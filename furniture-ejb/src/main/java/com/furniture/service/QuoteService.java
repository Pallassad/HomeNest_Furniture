//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteService.java
//  Purpose			:	Nghiep vu bao gia doanh nghiep B2B (Nhom 4)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	13/12/2026
//  Content			:	Viet nghiep vu F9: gui yeu cau, soan dong, gui bao
//						gia, tra loi, het han, chuyen thanh don
//  ChangedSign		:	@vy

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.QuoteDelivery;
import com.furniture.dto.QuoteForm;
import com.furniture.dto.QuoteLine;
import com.furniture.dto.SessionUser;
import com.furniture.entity.Appointment;
import com.furniture.entity.Order;
import com.furniture.entity.ProductVariant;
import com.furniture.entity.QuoteItem;
import com.furniture.entity.QuoteRequest;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.PhoneUtil;
import com.furniture.util.ShopUtil;
import com.furniture.util.TextUtil;
import com.furniture.util.VnAdmin;

import jakarta.ejb.EJB;
import jakarta.ejb.Schedule;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static com.furniture.util.TextUtil.isBlank;


/**
 * Nghiệp vụ báo giá doanh nghiệp B2B (Nhóm 4, F9).
 *
 * Vòng đời: NEW -> QUOTED -> ACCEPTED -> CONVERTED; QUOTED -> REJECTED
 * hoặc EXPIRED (quá hạn); REJECTED / EXPIRED / QUOTED về NEW khi báo
 * giá lại. Hàm ghi khóa dòng PESSIMISTIC_WRITE vì bảng không có cột
 * version. Hàm đọc chạy SUPPORTS để lỗi nghiệp vụ không làm hỏng
 * transaction của trang.
 * @author Nguyen Ngoc Tuong Vy
 */
@Stateless
public class QuoteService implements QuoteServiceLocal {

	private static final Set<String> GROUPS =
			Set.of("HOME", "OFFICE", "RESTAURANT");
	private static final Set<String> STATUSES =
			Set.copyOf(QuoteRequest.STATUSES);
	private static final BigDecimal MAX_AREA = new BigDecimal("100000");
	private static final int MAX_QTY = 9999;
	private static final int MAX_NAME = 100;
	private static final int MAX_COMPANY = 200;
	private static final int MAX_REQUIREMENT = 4000;
	private static final int MAX_ADDRESS = 400;
	private static final String FETCH = "SELECT DISTINCT x FROM QuoteRequest x"
			+ " LEFT JOIN FETCH x.items i LEFT JOIN FETCH i.variant v"
			+ " LEFT JOIN FETCH v.product LEFT JOIN FETCH x.staff"
			+ " LEFT JOIN FETCH x.order LEFT JOIN FETCH x.appointment"
			+ " WHERE ";

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	@EJB
	private ProductCatalogLocal productCatalog;

	@EJB
	private OrderServiceLocal orderService;

	@EJB
	private UserServiceLocal userService;

	// ===================== KHÁCH =====================

	/**
	 * Lưu yêu cầu báo giá mới (NEW).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param form dữ liệu form
	 * @param userIdOrNull mã khách đăng nhập, null nếu vãng lai
	 * @return yêu cầu vừa lưu
	 */
	@Override
	public QuoteRequest submit(QuoteForm form, Long userIdOrNull) {
		QuoteRequest q = new QuoteRequest();

		apply(q, form);
		q.setCode(ShopUtil.nextCode(em, "QuoteRequest", "QR"));
		q.setStatus(QuoteRequest.NEW);
		if (userIdOrNull != null) {
			q.setUser(em.getReference(User.class, userIdOrNull));
		}
		em.persist(q);
		em.flush();
		return q;
	}

