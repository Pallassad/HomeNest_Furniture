//---------------------------- MAIN ----------------------------//
//  Filename		:	WishlistPK.java
//  Purpose			:	Khoa chinh kep cua bang dbo.wishlists
//						(user_id, product_id)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;


/**
 * Khóa chính kép của bảng dbo.wishlists (user_id, product_id).
 * @author Nhom 6
 */
@Embeddable
public class WishlistPK implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "user_id")
	private Long userId;

	@Column(name = "product_id")
	private Long productId;

	/**
	 * Constructor rỗng (JPA yêu cầu).
	 * @author Nhom 6
	 */
	public WishlistPK() {
	}

	/**
	 * Tạo khóa chính kép.
	 * @author Nhom 6
	 * @param userId giá trị cột userId
	 * @param productId giá trị cột productId
	 */
	public WishlistPK(Long userId, Long productId) {
		this.userId = userId;
		this.productId = productId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long v) {
		this.userId = v;
	}

	public Long getProductId() {
		return productId;
	}

	public void setProductId(Long v) {
		this.productId = v;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof WishlistPK)) {
			return false;
		}
		WishlistPK k = (WishlistPK) o;
		return Objects.equals(userId, k.userId) && Objects.equals(productId,
				k.productId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(userId, productId);
	}

	@Override
	public String toString() {
		return "WishlistPK[" + userId + ", " + productId + "]";
	}
}
