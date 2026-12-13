//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminReviewServlet.java
//  Purpose			:	Xem, loc, an / hien danh gia trong khu quan tri
//						(F10)
//  Create date		:	12/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.service.ReviewServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Quản lý đánh giá. STAFF: xem, tìm, lọc; ẩn / hiện chỉ ADMIN.
 *
 *  GET  /admin/reviews?q=&amp;stars=&amp;status=&amp;page=   danh sách
 *  POST /admin/reviews/hide   ẩn (id, back) - ADMIN
 *  POST /admin/reviews/show   hiện lại (id, back) - ADMIN
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "AdminReviewServlet", urlPatterns = "/admin/reviews/*")
public class AdminReviewServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/reviews/list.jsp";
	private static final String LIST = "/admin/reviews";
	private static final int PAGE_SIZE = 20;

	@EJB
	private ReviewServiceLocal reviewService;

	/**
	 * Danh sách đánh giá có tìm kiếm và lọc.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		if (!"/".equals(action(req))) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		String q = req.getParameter("q");
		String status = req.getParameter("status");
		Integer stars = WebUtils.parseInt(req.getParameter("stars"), 0);

		req.setAttribute("activeMenu", "reviews");
		req.setAttribute("result", reviewService.search(q,
				stars, status, page(req), PAGE_SIZE));
		req.setAttribute("q", q);
		req.setAttribute("starsFilter", stars);
		req.setAttribute("statusFilter", status);
		req.setAttribute("canModerate", isAdmin(req));
		req.setAttribute("backUrl", req.getQueryString() == null ? LIST
				: LIST + "?" + req.getQueryString());
		render(req, resp, LIST_VIEW);
	}

	/**
	 * Ẩn / hiện lại đánh giá rồi về trang đang xem.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String action = action(req);
		boolean hide = "/hide".equals(action);

		if (!hide && !"/show".equals(action)) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		if (denyUnlessAdmin(req, resp)) {
			return;
		}
		Long id = WebUtils.parseLong(req.getParameter("id"));
		String back = req.getParameter("back");

		runAction(req, resp, WebUtils.isSafeRedirect(back) ? back : LIST,
				() -> I18n.t(req, hide ? "reviews.flash.hidden"
						: "reviews.flash.shown", reviewService
						.setHidden(id, hide).getOrderItem()
						.getProductName()));
	}
}
