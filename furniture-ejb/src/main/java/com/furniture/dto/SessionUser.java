//---------------------------- MAIN ----------------------------//
//  Filename		:	SessionUser.java
//  Purpose			:	Thong tin gon cua nguoi dang dang nhap, luu
//						trong HttpSession
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Role;
import com.furniture.entity.User;

import java.io.Serializable;


/**
 * Thông tin gọn của người đang đăng nhập, lưu trong HttpSession.
 * Không lưu cả Entity (có password_hash) vào session.
 * @author Pham Nhut Gia Huy
 */
public class SessionUser implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long id;
	private final String username;
	private final String fullName;
	private final Role role;

	/**
	 * Tạo thông tin phiên từ entity User (không lấy password_hash).
	 * @author Pham Nhut Gia Huy
	 * @param user người dùng vừa đăng nhập
	 */
	public SessionUser(User user) {
		this.id = user.getId();
		this.username = user.getUsername();
		this.fullName = user.getFullName();
		this.role = user.getRole();
	}

	public Long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getFullName() {
		return fullName;
	}

	public Role getRole() {
		return role;
	}

	public String getInitials() {
		return initialsOf(fullName);
	}

	/**
	 * "Nguyễn Phương Thảo" -> "PT" (2 chữ cái đầu của 2 từ cuối), dùng
	 * cho avatar.
	 * @author Pham Nhut Gia Huy
	 * @param name họ tên
	 * @return 1-2 chữ cái đầu, viết hoa
	 */
	public static String initialsOf(String name) {
		if (name == null || name.isBlank()) {
			return "?";
		}
		String[] w = name.trim().split("\\s+");
		String a = w.length > 1 ? w[w.length - 2].substring(0, 1) : "";
		String b = w[w.length - 1].substring(0, 1);
		return (a + b).toUpperCase();
	}

	public boolean isAdmin() {
		return role == Role.ADMIN;
	}

	public boolean isCanAccessAdmin() {
		return role != null && role.canAccessAdmin();
	}
}
