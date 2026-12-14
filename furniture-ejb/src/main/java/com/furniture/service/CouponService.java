//---------------------------- MAIN ----------------------------//
//  Filename		:	CouponService.java
//  Purpose			:	Nghiep vu ma giam gia (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Viet nghiep vu that: preview / apply / release va
//						quan tri ma (tim, them, sua, bat tat, xoa) (F5)
//  ChangedSign		:	@nhat
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	14/12/2026
//  Content			:	Them issuePersonal, khoa ma da phat, ma thu cu khong
//						dung chung (Thu cu doi moi)
//  ChangedSign		:	@huy

package com.furniture.service;

import com.furniture.dto.CouponForm;
import com.furniture.dto.CouponResult;
import com.furniture.dto.PageResult;
import com.furniture.entity.Coupon;
import com.furniture.entity.CouponUsage;
import com.furniture.entity.Order;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.ShopUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;


/**
 * Nghiệp vụ mã giảm giá (Nhóm 3, F5).
 *
 * Quy tắc:
 *  - Mã lưu chữ HOA, 3–30 ký tự A-Z 0-9 _ -, không trùng.
 *  - PERCENT: value 1–100, có thể có trần max_discount.
 *    AMOUNT: value là số tiền, không dùng max_discount.
 *  - Mã có chủ (user_id) chỉ người đó dùng được.
 *  - Mỗi khách dùng 1 mã một lần (uq_cu_coupon_user).
 *  - Mã đã được dùng hoặc gắn vào sự kiện thì không xóa, chỉ tắt.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class CouponService implements CouponServiceLocal {

	private static final int MAX_DESC = 255;
	private static final Set<String> TYPES = Set.of("PERCENT", "AMOUNT");
	private static final Set<String> STATES =
			Set.of("RUNNING", "UPCOMING", "EXPIRED", "OFF");
	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
	// @huy: bỏ chữ, số dễ nhầm (O, 0, I, 1)
	private static final String CODE_CHARS =
			"ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
	private static final int CODE_LENGTH = 8;
	private static final int CODE_TRIES = 5;
	private static final SecureRandom RANDOM = new SecureRandom();

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	// ===================== DÙNG KHI ĐẶT HÀNG =====================

	/**
	 * Kiểm điều kiện và tính số tiền giảm. KHÔNG ghi gì vào CSDL.
	 * @author Nguyen Si Minh Nhat
	 * @param code mã khách nhập (không phân biệt hoa/thường)
	 * @param userId mã khách hàng
	 * @param subtotal tổng tiền hàng
	 * @return kết quả áp mã
	 */
	@Override
	public CouponResult preview(String code, Long userId,
			BigDecimal subtotal) {
		Coupon c = findByCode(code, false);

		return new CouponResult(c.getId(), c.getCode(),
				discount(c, userId, subtotal));
	}

	/**
	 * Áp mã: khóa dòng coupon để 2 đơn không cùng lấy lượt cuối, kiểm
	 * lại điều kiện, tăng used_count và ghi coupon_usages.
	 * @author Nguyen Si Minh Nhat
	 * @param code mã khách nhập
	 * @param userId mã khách hàng
	 * @param orderId mã đơn vừa lưu
	 * @param subtotal tổng tiền hàng
	 * @return kết quả áp mã
	 */
	@Override
	public CouponResult apply(String code, Long userId, Long orderId,
			BigDecimal subtotal) {
		Coupon c = findByCode(code, true);
		BigDecimal amount;
		CouponUsage u = new CouponUsage();

		checkAlone(c, orderId); // @huy
		amount = discount(c, userId, subtotal);
		c.setUsedCount(c.getUsedCount() + 1);
		u.setCoupon(c);
		u.setUser(em.getReference(User.class, userId));
		u.setOrder(em.getReference(Order.class, orderId));
		em.persist(u);
		return new CouponResult(c.getId(), c.getCode(), amount);
	}

	/**
	 * Hoàn lượt dùng mã của đơn bị hủy.
	 * @author Nguyen Si Minh Nhat
	 * @param orderId mã đơn bị hủy
	 */
	@Override
	public void release(Long orderId) {
		List<CouponUsage> list = em.createQuery("SELECT u FROM CouponUsage"
				+ " u WHERE u.order.id = :id", CouponUsage.class)
				.setParameter("id", orderId).getResultList();

		for (CouponUsage u : list) {
			Coupon c = em.find(Coupon.class, u.getCoupon().getId(),
					LockModeType.PESSIMISTIC_WRITE);
			c.setUsedCount(Math.max(0, c.getUsedCount() - 1));
			em.remove(u);
		}
	}

	// ===================== QUẢN TRỊ: ĐỌC =====================

	/**
	 * Tìm mã có phân trang.
	 * @author Nguyen Si Minh Nhat
	 * @param keyword từ khóa (mã, mô tả)
	 * @param state RUNNING | UPCOMING | EXPIRED | OFF, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Coupon> search(String keyword, String state,
			int page, int size) {
		Map<String, Object> params = new HashMap<>();
		String where = where(state, params);
		String kw = TextUtil.trimToNull(keyword);

		if (kw != null) {
			where += " AND (LOWER(c.code) LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(c.description) LIKE :kw ESCAPE '\\')";
			params.put("kw", TextUtil.likePattern(kw));
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(c) FROM Coupon c" + where,
						Long.class),
				em.createQuery("SELECT c FROM Coupon c LEFT JOIN FETCH"
						+ " c.user" + where + " ORDER BY c.createdAt DESC",
						Coupon.class),
				params, page, size);
	}

	/**
	 * Đếm mã theo từng trạng thái, khóa "ALL" là tổng.
	 * @author Nguyen Si Minh Nhat
	 * @return trạng thái -> số mã
	 */
	@Override
	public Map<String, Long> countByState() {
		Map<String, Long> out = new HashMap<>();

		for (String st : STATES) {
			out.put(st, count(st));
		}
		out.put("ALL", count(null));
		return out;
	}

	/**
	 * Tìm theo mã số.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã số coupon
	 * @return coupon, hoặc null
	 */
	@Override
	public Coupon findById(Long id) {
		Coupon c = id == null ? null : em.find(Coupon.class, id);

		if (c != null && c.getUser() != null) {
			c.getUser().getUsername();
		}
		return c;
	}

	// ===================== QUẢN TRỊ: GHI =====================

	/**
	 * Thêm hoặc sửa mã giảm giá.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã số coupon, null khi thêm
	 * @param form dữ liệu form
	 * @return coupon đã lưu
	 */
	@Override
	public Coupon save(Long id, CouponForm form) {
		Coupon c = id == null ? new Coupon() : require(id);
		Map<String, String> errors = new LinkedHashMap<>();
		BigDecimal value;
		BigDecimal max;
		BigDecimal min;
		LocalDateTime start;
		LocalDateTime end;
		Integer limit;
		User owner = null;
		boolean percent;

		if (c.isIssued()) { // @huy
			throw new BusinessException("error.coupon.autoLocked");
		}
		form.normalize();
		percent = "PERCENT".equals(form.getType());
		checkCode(form.getCode(), c, errors);
		if (CatalogUtil.tooLong(form.getDescription(), MAX_DESC)) {
			errors.put("description", "error.coupon.descTooLong");
		}
		if (!CatalogUtil.isOneOf(TYPES, form.getType())) {
			errors.put("type", "error.validation");
		}
		value = CatalogUtil.parseMoney(form.getValue());
		if (value == null || value.signum() <= 0
				|| (percent && value.compareTo(HUNDRED) > 0)) {
			errors.put("value", percent ? "error.coupon.percent"
					: "error.coupon.amount");
		}
		max = percent ? CatalogUtil.parseMoney(form.getMaxDiscount()) : null;
		if (percent && form.getMaxDiscount() != null
				&& (max == null || max.signum() <= 0)) {
			errors.put("maxDiscount", "error.coupon.maxDiscount");
		}
		min = form.getMinOrder() == null ? BigDecimal.ZERO
				: CatalogUtil.parseMoney(form.getMinOrder());
		if (min == null) {
			errors.put("minOrder", "error.coupon.minOrderFormat");
		}
		start = TextUtil.parseDateTime(form.getStartAt());
		end = TextUtil.parseDateTime(form.getEndAt());
		if (start == null) {
			errors.put("startAt", "error.coupon.startAt");
		}
		if (end == null) {
			errors.put("endAt", "error.coupon.endAt");
		} else if (start != null && !end.isAfter(start)) {
			errors.put("endAt", "error.coupon.endBeforeStart");
		}
		limit = CatalogUtil.parseInt(form.getUsageLimit());
		if (limit == null || limit < 1 || limit < c.getUsedCount()) {
			errors.put("usageLimit", "error.coupon.usageLimit");
		}
		if (form.getOwner() != null) {
			owner = ShopUtil.findUser(em, form.getOwner());
			if (owner == null) {
				errors.put("owner", "error.coupon.ownerNotFound");
			}
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		c.setCode(form.getCode());
		c.setDescription(form.getDescription());
		c.setType(form.getType());
		c.setValue(value);
		c.setMaxDiscount(max);
		c.setMinOrder(min);
		c.setStartAt(start);
		c.setEndAt(end);
		c.setUsageLimit(limit);
		c.setActive(form.isActive());
		c.setUser(owner);
		if (id == null) {
			em.persist(c);
		}
		em.flush();
		return c;
	}

	/**
	 * Bật / tắt mã.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã số coupon
	 * @return coupon sau khi đổi
	 */
	@Override
	public Coupon toggleActive(Long id) {
		Coupon c = require(id);

		c.setActive(!Boolean.TRUE.equals(c.getActive()));
		return c;
	}

	/**
	 * Xóa mã; đã được dùng hoặc gắn vào sự kiện thì chỉ tắt.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã số coupon
	 * @return true nếu xóa hẳn
	 */
	@Override
	public boolean delete(Long id) {
		Coupon c = require(id);

		if (c.isIssued() || c.getUsedCount() > 0 // @huy
				|| refCount("Orders", id) > 0
				|| refCount("EventPrize", id) > 0
				|| refCount("EventSpin", id) > 0) {
			c.setActive(false);
			return false;
		}
		em.remove(c);
		return true;
	}

	// @huy: phát mã cá nhân (REQUIRED, chạy trong transaction của bên gọi)
	/**
	 * Phát mã giảm tiền cá nhân dùng 1 lần, dạng PREFIX-8KÝTỰ.
	 * @author Pham Nhut Gia Huy
	 * @param userId chủ mã
	 * @param prefix khóa của PERSONAL_SOURCES
	 * @param amount số tiền giảm
	 * @param validDays số ngày dùng được (1 đến 365)
	 * @param description ghi chú nguồn
	 * @return mã vừa phát
	 */
	@Override
	public Coupon issuePersonal(Long userId, String prefix,
			BigDecimal amount, int validDays, String description) {
		String source = PERSONAL_SOURCES.get(prefix);
		LocalDateTime now = LocalDateTime.now();
		Coupon c = new Coupon();

		if (source == null || validDays < 1 || validDays > 365) {
			throw new IllegalArgumentException("issuePersonal: " + prefix);
		}
		if (amount == null || amount.signum() <= 0
				|| amount.compareTo(CatalogUtil.MAX_MONEY) > 0) {
			throw new BusinessException("error.coupon.amount");
		}
		c.setCode(freeCode(prefix));
		c.setDescription(description);
		c.setType("AMOUNT");
		c.setValue(amount);
		c.setMinOrder(BigDecimal.ZERO);
		c.setStartAt(now);
		c.setEndAt(now.plusDays(validDays));
		c.setUsageLimit(1);
		c.setSource(source);
		c.setUser(em.getReference(User.class, userId));
		em.persist(c);
		em.flush();
		return c;
	}

	// ===================== HÀM NỘI BỘ =====================

	// @huy: mã chưa ai dùng, thử lại tối đa CODE_TRIES lần
	private String freeCode(String prefix) {
		for (int i = 0; i < CODE_TRIES; i++) {
			StringBuilder sb = new StringBuilder(prefix).append('-');

			for (int j = 0; j < CODE_LENGTH; j++) {
				sb.append(CODE_CHARS.charAt(
						RANDOM.nextInt(CODE_CHARS.length())));
			}
			if (em.createQuery("SELECT COUNT(x) FROM Coupon x WHERE x.code"
					+ " = :c", Long.class).setParameter("c", sb.toString())
					.getSingleResult() == 0) {
				return sb.toString();
			}
		}
		throw new BusinessException("error.coupon.codeTaken");
	}

	// @huy: đơn đã có mã thì không áp thêm; mã thu cũ không dùng chung
	private void checkAlone(Coupon c, Long orderId) {
		List<String> used = em.createQuery("SELECT u.coupon.source FROM"
				+ " CouponUsage u WHERE u.order.id = :o", String.class)
				.setParameter("o", orderId).getResultList();

		if (!used.isEmpty()) {
			throw new BusinessException(c.isTradeIn()
					|| used.contains(Coupon.TRADE_IN)
					? "error.coupon.notCombinable"
					: "error.coupon.onePerOrder");
		}
	}

	/**
	 * Tìm mã khách nhập; không có thì báo lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param code mã khách nhập
	 * @param lock true để khóa dòng (dùng khi apply)
	 * @return coupon
	 */
	private Coupon findByCode(String code, boolean lock) {
		String key = TextUtil.trimToNull(code);
		List<Coupon> list = key == null ? List.of() : em.createQuery(
				"SELECT c FROM Coupon c WHERE c.code = :c", Coupon.class)
				.setParameter("c", key.toUpperCase(Locale.ROOT))
				.setLockMode(lock ? LockModeType.PESSIMISTIC_WRITE
						: LockModeType.NONE)
				.getResultList();

		if (list.isEmpty()) {
			throw new BusinessException("error.coupon.notFound");
		}
		return list.get(0);
	}

	/**
	 * Kiểm mã dùng được cho khách và đơn này, rồi tính số tiền giảm
	 * (không vượt tổng tiền hàng).
	 * @author Nguyen Si Minh Nhat
	 * @param c coupon
	 * @param userId mã khách hàng
	 * @param subtotal tổng tiền hàng
	 * @return số tiền giảm
	 */
	private BigDecimal discount(Coupon c, Long userId, BigDecimal subtotal) {
		BigDecimal amount;

		switch (c.getState()) {
			case "RUNNING" -> {
			}
			case "USED_UP" -> throw new BusinessException(
					"error.coupon.usedUp");
			default -> throw new BusinessException("error.coupon.inactive");
		}
		if (c.getUser() != null && !c.getUser().getId().equals(userId)) {
			throw new BusinessException("error.coupon.notYours");
		}
		if (subtotal.compareTo(c.getMinOrder()) < 0) {
			throw new BusinessException("error.coupon.minOrder",
					c.getMinOrder());
		}
		if (em.createQuery("SELECT COUNT(u) FROM CouponUsage u WHERE"
				+ " u.coupon.id = :c AND u.user.id = :u", Long.class)
				.setParameter("c", c.getId()).setParameter("u", userId)
				.getSingleResult() > 0) {
			throw new BusinessException("error.coupon.alreadyUsed");
		}
		amount = c.isPercent()
				? subtotal.multiply(c.getValue()).divide(HUNDRED, 0,
						RoundingMode.DOWN)
				: c.getValue();
		if (c.getMaxDiscount() != null) {
			amount = amount.min(c.getMaxDiscount());
		}
		return amount.min(subtotal);
	}

	/**
	 * Kiểm mã khi lưu: bắt buộc, đúng dạng, không trùng; mã đã có người
	 * dùng thì không cho đổi.
	 * @author Nguyen Si Minh Nhat
	 * @param code mã mới (đã chữ HOA)
	 * @param c coupon đang lưu
	 * @param errors nơi ghi lỗi
	 */
	private void checkCode(String code, Coupon c, Map<String, String> errors) {
		if (code == null) {
			errors.put("code", "error.coupon.codeRequired");
		} else if (!code.matches("[A-Z0-9_-]{3,30}")) {
			errors.put("code", "error.coupon.codeFormat");
		} else if (c.getId() != null && c.getUsedCount() > 0
				&& !code.equals(c.getCode())) {
			errors.put("code", "error.coupon.codeLocked");
		} else if (em.createQuery("SELECT COUNT(x) FROM Coupon x WHERE"
				+ " x.code = :c AND x.id <> :id", Long.class)
				.setParameter("c", code)
				.setParameter("id", c.getId() == null ? 0L : c.getId())
				.getSingleResult() > 0) {
			errors.put("code", "error.coupon.codeTaken");
		}
	}

	/**
	 * Điều kiện WHERE theo trạng thái (cùng nghĩa với Coupon.getState;
	 * EXPIRED gồm cả hết lượt).
	 * @author Nguyen Si Minh Nhat
	 * @param state trạng thái lọc, null = tất cả
	 * @param params nơi gán tham số :now
	 * @return chuỗi " WHERE ..."
	 */
	private static String where(String state, Map<String, Object> params) {
		String cond = switch (CatalogUtil.isOneOf(STATES, state) ? state
				: "") {
			case "RUNNING" -> "c.active = TRUE AND c.startAt <= :now"
					+ " AND c.endAt > :now AND c.usedCount < c.usageLimit";
			case "UPCOMING" -> "c.active = TRUE AND c.startAt > :now";
			case "EXPIRED" -> "c.active = TRUE AND c.startAt <= :now"
					+ " AND (c.endAt <= :now"
					+ " OR c.usedCount >= c.usageLimit)";
			case "OFF" -> "c.active = FALSE";
			default -> "1 = 1";
		};

		if (cond.contains(":now")) {
			params.put("now", LocalDateTime.now());
		}
		return " WHERE " + cond;
	}

	/**
	 * Đếm mã theo 1 trạng thái.
	 * @author Nguyen Si Minh Nhat
	 * @param state trạng thái, null = tất cả
	 * @return số mã
	 */
	private long count(String state) {
		Map<String, Object> params = new HashMap<>();
		TypedQuery<Long> q = em.createQuery("SELECT COUNT(c) FROM Coupon c"
				+ where(state, params), Long.class);

		params.forEach(q::setParameter);
		return q.getSingleResult();
	}

	/**
	 * Đếm bản ghi của entity khác đang trỏ tới coupon.
	 * @author Nguyen Si Minh Nhat
	 * @param entity tên entity có trường coupon
	 * @param id mã số coupon
	 * @return số bản ghi
	 */
	private long refCount(String entity, Long id) {
		return em.createQuery("SELECT COUNT(x) FROM " + entity
				+ " x WHERE x.coupon.id = :id", Long.class)
				.setParameter("id", id).getSingleResult();
	}

	/**
	 * Lấy coupon, không có thì báo lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã số coupon
	 * @return coupon
	 */
	private Coupon require(Long id) {
		Coupon c = findById(id);

		if (c == null) {
			throw new BusinessException("error.coupon.notFound");
		}
		return c;
	}
}