	/**
	 * Báo giá của khách, mới nhất trước.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách (từ session)
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public PageResult<QuoteRequest> listMine(Long userId, int page,
			int size) {
		Map<String, Object> params = new HashMap<>();

		params.put("u", userId);
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(x) FROM QuoteRequest x"
						+ " WHERE x.user.id = :u", Long.class),
				em.createQuery("SELECT x FROM QuoteRequest x"
						+ " WHERE x.user.id = :u ORDER BY x.createdAt DESC,"
						+ " x.id DESC", QuoteRequest.class),
				params, page, size);
	}

	/**
	 * Chi tiết báo giá của khách.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param userId mã khách (từ session)
	 * @return yêu cầu, hoặc null nếu không phải của khách
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public QuoteRequest findMine(Long id, Long userId) {
		return id == null || userId == null ? null
				: fetch("x.id = :id AND x.user.id = :u",
				Map.of("id", id, "u", userId));
	}

	/**
	 * Xem báo giá bằng link có token.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param code mã yêu cầu
	 * @param token token thô trong link
	 * @return yêu cầu, hoặc null nếu mã / token sai
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public QuoteRequest findByToken(String code, String token) {
		if (isBlank(code)) {
			return null;
		}
		QuoteRequest q = fetch("x.code = :code", Map.of("code", code));
		return tokenMatches(q, token) ? q : null;
	}

	/**
	 * Khách đăng nhập đồng ý / từ chối báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param userId mã khách (từ session)
	 * @param stamp dấu phiên bản lúc khách mở trang
	 * @param accept true = đồng ý, false = từ chối
	 * @param reason lý do từ chối (không bắt buộc)
	 * @return yêu cầu sau khi trả lời
	 */
	@Override
	public QuoteRequest respondMine(Long id, Long userId, long stamp,
			boolean accept, String reason) {
		QuoteRequest q = findMine(id, userId);

		if (q == null) {
			throw new BusinessException("error.quote.notFound");
		}
		return respond(q.getId(), stamp, accept, reason);
	}

	/**
	 * Khách vãng lai đồng ý / từ chối bằng link token.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param code mã yêu cầu
	 * @param token token thô trong link
	 * @param stamp dấu phiên bản lúc khách mở trang
	 * @param accept true = đồng ý, false = từ chối
	 * @param reason lý do từ chối (không bắt buộc)
	 * @return yêu cầu sau khi trả lời
	 */
	@Override
	public QuoteRequest respondByToken(String code, String token,
			long stamp, boolean accept, String reason) {
		QuoteRequest q = findByToken(code, token);

		if (q == null) {
			throw new BusinessException("error.quote.notFound");
		}
		return respond(q.getId(), stamp, accept, reason);
	}

	// ===================== QUẢN TRỊ: ĐỌC =====================

