//---------------------------- MAIN ----------------------------//
//  Filename		:	AdvisorServlet.java
//  Purpose			:	Khach chat tu van noi that voi AI, goi y du phong
//						khi AI khong dung duoc (F8)
//  Create date		:	13/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.AiForm;
import com.furniture.dto.AiPicks;
import com.furniture.dto.SessionUser;
import com.furniture.entity.AiMessage;
import com.furniture.entity.AiSession;
import com.furniture.exception.BusinessException;
import com.furniture.service.AiServiceLocal;
import com.furniture.service.CartServiceLocal;
import com.furniture.service.ProductServiceLocal;
import com.furniture.util.CatalogUtil;
import com.furniture.web.filter.CartCountFilter;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 * Tư vấn AI cho khách (AuthFilter chặn /account/*). Mọi truy vấn lọc
 * theo mã người dùng trong SESSION.
 *
 *  GET  /account/advisor              lịch sử tư vấn của tôi
 *  GET  /account/advisor/new          form mở phiên (AI tạm ngừng: dự phòng)
 *  POST /account/advisor/new          mở phiên
 *  GET  /account/advisor/view?id=     trang chat
 *  POST /account/advisor/send         hỏi tiếp (fetch trả mảnh HTML)
 *  POST /account/advisor/cart         thêm gợi ý của 1 câu trả lời vào giỏ
 *  GET  /account/advisor/quick        gợi ý dự phòng theo bộ lọc
 *  POST /account/advisor/quick/cart   thêm gợi ý dự phòng vào giỏ
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AdvisorServlet",
		urlPatterns = {"/account/advisor", "/account/advisor/*"})
public class AdvisorServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG =
			Logger.getLogger(AdvisorServlet.class.getName());
	private static final int PAGE_SIZE = 10;
	private static final String VIEW = "/WEB-INF/views/advisor/";
	private static final String BASE = "/account/advisor";
	private static final String DRAFT = "aiDraft";

	@EJB
	private AiServiceLocal aiService;

	@EJB
	private ProductServiceLocal productService;

	@EJB
	private CartServiceLocal cartService;

	/**
	 * Danh sách, form mở phiên, trang chat, trang dự phòng.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		req.setAttribute("accountTab", "advisor");
		switch (WebUtils.action(req)) {
			case "/" -> {
				req.setAttribute("result", aiService.listMine(me.getId(),
						WebUtils.parseInt(req.getParameter("page"), 1),
						PAGE_SIZE));
				forward(req, resp, "list.jsp");
			}
			case "/new" -> showNew(req, resp);
			case "/view" -> showChat(req, resp, me);
			case "/quick" -> showQuick(req, resp,
					req.getParameter("group"),
					CatalogUtil.parseMoney(req.getParameter("budget")),
					req.getParameter("style"), null);
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Mở phiên, hỏi tiếp, thêm vào giỏ.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		switch (WebUtils.action(req)) {
			case "/new" -> start(req, resp, me);
			case "/send" -> send(req, resp, me);
			case "/cart" -> {
				Long id = WebUtils.parseLong(req.getParameter("id"));
				addToCart(req, resp, me, () -> aiService.addToCart(
						WebUtils.parseLong(req.getParameter("messageId")),
						me.getId()), BASE + "/view?id=" + id);
			}
			case "/quick/cart" -> {
				String group = req.getParameter("group");
				String style = req.getParameter("style");
				String budget = req.getParameter("budget");
				addToCart(req, resp, me, () -> aiService.addQuickPicks(
						me.getId(), group, style,
						CatalogUtil.parseMoney(budget)),
						quickUrl(group, budget, style));
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	private void showNew(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String group = req.getParameter("group");
		if (!aiService.isAvailable()) {
			showQuick(req, resp, group, null, null, null);
			return;
		}
		AiForm form = new AiForm();
		form.setSpaceGroup(CatalogUtil.isOneOf(AiServiceLocal.GROUPS, group)
				? group : "HOME");
		String q = req.getParameter("q");
		form.setQuestion(q == null || q.length() <= AiServiceLocal.MAX_INPUT
				? q : q.substring(0, AiServiceLocal.MAX_INPUT));
		showForm(req, resp, form);
	}

	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			AiForm form) throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("styles", productService.listStyles());
		req.setAttribute("mock", aiService.isMock());
		forward(req, resp, "new.jsp");
	}

	private void showChat(HttpServletRequest req, HttpServletResponse resp,
			SessionUser me) throws ServletException, IOException {
		AiSession s = aiService.findMine(
				WebUtils.parseLong(req.getParameter("id")), me.getId());
		if (s == null) {
			WebUtils.flash(req, "warning", I18n.t(req, "error.ai.notFound"));
			resp.sendRedirect(req.getContextPath() + BASE);
			return;
		}
		req.setAttribute("s", s);
		req.setAttribute("available", aiService.isAvailable());
		req.setAttribute("mock", aiService.isMock());
		req.setAttribute("quickUrl", quickUrl(s));
		req.setAttribute("maxInput", AiServiceLocal.MAX_INPUT);
		req.setAttribute("maxQuestions", AiServiceLocal.MAX_QUESTIONS);
		req.setAttribute(DRAFT, req.getSession().getAttribute(DRAFT));
		req.getSession().removeAttribute(DRAFT);
		forward(req, resp, "chat.jsp");
	}

	/**
	 * Trang dự phòng. Lỗi đọc dữ liệu cũng không làm trang hỏng: hiện
	 * danh sách rỗng.
	 */
	private void showQuick(HttpServletRequest req, HttpServletResponse resp,
			String group, BigDecimal budget, String style, String reason)
			throws ServletException, IOException {
		fallbackAttributes(req, group, budget, style, reason);
		forward(req, resp, "quick.jsp");
	}

	private void fallbackAttributes(HttpServletRequest req, String group,
			BigDecimal budget, String style, String reason) {
		AiPicks picks;
		List<String> styles;
		try {
			picks = aiService.quickPicks(group, style, budget);
			styles = productService.listStyles();
		} catch (RuntimeException e) {
			LOG.log(Level.WARNING, "AI quickPicks failed", e);
			picks = new AiPicks(CatalogUtil.isOneOf(AiServiceLocal.GROUPS,
					group) ? group : "HOME", null, null, List.of());
			styles = List.of();
		}
		req.setAttribute("picks", picks);
		req.setAttribute("styles", styles);
		req.setAttribute("available", aiService.isAvailable());
		req.setAttribute("mock", aiService.isMock());
		req.setAttribute("reason", reason);
	}

	private void start(HttpServletRequest req, HttpServletResponse resp,
			SessionUser me) throws ServletException, IOException {
		AiForm form = new AiForm();
		form.setSpaceGroup(req.getParameter("spaceGroup"));
		form.setArea(req.getParameter("area"));
		form.setBudget(req.getParameter("budget"));
		form.setStyle(req.getParameter("style"));
		form.setPeople(req.getParameter("people"));
		form.setQuestion(req.getParameter("question"));
		try {
			Long id = aiService.start(me.getId(), form, I18n.lang(req));
			resp.sendRedirect(req.getContextPath() + BASE + "/view?id=" + id);
		} catch (BusinessException e) {
			if (AiServiceLocal.FALLBACK_ERRORS.contains(e.getMessage())) {
				WebUtils.flash(req, "warning", I18n.message(req, e));
				resp.sendRedirect(req.getContextPath() + quickUrl(
						form.getSpaceGroup(), form.getBudget(),
						form.getStyle()));
				return;
			}
			I18n.showErrors(req, e);
			showForm(req, resp, form);
		}
	}

	private void send(HttpServletRequest req, HttpServletResponse resp,
			SessionUser me) throws ServletException, IOException {
		boolean ajax = "fetch".equals(req.getHeader("X-Requested-With"));
		Long id = WebUtils.parseLong(req.getParameter("id"));
		String text = req.getParameter("text");
		try {
			List<AiMessage> turn = aiService.send(id, me.getId(), text,
					I18n.lang(req));
			if (ajax) {
				req.setAttribute("turn", turn);
				req.setAttribute("s", turn.get(0).getSession());
				forward(req, resp, "_turn.jsp");
				return;
			}
			resp.sendRedirect(req.getContextPath() + BASE + "/view?id=" + id
					+ "#end");
		} catch (BusinessException e) {
			AiSession s = AiServiceLocal.FALLBACK_ERRORS
					.contains(e.getMessage())
					? aiService.findMine(id, me.getId()) : null;
			if (s != null) {
				fallback(req, resp, s, text, e, ajax);
			} else {
				reject(req, resp, e, text, id, ajax);
			}
		}
	}

	/** AI lỗi hoặc hết lượt: trả khối dự phòng theo bộ lọc của phiên. */
	private void fallback(HttpServletRequest req, HttpServletResponse resp,
			AiSession s, String text, BusinessException e, boolean ajax)
			throws ServletException, IOException {
		String reason = I18n.message(req, e);
		if (!ajax) {
			WebUtils.flash(req, "warning", reason);
			resp.sendRedirect(req.getContextPath() + quickUrl(s));
			return;
		}
		fallbackAttributes(req, s.getSpaceGroup(), s.getBudget(),
				s.getStyle(), reason);
		req.setAttribute("question", text);
		forward(req, resp, "_fallback.jsp");
	}

	/** Lỗi thường (đang chờ, câu sai...): báo lỗi, giữ chữ khách gõ. */
	private void reject(HttpServletRequest req, HttpServletResponse resp,
			BusinessException e, String text, Long id, boolean ajax)
			throws IOException {
		String msg = AccountAppointmentServlet.firstError(req, e);
		if (ajax) {
			resp.setStatus(422);
			resp.setContentType("text/plain; charset=UTF-8");
			resp.getWriter().write(msg);
			return;
		}
		WebUtils.flash(req, "danger", msg);
		req.getSession().setAttribute(DRAFT, text);
		resp.sendRedirect(req.getContextPath() + BASE + "/view?id=" + id);
	}

	private void addToCart(HttpServletRequest req, HttpServletResponse resp,
			SessionUser me, IntSupplier add, String back)
			throws IOException {
		try {
			int n = add.getAsInt();
			req.getSession().setAttribute(CartCountFilter.ATTR,
					cartService.count(me.getId()));
			WebUtils.flash(req, "success", I18n.t(req, "ai.flash.added", n));
			resp.sendRedirect(req.getContextPath() + "/cart");
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger",
					AccountAppointmentServlet.firstError(req, e));
			resp.sendRedirect(req.getContextPath() + back);
		}
	}

	private static String quickUrl(AiSession s) {
		return quickUrl(s.getSpaceGroup(), s.getBudget() == null ? null
				: s.getBudget().toPlainString(), s.getStyle());
	}

	private static String quickUrl(String group, String budget,
			String style) {
		StringBuilder url = new StringBuilder(BASE + "/quick?group=")
				.append(enc(group));
		if (budget != null) {
			url.append("&budget=").append(enc(budget));
		}
		if (style != null) {
			url.append("&style=").append(enc(style));
		}
		return url.toString();
	}

	private static String enc(String s) {
		return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8);
	}

	private static void forward(HttpServletRequest req,
			HttpServletResponse resp, String page)
			throws ServletException, IOException {
		req.getRequestDispatcher(VIEW + page).forward(req, resp);
	}
}
