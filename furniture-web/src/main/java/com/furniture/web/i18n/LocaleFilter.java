//---------------------------- MAIN ----------------------------//
//  Filename		:	LocaleFilter.java
//  Purpose			:	Filter chon ngon ngu cho moi request
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.i18n;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;


/**
 * Chạy ĐẦU TIÊN cho mọi request (khai báo trước CsrfFilter trong web.xml):
 * đọc cookie "lang" (vi/en), không có thì dùng tiếng Việt.
 * Lưu bằng cookie (không dùng session) nên đăng xuất vẫn giữ ngôn ngữ đã chọn.
 * @author Nhom 6
 */
public class LocaleFilter implements Filter {

	/**
	 * Đọc cookie "lang", gán ngôn ngữ cho request và ghi lại trang hiện
	 * tại cho nút VI | EN.
	 * @author Nhom 6
	 * @param request request hiện tại
	 * @param response response
	 * @param chain chuỗi filter tiếp theo
	 */
	@Override
	public void doFilter(ServletRequest request, ServletResponse response,
			FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;

		String lang = null;
		if (req.getCookies() != null) {
			for (Cookie c : req.getCookies()) {
				if (I18n.LANG.equals(c.getName())) {
					lang = I18n.normalize(c.getValue());
				}
			}
		}
		I18n.apply(req, lang != null ? lang : I18n.DEFAULT_LANG);

		// Trang hiện tại (để nút VI | EN quay lại đúng chỗ).
		// Trang hiện ra sau POST trong khu admin (VD /admin/users/create báo
		// lỗi) không mở lại bằng GET được
		// -> bỏ trống, lang-switch.jspf tự quay về crumbHref. /login, /register
		// thì GET lại được.
		String path = req.getRequestURI().substring(req.getContextPath()
				.length());
		if ("GET".equalsIgnoreCase(req.getMethod())) {
			String qs = req.getQueryString();
			req.setAttribute("langBack", qs == null ? path : path + "?" + qs);
		} else if (!path.startsWith("/admin")) {
			req.setAttribute("langBack", path);
		}
		chain.doFilter(request, response);
	}
}
