//---------------------------- MAIN ----------------------------//
//  Filename		:	CouponUsageFacadeLocal.java
//  Purpose			:	Interface @Local cho CouponUsageFacade (CRUD
//						CouponUsage)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.CouponUsage;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean CouponUsageFacade.
 * @author Nhom 6
 */
@Local
public interface CouponUsageFacadeLocal {

	/**
	 * Thêm mới một CouponUsage.
	 * @author Nhom 6
	 * @param couponUsage CouponUsage cần thêm
	 */
	void create(CouponUsage couponUsage);

	/**
	 * Cập nhật một CouponUsage.
	 * @author Nhom 6
	 * @param couponUsage CouponUsage đã sửa
	 * @return CouponUsage sau khi cập nhật
	 */
	CouponUsage edit(CouponUsage couponUsage);

	/**
	 * Xóa một CouponUsage.
	 * @author Nhom 6
	 * @param couponUsage CouponUsage cần xóa
	 */
	void remove(CouponUsage couponUsage);

	/**
	 * Tìm CouponUsage theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return CouponUsage tìm thấy, hoặc null
	 */
	CouponUsage find(Object id);

	/**
	 * Lấy tất cả CouponUsage.
	 * @author Nhom 6
	 * @return danh sách CouponUsage
	 */
	List<CouponUsage> findAll();

	/**
	 * Lấy CouponUsage theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách CouponUsage trong khoảng
	 */
	List<CouponUsage> findRange(int[] range);

	/**
	 * Đếm số CouponUsage.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
