//---------------------------- MAIN ----------------------------//
//  Filename		:	LogoutServlet.java
//  Purpose			:	Servlet dang xuat, huy session
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.web.util.WebUtils;
import com.furniture.web.i18n.I18n;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;


/**
 * Đăng xuất bằng POST (có CSRF token) để trang khác không thể ép bạn đăng xuất
 * qua 1 link.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "LogoutServlet", urlPatterns = "/logout")
public class LogoutServlet extends HttpServlet {

	/**
	 * Hủy session hiện tại và quay về trang chủ.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		HttpSession session = req.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		WebUtils.flash(req, "info", I18n.t(req, "flash.signedOut"));
		resp.sendRedirect(req.getContextPath() + "/");
	}

	/**
	 * Không cho đăng xuất bằng GET, chỉ chuyển về trang chủ.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		resp.sendRedirect(req.getContextPath() + "/");
	}
}
