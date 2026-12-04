//---------------------------- MAIN ----------------------------//
//  Filename		:	ReviewFacadeLocal.java
//  Purpose			:	Interface @Local cho ReviewFacade (CRUD
//						Review)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Review;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean ReviewFacade.
 * @author Nhom 6
 */
@Local
public interface ReviewFacadeLocal {

	/**
	 * Thêm mới một Review.
	 * @author Nhom 6
	 * @param review Review cần thêm
	 */
	void create(Review review);

	/**
	 * Cập nhật một Review.
	 * @author Nhom 6
	 * @param review Review đã sửa
	 * @return Review sau khi cập nhật
	 */
	Review edit(Review review);

	/**
	 * Xóa một Review.
	 * @author Nhom 6
	 * @param review Review cần xóa
	 */
	void remove(Review review);

	/**
	 * Tìm Review theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Review tìm thấy, hoặc null
	 */
	Review find(Object id);

	/**
	 * Lấy tất cả Review.
	 * @author Nhom 6
	 * @return danh sách Review
	 */
	List<Review> findAll();

	/**
	 * Lấy Review theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Review trong khoảng
	 */
	List<Review> findRange(int[] range);

	/**
	 * Đếm số Review.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
