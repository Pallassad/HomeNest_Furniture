//---------------------------- MAIN ----------------------------//
//  Filename		:	AccountWarrantyServlet.java
//  Purpose			:	Khach gui, xem, huy yeu cau bao hanh / lap dat (F12)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.SessionUser;
import com.furniture.dto.WarrantyForm;
import com.furniture.entity.OrderItem;
import com.furniture.entity.WarrantyClaim;
import com.furniture.exception.BusinessException;
import com.furniture.service.AddressServiceLocal;
import com.furniture.service.UploadServiceLocal;
import com.furniture.service.WarrantyServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.Uploads;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;


/**
 * Yêu cầu bảo hành / lắp đặt của khách (AuthFilter chặn /account/*).
 *
 *  GET  /account/warranty            danh sách của tôi
 *  GET  /account/warranty/view?id=   chi tiết
 *  GET  /account/warranty/new?item=  mở form
 *  POST /account/warranty/new        gửi (multipart)
 *  POST /account/warranty/cancel     hủy khi còn NEW
 * Form có ảnh nên token CSRF gửi kèm trên URL (_csrf).
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "AccountWarrantyServlet",
		urlPatterns = {"/account/warranty", "/account/warranty/*"})
@MultipartConfig
public class AccountWarrantyServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final int PAGE_SIZE = 10;
	private static final String VIEW = "/WEB-INF/views/account/warranty";
	private static final String LIST = "/account/warranty";
	private static final String ORDERS = "/account/orders";

	@EJB
	private WarrantyServiceLocal warrantyService;

	@EJB
	private AddressServiceLocal addressService;

	@EJB
	private UploadServiceLocal uploadService;

	/**
	 * Danh sách, chi tiết hoặc form gửi yêu cầu.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		req.setAttribute("accountTab", "warranty");
		switch (WebUtils.action(req)) {
			case "/" -> {
				req.setAttribute("result", warrantyService.listMine(
						me.getId(), WebUtils.parseInt(
						req.getParameter("page"), 1), PAGE_SIZE));
				req.getRequestDispatcher(VIEW + ".jsp").forward(req, resp);
			}
			case "/view" -> {
				WarrantyClaim c = warrantyService.findMine(WebUtils.parseLong(
						req.getParameter("id")), me.getId());
				if (c == null) {
					WebUtils.flash(req, "warning",
							I18n.t(req, "error.warranty.notFound"));
					resp.sendRedirect(req.getContextPath() + LIST);
					return;
				}
				req.setAttribute("claim", c);
				req.getRequestDispatcher(VIEW + "-view.jsp")
						.forward(req, resp);
			}
			case "/new" -> {
				OrderItem item = prepare(req, resp);
				if (item != null) {
					showForm(req, resp, item, null);
				}
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Gửi yêu cầu mới hoặc hủy yêu cầu còn NEW.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		switch (WebUtils.action(req)) {
			case "/new" -> create(req, resp);
			case "/cancel" -> cancel(req, resp);
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	private void create(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		OrderItem item = prepare(req, resp);
		if (item == null) {
			return;
		}
		SessionUser me = WebUtils.currentUser(req);
		WarrantyForm form = new WarrantyForm();
		form.setOrderItemId(item.getId());
		form.setType(req.getParameter("type"));
		form.setDescription(req.getParameter("description"));
		form.setAddressId(WebUtils.parseLong(req.getParameter("addressId")));
		form.setPreferredDate(req.getParameter("preferredDate"));
		try {
			WarrantyClaim c = Uploads.saveAll(req, uploadService, "images",
					"warranty", WarrantyServiceLocal.MAX_IMAGES,
					"error.warranty.tooManyImages", urls -> warrantyService
					.create(me.getId(), form, urls));
			WebUtils.flash(req, "success",
					I18n.t(req, "warranty.flash.created", c.getCode()));
			resp.sendRedirect(req.getContextPath() + LIST + "/view?id="
					+ c.getId());
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			showForm(req, resp, item, form);
		}
	}

	private void cancel(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		try {
			WarrantyClaim c = warrantyService.cancelMine(id,
					WebUtils.currentUser(req).getId());
			WebUtils.flash(req, "success",
					I18n.t(req, "warranty.flash.cancelled", c.getCode()));
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger",
					AccountAppointmentServlet.firstError(req, e));
		}
		resp.sendRedirect(req.getContextPath() + LIST
				+ (id == null ? "" : "/view?id=" + id));
	}

	/**
	 * Kiểm khách được gửi yêu cầu cho món trên URL / form; không được thì
	 * báo flash đỏ và về danh sách đơn.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 * @return dòng đơn, hoặc null (đã chuyển hướng)
	 */
	private OrderItem prepare(HttpServletRequest req,
			HttpServletResponse resp) throws IOException {
		try {
			return warrantyService.prepare(WebUtils.parseLong(
					req.getParameter("item")),
					WebUtils.currentUser(req).getId());
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger",
					AccountAppointmentServlet.firstError(req, e));
			resp.sendRedirect(req.getContextPath() + ORDERS);
			return null;
		}
	}

	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			OrderItem item, WarrantyForm form)
			throws ServletException, IOException {
		LocalDate today = LocalDate.now();
		req.setAttribute("accountTab", "warranty");
		req.setAttribute("item", item);
		req.setAttribute("form", form);
		req.setAttribute("addresses", addressService.listByUser(
				WebUtils.currentUser(req).getId()));
		req.setAttribute("minDateIso", today.plusDays(1).toString());
		req.setAttribute("maxDateIso", today.plusDays(
				WarrantyServiceLocal.MAX_DAYS_AHEAD).toString());
		req.setAttribute("maxImages", WarrantyServiceLocal.MAX_IMAGES);
		req.getRequestDispatcher(VIEW + "-form.jsp").forward(req, resp);
	}
}
