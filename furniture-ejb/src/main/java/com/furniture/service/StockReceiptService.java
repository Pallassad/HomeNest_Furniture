//---------------------------- MAIN ----------------------------//
//  Filename		:	StockReceiptService.java
//  Purpose			:	Nghiep vu phieu nhap kho: lap, sua, duyet, huy
//						(F4, UC25)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.ReceiptForm;
import com.furniture.entity.ProductVariant;
import com.furniture.entity.StockReceipt;
import com.furniture.entity.StockReceiptItem;
import com.furniture.entity.Supplier;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Nghiệp vụ phiếu nhập kho.
 *
 * Luồng: STAFF lập phiếu DRAFT (nhà cung cấp + dòng hàng) → ADMIN
 * duyệt: CONFIRMED + cộng tồn kho; hoặc hủy phiếu nháp: CANCELLED.
 * Phiếu đã duyệt / đã hủy không sửa được nữa.
 * Mã phiếu dạng PN20261203-0001 (tăng theo ngày).
 * @author Nguyen Van Dang
 */
@Stateless
public class StockReceiptService implements StockReceiptServiceLocal {

	private static final int MAX_NOTE = 500;
	private static final int MAX_QTY = 100000;
	private static final Set<String> STATUSES = Set.of(StockReceipt.DRAFT,
			StockReceipt.CONFIRMED, StockReceipt.CANCELLED);

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	@EJB
	private ProductCatalogLocal catalog;

	// ===================== ĐỌC =====================

	/**
	 * Tìm phiếu có phân trang.
	 * @author Nguyen Van Dang
	 * @param keyword từ khóa
	 * @param status trạng thái
	 * @param supplierId mã nhà cung cấp
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<StockReceipt> search(String keyword, String status,
			Long supplierId, int page, int size) {
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		Map<String, Object> params = new HashMap<>();
		String kw = TextUtil.trimToNull(keyword);

		if (kw != null) {
			where.append(" AND (LOWER(r.code) LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(r.supplier.name) LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (CatalogUtil.isOneOf(STATUSES, status)) {
			where.append(" AND r.status = :status");
			params.put("status", status);
		}
		if (supplierId != null) {
			where.append(" AND r.supplier = :supplier");
			params.put("supplier",
					em.getReference(Supplier.class, supplierId));
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(r) FROM StockReceipt r" + where,
						Long.class),
				em.createQuery("SELECT r FROM StockReceipt r" + where
						+ " ORDER BY r.id DESC", StockReceipt.class),
				params, page, size);
	}

	/**
	 * Đếm phiếu theo trạng thái.
	 * @author Nguyen Van Dang
	 * @return trạng thái -> số phiếu, "ALL" = tổng
	 */
	@Override
	public Map<String, Long> countByStatus() {
		Map<String, Long> out = new HashMap<>();
		List<Object[]> rows = em.createQuery("SELECT r.status, COUNT(r)"
				+ " FROM StockReceipt r GROUP BY r.status", Object[].class)
				.getResultList();
		long all = 0;

		for (Object[] row : rows) {
			out.put((String) row[0], (Long) row[1]);
			all += (Long) row[1];
		}
		out.put("ALL", all);
		return out;
	}

	/**
	 * Tìm phiếu theo mã.
	 * @author Nguyen Van Dang
	 * @param id mã phiếu
	 * @return phiếu, hoặc null
	 */
	@Override
	public StockReceipt findById(Long id) {
		return id == null ? null : em.find(StockReceipt.class, id);
	}

	// ===================== GHI =====================

	/**
	 * Lập phiếu nháp.
	 * @author Nguyen Van Dang
	 * @param form dữ liệu form
	 * @param userId người lập
	 * @return phiếu vừa lập
	 */
	@Override
	public StockReceipt create(ReceiptForm form, Long userId) {
		StockReceipt r = new StockReceipt();
		User creator = userId == null ? null : em.find(User.class, userId);

		if (creator == null) {
			throw new BusinessException("error.validation");
		}
		apply(r, form);
		r.setCode(nextCode());
		r.setCreatedBy(creator);
		r.setStatus(StockReceipt.DRAFT);
		em.persist(r);
		em.flush();
		return r;
	}

	/**
	 * Sửa phiếu nháp.
	 * @author Nguyen Van Dang
	 * @param id mã phiếu
	 * @param form dữ liệu form
	 * @param actorId người thao tác
	 * @param admin người thao tác là ADMIN
	 * @return phiếu sau khi sửa
	 */
	@Override
	public StockReceipt update(Long id, ReceiptForm form, Long actorId,
			boolean admin) {
		StockReceipt r = requireDraft(id, actorId, admin);

		apply(r, form);
		em.flush();
		return r;
	}

	/**
	 * Duyệt phiếu và cộng tồn kho.
	 * @author Nguyen Van Dang
	 * @param id mã phiếu
	 * @return phiếu đã duyệt
	 */
	@Override
	public StockReceipt confirm(Long id) {
		StockReceipt r = requireDraft(id, null, true);

		if (r.getItems().isEmpty()) {
			throw new BusinessException("error.receipt.noLines");
		}
		r.setStatus(StockReceipt.CONFIRMED);
		r.setConfirmedAt(LocalDateTime.now());
		for (StockReceiptItem it : r.getItems()) {
			catalog.adjustStock(it.getVariant().getId(), it.getQty());
		}
		return r;
	}

