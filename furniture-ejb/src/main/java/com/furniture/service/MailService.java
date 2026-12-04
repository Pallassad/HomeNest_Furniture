//---------------------------- MAIN ----------------------------//
//  Filename		:	MailService.java
//  Purpose			:	Gui email HTML qua SMTP (Jakarta Mail), cau
//						hinh lay tu JNDI mail/HomeNest
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import jakarta.ejb.Asynchronous;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import static com.furniture.util.TextUtil.isBlank;


/**
 * Gửi email HTML dùng chung cho mọi nhóm (Nhóm 1).
 *
 * Cấu hình lấy từ JavaMail Session JNDI "mail/HomeNest" do GlassFish
 * quản lý (host, user, from, mật khẩu ứng dụng Gmail...). Code không
 * chứa mật khẩu nên đẩy lên repo public an toàn.
 *
 * Tra JNDI bằng InitialContext thay vì @Resource: nếu chưa tạo
 * resource thì app vẫn deploy được, mail chỉ được ghi ra server.log
 * (chế độ demo).
 *
 * Gửi bất đồng bộ (@Asynchronous) và không tham gia transaction
 * (NOT_SUPPORTED): SMTP chậm hay lỗi cũng không làm treo trang hoặc
 * rollback nghiệp vụ của người gọi.
 * @author Nhom 6
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class MailService implements MailServiceLocal {

	/** Tên JNDI của JavaMail Session trên GlassFish. */
	public static final String JNDI_NAME = "mail/HomeNest";

	private static final Logger LOG =
			Logger.getLogger(MailService.class.getName());
	private static final String SENDER_NAME = "HomeNest";
	private static final String CHARSET = "UTF-8";

	/**
	 * Gửi một email HTML. Lỗi chỉ ghi log, không ném ra ngoài.
	 * @author Nhom 6
	 * @param to địa chỉ người nhận
	 * @param subject tiêu đề email
	 * @param html nội dung HTML
	 */
	@Override
	@Asynchronous
	public void send(String to, String subject, String html) {
		if (isBlank(to)) {
			LOG.warning("MailService: bo qua email vi khong co nguoi nhan");
			return;
		}
		String safeSubject = oneLine(subject);
		Session session = lookupSession();
		if (session == null) {
			logInsteadOfSend(to, safeSubject, html);
			return;
		}
		try {
			MimeMessage msg = new MimeMessage(session);
			msg.setFrom(senderAddress(session));
			msg.setRecipients(Message.RecipientType.TO,
					InternetAddress.parse(to.trim(), true));
			msg.setSubject(safeSubject, CHARSET);
			msg.setSentDate(new Date());
			msg.setContent(html == null ? "" : html,
					"text/html; charset=" + CHARSET);
			transport(session, msg);
			LOG.log(Level.INFO, "MailService: da gui \"{0}\" toi {1}",
					new Object[]{safeSubject, to});
		} catch (MessagingException | UnsupportedEncodingException e) {
			// Không ném lỗi: mail là việc phụ, không được làm hỏng
			// nghiệp vụ chính. Ghi log để người quản trị kiểm tra.
			LOG.log(Level.WARNING, "MailService: gui mail toi " + to
					+ " that bai", e);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Tra JavaMail Session trên JNDI.
	 * @author Nhom 6
	 * @return Session, hoặc null nếu GlassFish chưa có mail/HomeNest
	 */
	private Session lookupSession() {
		try {
			return (Session) new InitialContext().lookup(JNDI_NAME);
		} catch (NamingException | ClassCastException e) {
			return null;
		}
	}

	/**
	 * Chế độ demo: chưa cấu hình SMTP thì ghi nội dung mail ra log.
	 * Lưu ý: link đặt lại mật khẩu cũng hiện trong log, chỉ dùng khi
	 * chạy thử trên máy mình.
	 * @author Nhom 6
	 * @param to người nhận
	 * @param subject tiêu đề
	 * @param html nội dung
	 */
	private void logInsteadOfSend(String to, String subject, String html) {
		LOG.log(Level.INFO, "MailService: chua cau hinh JNDI {0}, ghi log"
				+ " thay vi gui.\n  To: {1}\n  Subject: {2}\n  Body:\n{3}",
				new Object[]{JNDI_NAME, to, subject, html});
	}

	/**
	 * Địa chỉ người gửi: thuộc tính mail.from của Session, nếu không
	 * có thì dùng user SMTP.
	 * @author Nhom 6
	 * @param session JavaMail Session
	 * @return địa chỉ người gửi kèm tên HomeNest
	 */
	private InternetAddress senderAddress(Session session)
			throws MessagingException, UnsupportedEncodingException {
		String from = session.getProperty("mail.from");
		if (isBlank(from)) {
			from = smtpUser(session);
		}
		if (isBlank(from)) {
			throw new MessagingException("Thieu mail.from va mail.user");
		}
		InternetAddress address = new InternetAddress(from.trim(), true);
		address.setPersonal(SENDER_NAME, CHARSET);
		return address;
	}

	/**
	 * Gửi qua SMTP. Có mật khẩu trong Session (thuộc tính
	 * mail.smtp.password) thì đăng nhập bằng user/mật khẩu đó; không
	 * có thì để Session tự xác thực theo cấu hình của GlassFish.
	 * @author Nhom 6
	 * @param session JavaMail Session
	 * @param msg email đã soạn
	 */
	private void transport(Session session, MimeMessage msg)
			throws MessagingException {
		String password = session.getProperty("mail.smtp.password");
		if (isBlank(password)) {
			password = session.getProperty("mail.password");
		}
		String user = smtpUser(session);
		if (isBlank(password) || isBlank(user)) {
			Transport.send(msg);
		} else {
			Transport.send(msg, user, password);
		}
	}

	/**
	 * Lấy user SMTP từ Session (mail.smtp.user, rồi mail.user).
	 * @author Nhom 6
	 * @param session JavaMail Session
	 * @return user SMTP, có thể null
	 */
	private static String smtpUser(Session session) {
		String user = session.getProperty("mail.smtp.user");
		return isBlank(user) ? session.getProperty("mail.user") : user;
	}

	/**
	 * Bỏ ký tự xuống dòng trong tiêu đề (chống chèn header email).
	 * @author Nhom 6
	 * @param s tiêu đề gốc
	 * @return tiêu đề trên 1 dòng, không null
	 */
	private static String oneLine(String s) {
		return s == null ? "" : s.replaceAll("[\\r\\n]+", " ").trim();
	}
}
