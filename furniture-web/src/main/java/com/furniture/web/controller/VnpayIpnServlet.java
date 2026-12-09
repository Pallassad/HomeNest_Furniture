//---------------------------- MAIN ----------------------------//
//  Filename		:	VnpayIpnServlet.java
//  Purpose			:	Nhan thong bao ket qua thanh toan tu may chu VNPAY
//						(IPN), tra loi JSON theo chuan VNPAY (F6)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.service.OrderServiceLocal;
import com.furniture.web.util.Vnpay;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;


/**
 * GET /payment/vnpay-ipn: máy chủ VNPAY gọi (không đăng nhập, không
 * CSRF vì là GET). Kiểm chữ ký rồi ghi kết quả; trả lời
 * {"RspCode":"..","Message":".."}: 97 sai chữ ký, 01 không có giao dịch,
 * 04 sai số tiền, 02 đã xử lý, 00 xong. Chạy trên localhost thì VNPAY
 * không gọi tới được, khi đó trang trả về (/checkout/vnpay-return) ghi.
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "VnpayIpnServlet", urlPatterns = "/payment/vnpay-ipn")
public class VnpayIpnServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final Map<String, String> MESSAGES = Map.of(
			"00", "Confirm Success", "01", "Order not found",
			"02", "Order already confirmed", "04", "Invalid amount",
			"97", "Invalid signature");

	@EJB
	private OrderServiceLocal orderService;

	/**
	 * Nhận IPN.
	 * @author Nguyen Si Minh Nhat
	 * @param req request VNPAY gửi
	 * @param resp response JSON
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Map<String, String> p = Vnpay.params(req);
		String code = "97";

		if (Vnpay.verify(p)) {
			code = orderService.confirmVnpay(p.get("vnp_TxnRef"),
					Vnpay.amount(p), Vnpay.isSuccess(p), p.get("vnp_BankCode"),
					p.toString());
		}
		resp.setContentType("application/json;charset=UTF-8");
		resp.getWriter().write("{\"RspCode\":\"" + code
				+ "\",\"Message\":\"" + MESSAGES.get(code) + "\"}");
	}
}
