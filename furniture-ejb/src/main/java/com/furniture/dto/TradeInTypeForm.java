//---------------------------- MAIN ----------------------------//
//  Filename		:	TradeInTypeForm.java
//  Purpose			:	Du lieu form Them / Sua loai do trong khung gia thu cu (F13)
//  Create date		:	14/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.TradeInType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Locale;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form khung giá thu cũ. Giữ dạng chữ người dùng gõ để hiện
 * lại khi có lỗi; TradeInService kiểm tra và đổi kiểu.
 * @author Pham Nhut Gia Huy
 */
public class TradeInTypeForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private String code;
	private String name;
	private String priceA;
	private String priceB;
	private String priceC;
	private String priceD;
	private String sortOrder = "0";
	private boolean active = true;

	/**
	 * Đổ dữ liệu loại đồ có sẵn vào form sửa.
	 * @author Pham Nhut Gia Huy
	 * @param t loại đồ cần sửa
	 * @return form đã điền sẵn
	 */
	public static TradeInTypeForm from(TradeInType t) {
		TradeInTypeForm f = new TradeInTypeForm();

		f.code = t.getCode();
		f.name = t.getName();
		f.priceA = plain(t.getPriceA());
		f.priceB = plain(t.getPriceB());
		f.priceC = plain(t.getPriceC());
		f.priceD = plain(t.getPriceD());
		f.sortOrder = String.valueOf(t.getSortOrder());
		f.active = Boolean.TRUE.equals(t.getActive());
		return f;
	}

	/**
	 * Cắt khoảng trắng; ô trống thành null; mã đổi sang chữ HOA.
	 * @author Pham Nhut Gia Huy
	 */
	public void normalize() {
		code = trimToNull(code);
		if (code != null) {
			code = code.toUpperCase(Locale.ROOT);
		}
		name = trimToNull(name);
		priceA = trimToNull(priceA);
		priceB = trimToNull(priceB);
		priceC = trimToNull(priceC);
		priceD = trimToNull(priceD);
		sortOrder = trimToNull(sortOrder);
	}

	private static String plain(BigDecimal v) {
		return v == null ? null : v.toPlainString();
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPriceA() {
		return priceA;
	}

	public void setPriceA(String priceA) {
		this.priceA = priceA;
	}

	public String getPriceB() {
		return priceB;
	}

	public void setPriceB(String priceB) {
		this.priceB = priceB;
	}

	public String getPriceC() {
		return priceC;
	}

	public void setPriceC(String priceC) {
		this.priceC = priceC;
	}

	public String getPriceD() {
		return priceD;
	}

	public void setPriceD(String priceD) {
		this.priceD = priceD;
	}

	public String getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(String sortOrder) {
		this.sortOrder = sortOrder;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
