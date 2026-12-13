//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteDelivery.java
//  Purpose			:	Dia chi giao hang khi chuyen bao gia thanh don (F9)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.QuoteRequest;

import java.io.Serializable;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Địa chỉ giao hàng do nhân viên nhập lúc chuyển báo giá thành đơn.
 * @author Nguyen Ngoc Tuong Vy
 */
public class QuoteDelivery implements Serializable {

	private static final long serialVersionUID = 1L;

	private String receiverName;
	private String receiverPhone;
	private String province;
	private String shippingAddress;

	/**
	 * Cắt khoảng trắng đầu / cuối; ô trống thành null.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	public void normalize() {
		receiverName = trimToNull(receiverName);
		receiverPhone = trimToNull(receiverPhone);
		province = trimToNull(province);
		shippingAddress = trimToNull(shippingAddress);
	}

	/**
	 * Điền sẵn form chuyển đơn từ địa chỉ đã lưu / gợi ý trong báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param q yêu cầu báo giá
	 * @return form có dữ liệu của yêu cầu
	 */
	public static QuoteDelivery from(QuoteRequest q) {
		QuoteDelivery d = new QuoteDelivery();

		d.receiverName = q.getReceiverName();
		d.receiverPhone = q.getReceiverPhone();
		d.province = q.getProvince();
		d.shippingAddress = q.getShippingAddress();
		return d;
	}

	public String getReceiverName() {
		return receiverName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public String getReceiverPhone() {
		return receiverPhone;
	}

	public void setReceiverPhone(String receiverPhone) {
		this.receiverPhone = receiverPhone;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getShippingAddress() {
		return shippingAddress;
	}

	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}
}
