//---------------------------- MAIN ----------------------------//
//  Filename		:	AppointmentService.java
//  Purpose			:	Nghiep vu lich hen showroom / khao sat tai nha
//						(F11, UC11, UC21)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.AppointmentFilter;
import com.furniture.dto.AppointmentForm;
import com.furniture.dto.PageResult;
import com.furniture.dto.SessionUser;
import com.furniture.entity.Appointment;
import com.furniture.entity.QuoteRequest;
import com.furniture.entity.Role;
import com.furniture.entity.Showroom;
import com.furniture.entity.User;
import com.furniture.entity.UserStatus;
import com.furniture.exception.BusinessException;
import com.furniture.util.PhoneUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;


/**
 * Nghiệp vụ lịch hẹn (Nhóm 1, F11).
 *
 * Vòng đời: PENDING (khách vừa đặt) -> CONFIRMED (nhân viên xác nhận,
 * gán người phụ trách) -> COMPLETED. PENDING / CONFIRMED có thể chuyển
 * CANCELLED, bắt buộc có lý do.
 *
 * Quy tắc khi đặt (UC11):
 *  - SHOWROOM: phải chọn showroom đang ACTIVE, giờ hẹn nằm trong giờ
 *    mở cửa; mỗi showroom tối đa MAX_PER_SLOT lịch trong 1 khung 1 giờ
 *    (VD 9:00 đến trước 10:00).
 *  - HOME_VISIT: phải có địa chỉ khảo sát.
 *  - Giờ hẹn phải ở tương lai, không quá MAX_DAYS_AHEAD ngày.
 *  - Mã lịch: AP + yyyyMMdd (ngày đặt) + "-" + số thứ tự 4 chữ số
 *    trong ngày, VD AP20261202-0007.
 *
 * Chống IDOR: khách chỉ xem / hủy lịch có user_id = id trong SESSION.
 * @author Nhom 6
 */
@Stateless
public class AppointmentService implements AppointmentServiceLocal {

	private static final int MAX_NAME = 100;
	private static final int MAX_ADDRESS = 500;
	private static final int MAX_NOTE = 1000;
	private static final int MAX_REASON = 500;
	private static final int MAX_SEQ = 9999;
	/** Khoảng cách tối thiểu giữa 2 lịch CONFIRMED của 1 nhân viên. */
	private static final long STAFF_GAP_MINUTES = 60;
	private static final Set<String> SPACE_GROUPS =
			Set.of("HOME", "OFFICE", "RESTAURANT");
	private static final Set<String> STATUSES = Set.of(
			Appointment.PENDING, Appointment.CONFIRMED,
			Appointment.COMPLETED, Appointment.CANCELLED);
	private static final DateTimeFormatter CODE_DATE =
			DateTimeFormatter.ofPattern("yyyyMMdd");
	private static final String FETCH = "SELECT a FROM Appointment a"
			+ " LEFT JOIN FETCH a.showroom LEFT JOIN FETCH a.staff"
			+ " LEFT JOIN FETCH a.user";

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	@EJB
	private QuoteServiceLocal quoteService;

	// ===================== KHÁCH ĐẶT LỊCH =====================

