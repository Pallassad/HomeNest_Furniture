//---------------------------- MAIN ----------------------------//
//  Filename		:	RentalService.java
//  Purpose			:	Nghiep vu cho thue noi that: gia thue, kho cho
//						thue va hop dong thue
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.RentalForm;
import com.furniture.dto.RentalRequest;
import com.furniture.dto.RentalVariantForm;
import com.furniture.dto.ShippingQuote;
import com.furniture.entity.Address;
import com.furniture.entity.ProductVariant;
import com.furniture.entity.Rental;
import com.furniture.entity.RentalItem;
import com.furniture.entity.RentalVariant;
import com.furniture.entity.ShippingZone;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.PhoneUtil;
import com.furniture.util.ShopUtil;
import com.furniture.util.TextUtil;
import com.furniture.util.VnAdmin;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Nghiệp vụ cho thuê nội thất (Nhóm 3).
 *
 * Quy tắc:
 *  - Kho cho thuê tách riêng kho bán: available_qty giảm khi xác nhận
 *    hợp đồng (giữ đồ), tăng lại khi hủy hợp đồng đã giữ hoặc nhận đồ
 *    về.
 *  - Thuê theo tháng (1–36), không ít hơn min_months của từng món.
 *  - Phí giao tính như đơn hàng (ShippingService), theo tiền thuê.
 *  - Vòng đời: PENDING -> CONFIRMED -> RENTING -> RETURNING -> RETURNED;
 *    PENDING | CONFIRMED -> CANCELLED.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nguyen Si Minh Nhat
 */
@Stateless
public class RentalService implements RentalServiceLocal {

	private static final int MAX_MONTHS = 36;
	private static final int MAX_QTY = 99;
	private static final int MAX_NAME = 100;
	private static final int MAX_TEXT = 500;
	private static final Set<String> STATUSES = Set.of("PENDING",
			"CONFIRMED", "RENTING", "RETURNING", "RETURNED", "CANCELLED");

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	@EJB
	private ShippingServiceLocal shippingService;

	@EJB
	private AddressServiceLocal addressService;

	// ===================== SẢN PHẨM CHO THUÊ =====================

	/**
	 * Tìm biến thể cho thuê có phân trang.
	 * @author Nguyen Si Minh Nhat
	 * @param keyword SKU hoặc tên sản phẩm
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<RentalVariant> searchVariants(String keyword,
			int page, int size) {
		String where = " WHERE 1 = 1";
		Map<String, Object> params = new HashMap<>();
		String kw = TextUtil.trimToNull(keyword);

		if (kw != null) {
			where += " AND (LOWER(r.variant.sku) LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(r.variant.product.name) LIKE :kw"
					+ " ESCAPE '\\')";
			params.put("kw", TextUtil.likePattern(kw));
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(r) FROM RentalVariant r" + where,
						Long.class),
				em.createQuery("SELECT r FROM RentalVariant r JOIN FETCH"
						+ " r.variant v JOIN FETCH v.product" + where
						+ " ORDER BY r.status, v.product.name, v.sku",
						RentalVariant.class),
				params, page, size);
	}

	/**
	 * Tìm cấu hình cho thuê theo mã.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã rental_variants
	 * @return cấu hình, hoặc null
	 */
	@Override
	public RentalVariant findVariant(Long id) {
		RentalVariant r = id == null ? null
				: em.find(RentalVariant.class, id);

		if (r != null) {
			r.getVariant().getProduct().getName();
		}
		return r;
	}

