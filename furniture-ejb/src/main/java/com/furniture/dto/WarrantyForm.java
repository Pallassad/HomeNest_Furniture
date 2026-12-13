//---------------------------- MAIN ----------------------------//
//  Filename		:	WarrantyForm.java
//  Purpose			:	Du lieu form khach gui yeu cau bao hanh (F12)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;


/**
 * Dữ liệu form yêu cầu bảo hành / lắp đặt.
 * @author Nguyen Ngoc Tuong Vy
 */
public class WarrantyForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long orderItemId;
	private String type;
	private String description;
	private Long addressId;
	/** Ngày mong muốn, dạng yyyy-MM-dd; có thể trống. */
	private String preferredDate;

	public Long getOrderItemId() {
		return orderItemId;
	}

	public void setOrderItemId(Long orderItemId) {
		this.orderItemId = orderItemId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Long getAddressId() {
		return addressId;
	}

	public void setAddressId(Long addressId) {
		this.addressId = addressId;
	}

	public String getPreferredDate() {
		return preferredDate;
	}

	public void setPreferredDate(String preferredDate) {
		this.preferredDate = preferredDate;
	}
}
