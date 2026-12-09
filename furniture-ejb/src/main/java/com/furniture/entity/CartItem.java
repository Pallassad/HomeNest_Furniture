//---------------------------- MAIN ----------------------------//
//  Filename		:	CartItem.java
//  Purpose			:	Entity anh xa bang dbo.cart_items
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Them tien ich cho trang gio hang: thanh tien, con mua
//						duoc khong (F6)
//  ChangedSign		:	@nhat

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;


/**
 * Bảng dbo.cart_items: Dòng trong giỏ hàng – không lưu giá (TV3).
 * @author Nhom 6
 */
@Entity
@Table(name = "cart_items")
@NamedQuery(name = "CartItem.findAll", query = "SELECT x FROM CartItem x")
public class CartItem implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "variant_id", nullable = false)
	private ProductVariant variant;

	@Column(name = "qty", nullable = false)
	private Integer qty;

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

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof CartItem)) {
			return false;
		}
		return id != null && id.equals(((CartItem) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "CartItem[id=" + id + "]";
	}

	// @nhat: tiện ích cho trang giỏ hàng (giá luôn đọc từ biến thể)
	/**
	 * Thành tiền theo giá hiện tại của biến thể.
	 * @author Nguyen Si Minh Nhat
	 * @return giá x số lượng
	 */
	public BigDecimal getLineTotal() {
		return variant.getPrice().multiply(BigDecimal.valueOf(qty));
	}

	/**
	 * Biến thể và sản phẩm còn bán và đủ hàng cho số lượng trong giỏ.
	 * @author Nguyen Si Minh Nhat
	 * @return true nếu đặt mua được
	 */
	public boolean isAvailable() {
		return variant.isActive() && variant.getProduct().isActive()
				&& variant.getStock() >= qty;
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

	public ProductVariant getVariant() {
		return variant;
	}

	public void setVariant(ProductVariant variant) {
		this.variant = variant;
	}

	public Integer getQty() {
		return qty;
	}

	public void setQty(Integer qty) {
		this.qty = qty;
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
