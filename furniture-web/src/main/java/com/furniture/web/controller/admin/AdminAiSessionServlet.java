//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminAiSessionServlet.java
//  Purpose			:	Quan tri xem lich su tu van AI cua khach (F8)
//  Create date		:	13/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.entity.AiSession;
import com.furniture.service.AiServiceLocal;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Lịch sử tư vấn AI cho STAFF và ADMIN. Chỉ xem, không trả lời thay.
 *
 *  GET /admin/ai-sessions               danh sách (tìm, lọc nhóm)
 *  GET /admin/ai-sessions/view?id=      xem hội thoại
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AdminAiSessionServlet",
		urlPatterns = {"/admin/ai-sessions", "/admin/ai-sessions/*"})
public class AdminAiSessionServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String VIEW = "/WEB-INF/views/admin/ai-sessions/";
	private static final String LIST = "/admin/ai-sessions";
	private static final int PAGE_SIZE = 20;

	@EJB
	private AiServiceLocal aiService;

	/**
	 * Danh sách hoặc xem 1 phiên.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "aiSessions");
		req.setAttribute("mock", aiService.isMock());
		switch (action(req)) {
			case "/" -> {
				String q = req.getParameter("q");
				String group = req.getParameter("group");
				req.setAttribute("result", aiService.search(q, group,
						page(req), PAGE_SIZE));
				req.setAttribute("q", q);
				req.setAttribute("group", group);
				render(req, resp, VIEW + "list.jsp");
			}
			case "/view" -> {
				AiSession s = aiService.findDetail(
						WebUtils.parseLong(req.getParameter("id")));
				if (s == null) {
					flashTo(req, resp, "warning", "error.ai.notFound", LIST);
					return;
				}
				req.setAttribute("s", s);
				render(req, resp, VIEW + "view.jsp");
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Không có thao tác ghi: quay về danh sách.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		redirect(req, resp, LIST);
	}
}
