//---------------------------- MAIN ----------------------------//
//  Filename		:	RentalCatalogServlet.java
//  Purpose			:	Trang noi that cho thue cho khach (khong can
//						dang nhap)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.service.RentalServiceLocal;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Danh sách nội thất cho thuê theo tháng. Bấm "Thuê" thì sang
 * /account/rentals/new (phải đăng nhập).
 *
 *  GET /rentals    các món đang cho thuê
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "RentalCatalogServlet", urlPatterns = {"/rentals"})
public class RentalCatalogServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String VIEW = "/WEB-INF/views/shop/rentals.jsp";

	@EJB
	private RentalServiceLocal rentalService;

	/**
	 * Hiện các món đang cho thuê.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("items", rentalService.listRentable(null));
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}
}
