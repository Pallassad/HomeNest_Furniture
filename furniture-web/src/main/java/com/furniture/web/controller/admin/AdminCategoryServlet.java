//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminCategoryServlet.java
//  Purpose			:	Quan ly danh muc, thuong hieu, khong gian (F2)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	04/12/2026
//  Content			:	Tach 3 trang rieng: /admin/categories,
//						/admin/brands, /admin/spaces
//  ChangedSign		:	@huy
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	10/12/2026
//  Content			:	Khong gian: tai anh tu may, ve dung dong vua luu
//  ChangedSign		:	@huy

package com.furniture.web.controller.admin;

import com.furniture.entity.Brand;
import com.furniture.entity.Category;
import com.furniture.entity.Space;
import com.furniture.exception.BusinessException;
import com.furniture.service.CategoryServiceLocal;
import com.furniture.service.UploadServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.Uploads;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


/**
 * Quản lý 3 bảng phụ của sản phẩm, mỗi bảng 1 trang riêng. Đường dẫn
 * chọn bảng: /admin/categories | /admin/brands | /admin/spaces.
 *
 *  GET  /admin/xxx              danh sách + form thêm
 *  GET  /admin/xxx?id=..        mở form sửa
 *  POST /admin/xxx/save         thêm / sửa (STAFF, ADMIN)
 *  POST /admin/xxx/delete       xóa (chỉ ADMIN)
 * @author Nguyen Van Dang
 */
@WebServlet(name = "AdminCategoryServlet", urlPatterns = {
	"/admin/categories/*", "/admin/brands/*", "/admin/spaces/*"})
