//---------------------------- MAIN ----------------------------//
//  Filename		:	LanguageServlet.java
//  Purpose			:	Servlet doi ngon ngu VI | EN (/lang)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.i18n;

import com.furniture.web.util.WebUtils;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Nút VI | EN:  GET /lang?l=en&back=/admin/users?page=2
 * Lưu lựa chọn vào cookie 1 năm rồi quay lại trang đang xem.
 * Chỉ đổi giao diện, không đụng dữ liệu nên dùng GET là đủ (không cần CSRF
 * token).
 * @author Nhom 6
 */
@WebServlet(name = "LanguageServlet", urlPatterns = "/lang")
public class LanguageServlet extends HttpServlet {

	private static final int ONE_YEAR = 365 * 24 * 60 * 60;

	/**
	 * Lưu ngôn ngữ chọn vào cookie 1 năm rồi quay lại trang đang xem.
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		String lang = I18n.normalize(req.getParameter("l"));
		if (lang != null) {
			Cookie cookie = new Cookie(I18n.LANG, lang);
			cookie.setPath(req.getContextPath().isEmpty() ? "/"
					: req.getContextPath());
			cookie.setMaxAge(ONE_YEAR);
			cookie.setHttpOnly(true);
			resp.addCookie(cookie);
		}

		// Chỉ quay về đường dẫn nội bộ (chặn Open Redirect), không quay lại
		// chính /lang
		String back = req.getParameter("back");
		if (!WebUtils.isSafeRedirect(back) || back.startsWith("/lang")) {
			back = "/";
		}
		resp.sendRedirect(req.getContextPath() + back);
	}
}
