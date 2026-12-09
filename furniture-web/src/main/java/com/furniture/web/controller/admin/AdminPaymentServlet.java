//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminPaymentServlet.java
//  Purpose			:	Danh sach cac lan thanh toan (COD, VNPAY) trong khu
//						quan tri (F6)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.service.OrderServiceLocal;
import com.furniture.web.util.Vnpay;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * GET /admin/payments: các lần thanh toán, lọc theo trạng thái, tìm
 * theo mã đơn / mã giao dịch. Chỉ xem; đổi trạng thái đơn ở /admin/orders.
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "AdminPaymentServlet",
		urlPatterns = "/admin/payments/*")
public class AdminPaymentServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String VIEW =
			"/WEB-INF/views/admin/payments/list.jsp";
	private static final int PAGE_SIZE = 15;

	@EJB
	private OrderServiceLocal orderService;

	/**
	 * Danh sách lần thanh toán.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String q = req.getParameter("q");
		String status = req.getParameter("status");

		if (!"/".equals(action(req))) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		req.setAttribute("activeMenu", "payments");
		req.setAttribute("result", orderService.searchPayments(q, status,
				page(req), PAGE_SIZE));
		req.setAttribute("counts", orderService.countPayments());
		req.setAttribute("q", q);
		req.setAttribute("statusFilter", status);
		req.setAttribute("vnpayReady", Vnpay.isConfigured());
		render(req, resp, VIEW);
	}
}
