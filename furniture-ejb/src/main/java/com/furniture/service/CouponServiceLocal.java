//---------------------------- MAIN ----------------------------//
//  Filename		:	CouponServiceLocal.java
//  Purpose			:	Interface @Local cua CouponService (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.CouponResult;

import jakarta.ejb.Local;

import java.math.BigDecimal;


/**
 * Interface @Local: Nghiệp vụ mã giảm giá (Nhóm 3, F5).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nhom 6
 */
@Local
public interface CouponServiceLocal {

	/**
	 * Kiểm điều kiện và tính số tiền giảm. KHÔNG ghi gì vào CSDL.
	 * Mã không dùng được thì ném BusinessException.
	 * @author Nhom 6
	 * @param code mã khách nhập (không phân biệt hoa/thường)
	 * @param userId mã khách hàng
	 * @param subtotal tổng tiền hàng
	 * @return kết quả áp mã
	 */
	CouponResult preview(String code, Long userId, BigDecimal subtotal);

	/**
	 * Áp mã trong transaction đặt hàng: tăng used_count, ghi
	 * coupon_usages. Mỗi khách dùng 1 mã một lần.
	 * ĐOÁN: thêm tham số orderId vì coupon_usages.order_id là
	 * NOT NULL, nên đơn phải được lưu (flush) trước khi gọi.
	 * @author Nhom 6
	 * @param code mã khách nhập
	 * @param userId mã khách hàng
	 * @param orderId mã đơn vừa lưu
	 * @param subtotal tổng tiền hàng
	 * @return kết quả áp mã
	 */
	CouponResult apply(String code, Long userId, Long orderId,
			BigDecimal subtotal);

	/**
	 * Hoàn lượt dùng mã khi đơn bị hủy: giảm used_count, xóa
	 * coupon_usages của đơn. Đơn không dùng mã thì bỏ qua.
	 * @author Nhom 6
	 * @param orderId mã đơn bị hủy
	 */
	void release(Long orderId);
}
