//---------------------------- MAIN ----------------------------//
//  Filename		:	CategoryService.java
//  Purpose			:	Nghiep vu danh muc, thuong hieu, khong gian (F2)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	04/12/2026
//  Content			:	Kiem tra link anh bang TextUtil.isSafeUrl (dung chung)
//  ChangedSign		:	@huy
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	09/12/2026
//  Content			:	Khong xoa khong gian dang co bai viet dung (F10)
//  ChangedSign		:	@vy
//---------------------------- EDIT3 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	10/12/2026
//  Content			:	Them listShopSpaces cho menu Khong gian
//  ChangedSign		:	@huy

package com.furniture.service;

import com.furniture.entity.Brand;
import com.furniture.entity.Category;
import com.furniture.entity.Space;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Nghiệp vụ 3 bảng phụ của sản phẩm.
 *
 * Quy tắc:
 *  - Danh mục tối đa 2 cấp: cha phải là danh mục cấp 1, danh mục đang
 *    có con thì không được làm con của danh mục khác.
 *  - Slug tự sinh từ tên, trùng thì thêm hậu tố -2, -3...
 *  - Tên thương hiệu không trùng (UNIQUE uq_brands_name).
 *  - Đang được sản phẩm dùng thì không xóa (danh mục thì chỉ ẩn).
 * @author Nguyen Van Dang
 */
@Stateless
public class CategoryService implements CategoryServiceLocal {

	private static final int MAX_NAME = 100;
	private static final int MAX_DESC = 1000;
	private static final Set<String> STATUSES = Set.of("ACTIVE", "HIDDEN");
	private static final Set<String> GROUPS =
			Set.of("HOME", "OFFICE", "RESTAURANT");

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	// ===================== ĐỌC =====================

	/**
	 * Danh mục cấp 1 kèm danh mục con.
	 * @author Nguyen Van Dang
	 * @return danh mục gốc
	 */
	@Override
	public List<Category> listRoots() {
		return em.createQuery("SELECT c FROM Category c WHERE c.parent IS"
				+ " NULL ORDER BY c.sortOrder, c.name", Category.class)
				.getResultList();
	}

	/**
	 * Danh mục ACTIVE, cha đứng trước con.
	 * @author Nguyen Van Dang
	 * @return danh sách danh mục
	 */
	@Override
	public List<Category> listActiveCategories() {
		List<Category> out = new ArrayList<>();

		for (Category root : listRoots()) {
			if (root.isActive()) {
				out.add(root);
				root.getChildren().stream().filter(Category::isActive)
						.forEach(out::add);
			}
		}
		return out;
	}

	/**
	 * Thương hiệu xếp theo tên.
	 * @author Nguyen Van Dang
	 * @return danh sách thương hiệu
	 */
	@Override
	public List<Brand> listBrands() {
		return em.createQuery("SELECT b FROM Brand b ORDER BY b.name",
				Brand.class).getResultList();
	}

	/**
	 * Không gian xếp theo nhóm rồi tên.
	 * @author Nguyen Van Dang
	 * @return danh sách không gian
	 */
	@Override
	public List<Space> listSpaces() {
		return em.createQuery("SELECT s FROM Space s ORDER BY s.spaceGroup,"
				+ " s.name", Space.class).getResultList();
	}

	/**
	 * Không gian có ít nhất 1 sản phẩm khách thấy được.
	 * @author Pham Nhut Gia Huy
	 * @return danh sách không gian xếp theo nhóm rồi tên
	 */
	@Override
	public List<Space> listShopSpaces() {
		return em.createQuery("SELECT s FROM Space s WHERE EXISTS ("
				+ "SELECT p FROM Product p" + ProductService.PUBLIC
				+ ") AND s MEMBER OF p.spaces) ORDER BY s.spaceGroup,"
				+ " s.name", Space.class).getResultList();
	}

	/**
	 * Tìm 1 bản ghi của 3 bảng phụ.
	 * @author Nguyen Van Dang
	 * @param type lớp entity
	 * @param id mã bản ghi
	 * @return bản ghi, hoặc null
	 */
	@Override
	public <T> T find(Class<T> type, Long id) {
		boolean allowed = type == Category.class || type == Brand.class
				|| type == Space.class;

		return allowed && id != null ? em.find(type, id) : null;
	}

	// ===================== DANH MỤC =====================

