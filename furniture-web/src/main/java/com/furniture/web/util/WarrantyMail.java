//---------------------------- MAIN ----------------------------//
//  Filename		:	WarrantyMail.java
//  Purpose			:	Email bao khach khi yeu cau bao hanh doi trang thai
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.util;

import com.furniture.entity.WarrantyClaim;
import com.furniture.service.MailServiceLocal;
import com.furniture.web.i18n.I18n;

import jakarta.servlet.http.HttpServletRequest;


/**
 * Gửi email báo khách khi yêu cầu bảo hành được phân công, đổi lịch,
 * hoàn tất hoặc bị từ chối. MailService chạy nền: gửi lỗi chỉ ghi log.
 * Chữ do người dùng nhập đi qua MailHtml (thoát ký tự HTML). Ngôn ngữ
 * email theo người thao tác (nhân viên).
 * @author Nguyen Ngoc Tuong Vy
 */
public final class WarrantyMail {

	/** Vừa được phân công. */
	public static final String ASSIGNED = "assigned";
	/** Vừa đổi lịch. */
	public static final String RESCHEDULED = "rescheduled";
	/** Đã hoàn tất. */
	public static final String DONE = "done";
	/** Bị từ chối. */
	public static final String REJECTED = "rejected";

	/**
	 * Không tạo đối tượng.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	private WarrantyMail() {
	}

	/**
	 * Gửi email báo thay đổi; khách không có email thì bỏ qua.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại (lấy ngôn ngữ)
	 * @param mail MailService
	 * @param c yêu cầu đã nạp sẵn user, orderItem, technician
	 * @param kind ASSIGNED, RESCHEDULED, DONE hoặc REJECTED
	 */
	public static void send(HttpServletRequest req, MailServiceLocal mail,
			WarrantyClaim c, String kind) {
		if (c == null || c.getUser().getEmail() == null) {
			return;
		}
		String tech = c.getTechnician() == null ? ""
				: c.getTechnician().getFullName();
		String intro = switch (kind) {
			case ASSIGNED, RESCHEDULED -> I18n.t(req,
					"mail.warranty." + kind + ".intro", tech,
					c.getScheduledAtText());
			case REJECTED -> I18n.t(req, "mail.warranty.rejected.intro",
					c.getResultNote());
			default -> I18n.t(req, "mail.warranty.done.intro");
		};
		String body = MailHtml.p(I18n.t(req, "mail.warranty.greeting",
				c.getUser().getFullName()))
				+ MailHtml.p(intro)
				+ "<table style=\"border-collapse:collapse\">"
				+ MailHtml.row(I18n.t(req, "warranty.code"), c.getCode())
				+ MailHtml.row(I18n.t(req, "warranty.product"),
						c.getOrderItem().getProductName())
				+ MailHtml.row(I18n.t(req, "warranty.type"),
						I18n.t(req, "warranty.type." + c.getType()))
				+ MailHtml.row(I18n.t(req, "warranty.status"),
						I18n.t(req, "warranty.status." + c.getStatus()))
				+ MailHtml.row(I18n.t(req, "warranty.technician"), tech)
				+ MailHtml.row(I18n.t(req, "warranty.scheduledAt"),
						c.getScheduledAtText())
				+ MailHtml.row(I18n.t(req, "warranty.address"),
						c.getServiceAddress())
				+ (c.getPaid() ? MailHtml.row(I18n.t(req, "warranty.fee"),
						c.getFee().toPlainString() + " VND") : "")
				+ MailHtml.row(I18n.t(req, "warranty.resultNote"),
						c.getResultNote() == null ? "" : c.getResultNote())
				+ "</table>"
				+ MailHtml.p(I18n.t(req, "mail.signature"));
		mail.send(c.getUser().getEmail(), I18n.t(req,
				"mail.warranty." + kind + ".subject", c.getCode()),
				MailHtml.wrap(body));
	}
}
