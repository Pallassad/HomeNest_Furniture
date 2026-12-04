//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminDashboardServlet.java
//  Purpose			:	Servlet trang tong quan khu quan tri
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.SessionUser;
import com.furniture.service.UserServiceLocal;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Trang tổng quan quản trị. Chỉ số người dùng là thật (chỉ ADMIN xem),
 * các ô khác để trống chờ làm.
 * @author Nhom 6
 */
@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/admin", "/admin/"})
public class AdminDashboardServlet extends HttpServlet {

	@EJB
	private UserServiceLocal userService;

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
		req.setAttribute("activeMenu", "dashboard");
		req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp")
				.forward(req, resp);
	}
}
