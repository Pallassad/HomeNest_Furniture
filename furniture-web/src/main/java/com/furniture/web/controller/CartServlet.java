//---------------------------- MAIN ----------------------------//
//  Filename		:	CartServlet.java
//  Purpose			:	Gio hang cua khach: xem, them, sua so luong, xoa (F6)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.SessionUser;
import com.furniture.exception.BusinessException;
import com.furniture.service.CartServiceLocal;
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
 * Giỏ hàng (phải đăng nhập, AuthFilter chặn).
 *
 *  GET  /cart            xem giỏ
 *  POST /cart/add        thêm (variantId, qty), quay lại trang trước
 *  POST /cart/update     đổi số lượng (variantId, qty; 0 = xóa)
 *  POST /cart/remove     xóa 1 món (variantId)
 * Sau mỗi lần đổi, ghi tổng số món vào session "cartCount" cho đầu trang.
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "CartServlet", urlPatterns = {"/cart", "/cart/*"})
public class CartServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String VIEW = "/WEB-INF/views/shop/cart.jsp";
	private static final String CART = "/cart";

	@EJB
	private CartServiceLocal cartService;

	/**
	 * Xem giỏ. GET /cart/add (sau khi đăng nhập lại) cũng về giỏ.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);

		if (!"/".equals(WebUtils.action(req))) {
			resp.sendRedirect(req.getContextPath() + CART);
			return;
		}
		req.setAttribute("items", cartService.list(me.getId()));
		req.getSession().setAttribute(CartCountFilter.ATTR,
				cartService.count(me.getId()));
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}

	/**
	 * Thêm, đổi số lượng, xóa.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		// Trang sản phẩm gửi ô chọn biến thể tên "variant"
		Long variantId = WebUtils.parseLong(req.getParameter(
				req.getParameter("variantId") != null ? "variantId" : "variant"));
		int qty = WebUtils.parseInt(req.getParameter("qty"), 1);
		String back = CART;
		int count;

		try {
			switch (WebUtils.action(req)) {
				case "/add" -> {
					count = cartService.add(me.getId(), variantId, qty);
					WebUtils.flash(req, "success",
							I18n.t(req, "cart.flash.added"));
					back = WebUtils.isSafeRedirect(req.getParameter("back"))
							? req.getParameter("back") : CART;
				}
				case "/update" -> count = cartService.update(me.getId(),
						variantId, qty);
				case "/remove" -> {
					count = cartService.update(me.getId(), variantId, 0);
					WebUtils.flash(req, "success",
							I18n.t(req, "cart.flash.removed"));
				}
				default -> {
					resp.sendError(HttpServletResponse.SC_NOT_FOUND);
					return;
				}
			}
			req.getSession().setAttribute(CartCountFilter.ATTR, count);
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger", I18n.message(req, e));
			if ("/add".equals(WebUtils.action(req))
					&& WebUtils.isSafeRedirect(req.getParameter("back"))) {
				back = req.getParameter("back");
			}
		}
		resp.sendRedirect(req.getContextPath() + back);
	}
}
