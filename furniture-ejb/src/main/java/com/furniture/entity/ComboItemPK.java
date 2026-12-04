//---------------------------- MAIN ----------------------------//
//  Filename		:	ComboItemPK.java
//  Purpose			:	Khoa chinh kep cua bang dbo.combo_items
//						(combo_id, variant_id)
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
 * Khóa chính kép của bảng dbo.combo_items (combo_id, variant_id).
 * @author Nhom 6
 */
@Embeddable
public class ComboItemPK implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "combo_id")
	private Long comboId;

	@Column(name = "variant_id")
	private Long variantId;

	/**
	 * Constructor rỗng (JPA yêu cầu).
	 * @author Nhom 6
	 */
	public ComboItemPK() {
	}

	/**
	 * Tạo khóa chính kép.
	 * @author Nhom 6
	 * @param comboId giá trị cột comboId
	 * @param variantId giá trị cột variantId
	 */
	public ComboItemPK(Long comboId, Long variantId) {
		this.comboId = comboId;
		this.variantId = variantId;
	}

	public Long getComboId() {
		return comboId;
	}

	public void setComboId(Long v) {
		this.comboId = v;
	}

	public Long getVariantId() {
		return variantId;
	}

	public void setVariantId(Long v) {
		this.variantId = v;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof ComboItemPK)) {
			return false;
		}
		ComboItemPK k = (ComboItemPK) o;
		return Objects.equals(comboId, k.comboId) && Objects.equals(variantId,
				k.variantId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(comboId, variantId);
	}

	@Override
	public String toString() {
		return "ComboItemPK[" + comboId + ", " + variantId + "]";
	}
}
