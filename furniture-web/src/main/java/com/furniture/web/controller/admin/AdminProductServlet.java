//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminProductServlet.java
//  Purpose			:	Quan ly san pham, bien the, anh trong khu quan
//						tri (F2)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Van Dang
//  Edit date		:	03/12/2026
//  Content			:	Them anh bang cach tai file tu may (multipart)
//  ChangedSign		:	@nvdang
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	04/12/2026
//  Content			:	Luu anh qua UploadService dung chung (bo UploadUtil)
//  ChangedSign		:	@huy
//---------------------------- EDIT3 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	04/12/2026
//  Content			:	Bien the: doc 3 o dai, ngang, cao thay cho dimensions
//  ChangedSign		:	@huy

package com.furniture.web.controller.admin;

import com.furniture.dto.ProductForm;
import com.furniture.dto.VariantForm;
import com.furniture.entity.Product;
import com.furniture.entity.ProductVariant;
import com.furniture.exception.BusinessException;
import com.furniture.service.CategoryServiceLocal;
import com.furniture.service.ProductServiceLocal;
import com.furniture.service.UploadServiceLocal;
import com.furniture.util.TextUtil;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;


/**
 * Quản lý sản phẩm. STAFF: thêm, sửa, ẩn; xóa chỉ ADMIN.
 *
 *  GET  /admin/products                 danh sách (tìm, lọc, phân trang)
 *  GET  /admin/products/new             form thêm
 *  GET  /admin/products/edit?id=        form sửa + biến thể + ảnh
 *  POST /admin/products/create|update   lưu sản phẩm
 *  POST /admin/products/toggle|delete   ẩn-hiện / xóa
 *  POST /admin/products/variant         thêm / sửa biến thể
 *  POST /admin/products/variant-toggle  ẩn / hiện biến thể
 *  POST /admin/products/image-add|image-primary|image-delete
 *       (image-add nhận nhiều file ảnh từ máy và / hoặc 1 link ảnh)
 * @author Nguyen Van Dang
 */
