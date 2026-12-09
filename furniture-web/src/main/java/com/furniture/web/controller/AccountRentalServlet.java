//---------------------------- MAIN ----------------------------//
//  Filename		:	AccountRentalServlet.java
//  Purpose			:	Khach tu thue noi that: gui yeu cau, xem hop
//						dong, huy, bao tra do
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.RentalRequest;
import com.furniture.dto.SessionUser;
import com.furniture.entity.Address;
import com.furniture.entity.Rental;
import com.furniture.entity.RentalVariant;
import com.furniture.exception.BusinessException;
import com.furniture.service.AddressServiceLocal;
import com.furniture.service.RentalServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Thuê nội thất của tôi (AuthFilter chặn /account/*).
 *
 *  GET  /account/rentals            danh sách hợp đồng
 *  GET  /account/rentals/view?id=   chi tiết hợp đồng
 *  GET  /account/rentals/new?rv=    form thuê + tính thử tiền
 *  POST /account/rentals/new        gửi yêu cầu thuê (PENDING)
 *  POST /account/rentals/cancel     hủy khi chờ xác nhận (reason)
 *  POST /account/rentals/return     báo trả đồ khi đang thuê
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "AccountRentalServlet",
		urlPatterns = {"/account/rentals", "/account/rentals/*"})
public class AccountRentalServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String DIR = "/WEB-INF/views/account/";
	private static final String LIST = "/account/rentals";
	private static final int PAGE_SIZE = 10;

	@EJB
	private RentalServiceLocal rentalService;

	@EJB
	private AddressServiceLocal addressService;

	/**
	 * Danh sách / chi tiết / form thuê.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);

		req.setAttribute("accountTab", "rentals");
		switch (WebUtils.action(req)) {
			case "/" -> {
				req.setAttribute("result", rentalService.listMine(me.getId(),
						WebUtils.parseInt(req.getParameter("page"), 1),
						PAGE_SIZE));
				req.getRequestDispatcher(DIR + "rentals.jsp")
						.forward(req, resp);
			}
			case "/view" -> {
				Rental r = rentalService.findMine(WebUtils.parseLong(
						req.getParameter("id")), me.getId());
				if (r == null) {
					WebUtils.flash(req, "warning",
							I18n.t(req, "error.rental.notFound"));
					resp.sendRedirect(req.getContextPath() + LIST);
					return;
				}
				req.setAttribute("rental", r);
				req.getRequestDispatcher(DIR + "rental-view.jsp")
						.forward(req, resp);
			}
			case "/new" -> showForm(req, resp, readForm(req), false);
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Gửi yêu cầu thuê / hủy / báo trả đồ.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		Long id = WebUtils.parseLong(req.getParameter("id"));
		String action = WebUtils.action(req);

		if ("/new".equals(action)) {
			submit(req, resp);
			return;
		}
		try {
			switch (action) {
				case "/cancel" -> WebUtils.flash(req, "success", I18n.t(req,
						"rental.flash.cancelledMine", rentalService
								.cancelMine(id, me.getId(),
										req.getParameter("reason"))
								.getCode()));
				case "/return" -> WebUtils.flash(req, "success", I18n.t(req,
						"rental.flash.returnRequested", rentalService
								.requestReturnMine(id, me.getId())
								.getCode()));
				default -> {
					resp.sendError(HttpServletResponse.SC_NOT_FOUND);
					return;
				}
			}
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger",
					AccountAppointmentServlet.firstError(req, e));
		}
		resp.sendRedirect(req.getContextPath() + LIST + "/view?id=" + id);
	}

	/**
	 * Lưu yêu cầu thuê; lỗi thì hiện lại form.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void submit(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		RentalRequest form = readForm(req);
		Rental r;

		try {
			r = rentalService.request(WebUtils.currentUser(req).getId(),
					form);
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			showForm(req, resp, form, true);
			return;
		}
		WebUtils.flash(req, "success",
				I18n.t(req, "rental.flash.requested", r.getCode()));
		resp.sendRedirect(req.getContextPath() + LIST + "/view?id="
				+ r.getId());
	}

	/**
	 * Form thuê: món đang chọn, sổ địa chỉ và bảng tính thử tiền.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu đang nhập
	 * @param submitted true nếu vừa bấm gửi và bị lỗi (không tính thử)
	 */
	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			RentalRequest form, boolean submitted)
			throws ServletException, IOException {
		Long userId = WebUtils.currentUser(req).getId();
		RentalVariant rv = rentalService.findRentable(
				form.getRentalVariantId());
		Address def;

		if (rv == null) {
			WebUtils.flash(req, "warning",
					I18n.t(req, "error.rental.variantNotFound"));
			resp.sendRedirect(req.getContextPath() + "/rentals");
			return;
		}
		if (form.getMonths() == null) {
			form.setMonths(String.valueOf(rv.getMinMonths()));
		}
		if (form.getAddressId() == null) {
			def = addressService.getDefault(userId);
			form.setAddressId(def == null ? null : def.getId());
		}
		if (!submitted && form.getAddressId() != null) {
			try {
				req.setAttribute("quote", rentalService.preview(userId,
						form));
			} catch (BusinessException e) {
				req.setAttribute("errors", I18n.fieldErrors(req, e));
				req.setAttribute("previewError",
						AccountAppointmentServlet.firstError(req, e));
			}
		}
		req.setAttribute("rv", rv);
		req.setAttribute("form", form);
		req.setAttribute("addresses", addressService.listByUser(userId));
		req.getRequestDispatcher(DIR + "rental-new.jsp").forward(req, resp);
	}

	/**
	 * Đọc form thuê từ request.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @return dữ liệu form
	 */
	private static RentalRequest readForm(HttpServletRequest req) {
		RentalRequest f = new RentalRequest();

		f.setRentalVariantId(WebUtils.parseLong(req.getParameter("rv")));
		f.setAddressId(WebUtils.parseLong(req.getParameter("addressId")));
		if (req.getParameter("qty") != null) {
			f.setQty(req.getParameter("qty"));
		}
		f.setMonths(req.getParameter("months"));
		if (req.getParameter("startDate") != null) {
			f.setStartDate(req.getParameter("startDate"));
		}
		f.setNote(req.getParameter("note"));
		f.normalize();
		return f;
	}
}
