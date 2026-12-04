//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminBannerServlet.java
//  Purpose			:	Quan ly banner trang chu (F10, chi ADMIN)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.BannerForm;
import com.furniture.entity.Banner;
import com.furniture.exception.BusinessException;
import com.furniture.service.BannerServiceLocal;
import com.furniture.service.UploadServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.Uploads;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Quản lý banner trang chủ (chỉ ADMIN, AuthFilter đã kiểm tra).
 *
 *  GET  /admin/banners            danh sách
 *  GET  /admin/banners/new        form thêm
 *  GET  /admin/banners/edit?id=   form sửa
 *  POST /admin/banners/create     lưu mới (multipart, có ảnh)
 *  POST /admin/banners/update     lưu sửa (multipart, có ảnh)
 *  POST /admin/banners/toggle     bật / tắt
 *  POST /admin/banners/delete     xóa (xóa luôn file ảnh đã tải)
 *
 * Không đặt giới hạn trong MultipartConfig: lý do xem AdminPostServlet.
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "AdminBannerServlet", urlPatterns = "/admin/banners/*")
@MultipartConfig
public class AdminBannerServlet extends HttpServlet {

	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/banners/list.jsp";
	private static final String FORM_VIEW =
			"/WEB-INF/views/admin/banners/form.jsp";
	private static final String LIST = "/admin/banners";

	@EJB
	private BannerServiceLocal bannerService;

	@EJB
	private UploadServiceLocal uploadService;

	/**
	 * Điều hướng GET: danh sách, form thêm, form sửa.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "banners");
		switch (WebUtils.action(req)) {
			case "/" -> {
				req.setAttribute("banners", bannerService.listAll());
				req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
			}
			case "/new" -> showForm(req, resp, new BannerForm(), null);
			case "/edit" -> {
				Banner b = bannerService.findById(
						WebUtils.parseLong(req.getParameter("id")));
				if (b == null) {
					WebUtils.flash(req, "warning",
							I18n.t(req, "error.banner.notFound"));
					resp.sendRedirect(req.getContextPath() + LIST);
					return;
				}
				showForm(req, resp, BannerForm.from(b), b);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST: thêm, sửa, bật/tắt, xóa.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "banners");
		Long id = WebUtils.parseLong(req.getParameter("id"));
		switch (WebUtils.action(req)) {
			case "/create", "/update" -> save(req, resp, id);
			case "/toggle" -> {
				try {
					Banner b = bannerService.toggle(id);
					WebUtils.flash(req, "success", I18n.t(req,
							b.getActive() ? "banners.flash.on"
									: "banners.flash.off", b.getTitle()));
				} catch (BusinessException e) {
					WebUtils.flash(req, "danger", I18n.message(req, e));
				}
				resp.sendRedirect(req.getContextPath() + LIST);
			}
			case "/delete" -> {
				try {
					uploadService.delete(bannerService.delete(id));
					WebUtils.flash(req, "success",
							I18n.t(req, "banners.flash.deleted"));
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
	 * Thêm hoặc sửa banner, kèm ảnh nếu có.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request multipart
	 * @param resp response
	 * @param id mã banner đang sửa, null nếu thêm mới
	 */
	private void save(HttpServletRequest req, HttpServletResponse resp,
			Long id) throws ServletException, IOException {
		boolean isNew = "/create".equals(WebUtils.action(req));
		Banner original = isNew ? null : bannerService.findById(id);
		if (!isNew && original == null) {
			WebUtils.flash(req, "warning",
					I18n.t(req, "error.banner.notFound"));
			resp.sendRedirect(req.getContextPath() + LIST);
			return;
		}
		BannerForm form = readForm(req);
		String typed = form.getImageUrl();
		String old = isNew ? null : original.getImageUrl();
		try {
			Banner b = Uploads.save(req, uploadService, "imageFile",
					"banners", old, url -> {
						if (url != null) {
							form.setImageUrl(url);
						}
						return isNew ? bannerService.create(form)
								: bannerService.update(id, form);
					});
			WebUtils.flash(req, "success", I18n.t(req, isNew
					? "banners.flash.created" : "banners.flash.updated",
					b.getTitle()));
			resp.sendRedirect(req.getContextPath() + LIST);
		} catch (BusinessException e) {
			form.setImageUrl(typed);
			I18n.showErrors(req, e);
			showForm(req, resp, form, original);
		}
	}

	/**
	 * Hiện form thêm / sửa.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 * @param editing banner đang sửa, null nếu thêm mới
	 */
	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			BannerForm form, Banner editing)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);
		req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
	}

	/**
	 * Đọc form banner từ request.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @return dữ liệu form
	 */
	private static BannerForm readForm(HttpServletRequest req) {
		BannerForm f = new BannerForm();
		f.setId(WebUtils.parseLong(req.getParameter("id")));
		f.setTitle(req.getParameter("title"));
		f.setImageUrl(req.getParameter("imageUrl"));
		f.setLinkUrl(req.getParameter("linkUrl"));
		f.setSortOrder(req.getParameter("sortOrder"));
		f.setStartAt(req.getParameter("startAt"));
		f.setEndAt(req.getParameter("endAt"));
		f.setActive(req.getParameter("active") != null);
		return f;
	}
}
