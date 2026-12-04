//---------------------------- MAIN ----------------------------//
//  Filename		:	ComboItem.java
//  Purpose			:	Entity anh xa bang dbo.combo_items
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;


/**
 * Bảng dbo.combo_items: Món trong combo – khóa chính kép combo_id + variant_id
 * (TV5).
 * @author Nhom 6
 */
@Entity
@Table(name = "combo_items")
@NamedQuery(name = "ComboItem.findAll", query = "SELECT x FROM ComboItem x")
public class ComboItem implements Serializable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private ComboItemPK id = new ComboItemPK();

	@MapsId("comboId")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "combo_id", nullable = false)
	private Combo combo;

	@MapsId("variantId")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "variant_id", nullable = false)
	private ProductVariant variant;

	@Column(name = "qty", nullable = false)
	private Integer qty;

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof ComboItem)) {
			return false;
		}
		return id != null && id.equals(((ComboItem) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "ComboItem[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public ComboItemPK getId() {
		return id;
	}

	public void setId(ComboItemPK id) {
		this.id = id;
	}

	public Combo getCombo() {
		return combo;
	}

	public void setCombo(Combo combo) {
		this.combo = combo;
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
}
