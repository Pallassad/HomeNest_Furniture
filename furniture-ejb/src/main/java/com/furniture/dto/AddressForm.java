//---------------------------- MAIN ----------------------------//
//  Filename		:	AddressForm.java
//  Purpose			:	Du lieu tu form Them / Sua dia chi giao hang
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Address;
import com.furniture.util.PhoneUtil;

import java.io.Serializable;


/**
 * Dữ liệu từ form Thêm / Sửa địa chỉ giao hàng (sổ địa chỉ F1).
 * Không có userId: chủ địa chỉ luôn lấy từ session (chống IDOR).
 * @author Nhom 6
 */
public class AddressForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private String receiver;
	private String phone;
	private String province;
	private String ward;
	private String detail;
	private boolean defaultAddress;

	/**
	 * Đổ dữ liệu địa chỉ có sẵn vào form sửa.
	 * @author Nhom 6
	 * @param a địa chỉ cần sửa
	 * @return form đã điền sẵn
	 */
	public static AddressForm from(Address a) {
		AddressForm f = new AddressForm();
		f.id = a.getId();
		f.receiver = a.getReceiver();
		f.phone = a.getPhone();
		f.province = a.getProvince();
		f.ward = a.getWard();
		f.detail = a.getDetail();
		f.defaultAddress = Boolean.TRUE.equals(a.getDefaultAddress());
		return f;
	}

	/**
	 * Cắt khoảng trắng thừa; số điện thoại bỏ khoảng trắng, dấu chấm,
	 * dấu gạch ("090 123.45-67" -> "0901234567").
	 * @author Nhom 6
	 */
	public void normalize() {
		receiver = clean(receiver);
		phone = PhoneUtil.normalize(phone);
		province = clean(province);
		ward = clean(ward);
		detail = clean(detail);
	}

	/**
	 * Cắt 2 đầu và gộp nhiều khoảng trắng liền nhau thành 1.
	 * @author Nhom 6
	 * @param s chuỗi gốc
	 * @return chuỗi đã gọn, hoặc null nếu rỗng
	 */
	private static String clean(String s) {
		if (s == null) {
			return null;
		}
		String t = s.trim().replaceAll("\\s+", " ");
		return t.isEmpty() ? null : t;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getReceiver() {
		return receiver;
	}

	public void setReceiver(String receiver) {
		this.receiver = receiver;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getWard() {
		return ward;
	}

	public void setWard(String ward) {
		this.ward = ward;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public boolean isDefaultAddress() {
		return defaultAddress;
	}

	public void setDefaultAddress(boolean defaultAddress) {
		this.defaultAddress = defaultAddress;
	}
}