@WebServlet(name = "AdminProductServlet", urlPatterns = "/admin/products/*")
// Không đặt giới hạn: vượt giới hạn container thì lỗi 500 ở filter;
// UploadService tự chặn ảnh > 5 MB và báo lỗi rõ ràng.
@MultipartConfig
public class AdminProductServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/products/list.jsp";
	private static final String FORM_VIEW =
			"/WEB-INF/views/admin/products/form.jsp";
	private static final String LIST = "/admin/products";
	private static final int PAGE_SIZE = 10;

	@EJB
	private ProductServiceLocal productService;

	@EJB
	private CategoryServiceLocal categoryService;

	@EJB
	private UploadServiceLocal uploadService;

	/**
	 * Điều hướng GET: danh sách, form thêm, form sửa.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "products");
		switch (action(req)) {
			case "/" -> list(req, resp);
			case "/new" -> showForm(req, resp, new ProductForm(), null, null);
			case "/edit" -> {
				Product p = productService.findById(
						WebUtils.parseLong(req.getParameter("id")));
				if (p == null) {
					flashTo(req, resp, "warning", "error.product.notFound",
							LIST);
					return;
				}
				showForm(req, resp, ProductForm.from(p), p, variantForm(req,
						p));
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		Long pid = WebUtils.parseLong(req.getParameter("productId"));
		String back = "/admin/products/edit?id=" + pid;

		req.setAttribute("activeMenu", "products");
		switch (action(req)) {
			case "/create", "/update" -> saveProduct(req, resp, id);
			case "/toggle" -> runAction(req, resp, LIST, () -> {
				Product p = productService.toggleStatus(id);
				return I18n.t(req, p.isActive() ? "product.flash.shown"
						: "product.flash.hidden", p.getName());
			});
			case "/delete" -> {
				if (!denyUnlessAdmin(req, resp)) {
					runAction(req, resp, LIST, () -> I18n.t(req,
							productService.delete(id)
									? "product.flash.deleted"
									: "product.flash.hiddenInstead"));
				}
			}
			case "/variant" -> saveVariant(req, resp, pid);
			case "/variant-toggle" -> runAction(req, resp, back + "#variants",
					() -> {
						ProductVariant v = productService.toggleVariant(id);
						return I18n.t(req, v.isActive()
								? "product.flash.variantShown"
								: "product.flash.variantHidden", v.getSku());
					});
			case "/image-add" -> runAction(req, resp, back + "#images",
					() -> addImages(req, pid));
			case "/image-primary", "/image-delete" -> runAction(req, resp,
					back + "#images", () -> {
						productService.changeImage(id,
								"/image-delete".equals(action(req)));
						return I18n.t(req, "product.flash.imageSaved");
					});
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Lưu các file ảnh chọn từ máy (ô imageFile, chọn được nhiều) và
	 * link ảnh (ô imageUrl, nếu có) vào sản phẩm.
	 * @author Nguyen Van Dang
	 * @param req request multipart
	 * @param productId mã sản phẩm
	 * @return câu thông báo đã dịch
	 */
	private String addImages(HttpServletRequest req, Long productId) {
		String url = TextUtil.trimToNull(req.getParameter("imageUrl"));
		int added = 0;

		try {
			for (Part part : req.getParts()) {
				if ("imageFile".equals(part.getName()) && part.getSize() > 0) {
					saveImage(productId, part);
					added++;
				}
			}
		} catch (IOException | ServletException | IllegalStateException e) {
			throw new BusinessException("error.upload.failed");
		}
		if (url != null) {
			productService.addImage(productId, url);
			added++;
		}
		if (added == 0) {
			throw BusinessException.field("imageFile", "error.upload.empty");
		}
		return I18n.t(req, "product.flash.imagesAdded", added);
	}

	/**
	 * Lưu 1 file ảnh rồi gắn vào sản phẩm; gắn lỗi thì xóa file vừa
	 * lưu để không sinh ảnh rác.
	 * @author Pham Nhut Gia Huy
	 * @param productId mã sản phẩm
	 * @param part file ảnh trong form multipart
	 * @throws IOException lỗi đọc file tải lên
	 */
	private void saveImage(Long productId, Part part) throws IOException {
		String url;

		try (InputStream in = part.getInputStream()) {
			url = uploadService.save("products", in);
		} catch (BusinessException e) {
			throw BusinessException.field("imageFile", e.getMessage());
		}
		try {
			productService.addImage(productId, url);
		} catch (BusinessException e) {
			uploadService.delete(url);
			throw e;
		}
	}

	/**
	 * Danh sách có tìm kiếm, lọc, phân trang.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void list(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String q = req.getParameter("q");
		Long categoryId = WebUtils.parseLong(req.getParameter("categoryId"));
		String status = req.getParameter("status");

		req.setAttribute("result", productService.search(q, categoryId,
				status, page(req), PAGE_SIZE));
		req.setAttribute("q", q);
		req.setAttribute("categoryFilter", categoryId);
		req.setAttribute("statusFilter", status);
		req.setAttribute("categories", categoryService.listRoots());
		render(req, resp, LIST_VIEW);
	}

	/**
	 * Thêm (id null) hoặc sửa sản phẩm; lỗi thì hiện lại form.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param id mã sản phẩm đang sửa
	 */
	private void saveProduct(HttpServletRequest req, HttpServletResponse resp,
			Long id) throws ServletException, IOException {
		ProductForm form = readForm(req);
		boolean isNew = "/create".equals(action(req));
		Product p;

		try {
			p = isNew ? productService.create(form)
					: productService.update(id, form);
			flashTo(req, resp, "success", isNew ? "product.flash.created"
					: "product.flash.updated", "/admin/products/edit?id="
					+ p.getId(), p.getName());
		} catch (BusinessException e) {
			p = isNew ? null : productService.findById(id);
			if (!isNew && p == null) {
				flashTo(req, resp, "warning", "error.product.notFound", LIST);
				return;
			}
			I18n.showErrors(req, e);
			showForm(req, resp, form, p, new VariantForm());
		}
	}

	/**
	 * Thêm / sửa biến thể; lỗi thì hiện lại trang sửa sản phẩm kèm lỗi ở
	 * form biến thể (${vErrors}).
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param productId mã sản phẩm
	 */
	private void saveVariant(HttpServletRequest req, HttpServletResponse resp,
			Long productId) throws ServletException, IOException {
		VariantForm vf = new VariantForm();
		Product p;

		vf.setId(WebUtils.parseLong(req.getParameter("variantId")));
		vf.setSku(req.getParameter("sku"));
		vf.setColor(req.getParameter("color"));
		vf.setMaterial(req.getParameter("material"));
		vf.setLength(req.getParameter("length"));
		vf.setWidth(req.getParameter("width"));
		vf.setHeight(req.getParameter("height"));
		vf.setPrice(req.getParameter("price"));
		vf.setStatus(req.getParameter("vstatus"));
		try {
			ProductVariant v = productService.saveVariant(productId, vf);
			flashTo(req, resp, "success", "product.flash.variantSaved",
					"/admin/products/edit?id=" + productId + "#variants",
					v.getSku());
		} catch (BusinessException e) {
			p = productService.findById(productId);
			if (p == null) {
				flashTo(req, resp, "warning", "error.product.notFound", LIST);
				return;
			}
			req.setAttribute("vErrors", I18n.fieldErrors(req, e));
			if (!e.hasFieldErrors()) {
				req.setAttribute("error", I18n.message(req, e));
			}
			showForm(req, resp, ProductForm.from(p), p, vf);
		}
	}

	/**
	 * Form biến thể: ?variant= thì điền sẵn biến thể đó, không thì trống.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param p sản phẩm đang sửa
	 * @return form biến thể
	 */
	private static VariantForm variantForm(HttpServletRequest req,
			Product p) {
		Long vid = WebUtils.parseLong(req.getParameter("variant"));

		return p.getVariants().stream().filter(v -> v.getId().equals(vid))
				.findFirst().map(VariantForm::from)
				.orElseGet(VariantForm::new);
	}

	/**
	 * Hiện form sản phẩm.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu sản phẩm điền sẵn
	 * @param product sản phẩm đang sửa, null khi thêm
	 * @param variantForm dữ liệu form biến thể (khi sửa)
	 */
	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			ProductForm form, Product product, VariantForm variantForm)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("product", product);
		req.setAttribute("variantForm", variantForm);
		req.setAttribute("categories",
				categoryService.listActiveCategories());
		req.setAttribute("brands", categoryService.listBrands());
		req.setAttribute("spaces", categoryService.listSpaces());
		render(req, resp, FORM_VIEW);
	}

	/**
	 * Đọc form sản phẩm từ request.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @return dữ liệu form
	 */
	private static ProductForm readForm(HttpServletRequest req) {
		ProductForm f = new ProductForm();
		String[] spaceIds = req.getParameterValues("spaceIds");

		f.setCategoryId(WebUtils.parseLong(req.getParameter("categoryId")));
		f.setBrandId(WebUtils.parseLong(req.getParameter("brandId")));
		f.setName(req.getParameter("name"));
		f.setDescription(req.getParameter("description"));
		f.setStyle(req.getParameter("style"));
		f.setWarrantyMonths(req.getParameter("warrantyMonths"));
		f.setStatus(req.getParameter("status"));
		if (spaceIds != null) {
			for (String s : spaceIds) {
				Long sid = WebUtils.parseLong(s);
				if (sid != null) {
					f.getSpaceIds().add(sid);
				}
			}
		}
		return f;
	}
}
