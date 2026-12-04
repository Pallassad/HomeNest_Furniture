//---------------------------- MAIN ----------------------------//
//  Filename		:	SupplierService.java
//  Purpose			:	Nghiep vu quan ly nha cung cap (F3)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.SupplierForm;
import com.furniture.entity.Supplier;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.PhoneUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Nghiệp vụ nhà cung cấp.
 *
 * Quy tắc:
 *  - Tên không trùng, không phân biệt hoa thường (uq_suppliers_name).
 *  - Điện thoại, email không bắt buộc nhưng có thì phải đúng dạng.
 *  - Nhà cung cấp HIDDEN không hiện khi lập phiếu nhập mới.
 *  - Đã có phiếu nhập thì không xóa hẳn, chỉ ẩn.
 * @author Nguyen Van Dang
 */
@Stateless
public class SupplierService implements SupplierServiceLocal {

	private static final int MAX_NAME = 150;
	private static final int MAX_CONTACT = 100;
	private static final int MAX_ADDRESS = 255;
	private static final Set<String> STATUSES = Set.of("ACTIVE", "HIDDEN");

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	// ===================== ĐỌC =====================

	/**
	 * Tìm nhà cung cấp có phân trang.
	 * @author Nguyen Van Dang
	 * @param keyword từ khóa
	 * @param status trạng thái
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Supplier> search(String keyword, String status,
			int page, int size) {
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		Map<String, Object> params = new HashMap<>();
		String kw = TextUtil.trimToNull(keyword);

		if (kw != null) {
			where.append(" AND (LOWER(s.name) LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(s.contactName) LIKE :kw ESCAPE '\\'"
					+ " OR s.phone LIKE :kw ESCAPE '\\'"
					+ " OR s.email LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (CatalogUtil.isOneOf(STATUSES, status)) {
			where.append(" AND s.status = :status");
			params.put("status", status);
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(s) FROM Supplier s" + where,
						Long.class),
				em.createQuery("SELECT s FROM Supplier s" + where
						+ " ORDER BY s.status, s.name", Supplier.class),
				params, page, size);
	}

	/**
	 * Nhà cung cấp ACTIVE xếp theo tên.
	 * @author Nguyen Van Dang
	 * @return danh sách
	 */
	@Override
	public List<Supplier> listActive() {
		return em.createQuery("SELECT s FROM Supplier s WHERE s.status ="
				+ " 'ACTIVE' ORDER BY s.name", Supplier.class)
				.getResultList();
	}

	/**
	 * Tìm theo mã.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp
	 * @return nhà cung cấp, hoặc null
	 */
	@Override
	public Supplier findById(Long id) {
		return id == null ? null : em.find(Supplier.class, id);
	}

	/**
	 * Đếm phiếu nhập.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp
	 * @return số phiếu
	 */
	@Override
	public long countReceipts(Long id) {
		return id == null ? 0 : em.createQuery("SELECT COUNT(r) FROM"
				+ " StockReceipt r WHERE r.supplier.id = :id", Long.class)
				.setParameter("id", id).getSingleResult();
	}

	// ===================== GHI =====================

	/**
	 * Thêm hoặc sửa nhà cung cấp.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp, null khi thêm
	 * @param form dữ liệu form
	 * @return nhà cung cấp đã lưu
	 */
	@Override
	public Supplier save(Long id, SupplierForm form) {
		Supplier s = id == null ? new Supplier() : require(id);
		Map<String, String> errors = new LinkedHashMap<>();

		form.normalize();
		if (form.getName() == null) {
			errors.put("name", "error.supplier.nameRequired");
		} else if (form.getName().length() > MAX_NAME) {
			errors.put("name", "error.supplier.nameTooLong");
		} else if (em.createQuery("SELECT COUNT(s) FROM Supplier s WHERE"
				+ " LOWER(s.name) = :n AND s.id <> :id", Long.class)
				.setParameter("n", form.getName().toLowerCase())
				.setParameter("id", id == null ? 0L : id)
				.getSingleResult() > 0) {
			errors.put("name", "error.supplier.nameTaken");
		}
		if (CatalogUtil.tooLong(form.getContactName(), MAX_CONTACT)) {
			errors.put("contactName", "error.supplier.contactTooLong");
		}
		if (form.getPhone() != null && !PhoneUtil.isValid(form.getPhone())) {
			errors.put("phone", "error.phone.format");
		}
		if (form.getEmail() != null && !TextUtil.isEmail(form.getEmail())) {
			errors.put("email", "error.email.format");
		}
		if (CatalogUtil.tooLong(form.getAddress(), MAX_ADDRESS)) {
			errors.put("address", "error.supplier.addressTooLong");
		}
		if (!CatalogUtil.isOneOf(STATUSES, form.getStatus())) {
			errors.put("status", "error.validation");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		s.setName(form.getName());
		s.setContactName(form.getContactName());
		s.setPhone(form.getPhone());
		s.setEmail(form.getEmail());
		s.setAddress(form.getAddress());
		s.setStatus(form.getStatus());
		if (id == null) {
			em.persist(s);
		}
		em.flush();
		return s;
	}

	/**
	 * ACTIVE thành HIDDEN và ngược lại.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp
	 * @return nhà cung cấp sau khi đổi
	 */
	@Override
	public Supplier toggleStatus(Long id) {
		Supplier s = require(id);

		s.setStatus("ACTIVE".equals(s.getStatus()) ? "HIDDEN" : "ACTIVE");
		return s;
	}

	/**
	 * Xóa; đã có phiếu nhập thì chỉ ẩn.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp
	 * @return true nếu xóa hẳn
	 */
	@Override
	public boolean delete(Long id) {
		Supplier s = require(id);

		if (countReceipts(id) > 0) {
			s.setStatus("HIDDEN");
			return false;
		}
		em.remove(s);
		return true;
	}

	/**
	 * Lấy nhà cung cấp, không có thì báo lỗi.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp
	 * @return nhà cung cấp
	 */
	private Supplier require(Long id) {
		Supplier s = findById(id);

		if (s == null) {
			throw new BusinessException("error.supplier.notFound");
		}
		return s;
	}
}
