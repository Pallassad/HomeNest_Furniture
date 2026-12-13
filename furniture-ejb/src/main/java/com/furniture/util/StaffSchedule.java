//---------------------------- MAIN ----------------------------//
//  Filename		:	StaffSchedule.java
//  Purpose			:	Kiem tra nhan vien ban (lich hen, bao hanh, thu cu)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.util;

import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;


/**
 * Hàm dùng chung cho F11, F12, F13: một nhân viên không nhận 2 việc
 * quá gần giờ nhau, dù việc đó là lịch hẹn, bảo hành hay thu đồ cũ.
 * Lớp tĩnh nhận EntityManager của EJB gọi, nên không EJB nào phụ thuộc
 * EJB kia.
 * @author Nguyen Ngoc Tuong Vy
 */
public final class StaffSchedule {

	/** Lịch hẹn showroom / khảo sát (F11). */
	public static final String APPT = "APPT";
	/** Bảo hành / lắp đặt (F12). */
	public static final String WARRANTY = "WARRANTY";
	/** Thu đồ cũ (F13). */
	public static final String TRADE_IN = "TRADE_IN";
	/** Lịch hẹn chiếm ±60 phút. */
	public static final long APPT_GAP_MINUTES = 60;
	/** Thu đồ cũ chiếm ±90 phút. */
	public static final long TRADE_IN_GAP_MINUTES = 90;
	/** Bảo hành / lắp đặt chiếm ±120 phút. */
	public static final long WARRANTY_GAP_MINUTES = 120;

	private static final String TRADE_IN_COUNT =
			"SELECT COUNT(*) FROM trade_in_requests WHERE staff_id = ?1"
			+ " AND status = 'SCHEDULED' AND scheduled_at > ?2"
			+ " AND scheduled_at < ?3 AND id <> ?4";

	/**
	 * Không tạo đối tượng.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	private StaffSchedule() {
	}

	/**
	 * Nhân viên đã có việc khác quanh thời điểm này chưa. Khoảng chặn là
	 * khoảng lớn hơn trong 2 việc đang so.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param em EntityManager của EJB gọi
	 * @param staffId mã nhân viên
	 * @param when giờ hẹn của việc đang xếp
	 * @param job loại việc đang xếp: APPT, WARRANTY hoặc TRADE_IN
	 * @param excludeId mã bản ghi đang xếp (cùng loại với job), bỏ qua
	 *        để đổi giờ không tự chặn chính nó; null = không bỏ
	 * @return true nếu nhân viên đang bận
	 */
	public static boolean isBusy(EntityManager em, Long staffId,
			LocalDateTime when, String job, Long excludeId) {
		long self = excludeId == null ? -1L : excludeId;
		return count(em, "Appointment.countStaffBusy", staffId, when,
				gap(job, APPT_GAP_MINUTES), APPT.equals(job) ? self : -1L) > 0
				|| count(em, "WarrantyClaim.countTechBusy", staffId, when,
				gap(job, WARRANTY_GAP_MINUTES),
				WARRANTY.equals(job) ? self : -1L) > 0
				|| tradeIn(em, staffId, when, gap(job, TRADE_IN_GAP_MINUTES),
				TRADE_IN.equals(job) ? self : -1L) > 0;
	}

	private static long gap(String job, long other) {
		long mine = switch (job) {
			case WARRANTY -> WARRANTY_GAP_MINUTES;
			case TRADE_IN -> TRADE_IN_GAP_MINUTES;
			default -> APPT_GAP_MINUTES;
		};
		return Math.max(mine, other);
	}

	private static long count(EntityManager em, String query, Long staffId,
			LocalDateTime when, long gap, long excludeId) {
		return em.createNamedQuery(query, Long.class)
				.setParameter("staffId", staffId)
				.setParameter("from", when.minusMinutes(gap))
				.setParameter("to", when.plusMinutes(gap))
				.setParameter("excludeId", excludeId)
				.getSingleResult();
	}

	private static long tradeIn(EntityManager em, Long staffId,
			LocalDateTime when, long gap, long excludeId) {
		return ((Number) em.createNativeQuery(TRADE_IN_COUNT)
				.setParameter(1, staffId)
				.setParameter(2, when.minusMinutes(gap))
				.setParameter(3, when.plusMinutes(gap))
				.setParameter(4, excludeId)
				.getSingleResult()).longValue();
	}
}
