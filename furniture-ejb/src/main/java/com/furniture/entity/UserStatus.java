//---------------------------- MAIN ----------------------------//
//  Filename		:	UserStatus.java
//  Purpose			:	Trang thai tai khoan – khop voi CHECK (status
//						IN ('ACTIVE','LOCKED'))
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;


/**
 * Trạng thái tài khoản – khớp với CHECK (status IN ('ACTIVE','LOCKED')).
 * @author Pham Nhut Gia Huy
 */
public enum UserStatus {
	ACTIVE("Đang hoạt động"),
	LOCKED("Đã khóa");

	private final String label;

	/**
	 * Tạo trạng thái kèm nhãn tiếng Việt.
	 * @author Pham Nhut Gia Huy
	 * @param label nhãn hiển thị
	 */
	UserStatus(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