	/**
	 * Thêm hoặc sửa danh mục.
	 * @author Nguyen Van Dang
	 * @param id mã danh mục, null khi thêm
	 * @param name tên danh mục
	 * @param parentId mã danh mục cha
	 * @param sortOrder thứ tự hiển thị
	 * @param status ACTIVE | HIDDEN
	 * @return danh mục đã lưu
	 */
	@Override
	public Category saveCategory(Long id, String name, Long parentId,
			String sortOrder, String status) {
		Category c = id == null ? new Category()
				: require(Category.class, id, "error.category.notFound");
		Map<String, String> errors = new LinkedHashMap<>();
		Category parent = parentId == null ? null
				: em.find(Category.class, parentId);
		Integer order = trimToNull(sortOrder) == null ? Integer.valueOf(0)
				: CatalogUtil.parseInt(sortOrder);

		name = checkName(name, errors);
		if (parentId != null && (parent == null || parent.equals(c)
				|| parent.getParent() != null)) {
			errors.put("parentId", "error.category.parentInvalid");
		} else if (parent != null && !c.getChildren().isEmpty()) {
			errors.put("parentId", "error.category.hasChildrenNoParent");
		}
		if (order == null || order < 0) {
			errors.put("sortOrder", "error.category.sortOrder");
		}
		if (!CatalogUtil.isOneOf(STATUSES, status)) {
			errors.put("status", "error.validation");
		}
		throwIfAny(errors);

		// Giữ 2 phía quan hệ cha-con khớp nhau, vì EclipseLink lưu danh
		// sách con trong cache dùng chung, không tự đọc lại từ CSDL.
		if (!Objects.equals(c.getParent(), parent)) {
			if (c.getParent() != null) {
				c.getParent().getChildren().remove(c);
			}
			if (parent != null) {
				parent.getChildren().add(c);
			}
		}
		c.setName(name);
		c.setSlug(CatalogUtil.uniqueSlug(em, "Category", name, 120,
				id == null ? 0L : id));
		c.setParent(parent);
		c.setSortOrder(order);
		c.setStatus(status);
		return persist(c, id);
	}

	/**
	 * Xóa danh mục; đã có sản phẩm thì chỉ ẩn.
	 * @author Nguyen Van Dang
	 * @param id mã danh mục
	 * @return true nếu xóa hẳn
	 */
	@Override
	public boolean deleteCategory(Long id) {
		Category c = require(Category.class, id, "error.category.notFound");

		if (!c.getChildren().isEmpty()) {
			throw new BusinessException("error.category.hasChildren");
		}
		if (count("SELECT COUNT(p) FROM Product p WHERE p.category = :x",
				c) > 0) {
			c.setStatus("HIDDEN");
			return false;
		}
		if (c.getParent() != null) {
			c.getParent().getChildren().remove(c);
		}
		em.remove(c);
		return true;
	}

	// ===================== THƯƠNG HIỆU =====================

	/**
	 * Thêm hoặc sửa thương hiệu.
	 * @author Nguyen Van Dang
	 * @param id mã thương hiệu, null khi thêm
	 * @param name tên
	 * @param logoUrl link logo
	 * @param description mô tả
	 * @return thương hiệu đã lưu
	 */
	@Override
	public Brand saveBrand(Long id, String name, String logoUrl,
			String description) {
		Brand b = id == null ? new Brand()
				: require(Brand.class, id, "error.brand.notFound");
		Map<String, String> errors = new LinkedHashMap<>();

		name = checkName(name, errors);
		logoUrl = trimToNull(logoUrl);
		description = trimToNull(description);
		if (name != null && em.createQuery("SELECT COUNT(b) FROM Brand b"
				+ " WHERE LOWER(b.name) = :n AND b.id <> :id", Long.class)
				.setParameter("n", name.toLowerCase())
				.setParameter("id", id == null ? 0L : id)
				.getSingleResult() > 0) {
			errors.put("name", "error.brand.nameTaken");
		}
		if (!TextUtil.isSafeUrl(logoUrl, true)) {
			errors.put("logoUrl", "error.catalog.imageUrl");
		}
		if (CatalogUtil.tooLong(description, MAX_DESC)) {
			errors.put("description", "error.catalog.descTooLong");
		}
		throwIfAny(errors);

		b.setName(name);
		b.setLogoUrl(logoUrl);
		b.setDescription(description);
		return persist(b, id);
	}

