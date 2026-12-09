//---------------------------- MAIN ----------------------------//
//  Filename		:	RentalVariantForm.java
//  Purpose			:	Du lieu form gia thue cua 1 bien the (cho thue)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.RentalVariant;

import java.io.Serializable;
import java.util.Locale;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form cho thuê 1 biến thể: SKU, giá thuê / tháng, tiền cọc,
 * số tháng tối thiểu, số món dành cho thuê.
 * @author Nguyen Si Minh Nhat
 */
public class RentalVariantForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private String sku;
	private String monthlyPrice;
	private String deposit = "0";
	private String minMonths = "1";
	private String totalQty = "1";
	private boolean active = true;

	/**
	 * Đổ dữ liệu có sẵn vào form sửa.
	 * @author Nguyen Si Minh Nhat
	 * @param r cấu hình cho thuê cần sửa
	 * @return form đã điền sẵn
	 */
	public static RentalVariantForm from(RentalVariant r) {
		RentalVariantForm f = new RentalVariantForm();

		f.sku = r.getVariant().getSku();
		f.monthlyPrice = r.getMonthlyPrice().toPlainString();
		f.deposit = r.getDeposit().toPlainString();
		f.minMonths = String.valueOf(r.getMinMonths());
		f.totalQty = String.valueOf(r.getTotalQty());
		f.active = r.isActive();
		return f;
	}

	/**
	 * Cắt khoảng trắng, ô trống thành null; SKU chữ HOA.
	 * @author Nguyen Si Minh Nhat
	 */
	public void normalize() {
		sku = trimToNull(sku);
		if (sku != null) {
			sku = sku.toUpperCase(Locale.ROOT);
		}
		monthlyPrice = trimToNull(monthlyPrice);
		deposit = trimToNull(deposit);
		minMonths = trimToNull(minMonths);
		totalQty = trimToNull(totalQty);
	}


	// ---- Getter / Setter ----
	public String getSku() {
		return sku;
	}

	public void setSku(String sku) {
		this.sku = sku;
	}

	public String getMonthlyPrice() {
		return monthlyPrice;
	}

	public void setMonthlyPrice(String monthlyPrice) {
		this.monthlyPrice = monthlyPrice;
	}

	public String getDeposit() {
		return deposit;
	}

	public void setDeposit(String deposit) {
		this.deposit = deposit;
	}

	public String getMinMonths() {
		return minMonths;
	}

	public void setMinMonths(String minMonths) {
		this.minMonths = minMonths;
	}

	public String getTotalQty() {
		return totalQty;
	}

	public void setTotalQty(String totalQty) {
		this.totalQty = totalQty;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
