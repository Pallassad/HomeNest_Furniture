//---------------------------- MAIN ----------------------------//
//  Filename		:	AccountReviewServlet.java
//  Purpose			:	Khach viet danh gia mon da giao (F10)
//  Create date		:	12/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.DeliveredItem;
import com.furniture.dto.SessionUser;
import com.furniture.exception.BusinessException;
import com.furniture.service.ReviewServiceLocal;
import com.furniture.service.UploadServiceLocal;
import com.furniture.util.CatalogUtil;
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
import java.time.format.DateTimeFormatter;


/**
 * Viết đánh giá cho món của đơn đã giao (AuthFilter chặn /account/*).
 *
 *  GET  /account/reviews/new?item=   mở form
 *  POST /account/reviews/new         lưu (multipart: item, rating,
 *                                    content, images)
 * Form có ảnh nên token CSRF gửi kèm trên URL (_csrf).
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "AccountReviewServlet",
		urlPatterns = {"/account/reviews", "/account/reviews/*"})
@MultipartConfig
public class AccountReviewServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String FORM_VIEW =
			"/WEB-INF/views/account/review-form.jsp";
	private static final String ORDERS = "/account/orders";

	@EJB
	private ReviewServiceLocal reviewService;

	@EJB
	private UploadServiceLocal uploadService;

	/**
	 * Mở form đánh giá; không được phép thì về danh sách đơn.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		if (!"/new".equals(WebUtils.action(req))) {
			resp.sendRedirect(req.getContextPath() + ORDERS);
			return;
		}
		DeliveredItem item = prepare(req, resp);
		if (item != null) {
			showForm(req, resp, item);
		}
	}

	/**
	 * Lưu đánh giá rồi về chi tiết đơn; lỗi thì hiện lại form.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		if (!"/new".equals(WebUtils.action(req))) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		DeliveredItem item = prepare(req, resp);
		if (item == null) {
			return;
		}
		SessionUser me = WebUtils.currentUser(req);
		String content = req.getParameter("content");
		Integer rating = CatalogUtil.parseInt(req.getParameter("rating"));
		try {
			Uploads.saveAll(req, uploadService, "images", "reviews",
					ReviewServiceLocal.MAX_IMAGES,
					"error.review.tooManyImages", urls -> reviewService
					.create(me.getId(), item.getOrderItemId(), rating,
							content, urls));
			WebUtils.flash(req, "success", I18n.t(req, "reviews.flash.created",
					item.getProductName()));
			resp.sendRedirect(req.getContextPath() + ORDERS + "/view?id="
					+ item.getOrderId());
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			req.setAttribute("rating", rating);
			req.setAttribute("content", content);
			showForm(req, resp, item);
		}
	}

	/**
	 * Kiểm khách được đánh giá món trên URL / form; không được thì báo
	 * flash đỏ và về danh sách đơn.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 * @return món được phép đánh giá, hoặc null (đã chuyển hướng)
	 */
	private DeliveredItem prepare(HttpServletRequest req,
			HttpServletResponse resp) throws IOException {
		try {
			return reviewService.prepare(WebUtils.parseLong(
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
			DeliveredItem item) throws ServletException, IOException {
		req.setAttribute("accountTab", "orders");
		req.setAttribute("item", item);
		req.setAttribute("deliveredText", item.getDeliveredAt()
				.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
		req.setAttribute("maxImages", ReviewServiceLocal.MAX_IMAGES);
		req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
	}
}