	/**
	 * Hủy phiếu nháp.
	 * @author Nguyen Van Dang
	 * @param id mã phiếu
	 * @param actorId người thao tác
	 * @param admin người thao tác là ADMIN
	 * @return phiếu đã hủy
	 */
	@Override
	public StockReceipt cancel(Long id, Long actorId, boolean admin) {
		StockReceipt r = requireDraft(id, actorId, admin);

		r.setStatus(StockReceipt.CANCELLED);
		return r;
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Kiểm tra form rồi ghi nhà cung cấp, ghi chú, các dòng hàng vào
	 * phiếu. Lỗi dòng thứ i ghi vào ô "line" + i.
	 * @author Nguyen Van Dang
	 * @param r phiếu cần ghi
	 * @param form dữ liệu form
	 */
	private void apply(StockReceipt r, ReceiptForm form) {
		Map<String, String> errors = new LinkedHashMap<>();
		Map<Long, Row> rows = new LinkedHashMap<>();
		Supplier supplier;
		int i = 0;

		form.normalize();
		supplier = form.getSupplierId() == null ? null
				: em.find(Supplier.class, form.getSupplierId());
		if (supplier == null || !"ACTIVE".equals(supplier.getStatus())) {
			errors.put("supplierId", "error.receipt.supplier");
		}
		if (CatalogUtil.tooLong(form.getNote(), MAX_NOTE)) {
			errors.put("note", "error.receipt.noteTooLong");
		}
		if (form.getLines().isEmpty()) {
			errors.put("lines", "error.receipt.noLines");
		}
		for (ReceiptForm.Line line : form.getLines()) {
			String err = checkLine(line, rows);
			if (err != null) {
				errors.put("line" + i, err);
			}
			i++;
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		r.setSupplier(supplier);
		r.setNote(form.getNote());
		syncItems(r, rows);
	}

	/**
	 * Kiểm tra 1 dòng hàng; hợp lệ thì thêm vào rows.
	 * @author Nguyen Van Dang
	 * @param line dòng trên form
	 * @param rows các dòng hợp lệ đã đọc (khóa = mã biến thể)
	 * @return khóa lỗi, hoặc null nếu hợp lệ
	 */
	private String checkLine(ReceiptForm.Line line, Map<Long, Row> rows) {
		ProductVariant v = line.getVariantId() == null ? null
				: em.find(ProductVariant.class, line.getVariantId());
		Integer qty = CatalogUtil.parseInt(line.getQty());
		BigDecimal cost = CatalogUtil.parseMoney(line.getUnitCost());

		if (v == null || !v.isActive()) {
			return "error.receipt.variant";
		}
		if (rows.containsKey(v.getId())) {
			return "error.receipt.duplicateLine";
		}
		if (qty == null || qty < 1 || qty > MAX_QTY) {
			return "error.receipt.qty";
		}
		if (cost == null || cost.compareTo(CatalogUtil.MAX_MONEY) >= 0) {
			return "error.receipt.cost";
		}
		rows.put(v.getId(), new Row(v, qty, cost));
		return null;
	}

	/**
	 * Cập nhật dòng hàng tại chỗ theo biến thể (không xóa hết rồi thêm
	 * lại), vì EclipseLink chạy INSERT trước DELETE sẽ vi phạm UNIQUE
	 * (receipt_id, variant_id) khi giữ nguyên một biến thể.
	 * @author Nguyen Van Dang
	 * @param r phiếu nhập
	 * @param rows các dòng mới (khóa = mã biến thể)
	 */
	private void syncItems(StockReceipt r, Map<Long, Row> rows) {
		Map<Long, StockReceiptItem> old = new HashMap<>();

		r.getItems().removeIf(it -> !rows.containsKey(
				it.getVariant().getId()));
		if (r.getId() != null) {
			em.flush();
		}
		r.getItems().forEach(it -> old.put(it.getVariant().getId(), it));
		for (Row row : rows.values()) {
			StockReceiptItem it = old.get(row.variant().getId());
			if (it == null) {
				it = new StockReceiptItem();
				it.setReceipt(r);
				it.setVariant(row.variant());
				r.getItems().add(it);
			}
			it.setQty(row.qty());
			it.setUnitCost(row.cost());
		}
	}

	/**
	 * Lấy phiếu (khóa dòng) và kiểm tra còn là phiếu nháp, người thao
	 * tác là người lập hoặc ADMIN.
	 * @author Nguyen Van Dang
	 * @param id mã phiếu
	 * @param actorId người thao tác (bỏ qua khi admin = true)
	 * @param admin người thao tác là ADMIN
	 * @return phiếu nháp
	 */
	private StockReceipt requireDraft(Long id, Long actorId, boolean admin) {
		StockReceipt r = id == null ? null : em.find(StockReceipt.class, id,
				LockModeType.PESSIMISTIC_WRITE);

		if (r == null) {
			throw new BusinessException("error.receipt.notFound");
		}
		if (!r.isDraft()) {
			throw new BusinessException("error.receipt.notDraft");
		}
		if (!admin && !r.getCreatedBy().getId().equals(actorId)) {
			throw new BusinessException("error.receipt.notOwner");
		}
		return r;
	}

	/**
	 * Mã phiếu kế tiếp trong ngày: PN + yyyyMMdd + "-" + 4 số.
	 * @author Nguyen Van Dang
	 * @return mã phiếu mới
	 */
	private String nextCode() {
		String prefix = "PN" + LocalDate.now()
				.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
		String max = em.createQuery("SELECT MAX(r.code) FROM StockReceipt r"
				+ " WHERE r.code LIKE :p", String.class)
				.setParameter("p", prefix + "%").getSingleResult();
		int next = max == null ? 1
				: Integer.parseInt(max.substring(prefix.length())) + 1;

		return prefix + String.format("%04d", next);
	}


	/**
	 * Một dòng hàng hợp lệ sau khi kiểm tra.
	 * @author Nguyen Van Dang
	 * @param variant biến thể
	 * @param qty số lượng
	 * @param cost đơn giá nhập
	 */
	private record Row(ProductVariant variant, int qty, BigDecimal cost) {
	}
}
