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
//---------------------------- EDIT4 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	20/12/2026
//  Content			:	Phan quyen chuc nang cho STAFF: chan /admin/**
//						theo bang AdminPermissions, nap lai phien khi
//						Admin vua sua tai khoan
//  ChangedSign		:	@huy
//---------------------------- EDIT5 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	30/12/2026
//  Content			:	Dat lich /appointments/new va bao gia /quotes/new:
//						chi khach hang (CUSTOMER) da dang nhap
//  ChangedSign		:	@huy

package com.furniture.web.filter;

import com.furniture.dto.SessionUser;
import com.furniture.entity.Permission;
import com.furniture.entity.Role;
import com.furniture.service.UserServiceLocal;
import com.furniture.web.util.PermissionStamps;
import com.furniture.web.util.WebUtils;
import com.furniture.web.i18n.I18n;

import jakarta.ejb.EJB;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


/**
 * Bảo vệ khu /admin/* và /account/*:
 *  - Chưa đăng nhập -> chuyển tới /login, đăng nhập xong quay lại đúng trang.
 *  - /account, /account/*, /events, /events/*, /cart, /cart/*,
 *    /checkout, /checkout/*: chỉ cần đăng nhập, mọi
 *    vai trò đều vào được.
 *  - @huy: /appointments/new, /quotes/new: chỉ CUSTOMER, vai trò
 *    khác -> 403.
 *  - /admin/*: CUSTOMER -> 403.
 *  - @huy: /admin/** của STAFF chặn theo chức năng được cấp
 *    (bảng AdminPermissions). Chức năng chỉ dành cho ADMIN
 *    (users, showrooms, banners, events) -> 403.
 *  - @huy: tài khoản vừa bị Admin sửa thì nạp lại SessionUser
 *    (PermissionStamps); bị khóa hoặc bị xóa thì đăng xuất.
 * @author Nhom 6
 */
public class AuthFilter implements Filter {

	// @huy: nạp lại vai trò, quyền khi tài khoản vừa bị sửa
	@EJB
	private UserServiceLocal userService;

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
		// @huy: Admin vừa sửa tài khoản này -> nạp lại quyền ngay
		user = refreshIfStale(req, resp, user, path);
		if (user == null) {
			return;
		}
		// @huy: đặt lịch, báo giá chỉ dành cho khách hàng
		boolean customerOnly = path.equals("/appointments/new")
				|| path.equals("/quotes/new");
		if (customerOnly && user.getRole() != Role.CUSTOMER) {
			forbid(req, resp, I18n.t(req, "error.403.customerOnly"));
			return;
		}
		// @dang: thêm vòng quay /events (khách nào cũng vào được)
		boolean accountArea = path.equals("/account")
				|| path.startsWith("/account/")
				|| path.equals("/events") || path.startsWith("/events/")
				// @nhat: giỏ hàng, thanh toán
				|| path.equals("/cart") || path.startsWith("/cart/")
				|| path.equals("/checkout") || path.startsWith("/checkout/");
		if (!accountArea && !customerOnly && !user.isCanAccessAdmin()) {
			forbid(req, resp, I18n.t(req, "error.403.noAdminAccess"));
			return;
		}
		// @huy: thay danh sách adminOnly cũ (users, showrooms, @vy
		// banners, events) bằng bảng quyền AdminPermissions
		if (AdminPermissions.isAdminPath(path) && !user.isAdmin()
				&& !checkPermission(req, resp, user, path)) {
			return;
		}

		// Trang quản trị / trang cá nhân không cho trình duyệt lưu cache
		// (bấm Back sau khi đăng xuất không xem lại được)
		resp.setHeader("Cache-Control", "no-store");
		chain.doFilter(request, response);
	}

	/**
	 * @huy: kiểm tra STAFF có chức năng của trang /admin/** không.
	 * Vào /admin mà không có quyền Tổng quan thì chuyển tới trang
	 * đầu tiên được dùng.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 * @param user người đang đăng nhập (không phải ADMIN)
	 * @param path đường dẫn đã bỏ context path
	 * @return true nếu cho đi tiếp; false nếu đã trả 403 / chuyển trang
	 */
	private boolean checkPermission(HttpServletRequest req,
			HttpServletResponse resp, SessionUser user, String path)
			throws ServletException, IOException {
		Permission need = AdminPermissions.of(path);
		if (need == null || !need.isStaffGrantable()) {
			String key = need == Permission.USERS ? "error.403.adminOnly"
					: "error.403.adminOnlyFeature";
			forbid(req, resp, I18n.t(req, key));
			return false;
		}
		if (user.has(need)) {
			return true;
		}
		boolean home = path.equals("/admin") || path.equals("/admin/");
		Permission first = user.firstPermission();
		if (home && first != null) {
			resp.sendRedirect(req.getContextPath()
					+ AdminPermissions.homeOf(first));
			return false;
		}
		forbid(req, resp, I18n.t(req, first == null
				? "error.403.noPermissions" : "error.403.noPermission"));
		return false;
	}

	/**
	 * @huy: nếu Admin vừa sửa tài khoản đang đăng nhập thì nạp lại
	 * SessionUser (vai trò, quyền); tài khoản đã bị khóa hoặc xóa thì
	 * hủy phiên và về trang đăng nhập.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 * @param user thông tin phiên hiện tại
	 * @param path đường dẫn đã bỏ context path
	 * @return thông tin phiên (mới hoặc cũ); null nếu đã chuyển về
	 *   trang đăng nhập
	 */
	private SessionUser refreshIfStale(HttpServletRequest req,
			HttpServletResponse resp, SessionUser user, String path)
			throws IOException {
		HttpSession session = req.getSession(false);
		long stamp = PermissionStamps.latest(user.getId());
		if (session == null || !PermissionStamps.isStale(session, stamp)) {
			return user;
		}
		SessionUser fresh = userService.refreshSession(user.getId());
		if (fresh == null) {
			session.invalidate();
			resp.sendRedirect(req.getContextPath() + "/login?next="
					+ URLEncoder.encode(path, StandardCharsets.UTF_8));
			return null;
		}
		session.setAttribute(WebUtils.SESSION_USER, fresh);
		PermissionStamps.markFresh(session, stamp);
		return fresh;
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
