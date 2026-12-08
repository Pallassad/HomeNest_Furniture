//---------------------------- MAIN ----------------------------//
//  Filename		:	RentalRequest.java
//  Purpose			:	Du lieu khach tu gui yeu cau thue noi that
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;
import java.time.LocalDate;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Yêu cầu thuê của khách: 1 sản phẩm cho thuê, số lượng, số tháng,
 * ngày bắt đầu, địa chỉ trong sổ địa chỉ và ghi chú.
 * @author Nguyen Si Minh Nhat
 */
public class RentalRequest implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long rentalVariantId;
	private Long addressId;
	private String qty = "1";
	private String months;
	private String startDate = LocalDate.now().plusDays(1).toString();
	private String note;

	/**
	 * Cắt khoảng trắng, ô trống thành null.
	 * @author Nguyen Si Minh Nhat
	 */
	public void normalize() {
		qty = trimToNull(qty);
		months = trimToNull(months);
		startDate = trimToNull(startDate);
		note = trimToNull(note);
	}


	// ---- Getter / Setter ----
	public Long getRentalVariantId() {
		return rentalVariantId;
	}

	public void setRentalVariantId(Long rentalVariantId) {
		this.rentalVariantId = rentalVariantId;
	}

	public Long getAddressId() {
		return addressId;
	}

	public void setAddressId(Long addressId) {
		this.addressId = addressId;
	}

	public String getQty() {
		return qty;
	}

	public void setQty(String qty) {
		this.qty = qty;
	}

	public String getMonths() {
		return months;
	}

	public void setMonths(String months) {
		this.months = months;
	}

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
}
