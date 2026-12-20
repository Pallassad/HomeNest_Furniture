//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductService.java
//  Purpose			:	Nghiep vu quan ly san pham, bien the, anh (F2)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	04/12/2026
//  Content			:	isSafeUrl dung chung; xoa file anh tai len khi xoa anh
//  ChangedSign		:	@huy
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	04/12/2026
//  Content			:	Bien the: kich thuoc tach dai / ngang / cao (cm)
//  ChangedSign		:	@huy
//---------------------------- EDIT3 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	09/12/2026
//  Content			:	PUBLIC thanh package-private de ProductCatalog.findVisible dung chung (F10)
//  ChangedSign		:	@vy

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.ProductFilter;
import com.furniture.dto.ProductForm;
import com.furniture.dto.VariantForm;
import com.furniture.entity.Brand;
import com.furniture.entity.Category;
import com.furniture.entity.Product;
import com.furniture.entity.ProductImage;
import com.furniture.entity.ProductVariant;
import com.furniture.entity.Space;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Nghiệp vụ sản phẩm trong khu quản trị.
 *
 * Quy tắc:
 *  - Sản phẩm giữ thông tin chung; giá và tồn kho nằm ở biến thể.
 *  - SKU duy nhất (viết HOA), giá > 0. Tồn kho KHÔNG sửa ở đây, chỉ
 *    đổi qua ProductCatalog.adjustStock (phiếu nhập, đơn hàng).
 *  - Mỗi sản phẩm có đúng 1 ảnh đại diện khi đã có ảnh.
 *  - Sản phẩm đã có biến thể thì không xóa, chỉ ẩn.
 * @author Nguyen Van Dang
 */
@Stateless
public class ProductService implements ProductServiceLocal {

	private static final int MAX_NAME = 200;
	private static final int MAX_STYLE = 50;
	private static final int MAX_SKU = 50;
	private static final int MAX_COLOR = 50;
	private static final int MAX_MATERIAL = 100;
	private static final int MAX_SIZE_CM = 10000;
	private static final int MAX_WARRANTY = 120;
	private static final Set<String> STATUSES = Set.of("ACTIVE", "HIDDEN");
	/** Điều kiện để khách thấy sản phẩm (dùng chung cho các câu đọc). */
	static final String PUBLIC = " WHERE p.status = 'ACTIVE'"
			+ " AND p.category.status = 'ACTIVE' AND EXISTS (SELECT v FROM"
			+ " ProductVariant v WHERE v.product = p AND v.status = 'ACTIVE'";

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	@EJB
	private UploadServiceLocal uploadService;

	// ===================== ĐỌC =====================

	/**
	 * Tìm sản phẩm có phân trang.
	 * @author Nguyen Van Dang
	 * @param keyword từ khóa
	 * @param categoryId mã danh mục
	 * @param status trạng thái
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Product> search(String keyword, Long categoryId,
			String status, int page, int size) {
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		Map<String, Object> params = new HashMap<>();
		String kw = TextUtil.trimToNull(keyword);

		if (kw != null) {
			where.append(" AND (LOWER(p.name) LIKE :kw ESCAPE '\\'"
					+ " OR p.slug LIKE :kw ESCAPE '\\' OR EXISTS (SELECT v"
					+ " FROM ProductVariant v WHERE v.product = p AND"
					+ " LOWER(v.sku) LIKE :kw ESCAPE '\\'))");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (categoryId != null) {
			where.append(" AND (p.category = :cat"
					+ " OR p.category.parent = :cat)");
			params.put("cat", em.getReference(Category.class, categoryId));
		}
		if (CatalogUtil.isOneOf(STATUSES, status)) {
			where.append(" AND p.status = :status");
			params.put("status", status);
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(p) FROM Product p" + where,
						Long.class),
				em.createQuery("SELECT p FROM Product p" + where
						+ " ORDER BY p.id DESC", Product.class),
				params, page, size);
	}

	/**
	 * Trang Sản phẩm của khách.
	 * @author Nguyen Van Dang
	 * @param filter bộ lọc
	 * @param page trang cần lấy
	 * @param size số sản phẩm mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Product> browse(ProductFilter filter, int page,
			int size) {
		ProductFilter f = filter == null ? new ProductFilter() : filter;
		Map<String, Object> params = new HashMap<>();
		StringBuilder where = new StringBuilder(PUBLIC);
		BigDecimal min = CatalogUtil.parseMoney(f.getMinPrice());
		BigDecimal max = CatalogUtil.parseMoney(f.getMaxPrice());
		String kw = TextUtil.trimToNull(f.getKeyword());
		String style = TextUtil.trimToNull(f.getStyle());

		// Lọc giá trên biến thể: sản phẩm có ít nhất 1 biến thể trong khoảng
		if (min != null) {
			where.append(" AND v.price >= :min");
			params.put("min", min);
		}
		if (max != null) {
			where.append(" AND v.price <= :max");
			params.put("max", max);
		}
		where.append(")");
		if (kw != null) {
			where.append(" AND (LOWER(p.name) LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(p.style) LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (f.getCategoryId() != null) {
			where.append(" AND (p.category = :cat"
					+ " OR p.category.parent = :cat)");
			params.put("cat", em.getReference(Category.class,
					f.getCategoryId()));
		}
		if (f.getSpaceId() != null) {
			where.append(" AND :space MEMBER OF p.spaces");
			params.put("space", em.getReference(Space.class, f.getSpaceId()));
		}
		if (style != null) {
			where.append(" AND LOWER(p.style) = :style");
			params.put("style", style.toLowerCase());
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(p) FROM Product p" + where,
						Long.class),
				em.createQuery("SELECT p FROM Product p" + where
						+ (ProductFilter.SORT_NAME.equals(f.getSort())
								? " ORDER BY p.name" : " ORDER BY p.id DESC"),
						Product.class),
				params, page, size);
	}

	/**
	 * Sản phẩm khách xem được theo slug.
	 * @author Nguyen Van Dang
	 * @param slug đường dẫn sản phẩm
	 * @return sản phẩm, hoặc null
	 */
	@Override
	public Product findPublic(String slug) {
		List<Product> found = slug == null ? List.of() : em.createQuery(
				"SELECT p FROM Product p" + PUBLIC + ") AND p.slug = :slug",
				Product.class).setParameter("slug", slug).getResultList();

		return found.isEmpty() ? null : found.get(0);
	}

