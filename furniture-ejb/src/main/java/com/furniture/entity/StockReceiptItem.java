//---------------------------- MAIN ----------------------------//
//  Filename		:	StockReceiptItem.java
//  Purpose			:	Entity anh xa bang dbo.stock_receipt_items
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Van Dang
//  Edit date		:	03/12/2026
//  Content			:	Them getLineTotal() (so luong x don gia)
//  ChangedSign		:	@nvdang

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;


/**
 * Bảng dbo.stock_receipt_items: Dòng phiếu nhập kho (TV2).
 * @author Nhom 6
 */
@Entity
@Table(name = "stock_receipt_items")
@NamedQuery(name = "StockReceiptItem.findAll", query =
		"SELECT x FROM StockReceiptItem x")
public class StockReceiptItem implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "receipt_id", nullable = false)
	private StockReceipt receipt;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "variant_id", nullable = false)
	private ProductVariant variant;

	@Column(name = "qty", nullable = false)
	private Integer qty;

	@Column(name = "unit_cost", nullable = false, precision = 18, scale = 0)
	private BigDecimal unitCost;

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof StockReceiptItem)) {
			return false;
		}
		return id != null && id.equals(((StockReceiptItem) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "StockReceiptItem[id=" + id + "]";
	}

	// @nvdang
	/**
	 * Thành tiền của dòng = số lượng x đơn giá nhập.
	 * @author Nguyen Van Dang
	 * @return thành tiền
	 */
	public BigDecimal getLineTotal() {
		return unitCost.multiply(BigDecimal.valueOf(qty));
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public StockReceipt getReceipt() {
		return receipt;
	}

	public void setReceipt(StockReceipt receipt) {
		this.receipt = receipt;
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

	public BigDecimal getUnitCost() {
		return unitCost;
	}

	public void setUnitCost(BigDecimal unitCost) {
		this.unitCost = unitCost;
	}
}
