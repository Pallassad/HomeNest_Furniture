//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteServlet.java
//  Purpose			:	Khach gui yeu cau bao gia B2B, xem va tra loi bao
//						gia bang link co token (F9)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	30/12/2026
//  Content			:	Gui yeu cau bao gia bat buoc dang nhap CUSTOMER
//  ChangedSign		:	@huy

package com.furniture.web.controller;

import com.furniture.dto.QuoteForm;
import com.furniture.dto.SessionUser;
import com.furniture.entity.QuoteRequest;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.service.MailServiceLocal;
import com.furniture.service.QuoteServiceLocal;
import com.furniture.service.UserServiceLocal;
import com.furniture.util.TextUtil;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.QuoteMail;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


/**
 * Báo giá doanh nghiệp cho khách. /quotes/new chỉ CUSTOMER (AuthFilter
 * chặn); link token xem / trả lời không cần đăng nhập.
 *
 *  GET  /quotes/new                  form gửi yêu cầu
 *  POST /quotes/new                  gửi yêu cầu
 *  GET  /quotes/view?code=&amp;t=    xem báo giá bằng link có token
 *  POST /quotes/respond              đồng ý / từ chối bằng link token
 * Chống spam: ô ẩn website (honeypot) và 1 yêu cầu / 60 giây / phiên.
 * Mã khách luôn lấy từ session, không đọc từ form.
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "QuoteServlet", urlPatterns = "/quotes/*")
public class QuoteServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final long THROTTLE_MS = 60_000L;
	private static final String LAST_AT = "quoteLastAt";
	private static final String VIEW = "/WEB-INF/views/quote/";
	private static final String NEW = "/quotes/new";

	@EJB
	private QuoteServiceLocal quoteService;

	@EJB
	private UserServiceLocal userService;

	@EJB
	private MailServiceLocal mailService;

	/**
	 * Form gửi yêu cầu hoặc trang xem báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		switch (WebUtils.action(req)) {
			case "/new" -> {
				QuoteForm form = new QuoteForm();
				// @huy
				User u = userService.findById(
						WebUtils.currentUser(req).getId());
				if (u != null) {
					form.setContactName(u.getFullName());
					form.setEmail(u.getEmail());
					form.setPhone(u.getPhone());
				}
				show(req, resp, form);
			}
			case "/view" -> {
				QuoteRequest q = quoteService.findByToken(
						req.getParameter("code"), req.getParameter("t"));
				SessionUser me = WebUtils.currentUser(req);
				req.setAttribute("q", q);
				req.setAttribute("code", req.getParameter("code"));
				req.setAttribute("t", req.getParameter("t"));
				req.setAttribute("owner", q != null && me != null
						&& q.getUser() != null
						&& q.getUser().getId().equals(me.getId()));
				if (q == null) {
					resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
				}
				req.getRequestDispatcher(VIEW + "view.jsp")
						.forward(req, resp);
			}
			default -> resp.sendRedirect(req.getContextPath() + NEW);
		}
	}

	/**
	 * Gửi yêu cầu hoặc trả lời báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		switch (WebUtils.action(req)) {
			case "/new" -> submit(req, resp);
			case "/respond" -> respond(req, resp);
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Lưu yêu cầu: bẫy website, giới hạn 60 giây, gửi email xác nhận.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void submit(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		QuoteForm form = readForm(req);
		SessionUser me = WebUtils.currentUser(req);
		HttpSession session = req.getSession();
		Long last = (Long) session.getAttribute(LAST_AT);
		String code = "-";
		String next = NEW;

		if (TextUtil.isBlank(req.getParameter("website"))) {
			if (last != null
					&& System.currentTimeMillis() - last < THROTTLE_MS) {
				req.setAttribute("error", I18n.t(req, "error.quote.tooFast"));
				show(req, resp, form);
				return;
			}
			try {
				QuoteRequest q = quoteService.submit(form, me.getId());
				session.setAttribute(LAST_AT, System.currentTimeMillis());
				QuoteMail.received(req, mailService, q);
				code = q.getCode();
				next = "/account/quotes/view?id=" + q.getId();
			} catch (BusinessException e) {
				I18n.showErrors(req, e);
				show(req, resp, form);
				return;
			}
		}
		WebUtils.flash(req, "success",
				I18n.t(req, "quotes.flash.submitted", code));
		resp.sendRedirect(req.getContextPath() + next);
	}

	/**
	 * Khách đồng ý / từ chối bằng link token, rồi quay về trang xem.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void respond(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		String code = req.getParameter("code");
		String token = req.getParameter("t");
		boolean accept = "accept".equals(req.getParameter("decision"));
		long stamp = WebUtils.parseLong(req.getParameter("stamp")) == null
				? -1 : WebUtils.parseLong(req.getParameter("stamp"));

		try {
			QuoteRequest q = quoteService.respondByToken(code, token,
					stamp, accept, req.getParameter("reason"));
			QuoteMail.responded(req, mailService, q);
			WebUtils.flash(req, "success", I18n.t(req, accept
					? "quotes.flash.accepted" : "quotes.flash.rejected",
					q.getCode()));
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger",
					AccountAppointmentServlet.firstError(req, e));
		}
		resp.sendRedirect(req.getContextPath() + "/quotes/view?code="
				+ enc(code) + "&t=" + enc(token));
	}

	/**
	 * Hiện form gửi yêu cầu với dữ liệu điền sẵn / vừa nhập.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu form
	 */
	private void show(HttpServletRequest req, HttpServletResponse resp,
			QuoteForm form) throws ServletException, IOException {
		req.setAttribute("form", form);
		req.getRequestDispatcher(VIEW + "new.jsp").forward(req, resp);
	}

	/**
	 * Đọc form từ request (không đọc mã người dùng, chống IDOR).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @return dữ liệu form
	 */
	private static QuoteForm readForm(HttpServletRequest req) {
		QuoteForm f = new QuoteForm();

		f.setCompanyName(req.getParameter("companyName"));
		f.setContactName(req.getParameter("contactName"));
		f.setPhone(req.getParameter("phone"));
		f.setEmail(req.getParameter("email"));
		f.setSpaceGroup(req.getParameter("spaceGroup"));
		f.setArea(req.getParameter("area"));
		f.setBudget(req.getParameter("budget"));
		f.setRequirement(req.getParameter("requirement"));
		return f;
	}

	/**
	 * Mã hóa chữ để đặt vào URL.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param s chuỗi gốc, có thể null
	 * @return chuỗi đã mã hóa
	 */
	private static String enc(String s) {
		return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8);
	}
}
