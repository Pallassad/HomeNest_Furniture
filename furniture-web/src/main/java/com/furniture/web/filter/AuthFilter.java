//---------------------------- MAIN ----------------------------//
//  Filename		:	AuthFilter.java
//  Purpose			:	Filter kiem tra dang nhap va quyen vao /admin,
//						/account
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	03/12/2026
//  Content			:	Banner trang chu (F10) chi danh cho ADMIN
//  ChangedSign		:	@vy
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Nguyen Van Dang
//  Edit date		:	07/12/2026
//  Content			:	Vong quay /events: chi can dang nhap;
//						/admin/events chi danh cho ADMIN
//  ChangedSign		:	@dang
//---------------------------- EDIT3 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Gio hang /cart va thanh toan /checkout: chi can dang nhap
//						(F6)
//  ChangedSign		:	@nhat

package com.furniture.web.filter;

import com.furniture.dto.SessionUser;
import com.furniture.web.util.WebUtils;
import com.furniture.web.i18n.I18n;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


/**
 * Bảo vệ khu /admin/* và /account/*:
 *  - Chưa đăng nhập -> chuyển tới /login, đăng nhập xong quay lại đúng trang.
 *  - /account, /account/*, /events, /events/*, /cart, /cart/*,
 *    /checkout, /checkout/*: chỉ cần đăng nhập, mọi
 *    vai trò đều vào được.
 *  - /admin/*: CUSTOMER -> 403.
 *  - /admin/users/*, /admin/showrooms/*, /admin/banners/*,
 *    /admin/events/* chỉ dành cho ADMIN (STAFF -> 403).
 * @author Nhom 6
 */
public class AuthFilter implements Filter {

	/**
	 * Chặn /admin và /account: chưa đăng nhập thì về /login, sai quyền
	 * thì 403.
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
		HttpServletResponse resp = (HttpServletResponse) response;

		SessionUser user = WebUtils.currentUser(req);
		String path = req.getRequestURI().substring(req.getContextPath()
				.length());

		if (user == null) {
			String next = path + (req.getQueryString() != null ? "?"
					+ req.getQueryString() : "");
			resp.sendRedirect(req.getContextPath() + "/login?next="
					+ URLEncoder.encode(next, StandardCharsets.UTF_8));
			return;
		}
		// @dang: thêm vòng quay /events (khách nào cũng vào được)
		boolean accountArea = path.equals("/account")
				|| path.startsWith("/account/")
				|| path.equals("/events") || path.startsWith("/events/")
				// @nhat: giỏ hàng, thanh toán
				|| path.equals("/cart") || path.startsWith("/cart/")
				|| path.equals("/checkout") || path.startsWith("/checkout/");
		if (!accountArea && !user.isCanAccessAdmin()) {
			forbid(req, resp, I18n.t(req, "error.403.noAdminAccess"));
			return;
		}
		// Người dùng (F1), showroom (F11, UC29), banner (F10): chỉ ADMIN
		// @vy: thêm /admin/banners
		boolean adminOnly = path.startsWith("/admin/users")
				|| path.startsWith("/admin/showrooms")
				|| path.startsWith("/admin/banners")
				|| path.startsWith("/admin/events");
		if (adminOnly && !user.isAdmin()) {
			forbid(req, resp, I18n.t(req, "error.403.adminOnly"));
			return;
		}

		// Trang quản trị / trang cá nhân không cho trình duyệt lưu cache
		// (bấm Back sau khi đăng xuất không xem lại được)
		resp.setHeader("Cache-Control", "no-store");
		chain.doFilter(request, response);
	}

	/**
	 * Trả trang lỗi 403 kèm thông báo.
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 * @param message thông báo đã dịch theo ngôn ngữ
	 */
	private void forbid(HttpServletRequest req, HttpServletResponse resp,
			String message)
			throws ServletException, IOException {
		req.setAttribute("errorMessage", message);
		resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
		req.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(req,
				resp);
	}
}
