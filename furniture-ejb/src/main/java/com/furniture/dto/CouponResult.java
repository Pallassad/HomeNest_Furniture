//---------------------------- MAIN ----------------------------//
//  Filename		:	CouponResult.java
//  Purpose			:	Ket qua kiem tra / ap ma giam gia (F5)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * Kết quả của CouponService.preview và CouponService.apply.
 * Mã không hợp lệ thì service ném BusinessException, không trả về
 * đối tượng này.
 * @author Nhom 6
 */
public class CouponResult implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long couponId;
	private final String code;
	private final BigDecimal discount;

	/**
	 * Tạo kết quả áp mã.
	 * @author Nhom 6
	 * @param couponId mã coupon (coupons.id), để gán vào orders.coupon_id
	 * @param code mã giảm giá (chữ HOA)
	 * @param discount số tiền được giảm (VND, không vượt subtotal)
	 */
	public CouponResult(Long couponId, String code, BigDecimal discount) {
		this.couponId = couponId;
		this.code = code;
		this.discount = discount;
	}

	public Long getCouponId() {
		return couponId;
	}

	public String getCode() {
		return code;
	}

	public BigDecimal getDiscount() {
		return discount;
	}
}
