//---------------------------- MAIN ----------------------------//
//  Filename		:	TradeInForm.java
//  Purpose			:	Du lieu form khach gui yeu cau thu cu (F13)
//  Create date		:	14/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.util.PhoneUtil;

import java.io.Serializable;
import java.util.Locale;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form gửi yêu cầu thu cũ. Ô manual = true khi form có 2 ô
 * chọn loại và tình trạng (AI không sẵn sàng lúc mở form).
 * @author Pham Nhut Gia Huy
 */
public class TradeInForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private String description;
	private String phone;
	private String method = "SHOWROOM";
	private Long showroomId;
	private Long addressId;
	private boolean manual;
	private Long typeId;
	private String grade;

	/**
	 * Cắt khoảng trắng, chuẩn hóa số điện thoại, tình trạng thành chữ HOA.
	 * @author Pham Nhut Gia Huy
	 */
	public void normalize() {
		description = trimToNull(description);
		phone = PhoneUtil.normalize(phone);
		method = trimToNull(method);
		grade = trimToNull(grade);
		if (grade != null) {
			grade = grade.toUpperCase(Locale.ROOT);
		}
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getMethod() {
		return method;
	}

	public void setMethod(String method) {
		this.method = method;
	}

	public Long getShowroomId() {
		return showroomId;
	}

	public void setShowroomId(Long showroomId) {
		this.showroomId = showroomId;
	}

	public Long getAddressId() {
		return addressId;
	}

	public void setAddressId(Long addressId) {
		this.addressId = addressId;
	}

	public boolean isManual() {
		return manual;
	}

	public void setManual(boolean manual) {
		this.manual = manual;
	}

	public Long getTypeId() {
		return typeId;
	}

	public void setTypeId(Long typeId) {
		this.typeId = typeId;
	}

	public String getGrade() {
		return grade;
	}

	public void setGrade(String grade) {
		this.grade = grade;
	}
}