	/**
	 * Tìm cho trang quản trị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param keyword mã, công ty, liên hệ, email, SĐT; có thể null
	 * @param status trạng thái, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public PageResult<QuoteRequest> search(String keyword, String status,
			int page, int size) {
		Map<String, Object> params = new HashMap<>();
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		String kw = TextUtil.trimToNull(keyword);

		if (kw != null) {
			where.append(" AND (LOWER(x.code) LIKE :kw ESCAPE '\\'")
					.append(" OR LOWER(x.companyName) LIKE :kw ESCAPE '\\'")
					.append(" OR LOWER(x.contactName) LIKE :kw ESCAPE '\\'")
					.append(" OR LOWER(x.email) LIKE :kw ESCAPE '\\'")
					.append(" OR x.phone LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (CatalogUtil.isOneOf(STATUSES, status)) {
			where.append(" AND x.status = :status");
			params.put("status", status);
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(x) FROM QuoteRequest x" + where,
						Long.class),
				em.createQuery("SELECT x FROM QuoteRequest x" + where
						+ " ORDER BY x.createdAt DESC, x.id DESC",
						QuoteRequest.class),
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
		return ShopUtil.countByStatus(em, "QuoteRequest");
	}

	/**
	 * Chi tiết cho quản trị, kèm dòng báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @return yêu cầu, hoặc null
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public QuoteRequest findDetail(Long id) {
		return id == null ? null : fetch("x.id = :id", Map.of("id", id));
	}

	/**
	 * Báo giá đã tạo từ 1 lịch hẹn.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param appointmentId mã lịch hẹn
	 * @return yêu cầu, hoặc null nếu chưa có
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public QuoteRequest findByAppointment(Long appointmentId) {
		List<QuoteRequest> list = em.createNamedQuery(
				"QuoteRequest.findByAppointment", QuoteRequest.class)
				.setParameter("appt", appointmentId).getResultList();

		return list.isEmpty() ? null : list.get(0);
	}

	// ===================== QUẢN TRỊ: GHI =====================

	/**
	 * Lập yêu cầu báo giá (status NEW) sau khảo sát tại nhà, điền sẵn
	 * từ lịch hẹn. Email để trống nếu khách vãng lai: nhân viên bổ sung
	 * trước khi gửi báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param appointmentId mã lịch khảo sát đã COMPLETED
	 * @return yêu cầu báo giá vừa tạo
	 */
	@Override
	public QuoteRequest createFromAppointment(Long appointmentId) {
		Appointment a = appointmentId == null ? null
				: em.find(Appointment.class, appointmentId,
				LockModeType.PESSIMISTIC_WRITE);
		QuoteRequest q = new QuoteRequest();
		String address;

		if (a == null || !a.isHomeVisit()
				|| !Appointment.COMPLETED.equals(a.getStatus())) {
			throw new BusinessException("error.appt.quoteNotAllowed");
		}
		if (findByAppointment(a.getId()) != null) {
			throw new BusinessException("error.quote.apptUsed");
		}
		address = a.getVisitAddress();
		q.setCode(ShopUtil.nextCode(em, "QuoteRequest", "QR"));
		q.setStatus(QuoteRequest.NEW);
		q.setAppointment(a);
		q.setUser(a.getUser());
		q.setCompanyName(a.getContactName());
		q.setContactName(a.getContactName());
		q.setPhone(a.getPhone());
		q.setEmail(a.getUser() == null ? null : a.getUser().getEmail());
		q.setSpaceGroup(CatalogUtil.isOneOf(GROUPS, a.getSpaceGroup())
				? a.getSpaceGroup() : "HOME");
		q.setRequirement(a.getNote() == null ? address : a.getNote());
		q.setReceiverName(a.getContactName());
		q.setReceiverPhone(a.getPhone());
		q.setShippingAddress(address == null ? null
				: address.substring(0, Math.min(address.length(),
				MAX_ADDRESS)));
		em.persist(q);
		try {
			em.flush();
		} catch (PersistenceException e) {
			// Bấm 2 lần cùng lúc: vướng ux_qr_appt.
			throw new BusinessException("error.quote.apptUsed");
		}
		return q;
	}

	/**
	 * Nhân viên sửa thông tin yêu cầu (chỉ khi NEW).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param form dữ liệu form
	 * @return yêu cầu đã sửa
	 */
	@Override
	public QuoteRequest update(Long id, QuoteForm form) {
		QuoteRequest q = lock(id, QuoteRequest.NEW);

		apply(q, form);
		em.flush();
		return q;
	}

