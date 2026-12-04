//---------------------------- MAIN ----------------------------//
//  Filename		:	PostFacadeLocal.java
//  Purpose			:	Interface @Local cho PostFacade (CRUD Post)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Post;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean PostFacade.
 * @author Nhom 6
 */
@Local
public interface PostFacadeLocal {

	/**
	 * Thêm mới một Post.
	 * @author Nhom 6
	 * @param post Post cần thêm
	 */
	void create(Post post);

	/**
	 * Cập nhật một Post.
	 * @author Nhom 6
	 * @param post Post đã sửa
	 * @return Post sau khi cập nhật
	 */
	Post edit(Post post);

	/**
	 * Xóa một Post.
	 * @author Nhom 6
	 * @param post Post cần xóa
	 */
	void remove(Post post);

	/**
	 * Tìm Post theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Post tìm thấy, hoặc null
	 */
	Post find(Object id);

	/**
	 * Lấy tất cả Post.
	 * @author Nhom 6
	 * @return danh sách Post
	 */
	List<Post> findAll();

	/**
	 * Lấy Post theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Post trong khoảng
	 */
	List<Post> findRange(int[] range);

	/**
	 * Đếm số Post.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
