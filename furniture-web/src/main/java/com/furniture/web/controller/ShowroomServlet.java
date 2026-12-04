//---------------------------- MAIN ----------------------------//
//  Filename		:	ShowroomServlet.java
//  Purpose			:	Trang danh sach showroom cho khach (F11)
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.service.ShowroomServiceLocal;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * GET /showrooms: các showroom đang hoạt động (địa chỉ, giờ mở cửa,
 * bản đồ) kèm nút Đặt lịch. Không cần đăng nhập.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "ShowroomServlet", urlPatterns = "/showrooms")
public class ShowroomServlet extends HttpServlet {

	private static final String VIEW = "/WEB-INF/views/showroom/list.jsp";

	@EJB
	private ShowroomServiceLocal showroomService;

	/**
	 * Hiện danh sách showroom.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("showrooms", showroomService.listActive());
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}
}
