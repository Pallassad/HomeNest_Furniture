//---------------------------- MAIN ----------------------------//
//  Filename		:	Uploads.java
//  Purpose			:	Luu form kem anh tai len (dung chung cac servlet)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.util;

import com.furniture.exception.BusinessException;
import com.furniture.service.UploadServiceLocal;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;


/**
 * Lưu form có kèm ảnh tải lên, dùng chung cho các servlet quản trị
 * (bài viết, banner; sau này sản phẩm, bảo hành).
 *
 * Thứ tự: lưu ảnh mới (nếu có) -> gọi EJB lưu dữ liệu -> thành công
 * thì xóa ảnh cũ bị thay; EJB báo lỗi thì xóa ảnh vừa tải để không
 * sinh file rác.
 * @author Nguyen Ngoc Tuong Vy
 */
public final class Uploads {

	/**
	 * Thao tác lưu dữ liệu, nhận link ảnh vừa tải (null nếu người dùng
	 * không chọn ảnh mới).
	 * @param <T> kiểu kết quả
	 * @author Nguyen Ngoc Tuong Vy
	 */
	@FunctionalInterface
	public interface Save<T> {

		/**
		 * Lưu dữ liệu.
		 * @author Nguyen Ngoc Tuong Vy
		 * @param uploadedUrl link ảnh mới, hoặc null
		 * @return kết quả lưu
		 */
		T run(String uploadedUrl);
	}

	/**
	 * Thao tác lưu dữ liệu, nhận danh sách link ảnh vừa tải.
	 * @param <T> kiểu kết quả
	 * @author Nguyen Ngoc Tuong Vy
	 */
	@FunctionalInterface
	public interface SaveAll<T> {

		/**
		 * Lưu dữ liệu.
		 * @author Nguyen Ngoc Tuong Vy
		 * @param urls link các ảnh mới (rỗng nếu không chọn ảnh)
		 * @return kết quả lưu
		 */
		T run(List<String> urls);
	}

	/**
	 * Lớp tiện ích, không cho tạo đối tượng.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	private Uploads() {
	}

	/**
	 * Lưu ảnh của ô file (nếu có) rồi chạy thao tác lưu dữ liệu.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param <T> kiểu kết quả
	 * @param req request multipart (servlet có @MultipartConfig)
	 * @param uploads EJB lưu ảnh
	 * @param field tên ô input type=file; lỗi ảnh báo vào đúng ô này
	 * @param folder thư mục con (VD "posts")
	 * @param oldUrl ảnh cũ, bị xóa khi lưu thành công với ảnh mới
	 * @param save thao tác lưu dữ liệu
	 * @return kết quả của thao tác lưu
	 * @throws IOException lỗi đọc file tải lên
	 * @throws ServletException request không phải multipart
	 */
	public static <T> T save(HttpServletRequest req,
			UploadServiceLocal uploads, String field, String folder,
			String oldUrl, Save<T> save)
			throws IOException, ServletException {
		Part part = req.getPart(field);
		String url = null;
		if (part != null && part.getSize() > 0) {
			try (InputStream in = part.getInputStream()) {
				url = uploads.save(folder, in);
			} catch (BusinessException e) {
				throw BusinessException.field(field, e.getMessage());
			}
		}
		try {
			T result = save.run(url);
			if (url != null && !url.equals(oldUrl)) {
				uploads.delete(oldUrl);
			}
			return result;
		} catch (BusinessException e) {
			uploads.delete(url);
			throw e;
		}
	}

	/**
	 * Lưu nhiều ảnh của ô file (có multiple) rồi chạy thao tác lưu dữ
	 * liệu. Vượt số ảnh tối đa thì báo trước khi lưu file nào; lỗi ở bất
	 * kỳ bước nào thì xóa hết ảnh vừa lưu.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param <T> kiểu kết quả
	 * @param req request multipart (servlet có @MultipartConfig)
	 * @param uploads EJB lưu ảnh
	 * @param field tên ô input type=file; lỗi ảnh báo vào đúng ô này
	 * @param folder thư mục con (VD "reviews")
	 * @param max số ảnh tối đa
	 * @param tooManyKey khóa lỗi khi chọn quá số ảnh
	 * @param save thao tác lưu dữ liệu
	 * @return kết quả của thao tác lưu
	 * @throws IOException lỗi đọc file tải lên
	 * @throws ServletException request không phải multipart
	 */
	public static <T> T saveAll(HttpServletRequest req,
			UploadServiceLocal uploads, String field, String folder,
			int max, String tooManyKey, SaveAll<T> save)
			throws IOException, ServletException {
		List<Part> parts = req.getParts().stream()
				.filter(p -> field.equals(p.getName()) && p.getSize() > 0)
				.toList();
		if (parts.size() > max) {
			throw BusinessException.field(field, tooManyKey);
		}
		List<String> urls = new ArrayList<>();
		try {
			for (Part part : parts) {
				try (InputStream in = part.getInputStream()) {
					urls.add(uploads.save(folder, in));
				}
			}
		} catch (IOException | RuntimeException e) {
			urls.forEach(uploads::delete);
			if (e instanceof BusinessException) {
				throw BusinessException.field(field, e.getMessage());
			}
			throw e;
		}
		try {
			return save.run(urls);
		} catch (RuntimeException e) {
			urls.forEach(uploads::delete);
			throw e;
		}
	}
}
