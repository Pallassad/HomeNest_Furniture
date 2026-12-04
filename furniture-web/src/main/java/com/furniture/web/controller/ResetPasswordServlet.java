//---------------------------- MAIN ----------------------------//
//  Filename		:	ResetPasswordServlet.java
//  Purpose			:	Dat lai mat khau bang link trong email
//						(/reset-password?token=...)
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.exception.BusinessException;
import com.furniture.service.UserServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


/**
 * GET/POST /reset-password?token=...
 *  - Token sai, đã dùng hoặc hết hạn (30 phút): trang báo lỗi kèm link
 *    gửi lại.
 *  - Token đúng: form nhập mật khẩu mới; lưu xong token thành used = 1
 *    rồi chuyển về /login.
 * Trang có token trên URL nên tắt Referer và cache để token không lọt
 * sang trang khác hay nằm lại trong bộ nhớ trình duyệt.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "ResetPasswordServlet", urlPatterns = "/reset-password")
public class ResetPasswordServlet extends HttpServlet {

	private static final String VIEW = "/WEB-INF/views/auth/reset.jsp";

	@EJB
	private UserServiceLocal userService;

	/**
	 * Hiện form đặt mật khẩu mới, hoặc báo link không hợp lệ.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String token = req.getParameter("token");
		show(req, resp, token, userService.isResetTokenValid(token));
	}

	/**
	 * Lưu mật khẩu mới.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String token = req.getParameter("token");
		try {
			userService.resetPassword(token, req.getParameter("password"),
					req.getParameter("confirmPassword"));
			WebUtils.flash(req, "success", I18n.t(req, "flash.password.reset"));
			resp.sendRedirect(req.getContextPath() + "/login");
		} catch (BusinessException e) {
			if (!e.hasFieldErrors()) {
				// Token không còn dùng được
				show(req, resp, token, false);
				return;
			}
			req.setAttribute("errors", I18n.fieldErrors(req, e));
			show(req, resp, token, true);
		}
	}

	/**
	 * Hiện reset.jsp với header chống lộ token.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param token token gốc
	 * @param valid token còn dùng được không
	 */
	private static void show(HttpServletRequest req, HttpServletResponse resp,
			String token, boolean valid)
			throws ServletException, IOException {
		resp.setHeader("Referrer-Policy", "no-referrer");
		resp.setHeader("Cache-Control", "no-store");
		req.setAttribute("token", valid ? token : null);
		if (valid) {
			// Nút VI | EN quay lại đúng link (sau POST báo lỗi cũng vậy)
			req.setAttribute("langBack", "/reset-password?token="
					+ URLEncoder.encode(token, StandardCharsets.UTF_8));
		}
		req.setAttribute("tokenValid", valid);
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}
}
