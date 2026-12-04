//---------------------------- MAIN ----------------------------//
//  Filename		:	CouponService.java
//  Purpose			:	Nghiep vu ma giam gia (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.CouponResult;
import com.furniture.exception.BusinessException;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;


/**
 * Nghiệp vụ mã giảm giá (Nhóm 3, F5).
 * BẢN KHUNG: method chưa làm ném BusinessException
 * ("error.notImplemented") để nhóm khác code song song.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class CouponService implements CouponServiceLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Kiểm điều kiện và tính số tiền giảm. KHÔNG ghi gì vào CSDL.
	 * Mã không dùng được thì ném BusinessException.
	 * TODO Nhóm 3 (F5): viết nghiệp vụ thật.
	 * @author Nhom 6
	 * @param code mã khách nhập (không phân biệt hoa/thường)
	 * @param userId mã khách hàng
	 * @param subtotal tổng tiền hàng
	 * @return kết quả áp mã
	 */
	@Override
	public CouponResult preview(String code, Long userId, BigDecimal subtotal) {
		// Chức năng này đang được phát triển.
		throw new BusinessException("error.notImplemented");
	}

	/**
	 * Áp mã trong transaction đặt hàng: tăng used_count, ghi
	 * coupon_usages. Mỗi khách dùng 1 mã một lần.
	 * ĐOÁN: thêm tham số orderId vì coupon_usages.order_id là
	 * NOT NULL, nên đơn phải được lưu (flush) trước khi gọi.
	 * TODO Nhóm 3 (F5): viết nghiệp vụ thật.
	 * @author Nhom 6
	 * @param code mã khách nhập
	 * @param userId mã khách hàng
	 * @param orderId mã đơn vừa lưu
	 * @param subtotal tổng tiền hàng
	 * @return kết quả áp mã
	 */
	@Override
	public CouponResult apply(String code, Long userId, Long orderId,
			BigDecimal subtotal) {
		// Chức năng này đang được phát triển.
		throw new BusinessException("error.notImplemented");
	}

	/**
	 * Hoàn lượt dùng mã khi đơn bị hủy: giảm used_count, xóa
	 * coupon_usages của đơn. Đơn không dùng mã thì bỏ qua.
	 * TODO Nhóm 3 (F5): viết nghiệp vụ thật.
	 * @author Nhom 6
	 * @param orderId mã đơn bị hủy
	 */
	@Override
	public void release(Long orderId) {
		// Chức năng này đang được phát triển.
		throw new BusinessException("error.notImplemented");
	}
}
