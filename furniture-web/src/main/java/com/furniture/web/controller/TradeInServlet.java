//---------------------------- MAIN ----------------------------//
//  Filename		:	TradeInServlet.java
//  Purpose			:	Trang gioi thieu thu cu doi moi, ai cung xem duoc (F13)
//  Create date		:	14/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.service.TradeInServiceLocal;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Trang giới thiệu chương trình thu cũ đổi mới kèm bảng khung giá đang
 * áp dụng. Khách vãng lai xem được; nút gửi yêu cầu dẫn sang trang cần
 * đăng nhập.
 *
 *  GET /trade-in
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "TradeInServlet", urlPatterns = {"/trade-in"})
public class TradeInServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	@EJB
	private TradeInServiceLocal tradeInService;

	/**
	 * Hiện bảng khung giá các loại đang bật.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("types", tradeInService.listTypes(true));
		req.getRequestDispatcher("/WEB-INF/views/tradein/intro.jsp")
				.forward(req, resp);
	}
}
