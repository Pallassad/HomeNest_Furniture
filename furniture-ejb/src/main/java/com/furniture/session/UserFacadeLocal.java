//---------------------------- MAIN ----------------------------//
//  Filename		:	UserFacadeLocal.java
//  Purpose			:	Interface @Local cho UserFacade (CRUD User)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.User;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean UserFacade.
 * @author Nhom 6
 */
@Local
public interface UserFacadeLocal {

	/**
	 * Thêm mới một User.
	 * @author Nhom 6
	 * @param user User cần thêm
	 */
	void create(User user);

	/**
	 * Cập nhật một User.
	 * @author Nhom 6
	 * @param user User đã sửa
	 * @return User sau khi cập nhật
	 */
	User edit(User user);

	/**
	 * Xóa một User.
	 * @author Nhom 6
	 * @param user User cần xóa
	 */
	void remove(User user);

	/**
	 * Tìm User theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return User tìm thấy, hoặc null
	 */
	User find(Object id);

	/**
	 * Lấy tất cả User.
	 * @author Nhom 6
	 * @return danh sách User
	 */
	List<User> findAll();

	/**
	 * Lấy User theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách User trong khoảng
	 */
	List<User> findRange(int[] range);

	/**
	 * Đếm số User.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