	/**
	 * Sản phẩm cùng danh mục, mới nhất trước.
	 * @author Nguyen Van Dang
	 * @param product sản phẩm đang xem
	 * @param limit số sản phẩm tối đa
	 * @return danh sách gợi ý
	 */
	@Override
	public List<Product> related(Product product, int limit) {
		return em.createQuery("SELECT p FROM Product p" + PUBLIC
				+ ") AND p.category = :cat AND p <> :self ORDER BY p.id DESC",
				Product.class).setParameter("cat", product.getCategory())
				.setParameter("self", product).setMaxResults(limit)
				.getResultList();
	}

	/**
	 * Phong cách của sản phẩm đang bán.
	 * @author Nguyen Van Dang
	 * @return danh sách phong cách
	 */
	@Override
	public List<String> listStyles() {
		return em.createQuery("SELECT DISTINCT p.style FROM Product p WHERE"
				+ " p.status = 'ACTIVE' AND p.style IS NOT NULL ORDER BY"
				+ " p.style", String.class).getResultList();
	}

	/**
	 * Tìm sản phẩm theo mã.
	 * @author Nguyen Van Dang
	 * @param id mã sản phẩm
	 * @return sản phẩm, hoặc null
	 */
	@Override
	public Product findById(Long id) {
		return id == null ? null : em.find(Product.class, id);
	}

	/**
	 * Biến thể ACTIVE kèm sản phẩm.
	 * @author Nguyen Van Dang
	 * @return danh sách biến thể
	 */
	@Override
	public List<ProductVariant> listActiveVariants() {
		return em.createQuery("SELECT v FROM ProductVariant v JOIN FETCH"
				+ " v.product p WHERE v.status = 'ACTIVE' ORDER BY p.name,"
				+ " v.sku", ProductVariant.class).getResultList();
	}

	// ===================== SẢN PHẨM =====================

	/**
	 * Thêm sản phẩm.
	 * @author Nguyen Van Dang
	 * @param form dữ liệu form
	 * @return sản phẩm vừa thêm
	 */
	@Override
	public Product create(ProductForm form) {
		Product p = new Product();

		apply(p, form, 0L);
		em.persist(p);
		em.flush();
		return p;
	}

	/**
	 * Sửa sản phẩm.
	 * @author Nguyen Van Dang
	 * @param id mã sản phẩm
	 * @param form dữ liệu form
	 * @return sản phẩm sau khi sửa
	 */
	@Override
	public Product update(Long id, ProductForm form) {
		Product p = require(id);

		apply(p, form, id);
		em.flush();
		return p;
	}

	/**
	 * ACTIVE thành HIDDEN và ngược lại.
	 * @author Nguyen Van Dang
	 * @param id mã sản phẩm
	 * @return sản phẩm sau khi đổi
	 */
	@Override
	public Product toggleStatus(Long id) {
		Product p = require(id);

		p.setStatus(p.isActive() ? "HIDDEN" : "ACTIVE");
		return p;
	}

