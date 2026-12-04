//---------------------------- MAIN ----------------------------//
//  Filename		:	Role.java
//  Purpose			:	Vai tro nguoi dung – khop voi CHECK (role IN
//						('ADMIN','STAFF','CUSTOMER')) trong CSDL
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;


/**
 * Vai trò người dùng – khớp với CHECK (role IN ('ADMIN','STAFF','CUSTOMER'))
 * trong CSDL.
 * @author Pham Nhut Gia Huy
 */
public enum Role {
	ADMIN("Quản trị viên"),
	STAFF("Nhân viên"),
	CUSTOMER("Khách hàng");

	private final String label;

	/**
	 * Tạo vai trò kèm nhãn tiếng Việt.
	 * @author Pham Nhut Gia Huy
	 * @param label nhãn hiển thị
	 */
	Role(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

	/**
	 * ADMIN và STAFF được vào khu quản trị.
	 * @author Pham Nhut Gia Huy
	 * @return true nếu được vào /admin
	 */
	public boolean canAccessAdmin() {
		return this == ADMIN || this == STAFF;
	}
}