	/**
	 * Thay toàn bộ dòng báo giá (chỉ khi NEW). Lỗi dòng thứ i (tính từ
	 * 0 trong danh sách gửi lên) ghi vào ô "line" + i.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param lines các dòng nhân viên nhập
	 */
	@Override
	public void saveLines(Long id, List<QuoteLine> lines) {
		QuoteRequest q = lock(id, QuoteRequest.NEW);
		Map<String, String> errors = new LinkedHashMap<>();
		List<QuoteItem> items = new ArrayList<>();
		Set<Long> seen = new HashSet<>();

		for (int i = 0; i < lines.size(); i++) {
			QuoteLine l = lines.get(i);
			if (l.getVariantId() == null && isBlank(l.getQty())
					&& isBlank(l.getUnitPrice())) {
				continue;
			}
			String err = lineError(l, seen, items, q);
			if (err != null) {
				errors.put("line" + i, err);
			}
		}
		if (items.size() + errors.size() > MAX_LINES) {
			errors.put("lines", "error.quote.tooManyLines");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		q.getItems().clear();
		em.flush();
		q.getItems().addAll(items);
		em.flush();
	}

	/**
	 * Gửi báo giá cho khách (NEW sang QUOTED).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param validUntil hạn báo giá dạng yyyy-MM-dd
	 * @param actor nhân viên đang thao tác (từ session)
	 * @return token thô để dựng link gửi khách (CSDL chỉ lưu SHA-256)
	 */
	@Override
	public String send(Long id, String validUntil, SessionUser actor) {
		QuoteRequest q = lock(id, QuoteRequest.NEW);
		LocalDate today = LocalDate.now();
		LocalDate until = parseDate(validUntil);
		BigDecimal retail = q.getRetailTotal();
		BigDecimal total = q.getItemsTotal();
		String token = TextUtil.randomToken(32);

		if (q.getEmail() == null) {
			throw new BusinessException("error.quote.emailMissing");
		}
		if (q.getItems().isEmpty()) {
			throw new BusinessException("error.quote.noLines");
		}
		if (until == null || !until.isAfter(today)
				|| until.isAfter(today.plusDays(MAX_VALID_DAYS))) {
			throw BusinessException.field("validUntil",
					"error.quote.validUntil");
		}
		if (!actor.isAdmin() && retail.subtract(total)
				.multiply(BigDecimal.valueOf(100)).compareTo(retail
				.multiply(BigDecimal.valueOf(DEEP_DISCOUNT_PERCENT))) > 0) {
			// CEILING 1 số lẻ: giảm thật > 20% thì không bao giờ hiện 20,0%
			throw new BusinessException("error.quote.needsAdmin",
					retail.subtract(total).multiply(BigDecimal.valueOf(100))
					.divide(retail, 1, RoundingMode.CEILING),
					DEEP_DISCOUNT_PERCENT);
		}
		q.setStaff(em.getReference(User.class, actor.getId()));
		q.setQuotedTotal(total);
		q.setValidUntil(until);
		q.setRejectReason(null);
		q.setAccessToken(TextUtil.sha256(token));
		q.setStatus(QuoteRequest.QUOTED);
		em.flush();
		return token;
	}

	/**
	 * Báo giá lại: về NEW, link cũ hết hiệu lực.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @return yêu cầu đã về NEW
	 */
	@Override
	public QuoteRequest reopen(Long id) {
		QuoteRequest q = lock(id, null);
		String s = q.getStatus();
		boolean quoted = QuoteRequest.QUOTED.equals(s)
				|| QuoteRequest.EXPIRED.equals(s)
				|| QuoteRequest.REJECTED.equals(s) && q.getStaff() != null;

		if (!quoted) {
			throw new BusinessException("error.quote.badStatus",
					q.getCode());
		}
		q.setStatus(QuoteRequest.NEW);
		q.setAccessToken(null);
		q.setRejectReason(null);
		em.flush();
		return q;
	}

	/**
	 * Từ chối yêu cầu NEW, bắt buộc lý do.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param reason lý do gửi cho khách
	 * @return yêu cầu đã từ chối
	 */
	@Override
	public QuoteRequest decline(Long id, String reason) {
		QuoteRequest q = lock(id, QuoteRequest.NEW);

		q.setRejectReason(reason(reason, true));
		q.setStatus(QuoteRequest.REJECTED);
		em.flush();
		return q;
	}

	/**
	 * Chuyển báo giá ACCEPTED thành đơn hàng trong 1 transaction:
	 * ghi địa chỉ giao vào báo giá, gắn tài khoản cho khách vãng lai,
	 * gọi OrderService.createFromQuote rồi ghi đơn + CONVERTED.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param delivery địa chỉ giao hàng nhân viên nhập
	 * @return yêu cầu đã CONVERTED (có đơn)
	 */
	@Override
	public QuoteRequest convert(Long id, QuoteDelivery delivery) {
		QuoteRequest q = lock(id, QuoteRequest.ACCEPTED);
		Map<String, String> errors = deliveryErrors(delivery);
		Order o;

		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		q.setReceiverName(delivery.getReceiverName());
		q.setReceiverPhone(PhoneUtil.normalize(delivery.getReceiverPhone()));
		q.setProvince(delivery.getProvince());
		q.setShippingAddress(delivery.getShippingAddress());
		if (q.getUser() == null) {
			q.setUser(userService.findOrCreateCustomer(q.getEmail(),
					q.getContactName(), q.getPhone()));
		}
		em.flush();
		o = orderService.createFromQuote(q.getId());
		q.setOrder(o);
		q.setStatus(QuoteRequest.CONVERTED);
		em.flush();
		return q;
	}

	/**
	 * Đổi báo giá QUOTED quá hạn sang EXPIRED, mỗi giờ vào phút 05.
	 * persistent = false: không cần bảng timer, không chạy bù khi khởi
	 * động. Đọc trang vẫn kiểm hạn (getDisplayStatus) nên không phụ
	 * thuộc timer.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	@Schedule(hour = "*", minute = "5", persistent = false)
	public void expireOverdue() {
		em.createQuery("UPDATE QuoteRequest q SET q.status = 'EXPIRED',"
				+ " q.updatedAt = :now WHERE q.status = 'QUOTED'"
				+ " AND q.validUntil < :today")
				.setParameter("now", LocalDateTime.now())
				.setParameter("today", LocalDate.now()).executeUpdate();
		// UPDATE hàng loạt không cập nhật cache của EclipseLink.
		em.getEntityManagerFactory().getCache().evict(QuoteRequest.class);
	}

	// ===================== HÀM PHỤ =====================

	/**
	 * Khóa dòng yêu cầu; có status thì kiểm đúng trạng thái đó.
	 */
	private QuoteRequest lock(Long id, String status) {
		QuoteRequest q = id == null ? null
				: em.find(QuoteRequest.class, id,
				LockModeType.PESSIMISTIC_WRITE);

		if (q == null) {
			throw new BusinessException("error.quote.notFound");
		}
		if (status != null && !status.equals(q.getStatus())) {
			throw new BusinessException("error.quote.badStatus",
					q.getCode());
		}
		return q;
	}

	/**
	 * Khách trả lời báo giá QUOTED còn hạn, dấu phiên bản phải khớp.
	 */
	private QuoteRequest respond(Long id, long stamp, boolean accept,
			String reason) {
		QuoteRequest q = lock(id, QuoteRequest.QUOTED);

		if (q.isOverdue()) {
			throw new BusinessException("error.quote.expired");
		}
		if (q.getStamp() != stamp) {
			throw new BusinessException("error.quote.changed");
		}
		q.setRejectReason(accept ? null : reason(reason, false));
		q.setStatus(accept ? QuoteRequest.ACCEPTED : QuoteRequest.REJECTED);
		em.flush();
		return q;
	}

	/**
	 * Đọc 1 yêu cầu kèm dòng, biến thể, nhân viên, đơn, lịch hẹn.
	 */
	private QuoteRequest fetch(String where, Map<String, Object> params) {
		var query = em.createQuery(FETCH + where, QuoteRequest.class);
		List<QuoteRequest> list;

		params.forEach(query::setParameter);
		list = query.getResultList();
		return list.isEmpty() ? null : list.get(0);
	}

	/**
	 * Token thô khớp SHA-256 đã lưu (so sánh thời gian cố định).
	 */
	private static boolean tokenMatches(QuoteRequest q, String token) {
		return q != null && q.getAccessToken() != null && !isBlank(token)
				&& MessageDigest.isEqual(
				TextUtil.sha256(token.trim()).getBytes(
				StandardCharsets.UTF_8), q.getAccessToken().getBytes(
				StandardCharsets.UTF_8));
	}

	/**
	 * Kiểm form và ghi vào yêu cầu; sai ô nào báo đúng ô đó.
	 */
	private static void apply(QuoteRequest q, QuoteForm f) {
		Map<String, String> errors = new LinkedHashMap<>();
		String phone;
		BigDecimal area = null;
		BigDecimal budget = null;

		f.normalize();
		phone = PhoneUtil.normalize(f.getPhone());
		if (f.getCompanyName() == null
				|| f.getCompanyName().length() > MAX_COMPANY) {
			errors.put("companyName", "error.quote.company");
		}
		if (f.getContactName() == null
				|| f.getContactName().length() > MAX_NAME) {
			errors.put("contactName", "error.quote.contact");
		}
		if (phone == null) {
			errors.put("phone", "error.phone.required");
		} else if (!PhoneUtil.isValid(phone)) {
			errors.put("phone", "error.phone.format");
		}
		if (f.getEmail() == null) {
			errors.put("email", "error.email.required");
		} else if (!TextUtil.isEmail(f.getEmail())) {
			errors.put("email", "error.email.format");
		}
		if (!CatalogUtil.isOneOf(GROUPS, f.getSpaceGroup())) {
			errors.put("spaceGroup", "error.quote.spaceGroup");
		}
		if (f.getArea() != null) {
			area = parseArea(f.getArea());
			if (area == null) {
				errors.put("area", "error.quote.area");
			}
		}
		if (f.getBudget() != null) {
			budget = CatalogUtil.parseMoney(f.getBudget());
			if (budget == null || budget.signum() <= 0) {
				errors.put("budget", "error.quote.budget");
			}
		}
		if (f.getRequirement() == null
				|| f.getRequirement().length() > MAX_REQUIREMENT) {
			errors.put("requirement", "error.quote.requirement");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		q.setCompanyName(f.getCompanyName());
		q.setContactName(f.getContactName());
		q.setPhone(phone);
		q.setEmail(f.getEmail().toLowerCase(Locale.ROOT));
		q.setSpaceGroup(f.getSpaceGroup());
		q.setAreaM2(area);
		q.setBudget(budget);
		q.setRequirement(f.getRequirement());
	}

	/**
	 * Diện tích 1 đến 100000 m2, làm tròn 1 số lẻ; sai thì null.
	 */
	private static BigDecimal parseArea(String s) {
		try {
			BigDecimal a = new BigDecimal(s.replace(',', '.'))
					.setScale(1, RoundingMode.HALF_UP);

			return a.compareTo(BigDecimal.ONE) < 0
					|| a.compareTo(MAX_AREA) > 0 ? null : a;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * Kiểm 1 dòng báo giá; hợp lệ thì thêm vào items và trả null, sai
	 * thì trả khóa lỗi.
	 */
	private String lineError(QuoteLine l, Set<Long> seen,
			List<QuoteItem> items, QuoteRequest q) {
		ProductVariant v = l.getVariantId() == null ? null
				: productCatalog.findVariant(l.getVariantId());
		Integer qty = CatalogUtil.parseInt(l.getQty());
		BigDecimal price = CatalogUtil.parseMoney(l.getUnitPrice());
		QuoteItem it = new QuoteItem();

		if (v == null || !v.isActive()) {
			return "error.quote.variant";
		}
		if (qty == null || qty < 1 || qty > MAX_QTY) {
			return "error.quote.qty";
		}
		if (price == null || price.signum() <= 0
				|| price.compareTo(v.getPrice()) > 0) {
			return "error.quote.price";
		}
		if (!seen.add(v.getId())) {
			return "error.quote.duplicate";
		}
		it.setQuote(q);
		it.setVariant(v);
		it.setQty(qty);
		it.setUnitPrice(price);
		items.add(it);
		return null;
	}

	/**
	 * Lỗi từng ô của địa chỉ giao hàng (rỗng nếu hợp lệ).
	 */
	private static Map<String, String> deliveryErrors(QuoteDelivery d) {
		Map<String, String> errors = new LinkedHashMap<>();
		String phone;

		d.normalize();
		phone = PhoneUtil.normalize(d.getReceiverPhone());
		if (d.getReceiverName() == null
				|| d.getReceiverName().length() > MAX_NAME) {
			errors.put("receiverName", "error.quote.receiver");
		}
		if (phone == null) {
			errors.put("receiverPhone", "error.phone.required");
		} else if (!PhoneUtil.isValid(phone)) {
			errors.put("receiverPhone", "error.phone.format");
		}
		if (!VnAdmin.isProvince(d.getProvince())) {
			errors.put("province", "error.quote.province");
		}
		if (d.getShippingAddress() == null
				|| d.getShippingAddress().length() > MAX_ADDRESS) {
			errors.put("shippingAddress", "error.quote.address");
		}
		return errors;
	}

	/**
	 * Lý do từ chối: cắt khoảng trắng, kiểm độ dài, ô "reason".
	 */
	private static String reason(String s, boolean required) {
		String r = TextUtil.trimToNull(s);

		if (r == null && required) {
			throw BusinessException.field("reason",
					"error.quote.reasonRequired");
		}
		if (CatalogUtil.tooLong(r, MAX_REASON)) {
			throw BusinessException.field("reason",
					"error.quote.reasonTooLong");
		}
		return r;
	}

	/**
	 * Đọc ngày yyyy-MM-dd; sai thì null.
	 */
	private static LocalDate parseDate(String s) {
		try {
			return isBlank(s) ? null : LocalDate.parse(s.trim());
		} catch (DateTimeParseException e) {
			return null;
		}
	}
}