	/**
	 * Xóa sản phẩm chưa có biến thể; có rồi thì chỉ ẩn.
	 * @author Nguyen Van Dang
	 * @param id mã sản phẩm
	 * @return true nếu xóa hẳn
	 */
	@Override
	public boolean delete(Long id) {
		Product p = require(id);

		if (!p.getVariants().isEmpty()) {
			p.setStatus("HIDDEN");
			return false;
		}
		p.getSpaces().clear();
		em.remove(p);
		return true;
	}

	// ===================== BIẾN THỂ =====================

	/**
	 * Thêm hoặc sửa biến thể.
	 * @author Nguyen Van Dang
	 * @param productId mã sản phẩm
	 * @param form dữ liệu biến thể
	 * @return biến thể đã lưu
	 */
	@Override
	public ProductVariant saveVariant(Long productId, VariantForm form) {
		Product p = require(productId);
		ProductVariant v = form.getId() == null ? new ProductVariant()
				: findVariantOf(p, form.getId());
		Map<String, String> errors = new LinkedHashMap<>();
		BigDecimal price;
		Integer length;
		Integer width;
		Integer height;

		form.normalize();
		price = CatalogUtil.parseMoney(form.getPrice());
		length = sizeCm(form.getLength(), "length", errors);
		width = sizeCm(form.getWidth(), "width", errors);
		height = sizeCm(form.getHeight(), "height", errors);
		if (form.getSku() == null) {
			errors.put("sku", "error.variant.skuRequired");
		} else if (form.getSku().length() > MAX_SKU
				|| !form.getSku().matches("[A-Z0-9._-]+")) {
			errors.put("sku", "error.variant.skuFormat");
		} else if (em.createQuery("SELECT COUNT(v) FROM ProductVariant v"
				+ " WHERE v.sku = :sku AND v.id <> :id", Long.class)
				.setParameter("sku", form.getSku())
				.setParameter("id", form.getId() == null ? 0L : form.getId())
				.getSingleResult() > 0) {
			errors.put("sku", "error.variant.skuTaken");
		}
		if (CatalogUtil.tooLong(form.getColor(), MAX_COLOR)
				|| CatalogUtil.tooLong(form.getMaterial(), MAX_MATERIAL)) {
			errors.put("attrs", "error.variant.attrTooLong");
		}
		if (price == null || price.signum() <= 0
				|| price.compareTo(CatalogUtil.MAX_MONEY) >= 0) {
			errors.put("price", "error.variant.price");
		}
		if (!CatalogUtil.isOneOf(STATUSES, form.getStatus())) {
			errors.put("vstatus", "error.validation");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		v.setSku(form.getSku());
		v.setColor(form.getColor());
		v.setMaterial(form.getMaterial());
		v.setLengthCm(length);
		v.setWidthCm(width);
		v.setHeightCm(height);
		v.setPrice(price);
		v.setStatus(form.getStatus());
		if (form.getId() == null) {
			v.setProduct(p);
			p.getVariants().add(v);
			em.persist(v);
		}
		em.flush();
		return v;
	}

	/**
	 * Ẩn / hiện biến thể.
	 * @author Nguyen Van Dang
	 * @param variantId mã biến thể
	 * @return biến thể sau khi đổi
	 */
	@Override
	public ProductVariant toggleVariant(Long variantId) {
		ProductVariant v = variantId == null ? null
				: em.find(ProductVariant.class, variantId);

		if (v == null) {
			throw new BusinessException("error.variant.notFound");
		}
		v.setStatus(v.isActive() ? "HIDDEN" : "ACTIVE");
		return v;
	}

	// ===================== ẢNH =====================

	/**
	 * Thêm ảnh bằng link.
	 * @author Nguyen Van Dang
	 * @param productId mã sản phẩm
	 * @param url link ảnh
	 */
	@Override
	public void addImage(Long productId, String url) {
		Product p = require(productId);
		String link = TextUtil.trimToNull(url);
		ProductImage img = new ProductImage();

		if (link == null || !TextUtil.isSafeUrl(link, true)) {
			throw BusinessException.field("imageUrl",
					"error.catalog.imageUrl");
		}
		img.setProduct(p);
		img.setUrl(link);
		img.setSortOrder(p.getImages().size());
		img.setPrimary(p.getImages().isEmpty());
		p.getImages().add(img);
		em.persist(img);
	}

	/**
	 * Đặt ảnh đại diện hoặc xóa ảnh.
	 * @author Nguyen Van Dang
	 * @param imageId mã ảnh
	 * @param remove true = xóa
	 * @return mã sản phẩm
	 */
	@Override
	public Long changeImage(Long imageId, boolean remove) {
		ProductImage img = imageId == null ? null
				: em.find(ProductImage.class, imageId);
		Product p;
		ProductImage next;

		if (img == null) {
			throw new BusinessException("error.image.notFound");
		}
		p = img.getProduct();
		if (remove) {
			p.getImages().remove(img);
			em.remove(img);
			uploadService.delete(img.getUrl());
			next = img.getPrimary() && !p.getImages().isEmpty()
					? p.getImages().get(0) : null;
		} else {
			next = img;
		}
		if (next != null) {
			// Bỏ ảnh đại diện cũ và flush trước, nếu không SQL Server báo
			// trùng unique index ux_images_primary (1 ảnh chính / SP).
			p.getImages().forEach(i -> i.setPrimary(false));
			em.flush();
			next.setPrimary(true);
		}
		return p.getId();
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Kiểm tra form rồi chép vào entity. Lỗi ô nào báo ô đó.
	 * @author Nguyen Van Dang
	 * @param p sản phẩm cần ghi
	 * @param form dữ liệu form
	 * @param excludeId mã sản phẩm đang sửa (0 khi thêm mới)
	 */
	private void apply(Product p, ProductForm form, Long excludeId) {
		Map<String, String> errors = new LinkedHashMap<>();
		Category category;
		Brand brand;
		Integer warranty;
		Set<Space> spaces = new HashSet<>();

		form.normalize();
		category = form.getCategoryId() == null ? null
				: em.find(Category.class, form.getCategoryId());
		brand = form.getBrandId() == null ? null
				: em.find(Brand.class, form.getBrandId());
		warranty = CatalogUtil.parseInt(form.getWarrantyMonths());

		if (form.getName() == null) {
			errors.put("name", "error.product.nameRequired");
		} else if (form.getName().length() > MAX_NAME) {
			errors.put("name", "error.product.nameTooLong");
		}
		if (category == null) {
			errors.put("categoryId", "error.product.categoryRequired");
		}
		if (form.getBrandId() != null && brand == null) {
			errors.put("brandId", "error.validation");
		}
		if (CatalogUtil.tooLong(form.getStyle(), MAX_STYLE)) {
			errors.put("style", "error.product.styleTooLong");
		}
		if (warranty == null || warranty < 0 || warranty > MAX_WARRANTY) {
			errors.put("warrantyMonths", "error.product.warranty");
		}
		if (!CatalogUtil.isOneOf(STATUSES, form.getStatus())) {
			errors.put("status", "error.validation");
		}
		for (Long sid : form.getSpaceIds()) {
			Space s = em.find(Space.class, sid);
			if (s == null) {
				errors.put("spaceIds", "error.validation");
			} else {
				spaces.add(s);
			}
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		p.setName(form.getName());
		p.setSlug(CatalogUtil.uniqueSlug(em, "Product", form.getName(), 220,
				excludeId));
		p.setCategory(category);
		p.setBrand(brand);
		p.setDescription(form.getDescription());
		p.setStyle(form.getStyle());
		p.setWarrantyMonths(warranty);
		p.setStatus(form.getStatus());
		p.getSpaces().clear();
		p.getSpaces().addAll(spaces);
	}

	// @huy
	/**
	 * Đọc 1 cạnh kích thước (cm). Bỏ trống được; có nhập thì phải là số
	 * nguyên từ 1 đến MAX_SIZE_CM, sai thì ghi lỗi vào đúng ô.
	 * @author Pham Nhut Gia Huy
	 * @param text chữ người dùng nhập (đã cắt khoảng trắng)
	 * @param field tên ô: length | width | height
	 * @param errors nơi ghi lỗi
	 * @return số cm, hoặc null nếu bỏ trống / sai
	 */
	private static Integer sizeCm(String text, String field,
			Map<String, String> errors) {
		Integer n = CatalogUtil.parseInt(text);

		if (text != null && (n == null || n < 1 || n > MAX_SIZE_CM)) {
			errors.put(field, "error.variant.size");
		}
		return n;
	}

	/**
	 * Biến thể phải thuộc đúng sản phẩm (chống sửa chéo bằng id giả).
	 * @author Nguyen Van Dang
	 * @param p sản phẩm
	 * @param variantId mã biến thể
	 * @return biến thể
	 */
	private ProductVariant findVariantOf(Product p, Long variantId) {
		ProductVariant v = em.find(ProductVariant.class, variantId);

		if (v == null || !p.equals(v.getProduct())) {
			throw new BusinessException("error.variant.notFound");
		}
		return v;
	}

	/**
	 * Lấy sản phẩm, không có thì báo lỗi.
	 * @author Nguyen Van Dang
	 * @param id mã sản phẩm
	 * @return sản phẩm
	 */
	private Product require(Long id) {
		Product p = findById(id);

		if (p == null) {
			throw new BusinessException("error.product.notFound");
		}
		return p;
	}
}
