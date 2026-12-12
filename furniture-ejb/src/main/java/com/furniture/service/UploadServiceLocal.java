//---------------------------- MAIN ----------------------------//
//  Filename		:	UploadServiceLocal.java
//  Purpose			:	Interface @Local cua UploadService (F2, F10, F12)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import jakarta.ejb.Local;

import java.io.InputStream;
import java.nio.file.Path;


/**
 * Interface @Local: lưu ảnh tải lên ra thư mục ngoài file WAR, để
 * redeploy không mất ảnh. Dùng chung cho F2 (ảnh sản phẩm), F10 (bài
 * viết, banner, đánh giá) và F12 (ảnh bảo hành).
 * Ảnh được phục vụ lại qua đường dẫn /uploads/{thư mục}/{tên file}.
 * @author Nguyen Ngoc Tuong Vy
 */
@Local
public interface UploadServiceLocal {

	/** Dung lượng tối đa một ảnh: 5 MB. */
	long MAX_BYTES = 5L * 1024 * 1024;

	/**
	 * Lưu một ảnh (JPG, PNG, GIF, WEBP, AVIF, BMP; nhận dạng theo
	 * nội dung file, không tin phần đuôi tên). Từ chối SVG và HEIC.
	 * Tên file mới là chuỗi ngẫu nhiên.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param folder thư mục con, chữ thường a–z (VD "posts")
	 * @param in nội dung file
	 * @return đường dẫn để lưu vào CSDL, VD "/uploads/posts/ab12....jpg"
	 */
	String save(String folder, InputStream in);

	/**
	 * Tìm file thật trên đĩa theo phần đường dẫn sau "/uploads/".
	 * Chặn mọi đường dẫn lạ (../, tên không do save() tạo ra).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param relative VD "posts/ab12....jpg"
	 * @return file trên đĩa, hoặc null nếu không hợp lệ / không có
	 */
	Path resolve(String relative);

	/**
	 * Xóa ảnh đã tải lên (bỏ qua link ngoài hoặc null).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param url đường dẫn đã lưu trong CSDL
	 */
	void delete(String url);
}
