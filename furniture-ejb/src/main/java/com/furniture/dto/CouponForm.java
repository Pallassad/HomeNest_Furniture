//---------------------------- MAIN ----------------------------//
//  Filename		:	CouponForm.java
//  Purpose			:	Du lieu form Them / Sua ma giam gia (F5)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Coupon;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form Thêm / Sửa mã giảm giá. Giữ dạng chữ người dùng gõ để
 * hiện lại form khi có lỗi; CouponService kiểm tra và đổi kiểu.
 * @author Nguyen Si Minh Nhat
 */
public class CouponForm implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter INPUT =
			DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

	private String code;
	private String description;
	private String type = "PERCENT";
	private String value;
	private String maxDiscount;
	private String minOrder = "0";
	private String startAt = LocalDateTime.now().format(INPUT);
	private String endAt = LocalDateTime.now().plusDays(30).format(INPUT);
	private String usageLimit = "100";
	private boolean active = true;
	private String owner;

	/**
	 * Đổ dữ liệu mã có sẵn vào form sửa.
	 * @author Nguyen Si Minh Nhat
	 * @param c mã giảm giá cần sửa
	 * @return form đã điền sẵn
	 */
	public static CouponForm from(Coupon c) {
		CouponForm f = new CouponForm();

		f.code = c.getCode();
		f.description = c.getDescription();
		f.type = c.getType();
		f.value = plain(c.getValue());
		f.maxDiscount = plain(c.getMaxDiscount());
		f.minOrder = plain(c.getMinOrder());
		f.startAt = c.getStartAt().format(INPUT);
		f.endAt = c.getEndAt().format(INPUT);
		f.usageLimit = String.valueOf(c.getUsageLimit());
		f.active = Boolean.TRUE.equals(c.getActive());
		f.owner = c.getUser() == null ? null : c.getUser().getUsername();
		return f;
	}

	/**
	 * Cắt khoảng trắng, ô trống thành null; mã đổi sang chữ HOA.
	 * @author Nguyen Si Minh Nhat
	 */
	public void normalize() {
		code = trimToNull(code);
		if (code != null) {
			code = code.toUpperCase(Locale.ROOT);
		}
		description = trimToNull(description);
		type = trimToNull(type);
		value = trimToNull(value);
		maxDiscount = trimToNull(maxDiscount);
		minOrder = trimToNull(minOrder);
		startAt = trimToNull(startAt);
		endAt = trimToNull(endAt);
		usageLimit = trimToNull(usageLimit);
		owner = trimToNull(owner);
	}

	/**
	 * Số tiền dạng chữ không có phần thập phân.
	 * @author Nguyen Si Minh Nhat
	 * @param n số tiền, có thể null
	 * @return chuỗi số, hoặc null
	 */
	private static String plain(BigDecimal n) {
		return n == null ? null : n.toPlainString();
	}


	// ---- Getter / Setter ----
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getMaxDiscount() {
		return maxDiscount;
	}

	public void setMaxDiscount(String maxDiscount) {
		this.maxDiscount = maxDiscount;
	}

	public String getMinOrder() {
		return minOrder;
	}

	public void setMinOrder(String minOrder) {
		this.minOrder = minOrder;
	}

	public String getStartAt() {
		return startAt;
	}

	public void setStartAt(String startAt) {
		this.startAt = startAt;
	}

	public String getEndAt() {
		return endAt;
	}

	public void setEndAt(String endAt) {
		this.endAt = endAt;
	}

	public String getUsageLimit() {
		return usageLimit;
	}

	public void setUsageLimit(String usageLimit) {
		this.usageLimit = usageLimit;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public String getOwner() {
		return owner;
	}

	public void setOwner(String owner) {
		this.owner = owner;
	}
}
