//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteItem.java
//  Purpose			:	Entity anh xa bang dbo.quote_items
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	13/12/2026
//  Content			:	Them getLineTotal, getRetailPrice (F9)
//  ChangedSign		:	@vy

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;


/**
 * Bảng dbo.quote_items: Dòng báo giá B2B (TV5).
 * @author Nhom 6
 */
@Entity
@Table(name = "quote_items")
@NamedQuery(name = "QuoteItem.findAll", query = "SELECT x FROM QuoteItem x")
public class QuoteItem implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "quote_id", nullable = false)
	private QuoteRequest quote;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "variant_id", nullable = false)
	private ProductVariant variant;

	@Column(name = "qty", nullable = false)
	private Integer qty;

	@Column(name = "unit_price", nullable = false, precision = 18, scale = 0)
	private BigDecimal unitPrice;

	/**
	 * Thành tiền theo giá báo.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return đơn giá báo x số lượng
	 */
	public BigDecimal getLineTotal() {
		return unitPrice.multiply(BigDecimal.valueOf(qty));
	}

	/**
	 * Giá lẻ hiện tại của biến thể.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return giá lẻ
	 */
	public BigDecimal getRetailPrice() {
		return variant.getPrice();
	}

	/**
	 * Thành tiền theo giá lẻ hiện tại.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return giá lẻ x số lượng
	 */
	public BigDecimal getRetailLineTotal() {
		return variant.getPrice().multiply(BigDecimal.valueOf(qty));
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof QuoteItem)) {
			return false;
		}
		return id != null && id.equals(((QuoteItem) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "QuoteItem[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public QuoteRequest getQuote() {
		return quote;
	}

	public void setQuote(QuoteRequest quote) {
		this.quote = quote;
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

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}
}
