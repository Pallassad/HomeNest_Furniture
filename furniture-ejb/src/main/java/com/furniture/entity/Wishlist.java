//---------------------------- MAIN ----------------------------//
//  Filename		:	Wishlist.java
//  Purpose			:	Entity anh xa bang dbo.wishlists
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
 * Bảng dbo.wishlists: Sản phẩm yêu thích – khóa chính kép user_id + product_id
 * (TV3).
 * @author Nhom 6
 */
@Entity
@Table(name = "wishlists")
@NamedQuery(name = "Wishlist.findAll", query = "SELECT x FROM Wishlist x")
public class Wishlist implements Serializable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private WishlistPK id = new WishlistPK();

	@MapsId("userId")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@MapsId("productId")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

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

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Wishlist)) {
			return false;
		}
		return id != null && id.equals(((Wishlist) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Wishlist[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public WishlistPK getId() {
		return id;
	}

	public void setId(WishlistPK id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