@MultipartConfig
public class AdminCategoryServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	// @huy: đường dẫn trang -> loại bản ghi
	private static final Map<String, String> TYPES = Map.of(
			"/admin/categories", "category",
			"/admin/brands", "brand",
			"/admin/spaces", "space");
	private static final String[] FIELDS = {"name", "parentId",
		"sortOrder", "status", "logoUrl", "description", "spaceGroup",
		"imageUrl"};

	@EJB
	private CategoryServiceLocal categoryService;

	@EJB
	private UploadServiceLocal uploadService;

	/**
	 * Hiện trang; có type + id thì điền sẵn form sửa.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String type = TYPES.get(req.getServletPath());
		Long id = WebUtils.parseLong(req.getParameter("id"));

		if (!"/".equals(action(req))) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		if (id != null) {
			Map<String, Object> form = load(type, id);
			if (form == null) {
				flashTo(req, resp, "warning", "error.catalog.notFound",
						req.getServletPath());
				return;
			}
			req.setAttribute("form", form);
			req.setAttribute("editId", id);
		}
		show(req, resp, type);
	}

	/**
	 * Lưu hoặc xóa.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String type = TYPES.get(req.getServletPath());
		Long id = WebUtils.parseLong(req.getParameter("id"));

		switch (action(req)) {
			case "/save" -> save(req, resp, type, id);
			case "/delete" -> {
				if (!denyUnlessAdmin(req, resp)) {
					runAction(req, resp, req.getServletPath(),
							() -> delete(req, type, id));
				}
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Lưu bản ghi theo type; lỗi thì hiện lại trang kèm lỗi.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param type category | brand | space
	 * @param id mã bản ghi (null khi thêm)
	 */
	private void save(HttpServletRequest req, HttpServletResponse resp,
			String type, Long id) throws ServletException, IOException {
		String name;
		String back = req.getServletPath();

		try {
			switch (type == null ? "" : type) {
				case "category" -> name = categoryService.saveCategory(id,
						req.getParameter("name"),
						WebUtils.parseLong(req.getParameter("parentId")),
						req.getParameter("sortOrder"),
						req.getParameter("status")).getName();
				case "brand" -> name = categoryService.saveBrand(id,
						req.getParameter("name"),
						req.getParameter("logoUrl"),
						req.getParameter("description")).getName();
				case "space" -> {
					Space s = saveSpaceWithImage(req, id);
					name = s.getName();
					// @huy: về đúng dòng vừa lưu
					back += "?saved=" + s.getId() + "#space-" + s.getId();
				}
				default -> throw new BusinessException("error.validation");
			}
			flashTo(req, resp, "success", "catalog.flash.saved", back,
					name);
		} catch (BusinessException e) {
			Map<String, Object> form = new HashMap<>();
			for (String f : FIELDS) {
				form.put(f, req.getParameter(f));
			}
			I18n.showErrors(req, e);
			req.setAttribute("form", form);
			req.setAttribute("editId", id);
			show(req, resp, type);
		}
	}

	/**
	 * Lưu không gian kèm ảnh (file tải lên ưu tiên hơn link). Ảnh cũ
	 * đã tải lên bị xóa khi không còn dùng.
	 * @author Pham Nhut Gia Huy
	 * @param req request multipart
	 * @param id mã không gian (null khi thêm)
	 * @return không gian đã lưu
	 * @throws IOException lỗi đọc file tải lên
	 * @throws ServletException request không phải multipart
	 */
	private Space saveSpaceWithImage(HttpServletRequest req, Long id)
			throws IOException, ServletException {
		Space old = id == null ? null
				: categoryService.find(Space.class, id);
		String oldUrl = old == null ? null : old.getImageUrl();
		Space s = Uploads.save(req, uploadService, "imageFile", "spaces",
				null, url -> categoryService.saveSpace(id,
						req.getParameter("name"),
						req.getParameter("spaceGroup"),
						url != null ? url : req.getParameter("imageUrl")));

		if (!Objects.equals(oldUrl, s.getImageUrl())) {
			uploadService.delete(oldUrl);
		}
		return s;
	}

	/**
	 * Xóa bản ghi theo type.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param type category | brand | space
	 * @param id mã bản ghi
	 * @return câu thông báo đã dịch
	 */
	private String delete(HttpServletRequest req, String type, Long id) {
		switch (type == null ? "" : type) {
			case "category":
				return I18n.t(req, categoryService.deleteCategory(id)
						? "catalog.flash.deleted"
						: "catalog.flash.categoryHidden");
			case "brand":
				categoryService.deleteBrand(id);
				return I18n.t(req, "catalog.flash.deleted");
			case "space":
				Space s = categoryService.find(Space.class, id);
				String image = s == null ? null : s.getImageUrl();
				categoryService.deleteSpace(id);
				uploadService.delete(image);
				return I18n.t(req, "catalog.flash.deleted");
			default:
				throw new BusinessException("error.validation");
		}
	}

	/**
	 * Đọc bản ghi cần sửa thành map giá trị cho form.
	 * @author Nguyen Van Dang
	 * @param type category | brand | space
	 * @param id mã bản ghi
	 * @return tên ô -> giá trị, hoặc null nếu không tìm thấy
	 */
	private Map<String, Object> load(String type, Long id) {
		Map<String, Object> f = new HashMap<>();
		Category c = "category".equals(type)
				? categoryService.find(Category.class, id) : null;
		Brand b = "brand".equals(type)
				? categoryService.find(Brand.class, id) : null;
		Space s = "space".equals(type)
				? categoryService.find(Space.class, id) : null;

		if (c != null) {
			f.put("name", c.getName());
			f.put("parentId", c.getParent() == null ? null
					: c.getParent().getId());
			f.put("sortOrder", c.getSortOrder());
			f.put("status", c.getStatus());
		} else if (b != null) {
			f.put("name", b.getName());
			f.put("logoUrl", b.getLogoUrl());
			f.put("description", b.getDescription());
		} else if (s != null) {
			f.put("name", s.getName());
			f.put("spaceGroup", s.getSpaceGroup());
			f.put("imageUrl", s.getImageUrl());
		} else {
			return null;
		}
		return f;
	}

	/**
	 * Nạp danh sách của đúng 1 bảng rồi mở trang của bảng đó.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param type category | brand | space
	 */
	private void show(HttpServletRequest req, HttpServletResponse resp,
			String type) throws ServletException, IOException {
		// @huy: "/admin/brands" -> "brands" (tên menu = tên thư mục JSP)
		String page = req.getServletPath().substring(7);

		switch (type) {
			case "category" -> req.setAttribute("roots",
					categoryService.listRoots());
			case "brand" -> req.setAttribute("brands",
					categoryService.listBrands());
			default -> req.setAttribute("spaces",
					categoryService.listSpaces());
		}
		req.setAttribute("activeMenu", page);
		req.setAttribute("basePath", req.getServletPath());
		render(req, resp, "/WEB-INF/views/admin/" + page + "/list.jsp");
	}
}
