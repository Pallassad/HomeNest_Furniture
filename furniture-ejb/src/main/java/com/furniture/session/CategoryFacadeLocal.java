//---------------------------- MAIN ----------------------------//
//  Filename		:	CategoryFacadeLocal.java
//  Purpose			:	Interface @Local cho CategoryFacade (CRUD
//						Category)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Category;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean CategoryFacade.
 * @author Nhom 6
 */
@Local
public interface CategoryFacadeLocal {

	/**
	 * Thêm mới một Category.
	 * @author Nhom 6
	 * @param category Category cần thêm
	 */
	void create(Category category);

	/**
	 * Cập nhật một Category.
	 * @author Nhom 6
	 * @param category Category đã sửa
	 * @return Category sau khi cập nhật
	 */
	Category edit(Category category);

	/**
	 * Xóa một Category.
	 * @author Nhom 6
	 * @param category Category cần xóa
	 */
	void remove(Category category);

	/**
	 * Tìm Category theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Category tìm thấy, hoặc null
	 */
	Category find(Object id);

	/**
	 * Lấy tất cả Category.
	 * @author Nhom 6
	 * @return danh sách Category
	 */
	List<Category> findAll();

	/**
	 * Lấy Category theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Category trong khoảng
	 */
	List<Category> findRange(int[] range);

	/**
	 * Đếm số Category.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
