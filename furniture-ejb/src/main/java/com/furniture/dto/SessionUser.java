//---------------------------- MAIN ----------------------------//
//  Filename		:	SessionUser.java
//  Purpose			:	Thong tin gon cua nguoi dang dang nhap, luu
//						trong HttpSession
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Permission;
import com.furniture.entity.Role;
import com.furniture.entity.User;

import java.io.Serializable;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;


/**
 * Thông tin gọn của người đang đăng nhập, lưu trong HttpSession.
 * Không lưu cả Entity (có password_hash) vào session.
 * Kèm tập chức năng quản trị được dùng (ADMIN: tất cả; STAFF: theo
 * bảng user_permissions; CUSTOMER: không có), JSP đọc qua
 * currentUser.can['MÃ'] và currentUser.canGroup['NHÓM'].
 * @author Pham Nhut Gia Huy
 */
public class SessionUser implements Serializable {

	private static final long serialVersionUID = 2L;

	private final Long id;
	private final String username;
	private final String fullName;
	private final Role role;
	private final Set<Permission> permissions;
	private final Map<String, Boolean> can = new HashMap<>();
	private final Map<String, Boolean> canGroup = new HashMap<>();

	/**
	 * Tạo thông tin phiên từ entity User (không lấy password_hash).
	 * Gọi bên trong transaction của EJB để nạp được danh sách quyền.
	 * @author Pham Nhut Gia Huy
	 * @param user người dùng vừa đăng nhập
	 */
	public SessionUser(User user) {
		this.id = user.getId();
		this.username = user.getUsername();
		this.fullName = user.getFullName();
		this.role = user.getRole();

		Set<Permission> set = EnumSet.noneOf(Permission.class);
		if (role == Role.ADMIN) {
			set.addAll(EnumSet.allOf(Permission.class));
		} else if (role == Role.STAFF && user.getPermissions() != null) {
			set.addAll(Permission.onlyGrantable(user.getPermissions()));
		}
		this.permissions = Collections.unmodifiableSet(set);
		for (Permission p : Permission.values()) {
			can.put(p.name(), set.contains(p));
		}
		for (Permission.Group g : Permission.Group.values()) {
			canGroup.put(g.name(), false);
		}
		for (Permission p : set) {
			canGroup.put(p.getGroup().name(), true);
		}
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

	/**
	 * Có được dùng chức năng này không (ADMIN luôn được).
	 * @author Pham Nhut Gia Huy
	 * @param p chức năng cần kiểm tra
	 * @return true nếu được dùng
	 */
	public boolean has(Permission p) {
		return p != null && permissions.contains(p);
	}

	/**
	 * Chức năng đầu tiên (theo thứ tự sidebar) được dùng, để đưa Staff
	 * không có quyền Tổng quan tới trang khác.
	 * @author Pham Nhut Gia Huy
	 * @return chức năng, hoặc null nếu không có
	 */
	public Permission firstPermission() {
		for (Permission p : Permission.values()) {
			if (permissions.contains(p)) {
				return p;
			}
		}
		return null;
	}

	public Set<Permission> getPermissions() {
		return permissions;
	}

	// JSP: ${currentUser.can['PRODUCTS']}.
	public Map<String, Boolean> getCan() {
		return can;
	}

	// JSP: ${currentUser.canGroup['SALES']} - nhóm có mục nào hiện.
	public Map<String, Boolean> getCanGroup() {
		return canGroup;
	}
}
