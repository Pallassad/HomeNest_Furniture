//---------------------------- MAIN ----------------------------//
//  Filename		:	AppointmentMail.java
//  Purpose			:	Email bao khach khi lich hen doi trang thai
//						(xac nhan, doi gio, hoan tat, huy) - F11
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.util;

import com.furniture.entity.Appointment;
import com.furniture.service.MailServiceLocal;
import com.furniture.web.i18n.I18n;

import jakarta.servlet.http.HttpServletRequest;


/**
 * Gửi email báo khách khi lịch hẹn thay đổi.
 *
 * Chỉ gửi được cho lịch của khách CÓ tài khoản (lấy email tài khoản),
 * vì bảng appointments không lưu email của khách vãng lai.
 * MailService chạy nền: gửi lỗi chỉ ghi log, không làm hỏng thao tác.
 * Mọi chữ do người dùng nhập đều đi qua MailHtml (thoát ký tự HTML).
 * @author Pham Nhut Gia Huy
 */
public final class AppointmentMail {

	/** Lịch vừa được xác nhận, đã gán nhân viên. */
	public static final String CONFIRMED = "confirmed";
	/** Lịch vừa được đổi giờ. */
	public static final String RESCHEDULED = "rescheduled";
	/** Buổi hẹn đã hoàn tất. */
	public static final String COMPLETED = "completed";
	/** Lịch vừa bị hủy. */
	public static final String CANCELLED = "cancelled";

	/**
	 * Không tạo đối tượng.
	 * @author Pham Nhut Gia Huy
	 */
	private AppointmentMail() {
	}

	/**
	 * Gửi email báo thay đổi. Lịch của khách vãng lai thì bỏ qua.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại (để lấy ngôn ngữ cho chữ trong email)
	 * @param mail MailService
	 * @param a lịch hẹn đã nạp sẵn user, showroom, staff
	 * @param kind loại thay đổi: CONFIRMED, RESCHEDULED, COMPLETED,
	 *        CANCELLED
	 * @param oldTime giờ cũ (chỉ dùng khi RESCHEDULED), có thể null
	 */
	public static void send(HttpServletRequest req, MailServiceLocal mail,
			Appointment a, String kind, String oldTime) {
		if (a == null || a.getUser() == null
				|| a.getUser().getEmail() == null) {
			return;
		}
		String intro;
		switch (kind) {
			case CONFIRMED:
				intro = I18n.t(req, "mail.appt.confirmed.intro",
						a.getStaff() == null ? ""
								: a.getStaff().getFullName());
				break;
			case RESCHEDULED:
				intro = I18n.t(req, "mail.appt.rescheduled.intro",
						oldTime == null ? "" : oldTime);
				break;
			case COMPLETED:
				intro = I18n.t(req, "mail.appt.completed.intro");
				break;
			case CANCELLED:
				intro = I18n.t(req, "mail.appt.cancelled.intro",
						a.getCancelReason() == null ? ""
								: a.getCancelReason());
				break;
			default:
				return;
		}

		String body = MailHtml.p(I18n.t(req, "mail.appt.greeting",
				a.getContactName()))
				+ MailHtml.p(intro)
				+ "<table style=\"border-collapse:collapse\">"
				+ MailHtml.row(I18n.t(req, "appt.code"), a.getCode())
				+ MailHtml.row(I18n.t(req, "appt.status"),
						I18n.t(req, "appt.status." + a.getStatus()))
				+ MailHtml.row(I18n.t(req, "appt.type"),
						I18n.t(req, "appt.type." + a.getType()))
				+ MailHtml.row(I18n.t(req, "appt.place"), place(a))
				+ MailHtml.row(I18n.t(req, "appt.when"),
						a.getScheduledAtText())
				+ "</table>"
				+ MailHtml.p(I18n.t(req, "mail.appt.contactUs"))
				+ MailHtml.p(I18n.t(req, "mail.signature"));
		mail.send(a.getUser().getEmail(),
				I18n.t(req, "mail.appt." + kind + ".subject", a.getCode()),
				MailHtml.wrap(body));
	}

	/**
	 * Địa điểm hẹn dạng chữ.
	 * @author Pham Nhut Gia Huy
	 * @param a lịch hẹn
	 * @return địa chỉ khảo sát, hoặc tên + địa chỉ showroom
	 */
	private static String place(Appointment a) {
		if (a.isHomeVisit() || a.getShowroom() == null) {
			return a.getVisitAddress();
		}
		return a.getShowroom().getName() + " - "
				+ a.getShowroom().getAddress() + ", "
				+ a.getShowroom().getProvince();
	}
}
