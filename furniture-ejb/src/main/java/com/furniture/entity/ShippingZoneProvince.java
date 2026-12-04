//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingZoneProvince.java
//  Purpose			:	Entity anh xa bang dbo.shipping_zone_provinces
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;


/**
 * Bảng dbo.shipping_zone_provinces: Tỉnh thuộc vùng giao hàng – mỗi tỉnh 1 vùng
 * (TV4).
 * @author Nhom 6
 */
@Entity
@Table(name = "shipping_zone_provinces")
@NamedQuery(name = "ShippingZoneProvince.findAll", query =
		"SELECT x FROM ShippingZoneProvince x")
public class ShippingZoneProvince implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "zone_id", nullable = false)
	private ShippingZone zone;

	@Column(name = "province", nullable = false, length = 100)
	private String province;

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof ShippingZoneProvince)) {
			return false;
		}
		return id != null && id.equals(((ShippingZoneProvince) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "ShippingZoneProvince[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public ShippingZone getZone() {
		return zone;
	}

	public void setZone(ShippingZone zone) {
		this.zone = zone;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}
}
