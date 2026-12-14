//---------------------------- MAIN ----------------------------//
//  Filename		:	TradeInMail.java
//  Purpose			:	Email bao khach khi yeu cau thu cu duoc hen, co gia hoac bi tu choi
//  Create date		:	14/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.util;

import com.furniture.entity.TradeInRequest;
import com.furniture.service.MailServiceLocal;
import com.furniture.web.i18n.I18n;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;


/**
 * Gửi email báo khách khi yêu cầu thu cũ được hẹn nhận đồ, có giá chốt
 * hoặc bị từ chối. MailService chạy nền: gửi lỗi chỉ ghi log. Chữ do
 * người dùng nhập đi qua MailHtml (thoát ký tự HTML). Ngôn ngữ email
 * theo người thao tác (nhân viên).
 * @author Pham Nhut Gia Huy
 */
public final class TradeInMail {

	/** Vừa được hẹn nhận đồ. */
	public static final String SCHEDULED = "scheduled";
	/** Vừa có giá chốt. */
	public static final String OFFERED = "offered";
	/** Bị từ chối. */
	public static final String REJECTED = "rejected";

	/**
	 * Không tạo đối tượng.
	 * @author Pham Nhut Gia Huy
	 */
	private TradeInMail() {
	}

	/**
	 * Gửi email báo thay đổi; khách không có email thì bỏ qua.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại (lấy ngôn ngữ)
	 * @param mail MailService
	 * @param r yêu cầu đã nạp sẵn user
	 * @param kind SCHEDULED, OFFERED hoặc REJECTED
	 */
	public static void send(HttpServletRequest req, MailServiceLocal mail,
			TradeInRequest r, String kind) {
		String detail = switch (kind) {
			case SCHEDULED -> r.getScheduledAtText();
			case OFFERED -> money(r.getFinalPrice());
			default -> r.getReason();
		};
		String body;

		if (r.getUser().getEmail() == null) {
			return;
		}
		body = MailHtml.p(I18n.t(req, "tradein.mail.greeting",
				r.getUser().getFullName()))
				+ MailHtml.p(I18n.t(req, "tradein.mail." + kind + ".body",
				r.getCode(), detail))
				+ MailHtml.p(I18n.t(req, "mail.signature"));
		mail.send(r.getUser().getEmail(), I18n.t(req, "tradein.mail." + kind
				+ ".subject", r.getCode()), MailHtml.wrap(body));
	}

	private static String money(BigDecimal v) {
		return String.format(java.util.Locale.ROOT, "%,.0f VND", v);
	}
}
