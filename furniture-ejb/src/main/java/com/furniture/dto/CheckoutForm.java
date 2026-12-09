//---------------------------- MAIN ----------------------------//
//  Filename		:	CheckoutForm.java
//  Purpose			:	Du lieu trang thanh toan: dia chi, ma giam gia,
//						cach thanh toan, ghi chu (F6)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu trang thanh toán (checkout).
 * @author Nguyen Si Minh Nhat
 */
public class CheckoutForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long addressId;
	private String couponCode;
	private String paymentMethod = "COD";
	private String note;

	/**
	 * Cắt khoảng trắng, ô trống thành null.
	 * @author Nguyen Si Minh Nhat
	 */
	public void normalize() {
		couponCode = trimToNull(couponCode);
		paymentMethod = trimToNull(paymentMethod);
		note = trimToNull(note);
	}


	// ---- Getter / Setter ----
	public Long getAddressId() {
		return addressId;
	}

	public void setAddressId(Long addressId) {
		this.addressId = addressId;
	}

	public String getCouponCode() {
		return couponCode;
	}

	public void setCouponCode(String couponCode) {
		this.couponCode = couponCode;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
}
