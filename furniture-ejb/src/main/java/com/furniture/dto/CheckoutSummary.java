//---------------------------- MAIN ----------------------------//
//  Filename		:	CheckoutSummary.java
//  Purpose			:	Tom tat don truoc khi dat: mon, tien hang, giam gia,
//						phi giao, tong (F6)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Address;
import com.furniture.entity.CartItem;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;


/**
 * Tóm tắt đơn ở trang thanh toán (chưa ghi gì vào CSDL). Mã giảm giá
 * hoặc tỉnh giao không hợp lệ thì ghi khóa lỗi vào couponError /
 * shippingError thay vì ném lỗi, để trang vẫn hiện được.
 * @author Nguyen Si Minh Nhat
 */
public class CheckoutSummary implements Serializable {

	private static final long serialVersionUID = 1L;

	private List<CartItem> items;
	private Address address;
	private BigDecimal subtotal = BigDecimal.ZERO;
	private BigDecimal discount = BigDecimal.ZERO;
	private BigDecimal shippingFee = BigDecimal.ZERO;
	private boolean freeShip;
	private String couponCode;
	private String couponError;
	private Object[] couponErrorArgs = new Object[0];
	private String shippingError;

	/**
	 * Tổng phải trả = tiền hàng - giảm giá + phí giao.
	 * @author Nguyen Si Minh Nhat
	 * @return tổng tiền
	 */
	public BigDecimal getTotal() {
		return subtotal.subtract(discount).add(shippingFee);
	}

	/**
	 * Có món không đặt được (ngừng bán / không đủ hàng).
	 * @author Nguyen Si Minh Nhat
	 * @return true nếu có món lỗi
	 */
	public boolean isHasUnavailable() {
		return items.stream().anyMatch(i -> !i.isAvailable());
	}


	// ---- Getter / Setter ----
	public List<CartItem> getItems() {
		return items;
	}

	public void setItems(List<CartItem> items) {
		this.items = items;
	}

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(BigDecimal subtotal) {
		this.subtotal = subtotal;
	}

	public BigDecimal getDiscount() {
		return discount;
	}

	public void setDiscount(BigDecimal discount) {
		this.discount = discount;
	}

	public BigDecimal getShippingFee() {
		return shippingFee;
	}

	public void setShippingFee(BigDecimal shippingFee) {
		this.shippingFee = shippingFee;
	}

	public boolean isFreeShip() {
		return freeShip;
	}

	public void setFreeShip(boolean freeShip) {
		this.freeShip = freeShip;
	}

	public String getCouponCode() {
		return couponCode;
	}

	public void setCouponCode(String couponCode) {
		this.couponCode = couponCode;
	}

	public String getCouponError() {
		return couponError;
	}

	public Object[] getCouponErrorArgs() {
		return couponErrorArgs;
	}

	/**
	 * Ghi lỗi mã giảm giá kèm tham số.
	 * @author Nguyen Si Minh Nhat
	 * @param key khóa i18n
	 * @param args tham số {0}, {1}...
	 */
	public void setCouponError(String key, Object... args) {
		this.couponError = key;
		this.couponErrorArgs = args;
	}

	public String getShippingError() {
		return shippingError;
	}

	public void setShippingError(String shippingError) {
		this.shippingError = shippingError;
	}
}
