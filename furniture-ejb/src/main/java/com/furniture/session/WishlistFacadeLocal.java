//---------------------------- MAIN ----------------------------//
//  Filename		:	WishlistFacadeLocal.java
//  Purpose			:	Interface @Local cho WishlistFacade (CRUD
//						Wishlist)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Wishlist;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean WishlistFacade.
 * @author Nhom 6
 */
@Local
public interface WishlistFacadeLocal {

	/**
	 * Thêm mới một Wishlist.
	 * @author Nhom 6
	 * @param wishlist Wishlist cần thêm
	 */
	void create(Wishlist wishlist);

	/**
	 * Cập nhật một Wishlist.
	 * @author Nhom 6
	 * @param wishlist Wishlist đã sửa
	 * @return Wishlist sau khi cập nhật
	 */
	Wishlist edit(Wishlist wishlist);

	/**
	 * Xóa một Wishlist.
	 * @author Nhom 6
	 * @param wishlist Wishlist cần xóa
	 */
	void remove(Wishlist wishlist);

	/**
	 * Tìm Wishlist theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Wishlist tìm thấy, hoặc null
	 */
	Wishlist find(Object id);

	/**
	 * Lấy tất cả Wishlist.
	 * @author Nhom 6
	 * @return danh sách Wishlist
	 */
	List<Wishlist> findAll();

	/**
	 * Lấy Wishlist theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Wishlist trong khoảng
	 */
	List<Wishlist> findRange(int[] range);

	/**
	 * Đếm số Wishlist.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
