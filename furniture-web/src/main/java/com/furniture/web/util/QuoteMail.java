//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteMail.java
//  Purpose			:	Email bao khach / nhan vien khi bao gia B2B doi
//						trang thai (F9)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.util;

import com.furniture.entity.QuoteRequest;
import com.furniture.service.MailServiceLocal;
import com.furniture.web.i18n.I18n;

import jakarta.servlet.http.HttpServletRequest;


/**
 * Gửi email của luồng báo giá B2B. Gửi sau khi EJB đã commit; MailService
 * chạy nền nên gửi lỗi chỉ ghi log. Chữ do người dùng nhập đi qua
 * MailHtml (thoát ký tự HTML). Yêu cầu không có email thì bỏ qua.
 * @author Nguyen Ngoc Tuong Vy
 */
public final class QuoteMail {

	/**
	 * Không tạo đối tượng.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	private QuoteMail() {
	}

	/**
	 * Báo khách đã nhận yêu cầu (không có link xem).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại (lấy ngôn ngữ)
	 * @param mail MailService
	 * @param q yêu cầu vừa lưu
	 */
	public static void received(HttpServletRequest req,
			MailServiceLocal mail, QuoteRequest q) {
		send(req, mail, q, "received", I18n.t(req,
				"mail.quote.received.intro"), "");
	}

	/**
	 * Gửi báo giá kèm link xem có token.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param mail MailService
	 * @param q báo giá đã gửi (QUOTED)
	 * @param link link xem báo giá
	 */
	public static void quoted(HttpServletRequest req, MailServiceLocal mail,
			QuoteRequest q, String link) {
		send(req, mail, q, "quoted", I18n.t(req, "mail.quote.quoted.intro",
				q.getValidUntilText()), "<p><a href=\""
				+ MailHtml.escape(link) + "\">" + MailHtml.escape(I18n.t(
				req, "mail.quote.quoted.button")) + "</a></p><p>"
				+ MailHtml.escape(link) + "</p>");
	}

	/**
	 * Báo khách yêu cầu bị từ chối kèm lý do.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param mail MailService
	 * @param q yêu cầu đã từ chối
	 */
	public static void declined(HttpServletRequest req,
			MailServiceLocal mail, QuoteRequest q) {
		send(req, mail, q, "declined", I18n.t(req,
				"mail.quote.declined.intro", q.getRejectReason()), "");
	}

	/**
	 * Báo khách đã tạo đơn từ báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param mail MailService
	 * @param q yêu cầu đã CONVERTED
	 */
	public static void converted(HttpServletRequest req,
			MailServiceLocal mail, QuoteRequest q) {
		send(req, mail, q, "converted", I18n.t(req,
				"mail.quote.converted.intro", q.getOrder().getCode()),
				MailHtml.p(I18n.t(req, "mail.quote.converted.account")));
	}

	/**
	 * Báo nhân viên phụ trách khi khách đồng ý hoặc từ chối báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param mail MailService
	 * @param q yêu cầu đã trả lời (ACCEPTED hoặc REJECTED)
	 */
	public static void responded(HttpServletRequest req,
			MailServiceLocal mail, QuoteRequest q) {
		if (q.getStaff() == null || q.getStaff().getEmail() == null) {
			return;
		}
		String kind = QuoteRequest.ACCEPTED.equals(q.getStatus())
				? "accepted" : "rejected";
		String body = MailHtml.p(I18n.t(req, "mail.quote.greeting",
				q.getStaff().getFullName()))
				+ table(req, q)
				+ (q.getRejectReason() == null ? "" : MailHtml.p(
				I18n.t(req, "quotes.view.rejectReason") + ": "
				+ q.getRejectReason()))
				+ MailHtml.p(I18n.t(req, "mail.signature"));
		mail.send(q.getStaff().getEmail(), I18n.t(req,
				"mail.quote." + kind + ".subject", q.getCode()),
				MailHtml.wrap(body));
	}

	/**
	 * Ghép và gửi email cho khách.
	 */
	private static void send(HttpServletRequest req, MailServiceLocal mail,
			QuoteRequest q, String kind, String intro, String extra) {
		if (q.getEmail() == null) {
			return;
		}
		String body = MailHtml.p(I18n.t(req, "mail.quote.greeting",
				q.getContactName()))
				+ MailHtml.p(intro) + table(req, q) + extra
				+ MailHtml.p(I18n.t(req, "mail.signature"));
		mail.send(q.getEmail(), I18n.t(req, "mail.quote." + kind
				+ ".subject", q.getCode()), MailHtml.wrap(body));
	}

	/**
	 * Bảng thông tin chung: mã, công ty, trạng thái.
	 */
	private static String table(HttpServletRequest req, QuoteRequest q) {
		return "<table style=\"border-collapse:collapse\">"
				+ MailHtml.row(I18n.t(req, "quotes.col.code"), q.getCode())
				+ MailHtml.row(I18n.t(req, "quotes.field.company"),
						q.getCompanyName())
				+ MailHtml.row(I18n.t(req, "quotes.col.status"), I18n.t(req,
						"quotes.status." + q.getDisplayStatus()))
				+ "</table>";
	}
}
