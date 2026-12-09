//---------------------------- MAIN ----------------------------//
//  Filename		:	CheckoutServlet.java
//  Purpose			:	Trang thanh toan: chon dia chi, ma giam gia, cach
//						thanh toan, dat hang; nhan ket qua VNPAY (F5, F6, F7)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.CheckoutForm;
import com.furniture.dto.CheckoutSummary;
import com.furniture.dto.SessionUser;
import com.furniture.entity.Order;
import com.furniture.entity.Payment;
import com.furniture.exception.BusinessException;
import com.furniture.service.AddressServiceLocal;
import com.furniture.service.OrderServiceLocal;
import com.furniture.web.filter.CartCountFilter;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.Vnpay;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;


/**
 * Thanh toán (phải đăng nhập, AuthFilter chặn).
 *
 *  GET  /checkout?addressId=&coupon=   tóm tắt đơn (đổi địa chỉ / áp mã
 *                                     bằng form GET, chưa ghi gì)
 *  POST /checkout/place                đặt hàng; VNPAY thì chuyển sang
 *                                     trang thanh toán VNPAY
 *  POST /checkout/pay                  trả lại qua VNPAY cho đơn chưa trả
 *  GET  /checkout/vnpay-return         VNPAY đưa khách về: kiểm chữ ký,
 *                                     ghi kết quả, mở trang chi tiết đơn
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "CheckoutServlet",
		urlPatterns = {"/checkout", "/checkout/*"})
public class CheckoutServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String VIEW = "/WEB-INF/views/shop/checkout.jsp";
	private static final String ORDER_VIEW = "/account/orders/view?id=";

	@EJB
	private OrderServiceLocal orderService;

	@EJB
	private AddressServiceLocal addressService;

	/**
	 * Trang thanh toán, hoặc nhận khách VNPAY trả về.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		switch (WebUtils.action(req)) {
			case "/" -> {
				CheckoutForm form = new CheckoutForm();
				form.setAddressId(WebUtils.parseLong(
						req.getParameter("addressId")));
				form.setCouponCode(req.getParameter("coupon"));
				form.setNote(req.getParameter("note"));
				if (req.getParameter("paymentMethod") != null) {
					form.setPaymentMethod(req.getParameter("paymentMethod"));
				}
				show(req, resp, form);
			}
			case "/vnpay-return" -> vnpayReturn(req, resp);
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Đặt hàng / trả lại qua VNPAY.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		switch (WebUtils.action(req)) {
			case "/place" -> place(req, resp);
			case "/pay" -> pay(req, resp);
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Đặt hàng; lỗi thì hiện lại trang thanh toán kèm lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void place(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		CheckoutForm form = new CheckoutForm();
		Order o;

		form.setAddressId(WebUtils.parseLong(req.getParameter("addressId")));
		form.setCouponCode(req.getParameter("coupon"));
		form.setPaymentMethod(req.getParameter("paymentMethod"));
		form.setNote(req.getParameter("note"));
		if ("VNPAY".equals(form.getPaymentMethod()) && !Vnpay.isConfigured()) {
			req.setAttribute("error", I18n.t(req, "error.vnpay.notConfigured"));
			show(req, resp, form);
			return;
		}
		try {
			o = orderService.placeOrder(me.getId(), form);
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			show(req, resp, form);
			return;
		}
		req.getSession().setAttribute(CartCountFilter.ATTR, 0);
		if ("VNPAY".equals(o.getPaymentMethod())) {
			Payment p = o.getPayments().get(o.getPayments().size() - 1);
			resp.sendRedirect(Vnpay.payUrl(req, p.getTxnRef(), p.getAmount(),
					"Thanh toan don " + o.getCode()));
			return;
		}
		WebUtils.flash(req, "success",
				I18n.t(req, "checkout.flash.placed", o.getCode()));
		resp.sendRedirect(req.getContextPath() + ORDER_VIEW + o.getId());
	}

	/**
	 * Trả lại qua VNPAY cho đơn VNPAY chưa thanh toán.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void pay(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		SessionUser me = WebUtils.currentUser(req);
		Long id = WebUtils.parseLong(req.getParameter("id"));

		if (!Vnpay.isConfigured()) {
			WebUtils.flash(req, "danger",
					I18n.t(req, "error.vnpay.notConfigured"));
			resp.sendRedirect(req.getContextPath() + ORDER_VIEW + id);
			return;
		}
		try {
			Payment p = orderService.newVnpayPayment(id, me.getId());
			resp.sendRedirect(Vnpay.payUrl(req, p.getTxnRef(), p.getAmount(),
					"Thanh toan don " + p.getOrder().getCode()));
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger", I18n.message(req, e));
			resp.sendRedirect(req.getContextPath() + ORDER_VIEW + id);
		}
	}

	/**
	 * VNPAY đưa khách về: kiểm chữ ký, ghi kết quả (IPN có thể đã ghi
	 * trước), rồi mở trang chi tiết đơn kèm thông báo.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void vnpayReturn(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		Map<String, String> p = Vnpay.params(req);
		Payment pay = orderService.findPayment(p.get("vnp_TxnRef"));
		boolean ok = Vnpay.isSuccess(p);

		if (pay == null || !Vnpay.verify(p)) {
			WebUtils.flash(req, "danger", I18n.t(req, "error.vnpay.badSign"));
			resp.sendRedirect(req.getContextPath() + "/account/orders");
			return;
		}
		orderService.confirmVnpay(p.get("vnp_TxnRef"), Vnpay.amount(p), ok,
				p.get("vnp_BankCode"), p.toString());
		WebUtils.flash(req, ok ? "success" : "warning", I18n.t(req, ok
				? "checkout.flash.paid" : "checkout.flash.payFailed",
				pay.getOrder().getCode()));
		resp.sendRedirect(req.getContextPath() + ORDER_VIEW
				+ pay.getOrder().getId());
	}

	/**
	 * Hiện trang thanh toán với tóm tắt đơn.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu đang chọn
	 */
	private void show(HttpServletRequest req, HttpServletResponse resp,
			CheckoutForm form) throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		CheckoutSummary sum = orderService.summarize(me.getId(),
				form.getAddressId(), form.getCouponCode());

		if (sum.getItems().isEmpty()) {
			resp.sendRedirect(req.getContextPath() + "/cart");
			return;
		}
		if (sum.getCouponError() != null) {
			req.setAttribute("couponError", I18n.t(req, sum.getCouponError(),
					sum.getCouponErrorArgs()));
		}
		if (sum.getShippingError() != null) {
			req.setAttribute("shippingError",
					I18n.t(req, sum.getShippingError()));
		}
		req.setAttribute("sum", sum);
		req.setAttribute("form", form);
		req.setAttribute("addresses", addressService.listByUser(me.getId()));
		req.setAttribute("vnpayReady", Vnpay.isConfigured());
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}
}
