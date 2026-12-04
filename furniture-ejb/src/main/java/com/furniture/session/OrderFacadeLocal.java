//---------------------------- MAIN ----------------------------//
//  Filename		:	OrderFacadeLocal.java
//  Purpose			:	Interface @Local cho OrderFacade (CRUD Order)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Order;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean OrderFacade.
 * @author Nhom 6
 */
@Local
public interface OrderFacadeLocal {

	/**
	 * Thêm mới một Order.
	 * @author Nhom 6
	 * @param order Order cần thêm
	 */
	void create(Order order);

	/**
	 * Cập nhật một Order.
	 * @author Nhom 6
	 * @param order Order đã sửa
	 * @return Order sau khi cập nhật
	 */
	Order edit(Order order);

	/**
	 * Xóa một Order.
	 * @author Nhom 6
	 * @param order Order cần xóa
	 */
	void remove(Order order);

	/**
	 * Tìm Order theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Order tìm thấy, hoặc null
	 */
	Order find(Object id);

	/**
	 * Lấy tất cả Order.
	 * @author Nhom 6
	 * @return danh sách Order
	 */
	List<Order> findAll();

	/**
	 * Lấy Order theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Order trong khoảng
	 */
	List<Order> findRange(int[] range);

	/**
	 * Đếm số Order.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
