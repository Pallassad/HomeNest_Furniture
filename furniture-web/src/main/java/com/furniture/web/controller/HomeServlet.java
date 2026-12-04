//---------------------------- MAIN ----------------------------//
//  Filename		:	HomeServlet.java
//  Purpose			:	Servlet hien thi trang chu cho khach
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	03/12/2026
//  Content			:	Lay banner dang chay va bai viet moi (F10)
//  ChangedSign		:	@vy
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Nguyen Van Dang
//  Edit date		:	03/12/2026
//  Content			:	Lay 4 san pham moi nhat cho khoi Hang moi ve
//  ChangedSign		:	@nvdang

package com.furniture.web.controller;

import com.furniture.service.BannerServiceLocal;
import com.furniture.service.PostServiceLocal;
import com.furniture.service.ProductServiceLocal;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Trang chủ khách hàng – trang đầu tiên khi mở http://localhost:8080/furniture
 * @author Nhom 6
 */
@WebServlet(name = "HomeServlet", urlPatterns = {"", "/home"})
public class HomeServlet extends HttpServlet {

	/** Số bài viết hiện ở mục "Cảm hứng" trên trang chủ. */
	private static final int HOME_POSTS = 3;
	/** Số sản phẩm ở khối "Hàng mới về" (@nvdang). */
	private static final int NEW_PRODUCTS = 4;

	@EJB
	private BannerServiceLocal bannerService;

	@EJB
	private PostServiceLocal postService;

	@EJB
	private ProductServiceLocal productService;

	/**
	 * Hiển thị trang chủ khách hàng kèm banner đang chạy và bài viết
	 * mới đăng (@vy), 4 sản phẩm mới nhất (@nvdang).
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("banners", bannerService.listLive());
		req.setAttribute("posts", postService.latestPublished(HOME_POSTS));
		// @nvdang: khối Hàng mới về; CSDL trống thì JSP giữ thẻ mẫu
		req.setAttribute("newProducts", productService.browse(null, 1,
				NEW_PRODUCTS).getItems());
		req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
	}
}
