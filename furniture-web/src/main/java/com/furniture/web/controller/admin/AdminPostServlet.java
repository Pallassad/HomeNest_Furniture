//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminPostServlet.java
//  Purpose			:	Quan ly bai viet trong khu quan tri (F10)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.PostForm;
import com.furniture.entity.Post;
import com.furniture.exception.BusinessException;
import com.furniture.service.PostServiceLocal;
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
import java.util.List;


/**
 * Quản lý bài viết (STAFF và ADMIN, AuthFilter đã kiểm tra).
 *
 *  GET  /admin/posts?q=&amp;status=&amp;page=   danh sách
 *  GET  /admin/posts/new                 form thêm
 *  GET  /admin/posts/edit?id=            form sửa
 *  POST /admin/posts/create              lưu mới (multipart, có ảnh)
 *  POST /admin/posts/update              lưu sửa (multipart, có ảnh)
 *  POST /admin/posts/status              đăng / ẩn / về nháp
 *  POST /admin/posts/delete              xóa (bài đang đăng thì ẩn)
 *
 * Không đặt giới hạn trong @MultipartConfig: vượt giới hạn thì
 * GlassFish ném lỗi ngay ở CsrfFilter (trang 500). UploadService tự
 * dừng và báo lỗi khi ảnh quá 5 MB.
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "AdminPostServlet", urlPatterns = "/admin/posts/*")
@MultipartConfig
public class AdminPostServlet extends HttpServlet {

	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/posts/list.jsp";
	private static final String FORM_VIEW =
			"/WEB-INF/views/admin/posts/form.jsp";
	private static final String LIST = "/admin/posts";
	private static final int PAGE_SIZE = 10;
	private static final List<String> STATUSES =
			List.of(Post.DRAFT, Post.PUBLISHED, Post.HIDDEN);

	@EJB
	private PostServiceLocal postService;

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
		req.setAttribute("activeMenu", "posts");
		switch (WebUtils.action(req)) {
			case "/" -> showList(req, resp);
			case "/new" -> showForm(req, resp, new PostForm(), null);
			case "/edit" -> {
				Post p = postService.findById(
						WebUtils.parseLong(req.getParameter("id")));
				if (p == null) {
					WebUtils.flash(req, "warning",
							I18n.t(req, "error.post.notFound"));
					resp.sendRedirect(req.getContextPath() + LIST);
					return;
				}
				showForm(req, resp, PostForm.from(p), p);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST: thêm, sửa, đổi trạng thái, xóa.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "posts");
		Long id = WebUtils.parseLong(req.getParameter("id"));
		switch (WebUtils.action(req)) {
			case "/create", "/update" -> save(req, resp, id);
			case "/status" -> {
				try {
					Post p = postService.changeStatus(id,
							req.getParameter("status"));
					WebUtils.flash(req, "success", I18n.t(req,
							"posts.flash.status." + p.getStatus(),
							p.getTitle()));
				} catch (BusinessException e) {
					WebUtils.flash(req, "danger", I18n.message(req, e));
				}
				resp.sendRedirect(req.getContextPath() + LIST);
			}
			case "/delete" -> {
				try {
					String thumb = thumbnailOf(id);
					boolean removed = postService.delete(id);
					if (removed) {
						uploadService.delete(thumb);
					}
					WebUtils.flash(req, removed ? "success" : "info",
							I18n.t(req, removed ? "posts.flash.deleted"
									: "posts.flash.hiddenInstead"));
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
	 * Thêm (id null) hoặc sửa bài viết, kèm ảnh đại diện nếu có.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request multipart
	 * @param resp response
	 * @param id mã bài đang sửa, null nếu thêm mới
	 */
	private void save(HttpServletRequest req, HttpServletResponse resp,
			Long id) throws ServletException, IOException {
		boolean isNew = "/create".equals(WebUtils.action(req));
		Post original = isNew ? null : postService.findById(id);
		if (!isNew && original == null) {
			WebUtils.flash(req, "warning",
					I18n.t(req, "error.post.notFound"));
			resp.sendRedirect(req.getContextPath() + LIST);
			return;
		}
		PostForm form = readForm(req);
		String typed = form.getThumbnail();
		String old = isNew ? null : original.getThumbnail();
		try {
			Post p = Uploads.save(req, uploadService, "thumbnailFile",
					"posts", old, url -> {
						if (url != null) {
							form.setThumbnail(url);
						}
						return isNew ? postService.create(form,
								WebUtils.currentUser(req).getId())
								: postService.update(id, form);
					});
			WebUtils.flash(req, "success", I18n.t(req, isNew
					? "posts.flash.created" : "posts.flash.updated",
					p.getTitle()));
			resp.sendRedirect(req.getContextPath() + LIST);
		} catch (BusinessException e) {
			form.setThumbnail(typed);
			I18n.showErrors(req, e);
			showForm(req, resp, form, original);
		}
	}

	/**
	 * Hiện danh sách bài viết có tìm kiếm, lọc, phân trang.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void showList(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String q = req.getParameter("q");
		String status = req.getParameter("status");
		req.setAttribute("q", q);
		req.setAttribute("statusFilter", status);
		req.setAttribute("statuses", STATUSES);
		req.setAttribute("result", postService.search(q, status,
				WebUtils.parseInt(req.getParameter("page"), 1), PAGE_SIZE));
		req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
	}

	/**
	 * Hiện form thêm / sửa.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 * @param editing bài đang sửa, null nếu thêm mới
	 */
	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			PostForm form, Post editing)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);
		req.setAttribute("statuses", STATUSES);
		req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
	}

	/**
	 * Ảnh đại diện hiện tại của bài (để xóa file khi xóa bài).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 * @return link ảnh, hoặc null
	 */
	private String thumbnailOf(Long id) {
		Post p = postService.findById(id);
		return p == null ? null : p.getThumbnail();
	}

	/**
	 * Đọc form bài viết từ request.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @return dữ liệu form
	 */
	private static PostForm readForm(HttpServletRequest req) {
		PostForm f = new PostForm();
		f.setId(WebUtils.parseLong(req.getParameter("id")));
		f.setTitle(req.getParameter("title"));
		f.setSlug(req.getParameter("slug"));
		f.setSummary(req.getParameter("summary"));
		f.setContent(req.getParameter("content"));
		f.setThumbnail(req.getParameter("thumbnail"));
		f.setStatus(req.getParameter("status"));
		return f;
	}
}
