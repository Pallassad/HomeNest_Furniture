//---------------------------- MAIN ----------------------------//
//  Filename		:	RentalItem.java
//  Purpose			:	Entity anh xa bang dbo.rental_items
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;


/**
 * Bảng dbo.rental_items: 1 món trong hợp đồng thuê. Chụp lại tên, SKU,
 * giá thuê / tháng và tiền cọc lúc lập để đổi giá sau không ảnh hưởng.
 * @author Nguyen Si Minh Nhat
 */
@Entity
@Table(name = "rental_items")
public class RentalItem implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "rental_id", nullable = false)
	private Rental rental;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "variant_id", nullable = false)
	private ProductVariant variant;

	@Column(name = "product_name", nullable = false, length = 200)
	private String productName;

	@Column(name = "variant_desc", length = 200)
	private String variantDesc;

	@Column(name = "sku", nullable = false, length = 50)
	private String sku;

	@Column(name = "monthly_price", nullable = false, precision = 18,
			scale = 0)
	private BigDecimal monthlyPrice;

	@Column(name = "deposit", nullable = false, precision = 18, scale = 0)
	private BigDecimal deposit;

	@Column(name = "qty", nullable = false)
	private Integer qty;

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof RentalItem)) {
			return false;
		}
		return id != null && id.equals(((RentalItem) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "RentalItem[id=" + id + "]";
	}

	/**
	 * Tiền thuê 1 tháng của dòng (giá thuê x số lượng).
	 * @author Nguyen Si Minh Nhat
	 * @return số tiền
	 */
	public BigDecimal getLineMonthly() {
		return monthlyPrice.multiply(BigDecimal.valueOf(qty));
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public Rental getRental() {
		return rental;
	}

	public void setRental(Rental rental) {
		this.rental = rental;
	}

	public ProductVariant getVariant() {
		return variant;
	}

	public void setVariant(ProductVariant variant) {
		this.variant = variant;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public String getVariantDesc() {
		return variantDesc;
	}

	public void setVariantDesc(String variantDesc) {
		this.variantDesc = variantDesc;
	}

	public String getSku() {
		return sku;
	}

	public void setSku(String sku) {
		this.sku = sku;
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

	public Integer getQty() {
		return qty;
	}

	public void setQty(Integer qty) {
		this.qty = qty;
	}
}