	/**
	 * Đặt lịch hẹn mới (UC11).
	 * @author Nhom 6
	 * @param form dữ liệu form
	 * @param userIdOrNull mã khách từ SESSION, null nếu khách vãng lai
	 * @return lịch hẹn vừa tạo
	 */
	@Override
	public Appointment book(AppointmentForm form, Long userIdOrNull) {
		if (form == null) {
			throw new BusinessException("error.validation");
		}
		form.normalize();
		Map<String, String> errors = new LinkedHashMap<>();

		String type = form.getType();
		boolean atShowroom = Appointment.TYPE_SHOWROOM.equals(type);
		boolean homeVisit = Appointment.TYPE_HOME_VISIT.equals(type);
		if (!atShowroom && !homeVisit) {
			errors.put("type", "error.appt.type");
		}

		Showroom showroom = null;
		if (atShowroom) {
			showroom = form.getShowroomId() == null ? null
					: em.find(Showroom.class, form.getShowroomId());
			if (showroom == null || !showroom.isActive()) {
				errors.put("showroomId", "error.appt.showroom");
				showroom = null;
			}
		}
		if (homeVisit) {
			if (form.getVisitAddress() == null) {
				errors.put("visitAddress", "error.appt.addressRequired");
			} else if (form.getVisitAddress().length() > MAX_ADDRESS) {
				errors.put("visitAddress", "error.appt.addressTooLong");
			}
		}

		checkContact(form, errors);

		if (form.getSpaceGroup() != null
				&& !SPACE_GROUPS.contains(form.getSpaceGroup())) {
			errors.put("spaceGroup", "error.validation");
		}
		if (form.getNote() != null && form.getNote().length() > MAX_NOTE) {
			errors.put("note", "error.appt.noteTooLong");
		}

		LocalDateTime when = checkSchedule(form.getDate(), form.getTime(),
				showroom, null, errors);

		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		Appointment a = new Appointment();
		a.setCode(nextCode());
		a.setType(type);
		if (userIdOrNull != null) {
			a.setUser(em.getReference(User.class, userIdOrNull));
		}
		if (atShowroom) {
			a.setShowroom(showroom);
		} else {
			a.setVisitAddress(form.getVisitAddress());
		}
		a.setContactName(form.getContactName());
		a.setPhone(form.getPhone());
		a.setSpaceGroup(form.getSpaceGroup());
		a.setScheduledAt(when);
		a.setNote(form.getNote());
		a.setStatus(Appointment.PENDING);
		em.persist(a);
		em.flush();
		return a;
	}

	// ===================== NHÂN VIÊN XỬ LÝ =====================

	/**
	 * Xác nhận lịch và gán nhân viên (UC21).
	 * @author Nhom 6
	 * @param id mã lịch hẹn
	 * @param staffId mã nhân viên phụ trách
	 * @return lịch hẹn sau khi xác nhận
	 */
	@Override
	public Appointment confirm(Long id, Long staffId) {
		Appointment a = require(id);
		if (!Appointment.PENDING.equals(a.getStatus())) {
			throw new BusinessException("error.appt.notPending");
		}
		User staff = staffId == null ? null : em.find(User.class, staffId);
		if (staff == null || staff.getStatus() != UserStatus.ACTIVE
				|| (staff.getRole() != Role.STAFF
						&& staff.getRole() != Role.ADMIN)) {
			throw BusinessException.field("staffId",
					"error.appt.staffInvalid");
		}
		if (staffBusy(staffId, a.getScheduledAt(), a.getId())) {
			throw BusinessException.field("staffId", "error.appt.staffBusy");
		}
		a.setStaff(staff);
		a.setStatus(Appointment.CONFIRMED);
		em.flush();
		return a;
	}

	/**
	 * Hoàn tất lịch đã xác nhận. Chỉ hoàn tất được khi đã tới giờ hẹn.
	 * @author Nhom 6
	 * @param id mã lịch hẹn
	 * @return lịch hẹn sau khi hoàn tất
	 */
	@Override
	public Appointment complete(Long id) {
		Appointment a = require(id);
		if (!Appointment.CONFIRMED.equals(a.getStatus())) {
			throw new BusinessException("error.appt.notConfirmed");
		}
		// Chỉ hoàn tất khi đã tới giờ hẹn (buổi hẹn phải diễn ra rồi)
		if (!a.isStarted()) {
			throw new BusinessException("error.appt.notStarted");
		}
		a.setStatus(Appointment.COMPLETED);
		return a;
	}

	/**
	 * Hủy lịch hẹn kèm lý do.
	 * @author Nhom 6
	 * @param id mã lịch hẹn
	 * @param reason lý do hủy
	 * @param actor người đang thao tác (từ SESSION)
	 * @return lịch hẹn sau khi hủy
	 */
	@Override
	public Appointment cancel(Long id, String reason, SessionUser actor) {
		Appointment a = loadFor(id, actor);
		if (!a.isCancellable()) {
			throw new BusinessException("error.appt.notCancellable");
		}
		String r = TextUtil.trimToNull(reason);
		if (r == null) {
			throw BusinessException.field("reason",
					"error.appt.reasonRequired");
		}
		if (r.length() > MAX_REASON) {
			throw BusinessException.field("reason",
					"error.appt.reasonTooLong");
		}
		a.setCancelReason(r);
		a.setStatus(Appointment.CANCELLED);
		return a;
	}

