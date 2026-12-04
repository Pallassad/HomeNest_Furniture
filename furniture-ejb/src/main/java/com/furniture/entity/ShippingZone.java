//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingZone.java
//  Purpose			:	Entity anh xa bang dbo.shipping_zones
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * Bảng dbo.shipping_zones: Vùng giao hàng và phí ship (TV4).
 * @author Nhom 6
 */
@Entity
@Table(name = "shipping_zones")
@NamedQuery(name = "ShippingZone.findAll", query =
		"SELECT x FROM ShippingZone x")
public class ShippingZone implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "name", nullable = false, length = 100)
	private String name;

	@Column(name = "fee", nullable = false, precision = 18, scale = 0)
	private BigDecimal fee;

	@Column(name = "free_ship_min", precision = 18, scale = 0)
	private BigDecimal freeShipMin;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@OneToMany(mappedBy = "zone", cascade = CascadeType.ALL, orphanRemoval =
			true)
	@OrderBy("province ASC")
	private List<ShippingZoneProvince> provinces = new ArrayList<>();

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
		if (!(o instanceof ShippingZone)) {
			return false;
		}
		return id != null && id.equals(((ShippingZone) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "ShippingZone[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public BigDecimal getFreeShipMin() {
		return freeShipMin;
	}

	public void setFreeShipMin(BigDecimal freeShipMin) {
		this.freeShipMin = freeShipMin;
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

	public List<ShippingZoneProvince> getProvinces() {
		return provinces;
	}

	public void setProvinces(List<ShippingZoneProvince> provinces) {
		this.provinces = provinces;
	}
}
