//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingZoneProvinceFacadeLocal.java
//  Purpose			:	Interface @Local cho
//						ShippingZoneProvinceFacade (CRUD
//						ShippingZoneProvince)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.ShippingZoneProvince;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean ShippingZoneProvinceFacade.
 * @author Nhom 6
 */
@Local
public interface ShippingZoneProvinceFacadeLocal {

	/**
	 * Thêm mới một ShippingZoneProvince.
	 * @author Nhom 6
	 * @param shippingZoneProvince ShippingZoneProvince cần thêm
	 */
	void create(ShippingZoneProvince shippingZoneProvince);

	/**
	 * Cập nhật một ShippingZoneProvince.
	 * @author Nhom 6
	 * @param shippingZoneProvince ShippingZoneProvince đã sửa
	 * @return ShippingZoneProvince sau khi cập nhật
	 */
	ShippingZoneProvince edit(ShippingZoneProvince shippingZoneProvince);

	/**
	 * Xóa một ShippingZoneProvince.
	 * @author Nhom 6
	 * @param shippingZoneProvince ShippingZoneProvince cần xóa
	 */
	void remove(ShippingZoneProvince shippingZoneProvince);

	/**
	 * Tìm ShippingZoneProvince theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return ShippingZoneProvince tìm thấy, hoặc null
	 */
	ShippingZoneProvince find(Object id);

	/**
	 * Lấy tất cả ShippingZoneProvince.
	 * @author Nhom 6
	 * @return danh sách ShippingZoneProvince
	 */
	List<ShippingZoneProvince> findAll();

	/**
	 * Lấy ShippingZoneProvince theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách ShippingZoneProvince trong khoảng
	 */
	List<ShippingZoneProvince> findRange(int[] range);

	/**
	 * Đếm số ShippingZoneProvince.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
