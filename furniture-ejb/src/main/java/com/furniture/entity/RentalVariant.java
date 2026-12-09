//---------------------------- MAIN ----------------------------//
//  Filename		:	RentalVariant.java
//  Purpose			:	Entity anh xa bang dbo.rental_variants (cho thue)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;


/**
 * Bảng dbo.rental_variants: biến thể được cho thuê, giá thuê / tháng,
 * tiền cọc và kho cho thuê (tách riêng kho bán).
 * @author Nguyen Si Minh Nhat
 */
@Entity
@Table(name = "rental_variants")
public class RentalVariant implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "variant_id", nullable = false)
	private ProductVariant variant;

	@Column(name = "monthly_price", nullable = false, precision = 18,
			scale = 0)
	private BigDecimal monthlyPrice;

	@Column(name = "deposit", nullable = false, precision = 18, scale = 0)
	private BigDecimal deposit = BigDecimal.ZERO;

	@Column(name = "min_months", nullable = false)
	private Integer minMonths = 1;

	@Column(name = "total_qty", nullable = false)
	private Integer totalQty = 0;

	@Column(name = "available_qty", nullable = false)
	private Integer availableQty = 0;

	@Column(name = "status", nullable = false, length = 10)
	private String status = "ACTIVE";

	@Version
	@Column(name = "version", nullable = false)
	private Integer version;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	/**
	 * Gán thời điểm tạo trước khi lưu lần đầu (@PrePersist).
	 * @author Nguyen Si Minh Nhat
	 */
	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
		updatedAt = createdAt;
	}

	/**
	 * Cập nhật updated_at trước khi lưu thay đổi (@PreUpdate).
	 * @author Nguyen Si Minh Nhat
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
		if (!(o instanceof RentalVariant)) {
			return false;
		}
		return id != null && id.equals(((RentalVariant) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "RentalVariant[id=" + id + "]";
	}

	public boolean isActive() {
		return "ACTIVE".equals(status);
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public ProductVariant getVariant() {
		return variant;
	}

	public void setVariant(ProductVariant variant) {
		this.variant = variant;
	}

	public BigDecimal getMonthlyPrice() {
		return monthlyPrice;
	}

	public void setMonthlyPrice(BigDecimal monthlyPrice) {
		this.monthlyPrice = monthlyPrice;
	}

	public BigDecimal getDeposit() {
		return deposit;
	}

	public void setDeposit(BigDecimal deposit) {
		this.deposit = deposit;
	}

	public Integer getMinMonths() {
		return minMonths;
	}

	public void setMinMonths(Integer minMonths) {
		this.minMonths = minMonths;
	}

	public Integer getTotalQty() {
		return totalQty;
	}

	public void setTotalQty(Integer totalQty) {
		this.totalQty = totalQty;
	}

	public Integer getAvailableQty() {
		return availableQty;
	}

	public void setAvailableQty(Integer availableQty) {
		this.availableQty = availableQty;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Integer getVersion() {
		return version;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}
}
