//---------------------------- MAIN ----------------------------//
//  Filename		:	AddressFacadeLocal.java
//  Purpose			:	Interface @Local cho AddressFacade (CRUD
//						Address)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Address;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean AddressFacade.
 * @author Nhom 6
 */
@Local
public interface AddressFacadeLocal {

	/**
	 * Thêm mới một Address.
	 * @author Nhom 6
	 * @param address Address cần thêm
	 */
	void create(Address address);

	/**
	 * Cập nhật một Address.
	 * @author Nhom 6
	 * @param address Address đã sửa
	 * @return Address sau khi cập nhật
	 */
	Address edit(Address address);

	/**
	 * Xóa một Address.
	 * @author Nhom 6
	 * @param address Address cần xóa
	 */
	void remove(Address address);

	/**
	 * Tìm Address theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Address tìm thấy, hoặc null
	 */
	Address find(Object id);

	/**
	 * Lấy tất cả Address.
	 * @author Nhom 6
	 * @return danh sách Address
	 */
	List<Address> findAll();

	/**
	 * Lấy Address theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Address trong khoảng
	 */
	List<Address> findRange(int[] range);

	/**
	 * Đếm số Address.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
