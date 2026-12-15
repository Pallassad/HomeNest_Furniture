//---------------------------- MAIN ----------------------------//
//  Filename		:	AccountWishlistServlet.java
//  Purpose			:	Danh sach yeu thich cua khach: xem, thich / bo
//						thich, bo khoi danh sach (F6)
//  Create date		:	15/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.SessionUser;
import com.furniture.exception.BusinessException;
import com.furniture.service.WishlistServiceLocal;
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


/**
 * Danh sách yêu thích (dưới /account nên AuthFilter bắt đăng nhập).
 *
 *  GET  /account/wishlist          xem danh sách
 *  POST /account/wishlist/toggle   thích / bỏ thích (productId, back)
 *  POST /account/wishlist/remove   bỏ khỏi danh sách (productId)
 * Sau mỗi lần đổi, ghi lại tập mã sản phẩm "wishIds" trong session để
 * tô nút tim trên các trang.
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "AccountWishlistServlet",
		urlPatterns = {"/account/wishlist", "/account/wishlist/*"})
public class AccountWishlistServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String VIEW = "/WEB-INF/views/account/wishlist.jsp";
	private static final String LIST = "/account/wishlist";

	@EJB
	private WishlistServiceLocal wishlistService;

	/**
	 * Xem danh sách. GET /toggle (sau khi đăng nhập lại) cũng về đây.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);

		if (!"/".equals(WebUtils.action(req))) {
			resp.sendRedirect(req.getContextPath() + LIST);
			return;
		}
		req.setAttribute("accountTab", "wishlist");
		req.setAttribute("items", wishlistService.list(me.getId()));
		req.getSession().setAttribute(CartCountFilter.WISH_ATTR,
				wishlistService.productIds(me.getId()));
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}

	/**
	 * Thích / bỏ thích, bỏ khỏi danh sách.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		Long productId = WebUtils.parseLong(req.getParameter("productId"));
		String back = req.getParameter("back");

		back = WebUtils.isSafeRedirect(back) ? back : LIST;
		try {
			switch (WebUtils.action(req)) {
				case "/toggle" -> WebUtils.flash(req, "success", I18n.t(req,
						wishlistService.toggle(me.getId(), productId)
								? "wishlist.flash.added"
								: "wishlist.flash.removed"));
				case "/remove" -> {
					wishlistService.remove(me.getId(), productId);
					WebUtils.flash(req, "success",
							I18n.t(req, "wishlist.flash.removed"));
					back = LIST;
				}
				default -> {
					resp.sendError(HttpServletResponse.SC_NOT_FOUND);
					return;
				}
			}
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger", I18n.message(req, e));
		}
		req.getSession().setAttribute(CartCountFilter.WISH_ATTR,
				wishlistService.productIds(me.getId()));
		resp.sendRedirect(req.getContextPath() + back);
	}
}
