//---------------------------- MAIN ----------------------------//
//  Filename		:	AccountOrderServlet.java
//  Purpose			:	Don hang cua toi trong trang ca nhan: xem, huy,
//						yeu cau tra hang (F6)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.SessionUser;
import com.furniture.entity.Order;
import com.furniture.exception.BusinessException;
import com.furniture.service.OrderServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.Vnpay;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Đơn hàng của tôi (AuthFilter chặn /account/*).
 *
 *  GET  /account/orders             danh sách đơn
 *  GET  /account/orders/view?id=    chi tiết đơn
 *  POST /account/orders/cancel      hủy đơn PENDING (reason)
 *  POST /account/orders/return      yêu cầu trả hàng trong 7 ngày (reason)
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "AccountOrderServlet",
		urlPatterns = {"/account/orders", "/account/orders/*"})
public class AccountOrderServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String LIST_VIEW =
			"/WEB-INF/views/account/orders.jsp";
	private static final String DETAIL_VIEW =
			"/WEB-INF/views/account/order-view.jsp";
	private static final String LIST = "/account/orders";
	private static final int PAGE_SIZE = 10;

	@EJB
	private OrderServiceLocal orderService;

	/**
	 * Danh sách / chi tiết đơn.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);

		req.setAttribute("accountTab", "orders");
		switch (WebUtils.action(req)) {
			case "/" -> {
				req.setAttribute("result", orderService.listMine(me.getId(),
						WebUtils.parseInt(req.getParameter("page"), 1),
						PAGE_SIZE));
				req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
			}
			case "/view" -> {
				Order o = orderService.findMine(WebUtils.parseLong(
						req.getParameter("id")), me.getId());
				if (o == null) {
					WebUtils.flash(req, "warning",
							I18n.t(req, "error.order.notFound"));
					resp.sendRedirect(req.getContextPath() + LIST);
					return;
				}
				req.setAttribute("order", o);
				req.setAttribute("vnpayReady", Vnpay.isConfigured());
				req.getRequestDispatcher(DETAIL_VIEW).forward(req, resp);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Hủy đơn / yêu cầu trả hàng, rồi quay lại trang chi tiết.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		Long id = WebUtils.parseLong(req.getParameter("id"));
		String reason = req.getParameter("reason");

		try {
			switch (WebUtils.action(req)) {
				case "/cancel" -> WebUtils.flash(req, "success", I18n.t(req,
						"order.flash.cancelledMine",
						orderService.cancelMine(id, me.getId(), reason)
								.getCode()));
				case "/return" -> WebUtils.flash(req, "success", I18n.t(req,
						"order.flash.returnRequested",
						orderService.requestReturn(id, me.getId(), reason)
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
}