	/**
	 * Thêm hoặc sửa giá thuê của 1 biến thể.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã rental_variants, null khi thêm
	 * @param form dữ liệu form
	 * @return cấu hình đã lưu
	 */
	@Override
	public RentalVariant saveVariant(Long id, RentalVariantForm form) {
		RentalVariant r = id == null ? new RentalVariant()
				: requireVariant(id);
		Map<String, String> errors = new LinkedHashMap<>();
		BigDecimal price;
		BigDecimal deposit;
		Integer min;
		Integer total;
		ProductVariant v = r.getVariant();

		form.normalize();
		if (id == null) {
			v = variantBySku(form.getSku());
			if (v == null) {
				errors.put("sku", "error.rental.skuUnknown");
			} else if (em.createQuery("SELECT COUNT(x) FROM RentalVariant x"
					+ " WHERE x.variant.id = :v", Long.class)
					.setParameter("v", v.getId()).getSingleResult() > 0) {
				errors.put("sku", "error.rental.skuTaken");
			}
		}
		price = CatalogUtil.parseMoney(form.getMonthlyPrice());
		if (price == null || price.signum() <= 0) {
			errors.put("monthlyPrice", "error.rental.monthlyPrice");
		}
		deposit = form.getDeposit() == null ? BigDecimal.ZERO
				: CatalogUtil.parseMoney(form.getDeposit());
		if (deposit == null) {
			errors.put("deposit", "error.rental.deposit");
		}
		min = CatalogUtil.parseInt(form.getMinMonths());
		if (min == null || min < 1 || min > MAX_MONTHS) {
			errors.put("minMonths", "error.rental.months");
		}
		total = CatalogUtil.parseInt(form.getTotalQty());
		if (total == null || total < 0) {
			errors.put("totalQty", "error.rental.totalQty");
		} else if (r.getAvailableQty() + total - r.getTotalQty() < 0) {
			errors.put("totalQty", "error.rental.qtyInUse");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		r.setAvailableQty(r.getAvailableQty() + total - r.getTotalQty());
		r.setTotalQty(total);
		r.setVariant(v);
		r.setMonthlyPrice(price);
		r.setDeposit(deposit);
		r.setMinMonths(min);
		r.setStatus(form.isActive() ? "ACTIVE" : "HIDDEN");
		if (id == null) {
			em.persist(r);
		}
		em.flush();
		return r;
	}

	/**
	 * Mở / ngừng cho thuê.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã rental_variants
	 * @return cấu hình sau khi đổi
	 */
	@Override
	public RentalVariant toggleVariant(Long id) {
		RentalVariant r = requireVariant(id);

		r.setStatus(r.isActive() ? "HIDDEN" : "ACTIVE");
		return r;
	}

	// ===================== HỢP ĐỒNG: ĐỌC =====================

	/**
	 * Tìm hợp đồng có phân trang, mới nhất trước.
	 * @author Nguyen Si Minh Nhat
	 * @param keyword mã hợp đồng, người nhận, điện thoại, email
	 * @param status trạng thái, OVERDUE = đang thuê quá hạn
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Rental> search(String keyword, String status,
			int page, int size) {
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		Map<String, Object> params = new HashMap<>();
		String kw = TextUtil.trimToNull(keyword);

		if (kw != null) {
			where.append(" AND (LOWER(r.code) LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(r.receiverName) LIKE :kw ESCAPE '\\'"
					+ " OR r.receiverPhone LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(r.user.email) LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if ("OVERDUE".equals(status)) {
			where.append(" AND r.status = 'RENTING' AND r.endDate < :today");
			params.put("today", LocalDate.now());
		} else if (CatalogUtil.isOneOf(STATUSES, status)) {
			where.append(" AND r.status = :st");
			params.put("st", status);
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(r) FROM Rental r" + where,
						Long.class),
				em.createQuery("SELECT r FROM Rental r JOIN FETCH r.user"
						+ where + " ORDER BY r.createdAt DESC", Rental.class),
				params, page, size);
	}

	/**
	 * Đếm hợp đồng theo trạng thái, kèm "ALL" và "OVERDUE".
	 * @author Nguyen Si Minh Nhat
	 * @return trạng thái -> số hợp đồng
	 */
	@Override
	public Map<String, Long> countByStatus() {
		Map<String, Long> out = ShopUtil.countByStatus(em, "Rental");

		out.put("OVERDUE", em.createQuery("SELECT COUNT(r) FROM Rental r"
				+ " WHERE r.status = 'RENTING' AND r.endDate < :today",
				Long.class).setParameter("today", LocalDate.now())
				.getSingleResult());
		return out;
	}

	/**
	 * Hợp đồng kèm khách và các món.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @return hợp đồng, hoặc null
	 */
	@Override
	public Rental findDetail(Long id) {
		Rental r = id == null ? null : em.find(Rental.class, id);

		if (r != null) {
			r.getUser().getFullName();
			r.getItems().size();
			if (r.getShippingZone() != null) {
				r.getShippingZone().getName();
			}
		}
		return r;
	}

	// ===================== HỢP ĐỒNG: GHI =====================

	/**
	 * Lập hợp đồng PENDING: kiểm khách, địa chỉ, ngày, các món, rồi tính
	 * tiền thuê, cọc và phí giao.
	 * @author Nguyen Si Minh Nhat
	 * @param form dữ liệu form
	 * @return hợp đồng vừa lập
	 */
	@Override
	public Rental create(RentalForm form) {
		User customer;
		Rental r;

		form.normalize();
		customer = ShopUtil.findUser(em, form.getCustomer());
		if (customer == null) {
			throw BusinessException.field("customer",
					"error.rental.customer");
		}
		r = build(customer, form);
		em.persist(r);
		em.flush();
		return r;
	}

	/**
	 * Dựng hợp đồng PENDING (chưa lưu): kiểm địa chỉ, ngày, các món, rồi
	 * tính tiền thuê, cọc và phí giao.
	 * @author Nguyen Si Minh Nhat
	 * @param customer khách thuê
	 * @param form dữ liệu form (đã normalize)
	 * @return hợp đồng chưa lưu
	 */
	private Rental build(User customer, RentalForm form) {
		Map<String, String> errors = new LinkedHashMap<>();
		LocalDate start;
		Integer months;
		String phone;
		Rental r = new Rental();
		BigDecimal monthly = BigDecimal.ZERO;
		BigDecimal deposit = BigDecimal.ZERO;
		ShippingQuote ship;

		if (form.getReceiverName() == null
				|| form.getReceiverName().length() > MAX_NAME) {
			errors.put("receiverName", "error.rental.receiver");
		}
		phone = PhoneUtil.normalize(form.getReceiverPhone());
		if (phone == null || !PhoneUtil.isValid(phone)) {
			errors.put("receiverPhone", "error.phone.format");
		}
		if (!VnAdmin.isProvince(form.getProvince())) {
			errors.put("province", "error.rental.province");
		}
		if (form.getAddress() == null
				|| form.getAddress().length() > MAX_TEXT) {
			errors.put("address", "error.rental.address");
		}
		start = parseDate(form.getStartDate());
		if (start == null || start.isBefore(LocalDate.now())) {
			errors.put("startDate", "error.rental.startDate");
		}
		months = CatalogUtil.parseInt(form.getMonths());
		if (months == null || months < 1 || months > MAX_MONTHS) {
			errors.put("months", "error.rental.months");
		}
		if (CatalogUtil.tooLong(form.getNote(), MAX_TEXT)) {
			errors.put("note", "error.rental.noteTooLong");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		for (RentalForm.Line l : form.getLines()) {
			if (l.getSku() != null) {
				RentalItem it = newItem(r, l, months);
				monthly = monthly.add(it.getLineMonthly());
				deposit = deposit.add(it.getDeposit()
						.multiply(BigDecimal.valueOf(it.getQty())));
			}
		}
		if (r.getItems().isEmpty()) {
			throw new BusinessException("error.rental.noLines");
		}
		r.setRentTotal(monthly.multiply(BigDecimal.valueOf(months)));
		try {
			ship = shippingService.quote(form.getProvince(), r.getRentTotal());
		} catch (BusinessException e) {
			throw BusinessException.field("province", e.getMessage());
		}

		r.setCode(ShopUtil.nextCode(em, "Rental", "RT"));
		r.setUser(customer);
		r.setReceiverName(form.getReceiverName());
		r.setReceiverPhone(phone);
		r.setProvince(form.getProvince());
		r.setShippingAddress(form.getAddress());
		r.setShippingZone(em.getReference(ShippingZone.class,
				ship.getZoneId()));
		r.setStartDate(start);
		r.setMonths(months);
		r.setEndDate(start.plusMonths(months));
		r.setDepositTotal(deposit);
		r.setShippingFee(ship.getFee());
		r.setTotal(r.getRentTotal().add(deposit).add(ship.getFee()));
		r.setNote(form.getNote());
		return r;
	}

	/**
	 * PENDING -> CONFIRMED: giữ đồ trong kho cho thuê.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @return hợp đồng sau khi đổi
	 */
	@Override
	public Rental confirm(Long id) {
		Rental r = move(id, "CONFIRMED", "PENDING");

		adjustStock(r, -1);
		return r;
	}

	/**
	 * CONFIRMED -> RENTING: đã giao đồ và thu tiền.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @return hợp đồng sau khi đổi
	 */
	@Override
	public Rental deliver(Long id) {
		Rental r = move(id, "RENTING", "CONFIRMED");
		LocalDateTime now = LocalDateTime.now();

		r.setDeliveredAt(now);
		r.setPaidAt(now);
		return r;
	}

	/**
	 * RENTING -> RETURNING.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @return hợp đồng sau khi đổi
	 */
	@Override
	public Rental startReturn(Long id) {
		return move(id, "RETURNING", "RENTING");
	}

	/**
	 * RETURNING -> RETURNED: nhận đồ về kho, trừ phí hư hỏng vào cọc.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @param damageFee phí hư hỏng (chữ), trống = 0
	 * @return hợp đồng sau khi đổi
	 */
	@Override
	public Rental completeReturn(Long id, String damageFee) {
		BigDecimal damage = TextUtil.isBlank(damageFee) ? BigDecimal.ZERO
				: CatalogUtil.parseMoney(damageFee);
		Rental r;

		if (damage == null) {
			throw BusinessException.field("damageFee",
					"error.rental.damageFee");
		}
		r = move(id, "RETURNED", "RETURNING");
		r.setDamageFee(damage);
		r.setDepositRefund(r.getDepositTotal().subtract(damage)
				.max(BigDecimal.ZERO));
		r.setReturnedAt(LocalDateTime.now());
		adjustStock(r, 1);
		return r;
	}

	/**
	 * PENDING | CONFIRMED -> CANCELLED; đồ đã giữ thì trả về kho.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @param reason lý do hủy
	 * @return hợp đồng sau khi đổi
	 */
	@Override
	public Rental cancel(Long id, String reason) {
		String why = TextUtil.trimToNull(reason);
		boolean held;
		Rental r;

		if (why == null || why.length() > MAX_TEXT) {
			throw BusinessException.field("reason", why == null
					? "error.order.reasonRequired"
					: "error.order.reasonTooLong");
		}
		held = "CONFIRMED".equals(requireRental(id).getStatus());
		r = move(id, "CANCELLED", "PENDING", "CONFIRMED");
		r.setCancelReason(why);
		if (held) {
			adjustStock(r, 1);
		}
		return r;
	}

	// ===================== KHÁCH TỰ THUÊ =====================

	/**
	 * Các món đang cho thuê (sản phẩm đang bán), kèm ảnh sản phẩm.
	 * @author Nguyen Si Minh Nhat
	 * @param productId chỉ lấy của 1 sản phẩm, null = tất cả
	 * @return danh sách theo tên sản phẩm
	 */
	@Override
	public List<RentalVariant> listRentable(Long productId) {
		TypedQuery<RentalVariant> q = em.createQuery("SELECT r FROM"
				+ " RentalVariant r JOIN FETCH r.variant v JOIN FETCH"
				+ " v.product p WHERE r.status = 'ACTIVE'"
				+ " AND v.status = 'ACTIVE' AND p.status = 'ACTIVE'"
				+ (productId == null ? "" : " AND p.id = :p")
				+ " ORDER BY p.name, v.sku", RentalVariant.class);
		List<RentalVariant> list;

		if (productId != null) {
			q.setParameter("p", productId);
		}
		list = q.getResultList();

		list.forEach(r -> r.getVariant().getProduct().getImages().size());
		return list;
	}

	/**
	 * 1 món đang cho thuê cho khách xem.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã rental_variants
	 * @return món cho thuê, hoặc null nếu không có / ngừng cho thuê
	 */
	@Override
	public RentalVariant findRentable(Long id) {
		RentalVariant r = findVariant(id);

		if (r == null || !r.isActive() || !r.getVariant().isActive()
				|| !r.getVariant().getProduct().isActive()) {
			return null;
		}
		r.getVariant().getProduct().getImages().size();
		return r;
	}

	/**
	 * Tính thử hợp đồng của khách (không ghi CSDL). Chạy ngoài
	 * transaction để lỗi kiểm tra không làm hỏng trang.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách
	 * @param req yêu cầu thuê
	 * @return hợp đồng chưa lưu
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public Rental preview(Long userId, RentalRequest req) {
		return build(em.find(User.class, userId), toForm(userId, req));
	}

	/**
	 * Khách gửi yêu cầu thuê: lập hợp đồng PENDING.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách
	 * @param req yêu cầu thuê
	 * @return hợp đồng vừa lập
	 */
	@Override
	public Rental request(Long userId, RentalRequest req) {
		Rental r = build(em.find(User.class, userId), toForm(userId, req));

		em.persist(r);
		em.flush();
		return r;
	}

	/**
	 * Hợp đồng thuê của khách, mới nhất trước.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Rental> listMine(Long userId, int page, int size) {
		PageResult<Rental> res = PageResult.fetch(
				em.createQuery("SELECT COUNT(r) FROM Rental r"
						+ " WHERE r.user.id = :u", Long.class),
				em.createQuery("SELECT r FROM Rental r WHERE r.user.id = :u"
						+ " ORDER BY r.createdAt DESC", Rental.class),
				Map.<String, Object>of("u", userId), page, size);

		res.getItems().forEach(r -> r.getItems().size());
		return res;
	}

	/**
	 * 1 hợp đồng của khách kèm các món.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @param userId mã khách
	 * @return hợp đồng, hoặc null nếu không phải của khách
	 */
	@Override
	public Rental findMine(Long id, Long userId) {
		Rental r = findDetail(id);

		return r != null && r.getUser().getId().equals(userId) ? r : null;
	}

	/**
	 * Khách tự hủy khi hợp đồng còn chờ xác nhận.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @param userId mã khách
	 * @param reason lý do hủy
	 * @return hợp đồng sau khi hủy
	 */
	@Override
	public Rental cancelMine(Long id, Long userId, String reason) {
		Rental r = requireMine(id, userId);

		if (!"PENDING".equals(r.getStatus())) {
			throw new BusinessException("error.rental.cannotCancel",
					r.getCode());
		}
		return cancel(id, reason);
	}

	/**
	 * Khách báo trả đồ khi đang thuê.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @param userId mã khách
	 * @return hợp đồng sau khi đổi
	 */
	@Override
	public Rental requestReturnMine(Long id, Long userId) {
		requireMine(id, userId);
		return startReturn(id);
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Đổi yêu cầu của khách thành form hợp đồng: người nhận và nơi giao
	 * lấy từ sổ địa chỉ, 1 dòng SKU.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách
	 * @param req yêu cầu thuê
	 * @return form đã normalize
	 */
	private RentalForm toForm(Long userId, RentalRequest req) {
		Address a = addressService.findOwned(req.getAddressId(), userId);
		RentalVariant rv = findRentable(req.getRentalVariantId());
		RentalForm f = new RentalForm();

		req.normalize();
		if (rv == null) {
			throw new BusinessException("error.rental.variantNotFound");
		}
		if (a == null) {
			throw BusinessException.field("addressId",
					"error.checkout.address");
		}
		f.setReceiverName(a.getReceiver());
		f.setReceiverPhone(a.getPhone());
		f.setProvince(a.getProvince());
		f.setAddress(TextUtil.trimToNull(a.getDetail()) == null
				? a.getWard() : a.getDetail() + ", " + a.getWard());
		f.setStartDate(req.getStartDate());
		f.setMonths(req.getMonths());
		f.setNote(req.getNote());
		f.getLines().set(0, new RentalForm.Line(rv.getVariant().getSku(),
				req.getQty()));
		f.normalize();
		return f;
	}

	/**
	 * Lấy hợp đồng của khách, không phải của khách thì báo lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @param userId mã khách
	 * @return hợp đồng
	 */
	private Rental requireMine(Long id, Long userId) {
		Rental r = findMine(id, userId);

		if (r == null) {
			throw new BusinessException("error.rental.notFound");
		}
		return r;
	}


	/**
	 * Tạo 1 dòng hàng từ dòng form: kiểm SKU đang cho thuê, số lượng,
	 * số tháng tối thiểu và số món còn trong kho; gộp SKU trùng.
	 * @author Nguyen Si Minh Nhat
	 * @param r hợp đồng đang lập
	 * @param l dòng form (có SKU)
	 * @param months số tháng thuê
	 * @return dòng hàng (đã gắn vào hợp đồng)
	 */
	private RentalItem newItem(Rental r, RentalForm.Line l, int months) {
		Integer qty = CatalogUtil.parseInt(l.getQty());
		RentalVariant rv = rentalBySku(l.getSku());
		ProductVariant v;
		RentalItem it;

		if (rv == null || !rv.isActive()) {
			throw new BusinessException("error.rental.skuNotRentable",
					l.getSku());
		}
		if (qty == null || qty < 1 || qty > MAX_QTY) {
			throw new BusinessException("error.rental.lineQty", l.getSku());
		}
		if (months < rv.getMinMonths()) {
			throw new BusinessException("error.rental.minMonths",
					l.getSku(), rv.getMinMonths());
		}
		v = rv.getVariant();
		it = r.getItems().stream()
				.filter(x -> x.getVariant().getId().equals(v.getId()))
				.findFirst().orElse(null);
		if (it == null) {
			it = new RentalItem();
			it.setRental(r);
			it.setVariant(v);
			it.setProductName(v.getProduct().getName());
			it.setVariantDesc(TextUtil.trimToNull(v.getLabel()));
			it.setSku(v.getSku());
			it.setMonthlyPrice(rv.getMonthlyPrice());
			it.setDeposit(rv.getDeposit());
			it.setQty(0);
			r.getItems().add(it);
		}
		it.setQty(it.getQty() + qty);
		if (it.getQty() > rv.getAvailableQty()) {
			throw new BusinessException("error.rental.notEnough",
					l.getSku(), rv.getAvailableQty());
		}
		return it;
	}

	/**
	 * Cộng / trừ kho cho thuê theo các món của hợp đồng (khóa dòng).
	 * @author Nguyen Si Minh Nhat
	 * @param r hợp đồng
	 * @param sign -1 giữ đồ, +1 trả đồ về kho
	 */
	private void adjustStock(Rental r, int sign) {
		for (RentalItem it : r.getItems()) {
			RentalVariant rv = em.createQuery("SELECT x FROM RentalVariant x"
					+ " WHERE x.variant.id = :v", RentalVariant.class)
					.setParameter("v", it.getVariant().getId())
					.setLockMode(LockModeType.PESSIMISTIC_WRITE)
					.getSingleResult();
			int left = rv.getAvailableQty() + sign * it.getQty();
			if (left < 0) {
				throw new BusinessException("error.rental.notEnough",
						it.getSku(), rv.getAvailableQty());
			}
			rv.setAvailableQty(Math.min(left, rv.getTotalQty()));
		}
	}

	/**
	 * Đổi trạng thái hợp đồng; không ở 1 trong các trạng thái from thì
	 * báo lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @param to trạng thái mới
	 * @param from các trạng thái hiện tại được phép
	 * @return hợp đồng sau khi đổi
	 */
	private Rental move(Long id, String to, String... from) {
		Rental r = requireRental(id);

		if (!List.of(from).contains(r.getStatus())) {
			throw new BusinessException("error.rental.badStatus",
					r.getCode());
		}
		r.setStatus(to);
		return r;
	}

	/**
	 * Biến thể đang bán theo SKU.
	 * @author Nguyen Si Minh Nhat
	 * @param sku mã SKU (chữ HOA)
	 * @return biến thể, hoặc null
	 */
	private ProductVariant variantBySku(String sku) {
		List<ProductVariant> list = sku == null ? List.of()
				: em.createQuery("SELECT v FROM ProductVariant v WHERE"
						+ " v.sku = :s", ProductVariant.class)
						.setParameter("s", sku).getResultList();

		return list.isEmpty() ? null : list.get(0);
	}

	/**
	 * Cấu hình cho thuê theo SKU.
	 * @author Nguyen Si Minh Nhat
	 * @param sku mã SKU (chữ HOA)
	 * @return cấu hình, hoặc null
	 */
	private RentalVariant rentalBySku(String sku) {
		List<RentalVariant> list = em.createQuery("SELECT r FROM"
				+ " RentalVariant r JOIN FETCH r.variant v JOIN FETCH"
				+ " v.product WHERE v.sku = :s", RentalVariant.class)
				.setParameter("s", sku).getResultList();

		return list.isEmpty() ? null : list.get(0);
	}

	/**
	 * Đọc ngày "yyyy-MM-dd".
	 * @author Nguyen Si Minh Nhat
	 * @param s chuỗi ngày
	 * @return ngày, hoặc null nếu sai dạng
	 */
	private static LocalDate parseDate(String s) {
		try {
			return s == null ? null : LocalDate.parse(s);
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	/**
	 * Lấy cấu hình cho thuê, không có thì báo lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã rental_variants
	 * @return cấu hình
	 */
	private RentalVariant requireVariant(Long id) {
		RentalVariant r = findVariant(id);

		if (r == null) {
			throw new BusinessException("error.rental.variantNotFound");
		}
		return r;
	}

	/**
	 * Lấy hợp đồng, không có thì báo lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @return hợp đồng
	 */
	private Rental requireRental(Long id) {
		Rental r = id == null ? null : em.find(Rental.class, id);

		if (r == null) {
			throw new BusinessException("error.rental.notFound");
		}
		return r;
	}
}
