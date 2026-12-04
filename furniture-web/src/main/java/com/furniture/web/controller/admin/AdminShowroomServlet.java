//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminShowroomServlet.java
//  Purpose			:	Quan ly showroom trong khu quan tri (F11, UC29,
//						chi ADMIN)
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	03/12/2026
//  Content			:	Dung WebUtils.action thay ham action rieng
//  ChangedSign		:	@vy

package com.furniture.web.controller.admin;

import com.furniture.dto.ShowroomForm;
import com.furniture.entity.Showroom;
import com.furniture.exception.BusinessException;
import com.furniture.service.ShowroomServiceLocal;
import com.furniture.util.VnAdmin;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Quản lý showroom (chỉ ADMIN, AuthFilter đã kiểm tra).
 *
 *  GET  /admin/showrooms            danh sách
 *  GET  /admin/showrooms/new        form thêm
 *  GET  /admin/showrooms/edit?id=   form sửa
 *  POST /admin/showrooms/create     lưu mới
 *  POST /admin/showrooms/update     lưu sửa
 *  POST /admin/showrooms/toggle     ẩn / hiện
 *  POST /admin/showrooms/delete     xóa (đã có lịch hẹn thì chỉ ẩn)
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AdminShowroomServlet",
		urlPatterns = "/admin/showrooms/*")
public class AdminShowroomServlet extends HttpServlet {

	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/showrooms/list.jsp";
	private static final String FORM_VIEW =
			"/WEB-INF/views/admin/showrooms/form.jsp";
	private static final String LIST = "/admin/showrooms";

	@EJB
	private ShowroomServiceLocal showroomService;

	/**
	 * Điều hướng GET: danh sách, form thêm, form sửa.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "showrooms");
		switch (WebUtils.action(req)) {
			case "/" -> {
				req.setAttribute("showrooms", showroomService.listAll());
				req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
			}
			case "/new" -> showForm(req, resp, new ShowroomForm(), null);
			case "/edit" -> {
				Showroom s = showroomService.findById(
						WebUtils.parseLong(req.getParameter("id")));
				if (s == null) {
					WebUtils.flash(req, "warning",
							I18n.t(req, "error.showroom.notFound"));
					resp.sendRedirect(req.getContextPath() + LIST);
					return;
				}
				showForm(req, resp, ShowroomForm.from(s), s);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST: thêm, sửa, ẩn/hiện, xóa.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "showrooms");
		Long id = WebUtils.parseLong(req.getParameter("id"));
		switch (WebUtils.action(req)) {
			case "/create" -> {
				ShowroomForm form = readForm(req);
				try {
					Showroom s = showroomService.create(form);
					WebUtils.flash(req, "success", I18n.t(req,
							"showroom.flash.created", s.getName()));
					resp.sendRedirect(req.getContextPath() + LIST);
				} catch (BusinessException e) {
					redisplay(req, resp, form, null, e);
				}
			}
			case "/update" -> {
				ShowroomForm form = readForm(req);
				try {
					Showroom s = showroomService.update(id, form);
					WebUtils.flash(req, "success", I18n.t(req,
							"showroom.flash.updated", s.getName()));
					resp.sendRedirect(req.getContextPath() + LIST);
				} catch (BusinessException e) {
					Showroom original = showroomService.findById(id);
					if (original == null) {
						WebUtils.flash(req, "warning", I18n.message(req, e));
						resp.sendRedirect(req.getContextPath() + LIST);
						return;
					}
					redisplay(req, resp, form, original, e);
				}
			}
			case "/toggle" -> {
				try {
					Showroom s = showroomService.toggleVisibility(id);
					WebUtils.flash(req, "success", I18n.t(req,
							s.isActive() ? "showroom.flash.shown"
									: "showroom.flash.hidden",
							s.getName()));
				} catch (BusinessException e) {
					WebUtils.flash(req, "danger", I18n.message(req, e));
				}
				resp.sendRedirect(req.getContextPath() + LIST);
			}
			case "/delete" -> {
				try {
					boolean removed = showroomService.delete(id);
					WebUtils.flash(req, removed ? "success" : "info",
							I18n.t(req, removed ? "showroom.flash.deleted"
									: "showroom.flash.hiddenInstead"));
				} catch (BusinessException e) {
					WebUtils.flash(req, "danger", I18n.message(req, e));
				}
				resp.sendRedirect(req.getContextPath() + LIST);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Hiện form thêm / sửa.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 * @param editing showroom đang sửa, null nếu thêm mới
	 */
	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			ShowroomForm form, Showroom editing)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);
		req.setAttribute("provinces", VnAdmin.provinces());
		if (editing != null) {
			req.setAttribute("apptCount",
					showroomService.countAppointments(editing.getId()));
		}
		req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
	}

	/**
	 * Hiện lại form kèm lỗi.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu đã nhập
	 * @param editing showroom đang sửa, null nếu thêm mới
	 * @param e lỗi nghiệp vụ
	 */
	private void redisplay(HttpServletRequest req, HttpServletResponse resp,
			ShowroomForm form, Showroom editing, BusinessException e)
			throws ServletException, IOException {
		req.setAttribute("errors", I18n.fieldErrors(req, e));
		if (!e.hasFieldErrors()) {
			req.setAttribute("error", I18n.message(req, e));
		}
		showForm(req, resp, form, editing);
	}

	/**
	 * Đọc form showroom từ request.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @return dữ liệu form
	 */
	private static ShowroomForm readForm(HttpServletRequest req) {
		ShowroomForm f = new ShowroomForm();
		f.setId(WebUtils.parseLong(req.getParameter("id")));
		f.setName(req.getParameter("name"));
		f.setProvince(req.getParameter("province"));
		f.setAddress(req.getParameter("address"));
		f.setPhone(req.getParameter("phone"));
		f.setOpenTime(req.getParameter("openTime"));
		f.setCloseTime(req.getParameter("closeTime"));
		f.setMapUrl(req.getParameter("mapUrl"));
		f.setImageUrl(req.getParameter("imageUrl"));
		f.setStatus(req.getParameter("status"));
		return f;
	}
}
