//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminDashboardServlet.java
//  Purpose			:	Servlet trang tong quan khu quan tri
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.DashboardData;
import com.furniture.dto.SessionUser;
import com.furniture.service.AppointmentServiceLocal;
import com.furniture.service.DashboardServiceLocal;
import com.furniture.service.OrderServiceLocal;
import com.furniture.service.QuoteServiceLocal;
import com.furniture.service.UserServiceLocal;
import com.furniture.service.WarrantyServiceLocal;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;


/**
 * Trang tổng quan quản trị: doanh thu, đơn, khách mới, phiên AI theo
 * 7 ngày / 30 ngày / 12 tháng, việc cần xử lý, đơn gần đây, sắp hết hàng.
 * Chỉ số tài khoản chỉ nạp cho ADMIN.
 * @author Nhom 6
 */
@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/admin", "/admin/"})
public class AdminDashboardServlet extends HttpServlet {

	@EJB
	private UserServiceLocal userService;

	@EJB
	private DashboardServiceLocal dashboardService;

	@EJB
	private OrderServiceLocal orderService;

	@EJB
	private QuoteServiceLocal quoteService;

	@EJB
	private WarrantyServiceLocal warrantyService;

	@EJB
	private AppointmentServiceLocal appointmentService;

	/**
	 * Hiển thị trang tổng quan; số liệu người dùng chỉ nạp cho ADMIN.
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		// Chỉ ADMIN được xem dữ liệu người dùng (số liệu, email...).
		// STAFF vẫn vào dashboard nhưng không nạp các số liệu này.
		if (me != null && me.isAdmin()) {
			req.setAttribute("stats", userService.stats());
			req.setAttribute("latestUsers", userService.latest(5));
		}
		int days = 30;
		try {
			days = Integer.parseInt(req.getParameter("days"));
		} catch (NumberFormatException e) {
			days = 30;
		}
		DashboardData dash = dashboardService.summary(days);
		String status = req.getParameter("status");
		Map<String, Long> orderCounts = orderService.countByStatus();

		req.setAttribute("dash", dash);
		req.setAttribute("orderCounts", orderCounts);
		req.setAttribute("recentStatus", status);
		req.setAttribute("recentOrders", orderService
				.search(null, status == null || status.isBlank()
						? null : status, 1, 6).getItems());
		req.setAttribute("newQuotes",
				quoteService.countByStatus().getOrDefault("NEW", 0L));
		req.setAttribute("newWarranty",
				warrantyService.countByStatus().getOrDefault("NEW", 0L));
		req.setAttribute("pendingAppts",
				appointmentService.countByStatus("PENDING"));
		req.setAttribute("activeMenu", "dashboard");
		req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp")
				.forward(req, resp);
	}
}