	/**
	 * Xóa thương hiệu chưa có sản phẩm.
	 * @author Nguyen Van Dang
	 * @param id mã thương hiệu
	 */
	@Override
	public void deleteBrand(Long id) {
		Brand b = require(Brand.class, id, "error.brand.notFound");

		if (count("SELECT COUNT(p) FROM Product p WHERE p.brand = :x",
				b) > 0) {
			throw new BusinessException("error.catalog.inUse");
		}
		em.remove(b);
	}

	// ===================== KHÔNG GIAN =====================

	/**
	 * Thêm hoặc sửa không gian.
	 * @author Nguyen Van Dang
	 * @param id mã không gian, null khi thêm
	 * @param name tên
	 * @param spaceGroup nhóm không gian
	 * @param imageUrl link ảnh
	 * @return không gian đã lưu
	 */
	@Override
	public Space saveSpace(Long id, String name, String spaceGroup,
			String imageUrl) {
		Space s = id == null ? new Space()
				: require(Space.class, id, "error.space.notFound");
		Map<String, String> errors = new LinkedHashMap<>();

		name = checkName(name, errors);
		imageUrl = trimToNull(imageUrl);
		if (!CatalogUtil.isOneOf(GROUPS, spaceGroup)) {
			errors.put("spaceGroup", "error.space.group");
		}
		if (!TextUtil.isSafeUrl(imageUrl, true)) {
			errors.put("imageUrl", "error.catalog.imageUrl");
		}
		throwIfAny(errors);

		s.setName(name);
		s.setSlug(CatalogUtil.uniqueSlug(em, "Space", name, 120,
				id == null ? 0L : id));
		s.setSpaceGroup(spaceGroup);
		s.setImageUrl(imageUrl);
		return persist(s, id);
	}

	/**
	 * Xóa không gian chưa gắn với sản phẩm / combo.
	 * @author Nguyen Van Dang
	 * @param id mã không gian
	 */
	@Override
	public void deleteSpace(Long id) {
		Space s = require(Space.class, id, "error.space.notFound");

		if (count("SELECT COUNT(p) FROM Product p JOIN p.spaces s"
				+ " WHERE s = :x", s) > 0 || count("SELECT COUNT(c) FROM"
				+ " Combo c WHERE c.space = :x", s) > 0
				|| count("SELECT COUNT(b) FROM Post b WHERE b.space = :x",
				s) > 0) {
			throw new BusinessException("error.catalog.inUse");
		}
		em.remove(s);
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Kiểm tra tên (bắt buộc, tối đa 100 ký tự), lỗi ghi vào ô "name".
	 * @author Nguyen Van Dang
	 * @param name tên người dùng nhập
	 * @param errors nơi ghi lỗi
	 * @return tên đã cắt khoảng trắng
	 */
	private static String checkName(String name, Map<String, String> errors) {
		String s = trimToNull(name);

		if (s == null) {
			errors.put("name", "error.catalog.nameRequired");
		} else if (s.length() > MAX_NAME) {
			errors.put("name", "error.catalog.nameTooLong");
		}
		return s;
	}

	/**
	 * Có lỗi thì ném BusinessException theo ô.
	 * @author Nguyen Van Dang
	 * @param errors tên ô -> khóa lỗi
	 */
	private static void throwIfAny(Map<String, String> errors) {
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
	}

	/**
	 * Lưu mới (id null) rồi flush để có mã; bản ghi đang sửa thì đã được
	 * quản lý, không cần merge.
	 * @author Nguyen Van Dang
	 * @param entity bản ghi
	 * @param id mã cũ, null khi thêm
	 * @return chính bản ghi đó
	 */
	private <T> T persist(T entity, Long id) {
		if (id == null) {
			em.persist(entity);
		}
		em.flush();
		return entity;
	}

	/**
	 * Lấy bản ghi theo mã, không có thì báo lỗi.
	 * @author Nguyen Van Dang
	 * @param type lớp entity
	 * @param id mã bản ghi
	 * @param errorKey khóa lỗi khi không tìm thấy
	 * @return bản ghi
	 */
	private <T> T require(Class<T> type, Long id, String errorKey) {
		T x = id == null ? null : em.find(type, id);

		if (x == null) {
			throw new BusinessException(errorKey);
		}
		return x;
	}

	/**
	 * Chạy câu đếm có 1 tham số :x.
	 * @author Nguyen Van Dang
	 * @param jpql câu JPQL SELECT COUNT(...)
	 * @param x giá trị tham số :x
	 * @return kết quả đếm
	 */
	private long count(String jpql, Object x) {
		return em.createQuery(jpql, Long.class).setParameter("x", x)
				.getSingleResult();
	}
}
