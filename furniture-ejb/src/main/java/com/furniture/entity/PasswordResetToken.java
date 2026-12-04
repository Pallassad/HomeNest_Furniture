//---------------------------- MAIN ----------------------------//
//  Filename		:	PasswordResetToken.java
//  Purpose			:	Entity anh xa bang dbo.password_reset_tokens
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;


/**
 * Bảng dbo.password_reset_tokens: Token đặt lại mật khẩu – chỉ lưu hash (TV1).
 * @author Nhom 6
 */
@Entity
@Table(name = "password_reset_tokens")
@NamedQueries({
	@NamedQuery(name = "PasswordResetToken.findAll", query =
			"SELECT x FROM PasswordResetToken x"),
	@NamedQuery(name = "PasswordResetToken.findByHash", query =
			"SELECT t FROM PasswordResetToken t JOIN FETCH t.user"
			+ " WHERE t.tokenHash = :hash"),
	@NamedQuery(name = "PasswordResetToken.findUnusedByUser", query =
			"SELECT t FROM PasswordResetToken t WHERE t.user.id = :userId"
			+ " AND t.used = FALSE"),
	@NamedQuery(name = "PasswordResetToken.countRecent", query =
			"SELECT COUNT(t) FROM PasswordResetToken t"
			+ " WHERE t.user.id = :userId AND t.createdAt > :since")
})
public class PasswordResetToken implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Column(name = "token_hash", nullable = false, length = 64)
	private String tokenHash;

	@Column(name = "expires_at", nullable = false)
	private LocalDateTime expiresAt;

	@Column(name = "used", nullable = false)
	private Boolean used = false;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	/**
	 * Gán thời điểm tạo trước khi lưu lần đầu (@PrePersist).
	 * @author Nhom 6
	 */
	@PrePersist
	protected void onCreate() {
		LocalDateTime now = LocalDateTime.now();
		if (createdAt == null) {
			createdAt = now;
		}
	}

	/**
	 * Token còn dùng được: chưa dùng và chưa hết hạn.
	 * @author Nhom 6
	 * @param now thời điểm hiện tại
	 * @return true nếu còn hiệu lực
	 */
	public boolean isUsable(LocalDateTime now) {
		return !Boolean.TRUE.equals(used) && expiresAt != null
				&& expiresAt.isAfter(now);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof PasswordResetToken)) {
			return false;
		}
		return id != null && id.equals(((PasswordResetToken) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "PasswordResetToken[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getTokenHash() {
		return tokenHash;
	}

	public void setTokenHash(String tokenHash) {
		this.tokenHash = tokenHash;
	}

	public LocalDateTime getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(LocalDateTime expiresAt) {
		this.expiresAt = expiresAt;
	}

	public Boolean getUsed() {
		return used;
	}

	public void setUsed(Boolean used) {
		this.used = used;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
