//---------------------------- MAIN ----------------------------//
//  Filename		:	CouponFacadeLocal.java
//  Purpose			:	Interface @Local cho CouponFacade (CRUD
//						Coupon)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Coupon;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean CouponFacade.
 * @author Nhom 6
 */
@Local
public interface CouponFacadeLocal {

	/**
	 * Thêm mới một Coupon.
	 * @author Nhom 6
	 * @param coupon Coupon cần thêm
	 */
	void create(Coupon coupon);

	/**
	 * Cập nhật một Coupon.
	 * @author Nhom 6
	 * @param coupon Coupon đã sửa
	 * @return Coupon sau khi cập nhật
	 */
	Coupon edit(Coupon coupon);

	/**
	 * Xóa một Coupon.
	 * @author Nhom 6
	 * @param coupon Coupon cần xóa
	 */
	void remove(Coupon coupon);

	/**
	 * Tìm Coupon theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Coupon tìm thấy, hoặc null
	 */
	Coupon find(Object id);

	/**
	 * Lấy tất cả Coupon.
	 * @author Nhom 6
	 * @return danh sách Coupon
	 */
	List<Coupon> findAll();

	/**
	 * Lấy Coupon theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Coupon trong khoảng
	 */
	List<Coupon> findRange(int[] range);

	/**
	 * Đếm số Coupon.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