	/**
	 * Đổi giờ hẹn (bảng phân công F11: xác nhận / đổi giờ / hủy).
	 * @author Pham Nhut Gia Huy
	 * @param id mã lịch hẹn
	 * @param date ngày mới "yyyy-MM-dd"
	 * @param time giờ mới "HH:mm"
	 * @param actor người đang thao tác (từ SESSION)
	 * @return lịch hẹn sau khi đổi giờ
	 */
	@Override
	public Appointment reschedule(Long id, String date, String time,
			SessionUser actor) {
		Appointment a = loadFor(id, actor);
		if (!actor.isCanAccessAdmin()
				&& !Appointment.PENDING.equals(a.getStatus())) {
			throw new BusinessException("error.appt.customerReschedule");
		}
		if (!a.isCancellable()) {
			throw new BusinessException("error.appt.notReschedulable");
		}

		Map<String, String> errors = new LinkedHashMap<>();
		Showroom showroom = a.isHomeVisit() ? null : a.getShowroom();
		LocalDateTime when = checkSchedule(date, time, showroom, a.getId(),
				errors);
		if (when != null && when.equals(a.getScheduledAt())) {
			errors.put("time", "error.appt.sameTime");
		}
		if (when != null && errors.isEmpty()
				&& Appointment.CONFIRMED.equals(a.getStatus())
				&& a.getStaff() != null) {
			if (staffBusy(a.getStaff().getId(), when, a.getId())) {
				errors.put("time", "error.appt.staffBusyNewTime");
			}
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		a.setScheduledAt(when);
		em.flush();
		return a;
	}

	/**
	 * Lập yêu cầu báo giá từ lịch khảo sát tại nhà đã hoàn tất.
	 * @author Nhom 6
	 * @param id mã lịch hẹn
	 * @return yêu cầu báo giá do Nhóm 4 tạo
	 */
	@Override
	public QuoteRequest requestQuote(Long id) {
		Appointment a = require(id);
		if (!a.isHomeVisit()
				|| !Appointment.COMPLETED.equals(a.getStatus())) {
			throw new BusinessException("error.appt.quoteNotAllowed");
		}
		// TODO Nhóm 4 (F9): QuoteService.createFromAppointment hiện là
		// bản giả, ném error.notImplemented cho tới khi Nhóm 4 làm xong.
		return quoteService.createFromAppointment(a.getId());
	}

	// ===================== ĐỌC =====================

	/**
	 * Lịch hẹn của 1 khách, mới nhất trước.
	 * @author Nhom 6
	 * @param userId mã khách từ SESSION
	 * @return danh sách lịch hẹn
	 */
	@Override
	public List<Appointment> listMine(Long userId) {
		if (userId == null) {
			return List.of();
		}
		return em.createNamedQuery("Appointment.findByUser",
				Appointment.class)
				.setParameter("userId", userId)
				.getResultList();
	}

	/**
	 * Lấy 1 lịch kèm showroom, nhân viên, khách.
	 * @author Nhom 6
	 * @param id mã lịch hẹn
	 * @return lịch hẹn, hoặc null
	 */
	@Override
	public Appointment findById(Long id) {
		if (id == null) {
			return null;
		}
		List<Appointment> found = em.createQuery(FETCH + " WHERE a.id = :id",
				Appointment.class)
				.setParameter("id", id)
				.getResultList();
		return found.isEmpty() ? null : found.get(0);
	}

	/**
	 * Tìm lịch hẹn theo bộ lọc, có phân trang. Giờ hẹn muộn nhất
	 * lên trước.
	 * @author Nhom 6
	 * @param filter bộ lọc
	 * @param page trang cần xem
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Appointment> search(AppointmentFilter filter,
			int page, int size) {
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		Map<String, Object> params = new HashMap<>();
		AppointmentFilter f = filter == null ? new AppointmentFilter()
				: filter;

		String kw = TextUtil.trimToNull(f.getKeyword());
		if (kw != null) {
			where.append(" AND (LOWER(a.code) LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(a.contactName) LIKE :kw ESCAPE '\\'"
					+ " OR a.phone LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (f.getStatus() != null && STATUSES.contains(f.getStatus())) {
			where.append(" AND a.status = :status");
			params.put("status", f.getStatus());
		}
		if (Appointment.TYPE_SHOWROOM.equals(f.getType())
				|| Appointment.TYPE_HOME_VISIT.equals(f.getType())) {
			where.append(" AND a.type = :type");
			params.put("type", f.getType());
		}
		// So sánh thẳng với entity (cột khóa ngoại) thay vì đi đường dẫn
		// a.showroom.id: EclipseLink sinh SQL lỗi khi 1 quan hệ vừa
		// JOIN FETCH vừa bị đi đường dẫn trong WHERE kèm phân trang.
		if (f.getShowroomId() != null) {
			where.append(" AND a.showroom = :showroom");
			params.put("showroom",
					em.getReference(Showroom.class, f.getShowroomId()));
		}
		if (f.getStaffId() != null) {
			where.append(" AND a.staff = :staff");
			params.put("staff", em.getReference(User.class, f.getStaffId()));
		}
		if (f.getFrom() != null) {
			where.append(" AND a.scheduledAt >= :from");
			params.put("from", f.getFrom().atStartOfDay());
		}
		if (f.getTo() != null) {
			where.append(" AND a.scheduledAt < :to");
			params.put("to", f.getTo().plusDays(1).atStartOfDay());
		}

		return PageResult.fetch(
				em.createQuery("SELECT COUNT(a) FROM Appointment a" + where,
						Long.class),
				em.createQuery(FETCH + where
						+ " ORDER BY a.scheduledAt DESC, a.id DESC",
						Appointment.class),
				params, page, size);
	}

	/**
	 * Đếm lịch theo trạng thái.
	 * @author Nhom 6
	 * @param status trạng thái
	 * @return số lịch
	 */
	@Override
	public long countByStatus(String status) {
		return em.createNamedQuery("Appointment.countByStatus", Long.class)
				.setParameter("status", status)
				.getSingleResult();
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Kiểm tra họ tên, số điện thoại, email (email không bắt buộc).
	 * @author Nhom 6
	 * @param form dữ liệu form
	 * @param errors nơi ghi lỗi theo ô
	 */
	private static void checkContact(AppointmentForm form,
			Map<String, String> errors) {
		if (form.getContactName() == null) {
			errors.put("contactName", "error.fullName.required");
		} else if (form.getContactName().length() > MAX_NAME) {
			errors.put("contactName", "error.fullName.tooLong");
		}
		if (form.getPhone() == null) {
			errors.put("phone", "error.phone.required");
		} else if (!PhoneUtil.isValid(form.getPhone())) {
			errors.put("phone", "error.phone.format");
		}
		if (form.getEmail() != null && !TextUtil.isEmail(form.getEmail())) {
			errors.put("email", "error.email.format");
		}
	}

	/**
	 * Đọc ngày giờ hẹn và kiểm tra: ở tương lai, không quá xa, trong
	 * giờ mở cửa và showroom chưa kín khung giờ đó.
	 * Dùng chung cho đặt lịch mới và đổi giờ.
	 * @author Nhom 6
	 * @param dateText ngày "yyyy-MM-dd"
	 * @param timeText giờ "HH:mm"
	 * @param showroom showroom đã chọn (null nếu khảo sát tại nhà)
	 * @param excludeId lịch được bỏ qua khi đếm khung giờ (lịch đang
	 *        đổi giờ), null khi đặt mới
	 * @param errors nơi ghi lỗi theo ô
	 * @return thời điểm hẹn, hoặc null nếu có lỗi
	 */
	private LocalDateTime checkSchedule(String dateText, String timeText,
			Showroom showroom, Long excludeId, Map<String, String> errors) {
		LocalDate date = parse(dateText, LocalDate::parse);
		LocalTime time = parse(timeText, LocalTime::parse);
		if (date == null) {
			errors.put("date", "error.appt.date");
		}
		if (time == null) {
			errors.put("time", "error.appt.time");
		}
		if (date == null || time == null) {
			return null;
		}

		LocalDateTime when = date.atTime(time)
				.truncatedTo(ChronoUnit.MINUTES);
		LocalDateTime now = LocalDateTime.now();
		if (!when.isAfter(now)) {
			errors.put("time", "error.appt.past");
			return null;
		}
		if (date.isAfter(now.toLocalDate().plusDays(MAX_DAYS_AHEAD))) {
			errors.put("date", "error.appt.tooFar");
			return null;
		}
		if (showroom == null) {
			return when;
		}
		if (!showroom.isOpenAt(when.toLocalTime())) {
			errors.put("time", "error.appt.closed");
			return null;
		}
		LocalDateTime slot = when.truncatedTo(ChronoUnit.HOURS);
		// id thật luôn >= 1 nên 0 nghĩa là "không bỏ qua lịch nào"
		long taken = em.createNamedQuery("Appointment.countInSlot",
				Long.class)
				.setParameter("showroomId", showroom.getId())
				.setParameter("from", slot)
				.setParameter("to", slot.plusHours(1))
				.setParameter("excludeId",
						excludeId == null ? 0L : excludeId)
				.getSingleResult();
		if (taken >= MAX_PER_SLOT) {
			errors.put("time", "error.appt.slotFull");
			return null;
		}
		return when;
	}

	/**
	 * Sinh mã lịch tiếp theo trong ngày: AP + yyyyMMdd + "-" + 4 số.
	 * Hai người đặt cùng lúc có thể ra trùng mã; khi đó UNIQUE
	 * uq_appt_code chặn lại và người sau chỉ cần bấm đặt lại.
	 * @author Nhom 6
	 * @return mã lịch mới
	 */
	private String nextCode() {
		String prefix = "AP" + LocalDate.now().format(CODE_DATE) + "-";
		String max = em.createNamedQuery("Appointment.maxCodeLike",
				String.class)
				.setParameter("prefix", prefix + "%")
				.getSingleResult();
		int seq = 1;
		if (max != null && max.length() > prefix.length()) {
			try {
				seq = Integer.parseInt(max.substring(prefix.length())) + 1;
			} catch (NumberFormatException e) {
				seq = 1;
			}
		}
		if (seq > MAX_SEQ) {
			throw new BusinessException("error.appt.dayFull");
		}
		return prefix + String.format("%04d", seq);
	}

	/**
	 * Lấy lịch hẹn kèm showroom, không có thì báo lỗi.
	 * @author Nhom 6
	 * @param id mã lịch hẹn
	 * @return lịch hẹn
	 */
	private Appointment require(Long id) {
		Appointment a = findById(id);
		if (a == null) {
			throw new BusinessException("error.appt.notFound");
		}
		return a;
	}

	/**
	 * Lấy lịch theo vai trò: admin / nhân viên lấy theo id; khách chỉ
	 * lấy được lịch của chính mình (lọc id + user_id trong câu truy vấn,
	 * chống IDOR).
	 * @author Pham Nhut Gia Huy
	 * @param id mã lịch hẹn
	 * @param actor người đang thao tác (từ SESSION)
	 * @return lịch hẹn
	 */
	private Appointment loadFor(Long id, SessionUser actor) {
		if (actor == null || id == null) {
			throw new BusinessException("error.appt.notFound");
		}
		if (actor.isCanAccessAdmin()) {
			return require(id);
		}
		List<Appointment> found = em.createNamedQuery(
				"Appointment.findOwned", Appointment.class)
				.setParameter("id", id)
				.setParameter("userId", actor.getId())
				.getResultList();
		if (found.isEmpty()) {
			throw new BusinessException("error.appt.notFound");
		}
		return found.get(0);
	}

	/**
	 * Nhân viên đã có lịch khác trong khoảng ±STAFF_GAP_MINUTES quanh
	 * thời điểm này chưa.
	 * @author Pham Nhut Gia Huy
	 * @param staffId mã nhân viên
	 * @param when thời điểm hẹn
	 * @param excludeId lịch được bỏ qua (chính lịch đang xử lý)
	 * @return true nếu nhân viên đang bận
	 */
	private boolean staffBusy(Long staffId, LocalDateTime when,
			Long excludeId) {
		return em.createNamedQuery("Appointment.countStaffBusy", Long.class)
				.setParameter("staffId", staffId)
				.setParameter("from", when.minusMinutes(STAFF_GAP_MINUTES))
				.setParameter("to", when.plusMinutes(STAFF_GAP_MINUTES))
				.setParameter("excludeId", excludeId)
				.getSingleResult() > 0;
	}

	/**
	 * Đọc ngày / giờ từ chuỗi; rỗng hoặc sai định dạng trả về null.
	 * @author Pham Nhut Gia Huy
	 * @param text chuỗi người dùng nhập
	 * @param parser LocalDate::parse hoặc LocalTime::parse
	 * @return giá trị đọc được, hoặc null
	 */
	private static <T> T parse(String text, Function<String, T> parser) {
		String t = TextUtil.trimToNull(text);
		try {
			return t == null ? null : parser.apply(t);
		} catch (DateTimeParseException e) {
			return null;
		}
	}
}
