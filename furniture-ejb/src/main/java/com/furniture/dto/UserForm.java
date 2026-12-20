//---------------------------- MAIN ----------------------------//
//  Filename		:	UserForm.java
//  Purpose			:	Du lieu tu form Dang ky / Them / Sua nguoi
//						dung
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Permission;
import com.furniture.entity.Role;
import com.furniture.entity.User;
import com.furniture.entity.UserStatus;
import com.furniture.util.PhoneUtil;

import java.io.Serializable;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;


/**
 * Dữ liệu từ form Đăng ký / Thêm / Sửa người dùng.
 * @author Pham Nhut Gia Huy
 */
public class UserForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private String username;
	private String email;
	private String password;
	private String confirmPassword;
	private String fullName;
	private String phone;
	private Role role;
	private UserStatus status;
	/** Chức năng quản trị được tick (chỉ dùng khi role = STAFF). */
	private Set<Permission> permissions = EnumSet.noneOf(Permission.class);

	/**
	 * Đổ dữ liệu có sẵn vào form sửa (không đổ mật khẩu, không đổ
	 * quyền: tầng web lấy quyền qua UserServiceLocal.listPermissions).
	 * @author Pham Nhut Gia Huy
	 * @param u người dùng lấy từ CSDL
	 * @return form đã đổ dữ liệu
	 */
	public static UserForm from(User u) {
		UserForm f = new UserForm();
		f.username = u.getUsername();
		f.email = u.getEmail();
		f.fullName = u.getFullName();
		f.phone = u.getPhone();
		f.role = u.getRole();
		f.status = u.getStatus();
		return f;
	}

	/**
	 * Cắt khoảng trắng thừa, email về chữ thường, số điện thoại bỏ
	 * khoảng trắng, dấu chấm, dấu gạch.
	 * @author Pham Nhut Gia Huy
	 */
	public void normalize() {
		username = trim(username);
		email = trim(email);
		if (email != null) {
			email = email.toLowerCase();
		}
		fullName = trim(fullName);
		if (fullName != null) {
			fullName = fullName.replaceAll("\\s+", " ");
		}
		// "090 123.45-67" -> "0901234567"; rỗng -> null
		phone = PhoneUtil.normalize(trim(phone));
	}

	/**
	 * Cắt khoảng trắng hai đầu, giữ nguyên null.
	 * @author Pham Nhut Gia Huy
	 * @param s chuỗi cần cắt
	 * @return chuỗi đã cắt hoặc null
	 */
	private static String trim(String s) {
		return s == null ? null : s.trim();
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getConfirmPassword() {
		return confirmPassword;
	}

	public void setConfirmPassword(String confirmPassword) {
		this.confirmPassword = confirmPassword;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public UserStatus getStatus() {
		return status;
	}

	public void setStatus(UserStatus status) {
		this.status = status;
	}

	public Set<Permission> getPermissions() {
		return permissions;
	}

	/**
	 * Gán chức năng được tick; null thành tập rỗng.
	 * @author Pham Nhut Gia Huy
	 * @param permissions tập chức năng
	 */
	public void setPermissions(Set<Permission> permissions) {
		this.permissions = EnumSet.noneOf(Permission.class);
		if (permissions != null) {
			this.permissions.addAll(permissions);
		}
	}

	/**
	 * Mã đã tick, cho JSP: ${form.permissionCodes['PRODUCTS']}.
	 * @author Pham Nhut Gia Huy
	 * @return map mã -> true
	 */
	public Map<String, Boolean> getPermissionCodes() {
		Map<String, Boolean> m = new HashMap<>();
		for (Permission p : permissions) {
			m.put(p.name(), true);
		}
		return m;
	}
}
