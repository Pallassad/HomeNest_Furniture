//---------------------------- MAIN ----------------------------//
//  Filename		:	WarrantyService.java
//  Purpose			:	Nghiep vu bao hanh va lap dat (F12)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.WarrantyForm;
import com.furniture.entity.Address;
import com.furniture.entity.OrderItem;
import com.furniture.entity.Role;
import com.furniture.entity.User;
import com.furniture.entity.UserStatus;
import com.furniture.entity.WarrantyClaim;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.JsonUtil;
import com.furniture.util.ShopUtil;
import com.furniture.util.StaffSchedule;
import com.furniture.util.TextUtil;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Nghiệp vụ bảo hành và lắp đặt (Nhóm 4, F12).
 *
 * Chỉ món của đơn đã giao; hạn bảo hành = ngày giao + số tháng chụp lúc
 * mua (order_items.warranty_months); quá hạn thì có tính phí. Mỗi món tối
 * đa 1 yêu cầu đang mở. Hàm ghi khóa dòng PESSIMISTIC_WRITE vì bảng
 * không có cột version. Hàm đọc chạy SUPPORTS để lỗi nghiệp vụ không làm
 * hỏng transaction.
 * @author Nguyen Ngoc Tuong Vy
 */
@Stateless
public class WarrantyService implements WarrantyServiceLocal {

	private static final String IMAGE_PREFIX = "/uploads/warranty/";
	private static final Set<String> TYPES = WarrantyClaim.TYPES;
	private static final Set<String> STATUSES =
			Set.copyOf(WarrantyClaim.STATUSES);
	private static final String FROM = " FROM WarrantyClaim x"
			+ " JOIN %s x.orderItem i JOIN %s i.order o JOIN %s x.user u";
	private static final String FETCH_MINE = "SELECT x FROM WarrantyClaim x"
			+ " JOIN FETCH x.orderItem i JOIN FETCH i.order"
			+ " LEFT JOIN FETCH x.technician WHERE x.id = :id";

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	@EJB
	private OrderServiceLocal orderService;

	@EJB
	private AddressServiceLocal addressService;

	// ===================== KHÁCH =====================

