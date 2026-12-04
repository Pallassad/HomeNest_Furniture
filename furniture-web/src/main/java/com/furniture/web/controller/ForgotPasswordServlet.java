//---------------------------- MAIN ----------------------------//
//  Filename		:	ForgotPasswordServlet.java
//  Purpose			:	Quen mat khau: nhap email, gui link dat lai
//						mat khau qua MailService
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.PasswordResetTicket;
import com.furniture.exception.BusinessException;
import com.furniture.service.MailServiceLocal;
import com.furniture.service.UserServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


/**
 * GET/POST /forgot-password.
 *
 * Luôn hiện CÙNG MỘT câu "Nếu email tồn tại, chúng tôi đã gửi link..."
 * dù email có tài khoản hay không, để người ngoài không dò được email
 * nào đã đăng ký.
 *
 * Link trong email lấy gốc từ biến môi trường HOMENEST_BASE_URL (VD
 * https://homenest.vn/furniture-web). Không đặt thì lấy theo request;
 * khi chạy thật nên đặt, vì header Host do trình duyệt gửi có thể bị
 * giả để link trỏ sang trang lạ.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "ForgotPasswordServlet", urlPatterns = "/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

	/** Tên biến môi trường chứa địa chỉ gốc của website. */
	public static final String BASE_URL_ENV = "HOMENEST_BASE_URL";
	private static final String VIEW = "/WEB-INF/views/auth/forgot.jsp";

	@EJB
	private UserServiceLocal userService;

	@EJB
	private MailServiceLocal mailService;

	/**
	 * Hiện form nhập email.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}

	/**
	 * Tạo token, gửi email (nếu có tài khoản) rồi redirect kèm thông
	 * báo chung.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String email = req.getParameter("email");
		try {
			PasswordResetTicket ticket = userService.issueResetToken(email);
			if (ticket != null) {
				String link = baseUrl(req) + "/reset-password?token="
						+ URLEncoder.encode(ticket.getToken(),
								StandardCharsets.UTF_8);
				mailService.send(ticket.getEmail(),
						I18n.t(req, "mail.reset.subject"),
						resetMailHtml(req, ticket, link));
			}
			// Nếu email tồn tại, chúng tôi đã gửi link...
			WebUtils.flash(req, "info", I18n.t(req, "flash.forgot.sent"));
			resp.sendRedirect(req.getContextPath() + "/forgot-password");
		} catch (BusinessException e) {
			req.setAttribute("email", email);
			req.setAttribute("errors", I18n.fieldErrors(req, e));
			req.getRequestDispatcher(VIEW).forward(req, resp);
		}
	}

	/**
	 * Nội dung email HTML theo ngôn ngữ đang chọn. Họ tên được thoát
	 * ký tự HTML trước khi ghép.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại (để lấy ngôn ngữ)
	 * @param ticket thông tin token
	 * @param link link đặt lại mật khẩu
	 * @return nội dung HTML
	 */
	private static String resetMailHtml(HttpServletRequest req,
			PasswordResetTicket ticket, String link) {
		String safeLink = escapeHtml(link);
		return "<div style=\"font-family:Arial,sans-serif;font-size:15px;"
				+ "line-height:1.5;color:#141414;max-width:520px\">"
				+ "<p>" + escapeHtml(I18n.t(req, "mail.reset.greeting",
						ticket.getFullName())) + "</p>"
				+ "<p>" + escapeHtml(I18n.t(req, "mail.reset.intro")) + "</p>"
				+ "<p><a href=\"" + safeLink + "\" style=\"display:"
				+ "inline-block;background:#141414;color:#fff;padding:12px"
				+ " 22px;border-radius:40px;text-decoration:none\">"
				+ escapeHtml(I18n.t(req, "mail.reset.button")) + "</a></p>"
				+ "<p>" + escapeHtml(I18n.t(req, "mail.reset.expire",
						ticket.getMinutes())) + "</p>"
				+ "<p style=\"color:#6f6f6f;font-size:13px\">"
				+ escapeHtml(I18n.t(req, "mail.reset.linkHint"))
				+ "<br>" + safeLink + "</p>"
				+ "<p style=\"color:#6f6f6f;font-size:13px\">"
				+ escapeHtml(I18n.t(req, "mail.reset.ignore")) + "</p>"
				+ "<p>" + escapeHtml(I18n.t(req, "mail.signature")) + "</p>"
				+ "</div>";
	}

	/**
	 * Địa chỉ gốc của website (không có dấu / ở cuối).
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @return VD http://localhost:8080/furniture-web
	 */
	private static String baseUrl(HttpServletRequest req) {
		String env = System.getenv(BASE_URL_ENV);
		if (env != null && !env.isBlank()) {
			String b = env.trim();
			return b.endsWith("/") ? b.substring(0, b.length() - 1) : b;
		}
		String scheme = req.getScheme();
		int port = req.getServerPort();
		boolean defaultPort = ("http".equals(scheme) && port == 80)
				|| ("https".equals(scheme) && port == 443);
		return scheme + "://" + req.getServerName()
				+ (defaultPort ? "" : ":" + port) + req.getContextPath();
	}

	/**
	 * Thoát ký tự đặc biệt HTML (&lt; &gt; &amp; &quot; &#39;).
	 * @author Pham Nhut Gia Huy
	 * @param s chuỗi gốc
	 * @return chuỗi an toàn để chèn vào HTML
	 */
	private static String escapeHtml(String s) {
		if (s == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder(s.length() + 16);
		for (char c : s.toCharArray()) {
			switch (c) {
				case '<':
					sb.append("&lt;");
					break;
				case '>':
					sb.append("&gt;");
					break;
				case '&':
					sb.append("&amp;");
					break;
				case '"':
					sb.append("&quot;");
					break;
				case '\'':
					sb.append("&#39;");
					break;
				default:
					sb.append(c);
					break;
			}
		}
		return sb.toString();
	}
}
