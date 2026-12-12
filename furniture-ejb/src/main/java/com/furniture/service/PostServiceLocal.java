//---------------------------- MAIN ----------------------------//
//  Filename		:	PostServiceLocal.java
//  Purpose			:	Interface @Local cua PostService (F10)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	09/12/2026
//  Content			:	Gan khong gian, san pham vao bai; loc bai (F10)
//  ChangedSign		:	@vy

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.PostForm;
import com.furniture.entity.Post;
import com.furniture.entity.Product;
import com.furniture.entity.Space;

import jakarta.ejb.Local;

import java.util.List;


/**
 * Interface @Local: bài viết cảm hứng (Nhóm 4, F10).
 * Đọc bài đã đăng: ai cũng gọi được. Ghi: khu /admin/posts (STAFF,
 * ADMIN).
 * @author Nguyen Ngoc Tuong Vy
 */
@Local
public interface PostServiceLocal {

	/** Số sản phẩm tối đa gắn vào 1 bài (2 hàng x 4 thẻ). */
	int MAX_PRODUCTS = 8;

	/**
	 * Tìm bài viết cho trang quản trị (mọi trạng thái), mới sửa trước.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param keyword từ khóa trong tiêu đề hoặc slug, có thể null
	 * @param status DRAFT / PUBLISHED / HIDDEN, null = tất cả
	 * @param page trang cần lấy (từ 1)
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Post> search(String keyword, String status, int page,
			int size);

	/**
	 * Bài đã đăng cho trang khách, mới đăng trước.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param spaceId chỉ lấy bài của không gian này, null = tất cả
	 * @param page trang cần lấy (từ 1)
	 * @param size số bài mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Post> listPublished(Long spaceId, int page, int size);

	/**
	 * Mã các sản phẩm đã gắn vào bài (kể cả sản phẩm nay đang ẩn).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param postId mã bài
	 * @return danh sách mã sản phẩm
	 */
	List<Long> productIds(Long postId);

	/**
	 * Sản phẩm đã gắn mà khách đang xem được, xếp theo tên.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param postId mã bài
	 * @return danh sách sản phẩm, rỗng nếu không có
	 */
	List<Product> visibleProducts(Long postId);

	/**
	 * Các không gian đang có bài đã đăng (cho nút lọc ở /posts).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return danh sách không gian
	 */
	List<Space> listPublishedSpaces();

	/**
	 * Vài bài mới đăng nhất (trang chủ, cuối trang đọc bài).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param limit số bài tối đa
	 * @return danh sách bài
	 */
	List<Post> latestPublished(int limit);

	/**
	 * Tìm bài theo mã (mọi trạng thái, dùng ở trang quản trị).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 * @return bài viết, hoặc null
	 */
	Post findById(Long id);

	/**
	 * Tìm bài đã đăng theo slug (trang đọc bài của khách).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param slug slug trên URL
	 * @return bài viết, hoặc null nếu không có / chưa đăng
	 */
	Post findPublished(String slug);

	/**
	 * Thêm bài viết.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param form dữ liệu form
	 * @param authorId mã người đang đăng nhập
	 * @return bài vừa thêm
	 */
	Post create(PostForm form, Long authorId);

	/**
	 * Sửa bài viết.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 * @param form dữ liệu form
	 * @return bài sau khi sửa
	 */
	Post update(Long id, PostForm form);

	/**
	 * Đổi trạng thái (đăng / ẩn / về nháp). Lần đầu đăng thì ghi
	 * published_at.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 * @param status trạng thái mới
	 * @return bài sau khi đổi
	 */
	Post changeStatus(Long id, String status);

	/**
	 * Xóa bài nháp / đã ẩn. Bài đang đăng thì chỉ ẩn, tránh link khách
	 * đã lưu bị hỏng đột ngột.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 * @return true nếu đã xóa hẳn, false nếu chỉ ẩn
	 */
	boolean delete(Long id);

	/**
	 * Tăng lượt xem thêm 1.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 */
	void addView(Long id);
}
