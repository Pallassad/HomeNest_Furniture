//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingZoneFacadeLocal.java
//  Purpose			:	Interface @Local cho ShippingZoneFacade (CRUD
//						ShippingZone)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.ShippingZone;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean ShippingZoneFacade.
 * @author Nhom 6
 */
@Local
public interface ShippingZoneFacadeLocal {

	/**
	 * Thêm mới một ShippingZone.
	 * @author Nhom 6
	 * @param shippingZone ShippingZone cần thêm
	 */
	void create(ShippingZone shippingZone);

	/**
	 * Cập nhật một ShippingZone.
	 * @author Nhom 6
	 * @param shippingZone ShippingZone đã sửa
	 * @return ShippingZone sau khi cập nhật
	 */
	ShippingZone edit(ShippingZone shippingZone);

	/**
	 * Xóa một ShippingZone.
	 * @author Nhom 6
	 * @param shippingZone ShippingZone cần xóa
	 */
	void remove(ShippingZone shippingZone);

	/**
	 * Tìm ShippingZone theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return ShippingZone tìm thấy, hoặc null
	 */
	ShippingZone find(Object id);

	/**
	 * Lấy tất cả ShippingZone.
	 * @author Nhom 6
	 * @return danh sách ShippingZone
	 */
	List<ShippingZone> findAll();

	/**
	 * Lấy ShippingZone theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách ShippingZone trong khoảng
	 */
	List<ShippingZone> findRange(int[] range);

	/**
	 * Đếm số ShippingZone.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
