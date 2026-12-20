//---------------------------- MAIN ----------------------------//
//  Filename		:	User.java
//  Purpose			:	Entity anh xa bang dbo.users
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;


/**
 * Ánh xạ bảng dbo.users.
 * @author Pham Nhut Gia Huy
 */
@Entity
@Table(name = "users")
@NamedQueries({
	@NamedQuery(name = "User.findByLogin",
		query = "SELECT u FROM User u WHERE LOWER(u.username) = :login OR "
				+ "u.email = :login"),
	@NamedQuery(name = "User.countByUsername",
		query = "SELECT COUNT(u) FROM User u WHERE LOWER(u.username) = "
				+ ":username AND u.id <> :excludeId"),
	@NamedQuery(name = "User.countByEmail",
		query = "SELECT COUNT(u) FROM User u WHERE u.email = :email AND u.id "
				+ "<> :excludeId"),
	@NamedQuery(name = "User.countActiveAdmins",
		query = "SELECT COUNT(u) FROM User u WHERE u.role = "
				+ "com.furniture.entity.Role.ADMIN AND u.status = "
				+ "com.furniture.entity.UserStatus.ACTIVE"),
	@NamedQuery(name = "User.countByRole",
		query = "SELECT COUNT(u) FROM User u WHERE u.role = :role"),
	@NamedQuery(name = "User.countByStatus",
		query = "SELECT COUNT(u) FROM User u WHERE u.status = :status"),
	@NamedQuery(name = "User.findByEmail",
		query = "SELECT u FROM User u WHERE u.email = :email"),
	@NamedQuery(name = "User.findActiveStaff",
		query = "SELECT u FROM User u WHERE u.role IN :roles AND u.status"
				+ " = :status ORDER BY u.fullName, u.id")
})
public class User implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DISPLAY =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "username", nullable = false, length = 50, updatable = false)
	private String username;

	@Column(name = "email", nullable = false, length = 255)
	private String email;

	@Column(name = "password_hash", nullable = false, length = 60)
	private String passwordHash;

	@Column(name = "full_name", nullable = false, length = 100)
	private String fullName;

	@Column(name = "phone", length = 15)
	private String phone;

	@Enumerated(EnumType.STRING)
	@Column(name = "role", nullable = false, length = 10)
	private Role role = Role.CUSTOMER;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 10)
	private UserStatus status = UserStatus.ACTIVE;

	@Column(name = "last_login_at")
	private LocalDateTime lastLoginAt;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	/** Chức năng quản trị được cấp (chỉ STAFF có dòng, bảng
	 *  user_permissions). Nạp khi cần (LAZY). */
	@ElementCollection
	@CollectionTable(name = "user_permissions",
			joinColumns = @JoinColumn(name = "user_id"))
	@Enumerated(EnumType.STRING)
	@Column(name = "permission", nullable = false, length = 40)
	private Set<Permission> permissions = new HashSet<>();

	/**
	 * Gán thời điểm tạo trước khi lưu lần đầu (@PrePersist).
	 * @author Pham Nhut Gia Huy
	 */
	@PrePersist
	void onCreate() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;
	}

	/**
	 * Cập nhật updated_at trước khi lưu thay đổi (@PreUpdate).
	 * @author Pham Nhut Gia Huy
	 */
	@PreUpdate
	void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	// ---- Tiện ích cho JSP ----
	public String getInitials() {
		return com.furniture.dto.SessionUser.initialsOf(fullName);
	}

	public boolean isLocked() {
		return status == UserStatus.LOCKED;
	}

	public String getCreatedAtText() {
		return createdAt == null ? "" : createdAt.format(DISPLAY);
	}

	public String getLastLoginAtText() {
		return lastLoginAt == null ? "Chưa đăng nhập"
				: lastLoginAt.format(DISPLAY);
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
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

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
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

	public LocalDateTime getLastLoginAt() {
		return lastLoginAt;
	}

	public void setLastLoginAt(LocalDateTime lastLoginAt) {
		this.lastLoginAt = lastLoginAt;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public Set<Permission> getPermissions() {
		return permissions;
	}

	public void setPermissions(Set<Permission> permissions) {
		this.permissions = permissions;
	}
}
