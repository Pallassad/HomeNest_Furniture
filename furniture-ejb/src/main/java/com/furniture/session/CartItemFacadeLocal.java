//---------------------------- MAIN ----------------------------//
//  Filename		:	CartItemFacadeLocal.java
//  Purpose			:	Interface @Local cho CartItemFacade (CRUD
//						CartItem)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.CartItem;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean CartItemFacade.
 * @author Nhom 6
 */
@Local
public interface CartItemFacadeLocal {

	/**
	 * Thêm mới một CartItem.
	 * @author Nhom 6
	 * @param cartItem CartItem cần thêm
	 */
	void create(CartItem cartItem);

	/**
	 * Cập nhật một CartItem.
	 * @author Nhom 6
	 * @param cartItem CartItem đã sửa
	 * @return CartItem sau khi cập nhật
	 */
	CartItem edit(CartItem cartItem);

	/**
	 * Xóa một CartItem.
	 * @author Nhom 6
	 * @param cartItem CartItem cần xóa
	 */
	void remove(CartItem cartItem);

	/**
	 * Tìm CartItem theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return CartItem tìm thấy, hoặc null
	 */
	CartItem find(Object id);

	/**
	 * Lấy tất cả CartItem.
	 * @author Nhom 6
	 * @return danh sách CartItem
	 */
	List<CartItem> findAll();

	/**
	 * Lấy CartItem theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách CartItem trong khoảng
	 */
	List<CartItem> findRange(int[] range);

	/**
	 * Đếm số CartItem.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
