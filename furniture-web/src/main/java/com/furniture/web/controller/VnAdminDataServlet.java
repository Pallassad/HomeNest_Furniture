//---------------------------- MAIN ----------------------------//
//  Filename		:	VnAdminDataServlet.java
//  Purpose			:	Tra danh muc tinh/phuong dang JSON cho trinh
//						duyet (GET /data/vn-admin.json)
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.util.VnAdmin;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * GET /data/vn-admin.json: 34 tỉnh và 3.321 phường/xã dạng
 * {"provinces":[{"name":"...","wards":["..."]}]}.
 * Lấy từ VnAdmin (cùng nguồn server dùng để kiểm tra) nên ô chọn trên
 * trình duyệt luôn khớp với kiểm tra phía server.
 * Dữ liệu công khai, cho trình duyệt lưu cache 1 ngày.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "VnAdminDataServlet", urlPatterns = "/data/vn-admin.json")
public class VnAdminDataServlet extends HttpServlet {

	private static final int CACHE_SECONDS = 86400;

	/**
	 * Trả JSON danh mục hành chính.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");
		resp.setHeader("Cache-Control", "public, max-age=" + CACHE_SECONDS);
		resp.setHeader("X-Content-Type-Options", "nosniff");
		resp.getWriter().write(VnAdmin.toJson());
	}
}
