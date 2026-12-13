//---------------------------- MAIN ----------------------------//
//  Filename		:	AccountQuoteServlet.java
//  Purpose			:	Khach da dang nhap xem va tra loi bao gia B2B cua
//						minh (F9)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.SessionUser;
import com.furniture.entity.QuoteRequest;
import com.furniture.exception.BusinessException;
import com.furniture.service.MailServiceLocal;
import com.furniture.service.QuoteServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.QuoteMail;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Báo giá của tôi (AuthFilter chặn /account/*). Mọi truy vấn lọc theo
 * mã người dùng trong SESSION, không nhận mã người dùng từ tham số.
 *
 *  GET  /account/quotes            danh sách của tôi
 *  GET  /account/quotes/view?id=   chi tiết
 *  POST /account/quotes/respond    đồng ý / từ chối
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "AccountQuoteServlet",
		urlPatterns = {"/account/quotes", "/account/quotes/*"})
public class AccountQuoteServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final int PAGE_SIZE = 10;
	private static final String VIEW = "/WEB-INF/views/account/";
	private static final String LIST = "/account/quotes";

	@EJB
	private QuoteServiceLocal quoteService;

	@EJB
	private MailServiceLocal mailService;

	/**
	 * Danh sách hoặc chi tiết.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		req.setAttribute("accountTab", "quotes");
		switch (WebUtils.action(req)) {
			case "/" -> {
				req.setAttribute("result", quoteService.listMine(me.getId(),
						WebUtils.parseInt(req.getParameter("page"), 1),
						PAGE_SIZE));
				req.getRequestDispatcher(VIEW + "quotes.jsp")
						.forward(req, resp);
			}
			case "/view" -> {
				QuoteRequest q = quoteService.findMine(WebUtils.parseLong(
						req.getParameter("id")), me.getId());
				if (q == null) {
					WebUtils.flash(req, "warning",
							I18n.t(req, "error.quote.notFound"));
					resp.sendRedirect(req.getContextPath() + LIST);
					return;
				}
				req.setAttribute("q", q);
				req.setAttribute("owner", true);
				req.getRequestDispatcher(VIEW + "quote-view.jsp")
						.forward(req, resp);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Đồng ý hoặc từ chối báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		if (!"/respond".equals(WebUtils.action(req))) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		Long id = WebUtils.parseLong(req.getParameter("id"));
		Long stamp = WebUtils.parseLong(req.getParameter("stamp"));
		boolean accept = "accept".equals(req.getParameter("decision"));

		try {
			QuoteRequest q = quoteService.respondMine(id,
					WebUtils.currentUser(req).getId(),
					stamp == null ? -1 : stamp, accept,
					req.getParameter("reason"));
			QuoteMail.responded(req, mailService, q);
			WebUtils.flash(req, "success", I18n.t(req, accept
					? "quotes.flash.accepted" : "quotes.flash.rejected",
					q.getCode()));
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger",
					AccountAppointmentServlet.firstError(req, e));
		}
		resp.sendRedirect(req.getContextPath() + LIST
				+ (id == null ? "" : "/view?id=" + id));
	}
}
