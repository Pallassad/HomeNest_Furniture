//---------------------------- MAIN ----------------------------//
//  Filename		:	SupplierFacadeLocal.java
//  Purpose			:	Interface @Local cho SupplierFacade (CRUD
//						Supplier)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Supplier;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean SupplierFacade.
 * @author Nhom 6
 */
@Local
public interface SupplierFacadeLocal {

	/**
	 * Thêm mới một Supplier.
	 * @author Nhom 6
	 * @param supplier Supplier cần thêm
	 */
	void create(Supplier supplier);

	/**
	 * Cập nhật một Supplier.
	 * @author Nhom 6
	 * @param supplier Supplier đã sửa
	 * @return Supplier sau khi cập nhật
	 */
	Supplier edit(Supplier supplier);

	/**
	 * Xóa một Supplier.
	 * @author Nhom 6
	 * @param supplier Supplier cần xóa
	 */
	void remove(Supplier supplier);

	/**
	 * Tìm Supplier theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Supplier tìm thấy, hoặc null
	 */
	Supplier find(Object id);

	/**
	 * Lấy tất cả Supplier.
	 * @author Nhom 6
	 * @return danh sách Supplier
	 */
	List<Supplier> findAll();

	/**
	 * Lấy Supplier theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Supplier trong khoảng
	 */
	List<Supplier> findRange(int[] range);

	/**
	 * Đếm số Supplier.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
