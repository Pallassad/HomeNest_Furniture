//---------------------------- MAIN ----------------------------//
//  Filename		:	RegisterServlet.java
//  Purpose			:	Servlet dang ky tai khoan khach hang
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.SessionUser;
import com.furniture.dto.UserForm;
import com.furniture.exception.BusinessException;
import com.furniture.service.UserServiceLocal;
import com.furniture.web.filter.CsrfFilter;
import com.furniture.web.util.WebUtils;
import com.furniture.web.i18n.I18n;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;


/**
 * Khách tự đăng ký tài khoản (luôn là CUSTOMER), đăng ký xong tự đăng
 * nhập và quay lại trang "next" nếu có.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "RegisterServlet", urlPatterns = "/register")
public class RegisterServlet extends HttpServlet {

	@EJB
	private UserServiceLocal userService;

	/**
	 * Hiện form đăng ký; đã đăng nhập thì về trang chủ.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		if (WebUtils.currentUser(req) != null) {
			resp.sendRedirect(req.getContextPath() + "/");
			return;
		}
		req.setAttribute("form", new UserForm());
		req.setAttribute("next", req.getParameter("next"));
		req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp")
				.forward(req, resp);
	}

	/**
	 * Đăng ký tài khoản khách hàng (luôn là CUSTOMER) rồi tự đăng nhập.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		UserForm form = new UserForm();
		form.setUsername(req.getParameter("username"));
		form.setEmail(req.getParameter("email"));
		form.setFullName(req.getParameter("fullName"));
		form.setPhone(req.getParameter("phone"));
		form.setPassword(req.getParameter("password"));
		form.setConfirmPassword(req.getParameter("confirmPassword"));
		String next = req.getParameter("next");
		req.setAttribute("next", next);
		// KHÔNG đọc role/status từ request: khách không được tự chọn làm ADMIN

		if (req.getParameter("agree") == null) {
			req.setAttribute("form", form);
			req.setAttribute("error", I18n.t(req, "error.terms.required"));
			req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp")
					.forward(req, resp);
			return;
		}

		try {
			SessionUser user = userService.register(form);
			req.changeSessionId();
			HttpSession session = req.getSession();
			session.setAttribute(WebUtils.SESSION_USER, user);
			session.setAttribute(CsrfFilter.TOKEN_ATTR, CsrfFilter.newToken());
			WebUtils.flash(req, "success", I18n.t(req, "flash.registered",
					user.getFullName()));
			resp.sendRedirect(req.getContextPath()
					+ (WebUtils.isSafeRedirect(next) ? next : "/"));
		} catch (BusinessException e) {
			form.setPassword(null);
			form.setConfirmPassword(null);
			req.setAttribute("form", form);
			I18n.showErrors(req, e);
			req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp")
					.forward(req, resp);
		}
	}
}
