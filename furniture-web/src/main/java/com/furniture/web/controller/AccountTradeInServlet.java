//---------------------------- MAIN ----------------------------//
//  Filename		:	AccountTradeInServlet.java
//  Purpose			:	Khach gui, xem, phan loai, huy, dong y / tu choi gia thu cu (F13)
//  Create date		:	14/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.SessionUser;
import com.furniture.dto.TradeInForm;
import com.furniture.entity.TradeInRequest;
import com.furniture.exception.BusinessException;
import com.furniture.service.AddressServiceLocal;
import com.furniture.service.ShowroomServiceLocal;
import com.furniture.service.TradeInServiceLocal;
import com.furniture.service.UploadServiceLocal;
import com.furniture.service.UserServiceLocal;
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
import java.util.Map;


/**
 * Thu cũ của khách (AuthFilter chặn /account/*). Mọi thao tác dùng mã
 * khách trong SESSION, không nhận mã khách từ form.
 *
 *  GET  /account/trade-ins           danh sách của tôi
 *  GET  /account/trade-ins/new       form gửi yêu cầu
 *  GET  /account/trade-ins/view?id=  chi tiết
 *  POST /account/trade-ins/new       gửi (multipart)
 *  POST /account/trade-ins/classify  tự chọn loại và tình trạng
 *  POST /account/trade-ins/cancel    hủy khi NEW hoặc SCHEDULED
 *  POST /account/trade-ins/accept    đồng ý giá
 *  POST /account/trade-ins/decline   từ chối giá
 * Form có ảnh nên token CSRF gửi kèm trên URL (_csrf).
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AccountTradeInServlet",
		urlPatterns = {"/account/trade-ins", "/account/trade-ins/*"})
@MultipartConfig
public class AccountTradeInServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final int PAGE_SIZE = 10;
	private static final String VIEW = "/WEB-INF/views/account/tradein-";
	private static final String LIST = "/account/trade-ins";
	/** Thao tác POST của trang chi tiết -> khóa thông báo thành công. */
	private static final Map<String, String> FLASH = Map.of(
			"/classify", "tradein.flash.classified",
			"/cancel", "tradein.flash.cancelled",
			"/accept", "tradein.flash.accepted",
			"/decline", "tradein.flash.declined");

	@EJB
	private TradeInServiceLocal tradeInService;

	@EJB
	private AddressServiceLocal addressService;

	@EJB
	private ShowroomServiceLocal showroomService;

	@EJB
	private UserServiceLocal userService;

	@EJB
	private UploadServiceLocal uploadService;

	/**
	 * Danh sách, chi tiết hoặc form gửi yêu cầu.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);

		req.setAttribute("accountTab", "tradeins");
		switch (WebUtils.action(req)) {
			case "/" -> {
				req.setAttribute("result", tradeInService.listMine(me.getId(),
						WebUtils.parseInt(req.getParameter("page"), 1),
						PAGE_SIZE));
				forward(req, resp, "list");
			}
			case "/new" -> {
				TradeInForm form = new TradeInForm();

				form.setPhone(userService.findById(me.getId()).getPhone());
				showForm(req, resp, form);
			}
			case "/view" -> {
				TradeInRequest r = tradeInService.findMine(WebUtils.parseLong(
						req.getParameter("id")), me.getId());

				if (r == null) {
					WebUtils.flash(req, "warning",
							I18n.t(req, "error.tradein.notFound"));
					resp.sendRedirect(req.getContextPath() + LIST);
					return;
				}
				req.setAttribute("tr", r);
				req.setAttribute("types", tradeInService.listTypes(true));
				forward(req, resp, "view");
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Gửi yêu cầu mới hoặc các nút trên trang chi tiết.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String action = WebUtils.action(req);

		if ("/new".equals(action)) {
			create(req, resp);
			return;
		}
		if (!FLASH.containsKey(action)) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		Long id = WebUtils.parseLong(req.getParameter("id"));
		Long me = WebUtils.currentUser(req).getId();

		try {
			switch (action) {
				case "/classify" -> tradeInService.classify(id, me,
						WebUtils.parseLong(req.getParameter("typeId")),
						req.getParameter("grade"));
				case "/cancel" -> tradeInService.cancel(id, me,
						req.getParameter("reason"));
				case "/accept" -> tradeInService.accept(id, me,
						WebUtils.parseInt(req.getParameter("version"), -1));
				default -> tradeInService.decline(id, me,
						WebUtils.parseInt(req.getParameter("version"), -1),
						req.getParameter("reason"));
			}
			WebUtils.flash(req, "success", I18n.t(req,
					"/accept".equals(action) && tradeInService
					.findMine(id, me).getCoupon() == null
					? "tradein.flash.acceptedFree" : FLASH.get(action)));
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger",
					AccountAppointmentServlet.firstError(req, e));
		}
		resp.sendRedirect(req.getContextPath() + LIST
				+ (id == null ? "" : "/view?id=" + id));
	}

	private void create(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		TradeInForm form = new TradeInForm();
		String lang = I18n.lang(req);

		form.setDescription(req.getParameter("description"));
		form.setPhone(req.getParameter("phone"));
		form.setMethod(req.getParameter("method"));
		form.setShowroomId(WebUtils.parseLong(req.getParameter("showroomId")));
		form.setAddressId(WebUtils.parseLong(req.getParameter("addressId")));
		form.setManual("1".equals(req.getParameter("manual")));
		form.setTypeId(WebUtils.parseLong(req.getParameter("typeId")));
		form.setGrade(req.getParameter("grade"));
		try {
			Long id = Uploads.saveAll(req, uploadService, "images",
					"tradeins", TradeInServiceLocal.MAX_IMAGES,
					"error.tradein.tooManyImages", urls -> tradeInService
					.submit(me.getId(), form, urls, lang));
			TradeInRequest r = tradeInService.findMine(id, me.getId());

			WebUtils.flash(req, "success", I18n.t(req,
					"tradein.flash.submitted", r.getCode()));
			resp.sendRedirect(req.getContextPath() + LIST + "/view?id=" + id);
		} catch (BusinessException e) {
			req.setAttribute("accountTab", "tradeins");
			I18n.showErrors(req, e);
			showForm(req, resp, form);
		}
	}

	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			TradeInForm form) throws ServletException, IOException {
		boolean ai = tradeInService.isAiAvailable();

		req.setAttribute("form", form);
		req.setAttribute("aiAvailable", ai);
		req.setAttribute("manual", form.isManual() || !ai);
		req.setAttribute("mock", tradeInService.isAiMock());
		req.setAttribute("types", tradeInService.listTypes(true));
		req.setAttribute("showrooms", showroomService.listActive());
		req.setAttribute("addresses", addressService.listByUser(
				WebUtils.currentUser(req).getId()));
		req.setAttribute("maxImages", TradeInServiceLocal.MAX_IMAGES);
		forward(req, resp, "new");
	}

	private static void forward(HttpServletRequest req,
			HttpServletResponse resp, String page)
			throws ServletException, IOException {
		req.getRequestDispatcher(VIEW + page + ".jsp").forward(req, resp);
	}
}
