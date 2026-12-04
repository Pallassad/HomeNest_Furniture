//---------------------------- MAIN ----------------------------//
//  Filename		:	LoginServlet.java
//  Purpose			:	Servlet dang nhap (GET form, POST xac thuc)
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.SessionUser;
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
 * Đăng nhập chung cho mọi vai trò.
 * ADMIN / STAFF -> /admin ; CUSTOMER -> trang chủ.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

	@EJB
	private UserServiceLocal userService;

	/**
	 * Hiện form đăng nhập; đã đăng nhập rồi thì về trang chủ tương ứng.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser user = WebUtils.currentUser(req);
		// đã đăng nhập thì khỏi hiện form
		if (user != null) {
			resp.sendRedirect(req.getContextPath() + homeOf(user));
			return;
		}
		req.setAttribute("next", req.getParameter("next"));
		req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req,
				resp);
	}

	/**
	 * Xác thực đăng nhập, đổi session id (chống Session Fixation) rồi
	 * chuyển về trang "next" nếu an toàn.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String login = req.getParameter("login");
		String password = req.getParameter("password");
		String next = req.getParameter("next");

		try {
			SessionUser user = userService.authenticate(login, password);

			// Đổi session id sau đăng nhập -> chống Session Fixation
			req.changeSessionId();
			HttpSession session = req.getSession();
			session.setAttribute(WebUtils.SESSION_USER, user);
			session.setAttribute(CsrfFilter.TOKEN_ATTR, CsrfFilter.newToken());

			WebUtils.flash(req, "success", I18n.t(req, "flash.welcome",
					user.getFullName()));
			String target = homeOf(user);
			// Chỉ quay lại trang "next" nếu là đường dẫn nội bộ và user có
			// quyền vào
			if (WebUtils.isSafeRedirect(next) && (!next.startsWith("/admin")
					|| user.isCanAccessAdmin())) {
				target = next;
			}
			resp.sendRedirect(req.getContextPath() + target);
		} catch (BusinessException e) {
			req.setAttribute("error", I18n.message(req, e));
			// giữ lại tên đã nhập, KHÔNG giữ mật khẩu
			req.setAttribute("login", login);
			req.setAttribute("next", next);
			req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
					.forward(req, resp);
		}
	}

	/**
	 * Trang đích sau đăng nhập theo vai trò.
	 * @author Pham Nhut Gia Huy
	 * @param user người vừa đăng nhập
	 * @return "/admin" cho ADMIN, STAFF; "/" cho khách
	 */
	static String homeOf(SessionUser user) {
		return user.isCanAccessAdmin() ? "/admin" : "/";
	}
}
