//---------------------------- MAIN ----------------------------//
//  Filename		:	AccountServlet.java
//  Purpose			:	Trang ca nhan: ho so, doi mat khau, so dia chi
//						giao hang (/account/*)
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.AddressForm;
import com.furniture.dto.SessionUser;
import com.furniture.dto.UserForm;
import com.furniture.entity.Address;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.service.AddressServiceLocal;
import com.furniture.service.UserServiceLocal;
import com.furniture.util.VnAdmin;
import com.furniture.web.filter.CsrfFilter;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;


/**
 * Trang cá nhân của người đang đăng nhập (mọi vai trò).
 *
 *   GET  /account                         xem / sửa hồ sơ
 *   POST /account/profile                 lưu hồ sơ
 *   GET  /account/password                form đổi mật khẩu
 *   POST /account/password                đổi mật khẩu
 *   GET  /account/addresses               sổ địa chỉ
 *   GET  /account/addresses/new?next=...  form thêm địa chỉ
 *   GET  /account/addresses/edit?id=...   form sửa địa chỉ
 *   POST /account/addresses/create | update | delete | default
 *
 * AuthFilter đã chặn người chưa đăng nhập. Mã người dùng LUÔN lấy từ
 * session, không lấy từ form (chống IDOR). POST xong thì redirect
 * (PRG) kèm flash; lỗi nhập liệu thì hiện lại form với errors.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AccountServlet",
		urlPatterns = {"/account", "/account/*"})
public class AccountServlet extends HttpServlet {

	private static final String VIEW = "/WEB-INF/views/account/";
	private static final String ADDRESSES = "/account/addresses";
	/**
	 * Trang mà nút VI | EN quay lại. Form báo lỗi sau POST thì trỏ về
	 * trang GET tương ứng (URL POST mở bằng GET sẽ ra 404).
	 */
	private static final String LANG_BACK = "langBack";

	@EJB
	private UserServiceLocal userService;

	@EJB
	private AddressServiceLocal addressService;

	/**
	 * Hiện các trang xem / form.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		String path = subPath(req);
		switch (path) {
			case "/":
				showProfile(req, resp, me, null);
				break;
			case "/password":
				forward(req, resp, "password.jsp", "password");
				break;
			case "/addresses":
				showAddresses(req, resp, me);
				break;
			case "/addresses/new":
				showNewAddress(req, resp, me);
				break;
			case "/addresses/edit":
				showEditAddress(req, resp, me);
				break;
			default:
				resp.sendError(HttpServletResponse.SC_NOT_FOUND);
				break;
		}
	}

	/**
	 * Xử lý các form POST.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		String path = subPath(req);
		switch (path) {
			case "/profile":
				saveProfile(req, resp, me);
				break;
			case "/password":
				changePassword(req, resp, me);
				break;
			case "/addresses/create":
			case "/addresses/update":
				saveAddress(req, resp, me, path.endsWith("create"));
				break;
			case "/addresses/delete":
			case "/addresses/default":
				changeAddress(req, resp, me, path.endsWith("delete"));
				break;
			default:
				resp.sendError(HttpServletResponse.SC_NOT_FOUND);
				break;
		}
	}

	// ===================== HỒ SƠ =====================

	/**
	 * Hiện trang hồ sơ. form null thì đổ dữ liệu từ CSDL.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param me người đang đăng nhập
	 * @param form dữ liệu khách vừa nhập (khi có lỗi), hoặc null
	 */
	private void showProfile(HttpServletRequest req, HttpServletResponse resp,
			SessionUser me, UserForm form)
			throws ServletException, IOException {
		User user = userService.findById(me.getId());
		if (user == null) {
			// Tài khoản đã bị xóa trong lúc đang đăng nhập
			req.getSession().invalidate();
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}
		req.setAttribute("user", user);
		req.setAttribute("form", form != null ? form : UserForm.from(user));
		forward(req, resp, "profile.jsp", "profile");
	}

	/**
	 * Lưu họ tên, email, số điện thoại; cập nhật lại session để header
	 * hiện tên mới.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param me người đang đăng nhập
	 */
	private void saveProfile(HttpServletRequest req, HttpServletResponse resp,
			SessionUser me) throws ServletException, IOException {
		UserForm form = new UserForm();
		form.setEmail(req.getParameter("email"));
		form.setFullName(req.getParameter("fullName"));
		form.setPhone(req.getParameter("phone"));
		try {
			SessionUser updated = userService.updateProfile(me.getId(), form);
			req.getSession().setAttribute(WebUtils.SESSION_USER, updated);
			WebUtils.flash(req, "success", I18n.t(req, "flash.profile.saved"));
			resp.sendRedirect(req.getContextPath() + "/account");
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			req.setAttribute(LANG_BACK, "/account");
			showProfile(req, resp, me, form);
		}
	}

	// ===================== ĐỔI MẬT KHẨU =====================

	/**
	 * Đổi mật khẩu; thành công thì đổi session id và token CSRF (phiên
	 * cũ lỡ bị lộ cũng không dùng tiếp được).
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param me người đang đăng nhập
	 */
	private void changePassword(HttpServletRequest req,
			HttpServletResponse resp, SessionUser me)
			throws ServletException, IOException {
		try {
			userService.changePassword(me.getId(),
					req.getParameter("currentPassword"),
					req.getParameter("password"),
					req.getParameter("confirmPassword"));
			req.changeSessionId();
			HttpSession session = req.getSession();
			session.setAttribute(CsrfFilter.TOKEN_ATTR, CsrfFilter.newToken());
			WebUtils.flash(req, "success",
					I18n.t(req, "flash.password.changed"));
			resp.sendRedirect(req.getContextPath() + "/account");
		} catch (BusinessException e) {
			// Không trả mật khẩu về form
			I18n.showErrors(req, e);
			req.setAttribute(LANG_BACK, "/account/password");
			forward(req, resp, "password.jsp", "password");
		}
	}

	// ===================== SỔ ĐỊA CHỈ =====================

	/**
	 * Danh sách địa chỉ, mặc định đứng đầu.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param me người đang đăng nhập
	 */
	private void showAddresses(HttpServletRequest req,
			HttpServletResponse resp, SessionUser me)
			throws ServletException, IOException {
		List<Address> list = addressService.listByUser(me.getId());
		req.setAttribute("addresses", list);
		req.setAttribute("maxAddresses", AddressServiceLocal.MAX_ADDRESSES);
		req.setAttribute("canAdd",
				list.size() < AddressServiceLocal.MAX_ADDRESSES);
		forward(req, resp, "addresses.jsp", "addresses");
	}

	/**
	 * Form thêm địa chỉ. Đủ 10 địa chỉ thì quay về danh sách kèm
	 * thông báo. Chưa có địa chỉ nào thì ô "mặc định" được tích sẵn.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param me người đang đăng nhập
	 */
	private void showNewAddress(HttpServletRequest req,
			HttpServletResponse resp, SessionUser me)
			throws ServletException, IOException {
		List<Address> list = addressService.listByUser(me.getId());
		if (list.size() >= AddressServiceLocal.MAX_ADDRESSES) {
			WebUtils.flash(req, "warning", I18n.t(req, "error.address.limit",
					AddressServiceLocal.MAX_ADDRESSES));
			resp.sendRedirect(req.getContextPath() + ADDRESSES);
			return;
		}
		AddressForm form = new AddressForm();
		form.setDefaultAddress(list.isEmpty());
		showAddressForm(req, resp, me, form, false);
	}

	/**
	 * Form sửa địa chỉ: chỉ mở được địa chỉ của chính mình.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param me người đang đăng nhập
	 */
	private void showEditAddress(HttpServletRequest req,
			HttpServletResponse resp, SessionUser me)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		Address a = addressService.findOwned(id, me.getId());
		if (a == null) {
			WebUtils.flash(req, "danger",
					I18n.t(req, "error.address.notFound"));
			resp.sendRedirect(req.getContextPath() + ADDRESSES);
			return;
		}
		showAddressForm(req, resp, me, AddressForm.from(a), true);
	}

	/**
	 * Đổ dữ liệu cho address-form.jsp: danh sách tỉnh và phường của
	 * tỉnh đang chọn (để trang dùng được cả khi tắt JavaScript).
	 * firstAddress = true khi khách chưa có địa chỉ nào (địa chỉ này
	 * sẽ tự thành mặc định); defaultLocked = true thì ô "mặc định"
	 * được tích sẵn và khóa lại (luôn phải có 1 địa chỉ mặc định).
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param me người đang đăng nhập
	 * @param form dữ liệu form
	 * @param editing true nếu đang sửa
	 */
	private void showAddressForm(HttpServletRequest req,
			HttpServletResponse resp, SessionUser me, AddressForm form,
			boolean editing) throws ServletException, IOException {
		Address current = addressService.getDefault(me.getId());
		boolean first = !editing && current == null;
		boolean defaultLocked = first || (editing && current != null
				&& current.getId().equals(form.getId()));
		req.setAttribute("firstAddress", first);
		req.setAttribute("defaultLocked", defaultLocked);
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);
		req.setAttribute("provinces", VnAdmin.provinces());
		req.setAttribute("wards", VnAdmin.wards(form.getProvince()));
		req.setAttribute("next", safeNext(req));
		forward(req, resp, "address-form.jsp", "addresses");
	}

	/**
	 * Lưu địa chỉ (thêm hoặc sửa). Thành công thì quay về "next" nếu
	 * là đường dẫn nội bộ, không thì về sổ địa chỉ.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param me người đang đăng nhập
	 * @param creating true = thêm mới, false = sửa
	 */
	private void saveAddress(HttpServletRequest req, HttpServletResponse resp,
			SessionUser me, boolean creating)
			throws ServletException, IOException {
		AddressForm form = new AddressForm();
		if (!creating) {
			form.setId(WebUtils.parseLong(req.getParameter("id")));
		}
		form.setReceiver(req.getParameter("receiver"));
		form.setPhone(req.getParameter("phone"));
		form.setProvince(req.getParameter("province"));
		form.setWard(req.getParameter("ward"));
		form.setDetail(req.getParameter("detail"));
		form.setDefaultAddress(req.getParameter("defaultAddress") != null);
		try {
			if (creating) {
				addressService.create(me.getId(), form);
				WebUtils.flash(req, "success",
						I18n.t(req, "flash.address.created"));
			} else {
				addressService.update(me.getId(), form);
				WebUtils.flash(req, "success",
						I18n.t(req, "flash.address.updated"));
			}
			String next = safeNext(req);
			resp.sendRedirect(req.getContextPath()
					+ (next != null ? next : ADDRESSES));
		} catch (BusinessException e) {
			if (!e.hasFieldErrors()) {
				// Lỗi chung (không tìm thấy, quá 10 địa chỉ): về danh sách
				WebUtils.flash(req, "danger", I18n.message(req, e));
				resp.sendRedirect(req.getContextPath() + ADDRESSES);
				return;
			}
			I18n.showErrors(req, e);
			req.setAttribute(LANG_BACK, creating ? ADDRESSES + "/new"
					: ADDRESSES + "/edit?id=" + form.getId());
			showAddressForm(req, resp, me, form, !creating);
		}
	}

	/**
	 * Xóa địa chỉ hoặc đặt làm mặc định (chỉ địa chỉ của chính mình),
	 * rồi quay về sổ địa chỉ kèm thông báo.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param me người đang đăng nhập
	 * @param delete true = xóa, false = đặt mặc định
	 */
	private void changeAddress(HttpServletRequest req,
			HttpServletResponse resp, SessionUser me, boolean delete)
			throws IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		try {
			if (delete) {
				addressService.delete(id, me.getId());
			} else {
				addressService.setDefault(id, me.getId());
			}
			WebUtils.flash(req, "success", I18n.t(req, delete
					? "flash.address.deleted" : "flash.address.defaultSet"));
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger", I18n.message(req, e));
		}
		resp.sendRedirect(req.getContextPath() + ADDRESSES);
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Phần đường dẫn sau /account: "/" cho chính /account.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @return "/", "/password", "/addresses/new"...
	 */
	private static String subPath(HttpServletRequest req) {
		String p = req.getPathInfo();
		if (p == null || p.isEmpty()) {
			return "/";
		}
		return p.length() > 1 && p.endsWith("/")
				? p.substring(0, p.length() - 1) : p;
	}

	/**
	 * Tham số next (trang quay về sau khi lưu địa chỉ), chỉ nhận đường
	 * dẫn nội bộ (chống Open Redirect).
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @return đường dẫn an toàn, hoặc null
	 */
	private static String safeNext(HttpServletRequest req) {
		String next = req.getParameter("next");
		return WebUtils.isSafeRedirect(next) ? next : null;
	}

	/**
	 * Chuyển tới JSP trong views/account, đánh dấu mục menu đang xem.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param jsp tên file JSP
	 * @param tab mục menu: profile | password | addresses
	 */
	private static void forward(HttpServletRequest req,
			HttpServletResponse resp, String jsp, String tab)
			throws ServletException, IOException {
		req.setAttribute("accountTab", tab);
		req.getRequestDispatcher(VIEW + jsp).forward(req, resp);
	}
}
