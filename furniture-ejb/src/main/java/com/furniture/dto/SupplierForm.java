//---------------------------- MAIN ----------------------------//
//  Filename		:	SupplierForm.java
//  Purpose			:	Du lieu form Them / Sua nha cung cap (F3)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Supplier;
import com.furniture.util.PhoneUtil;

import java.io.Serializable;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form Thêm / Sửa nhà cung cấp.
 * @author Nguyen Van Dang
 */
public class SupplierForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private String name;
	private String contactName;
	private String phone;
	private String email;
	private String address;
	private String status = "ACTIVE";

	/**
	 * Đổ dữ liệu nhà cung cấp có sẵn vào form sửa.
	 * @author Nguyen Van Dang
	 * @param s nhà cung cấp cần sửa
	 * @return form đã điền sẵn
	 */
	public static SupplierForm from(Supplier s) {
		SupplierForm f = new SupplierForm();

		f.name = s.getName();
		f.contactName = s.getContactName();
		f.phone = s.getPhone();
		f.email = s.getEmail();
		f.address = s.getAddress();
		f.status = s.getStatus();
		return f;
	}

	/**
	 * Cắt khoảng trắng; số điện thoại bỏ dấu chấm, gạch; email chữ
	 * thường.
	 * @author Nguyen Van Dang
	 */
	public void normalize() {
		name = trimToNull(name);
		contactName = trimToNull(contactName);
		phone = PhoneUtil.normalize(trimToNull(phone));
		email = trimToNull(email);
		if (email != null) {
			email = email.toLowerCase();
		}
		address = trimToNull(address);
		status = trimToNull(status);
	}


	// ---- Getter / Setter ----
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getContactName() {
		return contactName;
	}

	public void setContactName(String contactName) {
		this.contactName = contactName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
}
