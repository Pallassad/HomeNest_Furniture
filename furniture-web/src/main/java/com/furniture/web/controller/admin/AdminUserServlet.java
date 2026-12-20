//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminUserServlet.java
//  Purpose			:	Servlet CRUD nguoi dung trong khu quan tri
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	03/12/2026
//  Content			:	Dung WebUtils.action thay ham action rieng
//  ChangedSign		:	@vy

package com.furniture.web.controller.admin;

import com.furniture.dto.PageResult;
import com.furniture.dto.SessionUser;
import com.furniture.dto.UserForm;
import com.furniture.entity.Permission;
import com.furniture.entity.Role;
import com.furniture.entity.User;
import com.furniture.entity.UserStatus;
import com.furniture.exception.BusinessException;
import com.furniture.service.UserServiceLocal;
import com.furniture.web.util.PermissionStamps;
import com.furniture.web.util.WebUtils;
import com.furniture.web.i18n.I18n;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * CRUD người dùng (chỉ ADMIN – AuthFilter đã kiểm tra).
 *
 *  GET  /admin/users              danh sách + tìm kiếm + lọc + phân trang
 *  GET  /admin/users/new          form thêm
 *  POST /admin/users/create       lưu mới
 *  GET  /admin/users/edit?id=     form sửa
 *  POST /admin/users/update       lưu sửa
 *  POST /admin/users/toggle-lock  khóa / mở khóa
 *  POST /admin/users/delete       xóa
 * Form thêm/sửa có khối "Chức năng được phép dùng" (checkbox
 * name="perm") cho vai trò STAFF.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AdminUserServlet", urlPatterns = "/admin/users/*")
public class AdminUserServlet extends HttpServlet {

	private static final int PAGE_SIZE = 10;
	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/users/list.jsp";
	private static final String FORM_VIEW =
			"/WEB-INF/views/admin/users/form.jsp";

	@EJB
	private UserServiceLocal userService;

	/**
	 * Điều hướng GET: danh sách, form thêm, form sửa.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "users");
		req.setAttribute("roles", Role.values());
		req.setAttribute("statuses", UserStatus.values());

		switch (WebUtils.action(req)) {
			case "/" -> showList(req, resp);
			case "/new" -> {
				UserForm form = new UserForm();
				form.setRole(Role.CUSTOMER);
				form.setStatus(UserStatus.ACTIVE);
				showForm(req, resp, form, null);
			}
			case "/edit" -> {
				Long id = WebUtils.parseLong(req.getParameter("id"));
				User user = userService.findById(id);
				if (user == null) {
					WebUtils.flash(req, "warning", I18n.t(req,
							"error.user.notFound"));
					resp.sendRedirect(listUrl(req));
					return;
				}
				UserForm form = UserForm.from(user);
				// ADMIN trả về mọi mã: chỉ giữ mã cấp được cho STAFF
				form.setPermissions(Permission.onlyGrantable(
						userService.listPermissions(id)));
				showForm(req, resp, form, user);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST: thêm, sửa, khóa/mở khóa, xóa người dùng.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "users");
		req.setAttribute("roles", Role.values());
		req.setAttribute("statuses", UserStatus.values());
		SessionUser me = WebUtils.currentUser(req);

		switch (WebUtils.action(req)) {
			case "/create" -> {
				UserForm form = readForm(req);
				try {
					User created = userService.create(form);
					WebUtils.flash(req, "success", I18n.t(req,
							"flash.user.created", created.getUsername()));
					resp.sendRedirect(listUrl(req));
				} catch (BusinessException e) {
					redisplay(req, resp, form, null, e);
				}
			}
			case "/update" -> {
				Long id = WebUtils.parseLong(req.getParameter("id"));
				UserForm form = readForm(req);
				try {
					User updated = userService.update(id, form, me.getId());
					// quyền mới có hiệu lực ở request kế tiếp của người đó
					PermissionStamps.touch(updated.getId());
					WebUtils.flash(req, "success", I18n.t(req,
							"flash.user.updated", updated.getUsername()));
					resp.sendRedirect(listUrl(req));
				} catch (BusinessException e) {
					User original = userService.findById(id);
					if (original == null) {
						WebUtils.flash(req, "warning", I18n.message(req, e));
						resp.sendRedirect(listUrl(req));
						return;
					}
					form.setUsername(original.getUsername());
					redisplay(req, resp, form, original, e);
				}
			}
			case "/toggle-lock" -> {
				try {
					Long id = WebUtils.parseLong(req.getParameter("id"));
					User u = userService.toggleLock(id, me.getId());
					PermissionStamps.touch(u.getId());
					String key = u.isLocked()
							? "flash.user.locked" : "flash.user.unlocked";
					WebUtils.flash(req, "success",
							I18n.t(req, key, u.getUsername()));
				} catch (BusinessException e) {
					WebUtils.flash(req, "danger", I18n.message(req, e));
				}
				resp.sendRedirect(backToList(req));
			}
			case "/delete" -> {
				try {
					Long id = WebUtils.parseLong(req.getParameter("id"));
					userService.delete(id, me.getId());
					PermissionStamps.touch(id);
					WebUtils.flash(req, "success", I18n.t(req,
							"flash.user.deleted"));
				} catch (BusinessException e) {
					WebUtils.flash(req, "danger", I18n.message(req, e));
				}
				resp.sendRedirect(backToList(req));
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ---------------------------------------------------------------

	/**
	 * Hiển thị danh sách người dùng theo từ khóa, bộ lọc và trang.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	private void showList(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String keyword = req.getParameter("q");
		Role role = WebUtils.parseEnum(Role.class, req.getParameter("role"));
		UserStatus status = WebUtils.parseEnum(UserStatus.class,
				req.getParameter("status"));
		int page = WebUtils.parseInt(req.getParameter("page"), 1);

		PageResult<User> result = userService.search(keyword, role, status,
				page, PAGE_SIZE);
		req.setAttribute("result", result);
		List<Long> ids = new ArrayList<>();
		for (User u : result.getItems()) {
			ids.add(u.getId());
		}
		// số chức năng đã cấp của từng STAFF (cột "x/20")
		req.setAttribute("permCounts", userService.countPermissions(ids));
		req.setAttribute("permTotal", Permission.staffGrantable().size());
		req.setAttribute("stats", userService.stats());   // số đếm trên các tab
		req.setAttribute("q", keyword);
		req.setAttribute("roleFilter", role);
		req.setAttribute("statusFilter", status);
		req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
	}

	/**
	 * Hiển thị form thêm/sửa người dùng.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 * @param form dữ liệu điền sẵn vào form
	 * @param editing người dùng đang sửa, null nếu đang thêm mới
	 */
	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			UserForm form, User editing)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);     // null = đang thêm mới
		req.setAttribute("permGroups", Permission.grantableGroups());
		req.setAttribute("permTotal", Permission.staffGrantable().size());
		req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
	}

	/**
	 * Hiện lại form kèm lỗi, xóa mật khẩu đã nhập.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 * @param form dữ liệu người dùng đã nhập
	 * @param editing người dùng đang sửa, null nếu đang thêm mới
	 * @param e lỗi nghiệp vụ từ EJB
	 */
	private void redisplay(HttpServletRequest req, HttpServletResponse resp,
			UserForm form, User editing,
						   BusinessException e) throws ServletException,
						   		IOException {
		form.setPassword(null);
		form.setConfirmPassword(null);
		I18n.showErrors(req, e);
		showForm(req, resp, form, editing);
	}

	/**
	 * Đọc dữ liệu form người dùng từ request.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @return đối tượng UserForm
	 */
	private UserForm readForm(HttpServletRequest req) {
		UserForm f = new UserForm();
		f.setUsername(req.getParameter("username"));
		f.setEmail(req.getParameter("email"));
		f.setFullName(req.getParameter("fullName"));
		f.setPhone(req.getParameter("phone"));
		f.setPassword(req.getParameter("password"));
		f.setConfirmPassword(req.getParameter("confirmPassword"));
		f.setRole(WebUtils.parseEnum(Role.class, req.getParameter("role")));
		f.setStatus(WebUtils.parseEnum(UserStatus.class,
				req.getParameter("status")));
		// chỉ nhận mã hợp lệ; EJB lọc tiếp theo vai trò
		f.setPermissions(Permission.onlyGrantable(
				Permission.parseAll(req.getParameterValues("perm"))));
		return f;
	}


	/**
	 * Đường dẫn đầy đủ của trang danh sách người dùng.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @return URL trang danh sách
	 */
	private static String listUrl(HttpServletRequest req) {
		return req.getContextPath() + "/admin/users";
	}

	/**
	 * Sau khóa/xóa quay lại đúng trang + bộ lọc đang xem (gửi kèm trong
	 * input "back").
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @return đường dẫn danh sách người dùng
	 */
	private static String backToList(HttpServletRequest req) {
		String back = req.getParameter("back");
		if (back != null && back.startsWith("/admin/users")
				&& WebUtils.isSafeRedirect(back)) {
			return req.getContextPath() + back;
		}
		return listUrl(req);
	}
}
