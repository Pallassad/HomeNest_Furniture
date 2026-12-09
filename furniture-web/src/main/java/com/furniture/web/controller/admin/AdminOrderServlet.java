//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminOrderServlet.java
//  Purpose			:	Quan ly don hang trong khu quan tri (F6, F7, UC19)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.entity.Order;
import com.furniture.service.OrderServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Quản lý đơn hàng. STAFF và ADMIN đều duyệt, giao, hủy được.
 *
 *  GET  /admin/orders               danh sách (tab trạng thái, tìm)
 *  GET  /admin/orders/view?id=      chi tiết đơn
 *  POST /admin/orders/confirm       PENDING -> CONFIRMED
 *  POST /admin/orders/ship          CONFIRMED -> SHIPPING (mã vận đơn)
 *  POST /admin/orders/deliver       SHIPPING -> DELIVERED
 *  POST /admin/orders/cancel        PENDING -> CANCELLED (lý do)
 *  POST /admin/orders/return        RETURN_REQUESTED -> RETURNED
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "AdminOrderServlet", urlPatterns = "/admin/orders/*")
public class AdminOrderServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/orders/list.jsp";
	private static final String DETAIL_VIEW =
			"/WEB-INF/views/admin/orders/view.jsp";
	private static final String LIST = "/admin/orders";
	private static final int PAGE_SIZE = 15;

	@EJB
	private OrderServiceLocal orderService;

	/**
	 * Điều hướng GET: danh sách, chi tiết.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "orders");
		switch (action(req)) {
			case "/" -> {
				String q = req.getParameter("q");
				String status = req.getParameter("status");
				req.setAttribute("result", orderService.search(q, status,
						page(req), PAGE_SIZE));
				req.setAttribute("counts", orderService.countByStatus());
				req.setAttribute("q", q);
				req.setAttribute("statusFilter", status);
				render(req, resp, LIST_VIEW);
			}
			case "/view" -> {
				Order o = orderService.findDetail(
						WebUtils.parseLong(req.getParameter("id")));
				if (o == null) {
					flashTo(req, resp, "warning", "error.order.notFound",
							LIST);
					return;
				}
				req.setAttribute("order", o);
				render(req, resp, DETAIL_VIEW);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST: đổi trạng thái đơn, rồi quay về trang chi tiết.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		String back = LIST + "/view?id=" + id;

		switch (action(req)) {
			case "/confirm" -> runAction(req, resp, back, () -> done(req,
					orderService.confirm(id)));
			case "/ship" -> runAction(req, resp, back, () -> done(req,
					orderService.ship(id, req.getParameter("trackingCode"))));
			case "/deliver" -> runAction(req, resp, back, () -> done(req,
					orderService.deliver(id)));
			case "/cancel" -> runAction(req, resp, back, () -> done(req,
					orderService.cancel(id, req.getParameter("reason"))));
			case "/return" -> runAction(req, resp, back, () -> done(req,
					orderService.completeReturn(id)));
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Câu báo sau khi đổi trạng thái: "Đơn X: <trạng thái mới>".
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param o đơn sau khi đổi
	 * @return câu thông báo đã dịch
	 */
	private static String done(HttpServletRequest req, Order o) {
		return I18n.t(req, "order.flash.moved", o.getCode(),
				I18n.t(req, "order.status." + o.getStatus()));
	}
}
