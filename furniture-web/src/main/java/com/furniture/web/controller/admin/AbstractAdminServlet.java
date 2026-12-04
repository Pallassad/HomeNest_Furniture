//---------------------------- MAIN ----------------------------//
//  Filename		:	AbstractAdminServlet.java
//  Purpose			:	Lop cha cho servlet quan tri F2, F3, F4: dieu
//						huong, flash, kiem quyen ADMIN
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.SessionUser;
import com.furniture.exception.BusinessException;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Gom các bước lặp lại ở servlet sản phẩm, danh mục, nhà cung cấp,
 * phiếu nhập: đọc đường dẫn con, chuyển trang, báo flash, chặn STAFF
 * ở các việc chỉ ADMIN được làm. AuthFilter đã chặn khách.
 * @author Nguyen Van Dang
 */
public abstract class AbstractAdminServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String VIEW_403 = "/WEB-INF/views/error/403.jsp";

	/**
	 * Phần đường dẫn sau mẫu servlet (VD "/edit").
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @return đường dẫn con, mặc định "/"
	 */
	protected static String action(HttpServletRequest req) {
		String p = req.getPathInfo();

		return (p == null || p.isEmpty()) ? "/" : p;
	}

	/**
	 * Mở JSP.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param view đường dẫn JSP trong WEB-INF
	 */
	protected static void render(HttpServletRequest req,
			HttpServletResponse resp, String view)
			throws ServletException, IOException {
		req.getRequestDispatcher(view).forward(req, resp);
	}

	/**
	 * Chuyển về đường dẫn nội bộ (mẫu PRG).
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param path đường dẫn sau context path (VD "/admin/products")
	 */
	protected static void redirect(HttpServletRequest req,
			HttpServletResponse resp, String path) throws IOException {
		resp.sendRedirect(req.getContextPath() + path);
	}

	/**
	 * Báo flash rồi chuyển trang.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param type success | danger | warning | info
	 * @param key khóa i18n của thông báo
	 * @param path đường dẫn quay về
	 * @param args tham số {0}, {1}...
	 */
	protected static void flashTo(HttpServletRequest req,
			HttpServletResponse resp, String type, String key, String path,
			Object... args) throws IOException {
		WebUtils.flash(req, type, I18n.t(req, key, args));
		redirect(req, resp, path);
	}

	/**
	 * Chạy 1 thao tác POST ngắn (ẩn, xóa, duyệt...): thành công báo
	 * flash xanh, lỗi nghiệp vụ báo flash đỏ (lỗi theo ô thì lấy câu
	 * của ô đầu tiên), rồi chuyển về path.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param path đường dẫn quay về
	 * @param body thao tác, trả về câu thông báo đã dịch
	 */
	protected static void runAction(HttpServletRequest req,
			HttpServletResponse resp, String path, Action body)
			throws IOException {
		try {
			WebUtils.flash(req, "success", body.run());
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger", e.hasFieldErrors()
					? I18n.t(req, e.getFieldErrors().values().iterator()
							.next())
					: I18n.message(req, e));
		}
		redirect(req, resp, path);
	}

	/**
	 * Chặn STAFF ở việc chỉ ADMIN được làm: trả trang 403.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @return true nếu đã chặn (servlet dừng xử lý)
	 */
	protected static boolean denyUnlessAdmin(HttpServletRequest req,
			HttpServletResponse resp) throws ServletException, IOException {
		if (isAdmin(req)) {
			return false;
		}
		req.setAttribute("errorMessage",
				I18n.t(req, "error.catalog.adminOnly"));
		resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
		render(req, resp, VIEW_403);
		return true;
	}

	/**
	 * Người đang đăng nhập là ADMIN.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @return true nếu là ADMIN
	 */
	protected static boolean isAdmin(HttpServletRequest req) {
		SessionUser u = WebUtils.currentUser(req);

		return u != null && u.isAdmin();
	}

	/**
	 * Đọc số trang từ tham số "page" (mặc định 1).
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @return số trang
	 */
	protected static int page(HttpServletRequest req) {
		return WebUtils.parseInt(req.getParameter("page"), 1);
	}


	/**
	 * Thân 1 thao tác POST ngắn.
	 * @author Nguyen Van Dang
	 */
	@FunctionalInterface
	protected interface Action {

		/**
		 * Chạy thao tác.
		 * @author Nguyen Van Dang
		 * @return câu thông báo thành công đã dịch
		 */
		String run();
	}
}
