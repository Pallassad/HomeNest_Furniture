//---------------------------- MAIN ----------------------------//
//  Filename		:	Address.java
//  Purpose			:	Entity anh xa bang dbo.addresses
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
 * Bảng dbo.addresses: Sổ địa chỉ giao hàng của người dùng (TV1).
 * @author Nhom 6
 */
@Entity
@Table(name = "addresses")
@NamedQueries({
	@NamedQuery(name = "Address.findAll", query = "SELECT x FROM Address x"),
	@NamedQuery(name = "Address.findByUser", query = "SELECT a FROM Address a"
			+ " WHERE a.user.id = :userId ORDER BY a.defaultAddress DESC,"
			+ " a.createdAt DESC, a.id DESC"),
	@NamedQuery(name = "Address.findOwned", query = "SELECT a FROM Address a"
			+ " WHERE a.id = :id AND a.user.id = :userId"),
	@NamedQuery(name = "Address.findDefault", query = "SELECT a FROM Address a"
			+ " WHERE a.user.id = :userId AND a.defaultAddress = TRUE"),
	@NamedQuery(name = "Address.countByUser", query = "SELECT COUNT(a) FROM"
			+ " Address a WHERE a.user.id = :userId")
})
public class Address implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Column(name = "receiver", nullable = false, length = 100)
	private String receiver;

	@Column(name = "phone", nullable = false, length = 15)
	private String phone;

	@Column(name = "province", nullable = false, length = 100)
	private String province;


	@Column(name = "ward", nullable = false, length = 100)
	private String ward;

	@Column(name = "detail", nullable = false, length = 255)
	private String detail;

	@Column(name = "is_default", nullable = false)
	private Boolean defaultAddress = false;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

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
		if (updatedAt == null) {
			updatedAt = now;
		}
	}

	/**
	 * Cập nhật updated_at trước khi lưu thay đổi (@PreUpdate).
	 * @author Nhom 6
	 */
	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	/**
	 * Địa chỉ đầy đủ trên 1 dòng để in lên đơn hàng, phiếu giao:
	 * "12 Lý Thái Tổ, Phường Hoàn Kiếm, Thành phố Hà Nội".
	 * @author Nhom 6
	 * @return địa chỉ đầy đủ (bỏ qua phần trống)
	 */
	public String getFullText() {
		StringBuilder sb = new StringBuilder();
		for (String part : new String[]{detail, ward, province}) {
			if (part != null && !part.isBlank()) {
				if (sb.length() > 0) {
					sb.append(", ");
				}
				sb.append(part.trim());
			}
		}
		return sb.toString();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Address)) {
			return false;
		}
		return id != null && id.equals(((Address) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Address[id=" + id + "]";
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

	public Boolean getDefaultAddress() {
		return defaultAddress;
	}

	public void setDefaultAddress(Boolean defaultAddress) {
		this.defaultAddress = defaultAddress;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
}
