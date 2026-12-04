//---------------------------- MAIN ----------------------------//
//  Filename		:	UploadServlet.java
//  Purpose			:	Tra anh da tai len cho trinh duyet
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.service.UploadServiceLocal;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


/**
 * Trả ảnh đã tải lên (nằm ngoài file WAR) cho trình duyệt.
 *
 *  GET /uploads/{thư mục}/{tên file}
 *
 * UploadService.resolve chỉ nhận tên file do chính nó tạo ra, nên
 * không đọc được file nào khác trên máy chủ (chặn ../).
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "UploadServlet", urlPatterns = "/uploads/*")
public class UploadServlet extends HttpServlet {

	/** Ảnh có tên ngẫu nhiên, không đổi nội dung: cho cache 7 ngày. */
	private static final String CACHE = "public, max-age=604800";

	@EJB
	private UploadServiceLocal uploadService;

	/**
	 * Gửi file ảnh, không có thì 404.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String p = req.getPathInfo();
		Path file = p == null ? null : uploadService.resolve(p.substring(1));
		if (file == null) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		String type = getServletContext().getMimeType(file.toString());
		resp.setContentType(type == null ? "application/octet-stream"
				: type);
		resp.setContentLengthLong(Files.size(file));
		resp.setHeader("Cache-Control", CACHE);
		resp.setHeader("X-Content-Type-Options", "nosniff");
		Files.copy(file, resp.getOutputStream());
	}
}