	/**
	 * Kiểm khách được gửi yêu cầu cho món này.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param orderItemId mã dòng đơn
	 * @param userId mã khách (từ session)
	 * @return dòng đơn đã nạp
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public OrderItem prepare(Long orderItemId, Long userId) {
		orderService.findDeliveredItem(orderItemId, userId);
		OrderItem it = em.find(OrderItem.class, orderItemId);
		if ("RETURNED".equals(it.getOrder().getStatus())) {
			throw new BusinessException("error.warranty.returned");
		}
		long open = em.createNamedQuery("WarrantyClaim.countOpenByItem",
				Long.class).setParameter("item", orderItemId)
				.getSingleResult();
		if (open > 0) {
			throw new BusinessException("error.warranty.openExists");
		}
		return it;
	}

	/**
	 * Lưu yêu cầu mới (NEW).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách (từ session)
	 * @param form dữ liệu form
	 * @param images link ảnh đã tải lên
	 * @return yêu cầu vừa lưu
	 */
	@Override
	public WarrantyClaim create(Long userId, WarrantyForm form,
			List<String> images) {
		OrderItem it = prepare(form.getOrderItemId(), userId);
		String desc = TextUtil.trimToNull(form.getDescription());
		Address address = form.getAddressId() == null ? null
				: addressService.findOwned(form.getAddressId(), userId);
		LocalDate preferred = parseDate(form.getPreferredDate());
		LocalDate today = LocalDate.now();
		Map<String, String> errors = new HashMap<>();
		if (!CatalogUtil.isOneOf(TYPES, form.getType())) {
			errors.put("type", "error.warranty.type");
		}
		if (desc == null) {
			errors.put("description", "error.warranty.descRequired");
		} else if (CatalogUtil.tooLong(desc, MAX_DESCRIPTION)) {
			errors.put("description", "error.warranty.descTooLong");
		}
		if (address == null) {
			errors.put("addressId", "error.warranty.address");
		}
		if (!TextUtil.isBlank(form.getPreferredDate())
				&& (preferred == null || !preferred.isAfter(today)
				|| preferred.isAfter(today.plusDays(MAX_DAYS_AHEAD)))) {
			errors.put("preferredDate", "error.warranty.preferredDate");
		}
		if (images.size() > MAX_IMAGES) {
			errors.put("images", "error.warranty.tooManyImages");
		} else if (images.stream()
				.anyMatch(u -> !u.startsWith(IMAGE_PREFIX))) {
			errors.put("images", "error.warranty.image");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		WarrantyClaim c = new WarrantyClaim();
		c.setCode(ShopUtil.nextCode(em, "WarrantyClaim", "BH"));
		c.setOrderItem(it);
		c.setUser(em.getReference(User.class, userId));
		c.setType(form.getType());
		c.setDescription(desc);
		c.setImages(JsonUtil.toArray(images));
		String full = address.getReceiver() + " · " + address.getPhone()
				+ " · " + address.getFullText();
		c.setServiceAddress(full.length() > 500 ? full.substring(0, 500)
				: full);
		c.setPreferredDate(preferred);
		c.setPaid(!it.isUnderWarranty());
		c.setFee(BigDecimal.ZERO);
		em.persist(c);
		try {
			em.flush();
		} catch (PersistenceException e) {
			// Gửi 2 lần cùng lúc: vướng ux_wc_open hoặc trùng mã.
			throw new BusinessException("error.warranty.conflict");
		}
		return c;
	}

	/**
	 * Yêu cầu của khách, mới nhất trước.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public PageResult<WarrantyClaim> listMine(Long userId, int page,
			int size) {
		Map<String, Object> params = new HashMap<>();
		params.put("u", userId);
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(x) FROM WarrantyClaim x"
						+ " WHERE x.user.id = :u", Long.class),
				em.createQuery("SELECT x FROM WarrantyClaim x"
						+ " JOIN FETCH x.orderItem WHERE x.user.id = :u"
						+ " ORDER BY x.createdAt DESC, x.id DESC",
						WarrantyClaim.class),
				params, page, size);
	}

	/**
	 * Chi tiết yêu cầu của khách.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param userId mã khách
	 * @return yêu cầu, hoặc null nếu không phải của khách
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public WarrantyClaim findMine(Long id, Long userId) {
		return one(FETCH_MINE + " AND x.user.id = :u", id, userId);
	}

	/**
	 * Khách hủy yêu cầu còn NEW (đổi trạng thái, giữ dòng và ảnh).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param userId mã khách
	 * @return yêu cầu đã hủy
	 */
	@Override
	public WarrantyClaim cancelMine(Long id, Long userId) {
		WarrantyClaim c = findMine(id, userId);
		if (c == null) {
			throw new BusinessException("error.warranty.notFound");
		}
		c = lock(id);
		if (!WarrantyClaim.NEW.equals(c.getStatus())) {
			throw new BusinessException("error.warranty.notNew");
		}
		c.setStatus(WarrantyClaim.CANCELLED);
		return c;
	}

	// ===================== QUẢN TRỊ: ĐỌC =====================

	/**
	 * Tìm cho trang quản trị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param keyword mã, mã đơn, sản phẩm, khách; có thể null
	 * @param status trạng thái, null = tất cả
	 * @param type loại yêu cầu, null = tất cả
	 * @param technicianId kỹ thuật viên, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public PageResult<WarrantyClaim> search(String keyword, String status,
			String type, Long technicianId, int page, int size) {
		Map<String, Object> params = new HashMap<>();
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		String kw = TextUtil.trimToNull(keyword);
		if (kw != null) {
			where.append(" AND (LOWER(x.code) LIKE :kw ESCAPE '\\'")
					.append(" OR LOWER(o.code) LIKE :kw ESCAPE '\\'")
					.append(" OR LOWER(i.productName) LIKE :kw ESCAPE '\\'")
					.append(" OR LOWER(u.username) LIKE :kw ESCAPE '\\'")
					.append(" OR LOWER(u.fullName) LIKE :kw ESCAPE '\\'")
					.append(" OR u.phone LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (CatalogUtil.isOneOf(STATUSES, status)) {
			where.append(" AND x.status = :status");
			params.put("status", status);
		}
		if (CatalogUtil.isOneOf(TYPES, type)) {
			where.append(" AND x.type = :type");
			params.put("type", type);
		}
		if (technicianId != null) {
			where.append(" AND x.technician.id = :tech");
			params.put("tech", technicianId);
		}
		String order = WarrantyClaim.ASSIGNED.equals(status)
				? " ORDER BY x.scheduledAt ASC, x.id ASC"
				: " ORDER BY x.createdAt DESC, x.id DESC";
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(x)" + FROM.formatted("", "", "")
						+ where, Long.class),
				em.createQuery("SELECT x" + FROM.formatted("FETCH", "FETCH",
						"FETCH") + " LEFT JOIN FETCH x.technician" + where
						+ order, WarrantyClaim.class),
				params, page, size);
	}

	/**
	 * Số yêu cầu theo trạng thái (khóa ALL là tổng).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return trạng thái -> số lượng
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public Map<String, Long> countByStatus() {
		return ShopUtil.countByStatus(em, "WarrantyClaim");
	}

	/**
	 * Chi tiết yêu cầu cho quản trị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @return yêu cầu, hoặc null
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public WarrantyClaim findById(Long id) {
		return one(FETCH_MINE.replace(" LEFT JOIN FETCH x.technician",
				" JOIN FETCH x.user LEFT JOIN FETCH x.technician"), id, null);
	}

	// ===================== QUẢN TRỊ: GHI =====================

	/**
	 * Phân công kỹ thuật viên + giờ hẹn (NEW) hoặc đổi lịch (ASSIGNED).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param technicianId mã kỹ thuật viên
	 * @param date ngày hẹn yyyy-MM-dd
	 * @param time giờ hẹn HH:mm
	 * @param fee phí dự kiến (chỉ khi có tính phí), có thể trống
	 * @return yêu cầu đã phân công
	 */
	@Override
	public WarrantyClaim assign(Long id, Long technicianId, String date,
			String time, String fee) {
		WarrantyClaim c = lock(id);
		if (!WarrantyClaim.NEW.equals(c.getStatus())
				&& !WarrantyClaim.ASSIGNED.equals(c.getStatus())) {
			throw new BusinessException("error.warranty.notAssignable");
		}
		Map<String, String> errors = new LinkedHashMap<>();
		User tech = technicianId == null ? null
				: em.find(User.class, technicianId);
		if (tech == null || tech.getStatus() != UserStatus.ACTIVE
				|| (tech.getRole() != Role.STAFF
				&& tech.getRole() != Role.ADMIN)) {
			errors.put("technicianId", "error.warranty.techInvalid");
		}
		LocalDateTime when = when(date, time);
		if (when == null) {
			errors.put("time", "error.warranty.timeRequired");
		} else if (when.isBefore(LocalDateTime.now())) {
			errors.put("time", "error.warranty.timePast");
		} else if (when.toLocalDate().isAfter(
				LocalDate.now().plusDays(MAX_DAYS_AHEAD))) {
			errors.put("time", "error.warranty.timeTooFar");
		}
		BigDecimal estimate = null;
		if (c.getPaid() && !TextUtil.isBlank(fee)) {
			estimate = CatalogUtil.parseMoney(fee);
			if (estimate == null) {
				errors.put("fee", "error.warranty.fee");
			}
		}
		if (errors.isEmpty() && StaffSchedule.isBusy(em, technicianId, when,
				StaffSchedule.WARRANTY, id)) {
			errors.put("technicianId", "error.warranty.techBusy");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		c.setTechnician(tech);
		c.setScheduledAt(when);
		c.setStatus(WarrantyClaim.ASSIGNED);
		if (!c.getPaid()) {
			c.setFee(BigDecimal.ZERO);
		} else if (estimate != null) {
			c.setFee(estimate);
		}
		em.flush();
		return c;
	}

	/**
	 * Bắt đầu xử lý (ASSIGNED, từ giờ hẹn).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @return yêu cầu đang xử lý
	 */
	@Override
	public WarrantyClaim start(Long id) {
		WarrantyClaim c = lock(id);
		if (!WarrantyClaim.ASSIGNED.equals(c.getStatus())) {
			throw new BusinessException("error.warranty.notAssigned");
		}
		if (!c.isStarted()) {
			throw new BusinessException("error.warranty.notYet");
		}
		c.setStatus(WarrantyClaim.IN_PROGRESS);
		return c;
	}

	/**
	 * Hoàn tất (IN_PROGRESS, từ giờ hẹn).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param resultNote kết quả, có thể trống
	 * @param fee phí chốt (bắt buộc khi có tính phí)
	 * @return yêu cầu đã hoàn tất
	 */
	@Override
	public WarrantyClaim complete(Long id, String resultNote, String fee) {
		WarrantyClaim c = lock(id);
		if (!WarrantyClaim.IN_PROGRESS.equals(c.getStatus())) {
			throw new BusinessException("error.warranty.notInProgress");
		}
		if (!c.isStarted()) {
			throw new BusinessException("error.warranty.notYet");
		}
		String note = TextUtil.trimToNull(resultNote);
		Map<String, String> errors = new LinkedHashMap<>();
		if (CatalogUtil.tooLong(note, MAX_NOTE)) {
			errors.put("resultNote", "error.warranty.noteTooLong");
		}
		BigDecimal money = c.getPaid() ? CatalogUtil.parseMoney(fee)
				: BigDecimal.ZERO;
		if (money == null) {
			errors.put("fee", "error.warranty.feeRequired");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		c.setResultNote(note);
		c.setFee(money);
		c.setCompletedAt(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
		c.setStatus(WarrantyClaim.DONE);
		return c;
	}

	/**
	 * Từ chối kèm lý do (NEW, ASSIGNED, IN_PROGRESS).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param resultNote lý do, bắt buộc
	 * @return yêu cầu đã từ chối
	 */
	@Override
	public WarrantyClaim reject(Long id, String resultNote) {
		WarrantyClaim c = lock(id);
		if (!c.isOpen()) {
			throw new BusinessException("error.warranty.closed");
		}
		String note = TextUtil.trimToNull(resultNote);
		if (note == null) {
			throw BusinessException.field("resultNote",
					"error.warranty.reasonRequired");
		}
		if (CatalogUtil.tooLong(note, MAX_NOTE)) {
			throw BusinessException.field("resultNote",
					"error.warranty.noteTooLong");
		}
		c.setResultNote(note);
		c.setFee(BigDecimal.ZERO);
		c.setStatus(WarrantyClaim.REJECTED);
		return c;
	}

	// ===================== HÀM PHỤ =====================

	private WarrantyClaim lock(Long id) {
		WarrantyClaim c = id == null ? null
				: em.find(WarrantyClaim.class, id,
				LockModeType.PESSIMISTIC_WRITE);
		if (c == null) {
			throw new BusinessException("error.warranty.notFound");
		}
		return c;
	}

	private WarrantyClaim one(String jpql, Long id, Long userId) {
		if (id == null) {
			return null;
		}
		var q = em.createQuery(jpql, WarrantyClaim.class)
				.setParameter("id", id);
		if (userId != null) {
			q.setParameter("u", userId);
		}
		List<WarrantyClaim> list = q.getResultList();
		return list.isEmpty() ? null : list.get(0);
	}

	private static LocalDate parseDate(String s) {
		try {
			return TextUtil.isBlank(s) ? null : LocalDate.parse(s.trim());
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	private static LocalDateTime when(String date, String time) {
		try {
			return LocalDateTime.of(LocalDate.parse(date.trim()),
					LocalTime.parse(time.trim()));
		} catch (DateTimeParseException | NullPointerException e) {
			return null;
		}
	}
}
