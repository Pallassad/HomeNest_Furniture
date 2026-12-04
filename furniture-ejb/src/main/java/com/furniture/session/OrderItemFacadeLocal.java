//---------------------------- MAIN ----------------------------//
//  Filename		:	OrderItemFacadeLocal.java
//  Purpose			:	Interface @Local cho OrderItemFacade (CRUD
//						OrderItem)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.OrderItem;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean OrderItemFacade.
 * @author Nhom 6
 */
@Local
public interface OrderItemFacadeLocal {

	/**
	 * Thêm mới một OrderItem.
	 * @author Nhom 6
	 * @param orderItem OrderItem cần thêm
	 */
	void create(OrderItem orderItem);

	/**
	 * Cập nhật một OrderItem.
	 * @author Nhom 6
	 * @param orderItem OrderItem đã sửa
	 * @return OrderItem sau khi cập nhật
	 */
	OrderItem edit(OrderItem orderItem);

	/**
	 * Xóa một OrderItem.
	 * @author Nhom 6
	 * @param orderItem OrderItem cần xóa
	 */
	void remove(OrderItem orderItem);

	/**
	 * Tìm OrderItem theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return OrderItem tìm thấy, hoặc null
	 */
	OrderItem find(Object id);

	/**
	 * Lấy tất cả OrderItem.
	 * @author Nhom 6
	 * @return danh sách OrderItem
	 */
	List<OrderItem> findAll();

	/**
	 * Lấy OrderItem theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách OrderItem trong khoảng
	 */
	List<OrderItem> findRange(int[] range);

	/**
	 * Đếm số OrderItem.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
