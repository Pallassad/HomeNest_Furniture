//---------------------------- MAIN ----------------------------//
//  Filename		:	OrderItem.java
//  Purpose			:	Entity anh xa bang dbo.order_items
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	13/12/2026
//  Content			:	Them warranty_months chup luc mua (F12)
//  ChangedSign		:	@vy
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	13/12/2026
//  Content			:	Ham tinh han bao hanh getWarrantyUntil,
//						isUnderWarranty, getWarrantyUntilText (F12)
//  ChangedSign		:	@vy

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;


/**
 * Bảng dbo.order_items: Dòng đơn hàng – chụp lại tên, giá lúc mua (TV4).
 * @author Nhom 6
 */
@Entity
@Table(name = "order_items")
@NamedQuery(name = "OrderItem.findAll", query = "SELECT x FROM OrderItem x")
public class OrderItem implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", nullable = false)
	private Order order;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "variant_id", nullable = false)
	private ProductVariant variant;

	@Column(name = "product_name", nullable = false, length = 200)
	private String productName;

	@Column(name = "variant_desc", length = 200)
	private String variantDesc;

	@Column(name = "sku", nullable = false, length = 50)
	private String sku;

	@Column(name = "unit_price", nullable = false, precision = 18, scale = 0)
	private BigDecimal unitPrice;

	@Column(name = "qty", nullable = false)
	private Integer qty;

	@Column(name = "warranty_months", nullable = false) // @vy
	private Integer warrantyMonths;

	@Column(name = "line_total", precision = 18, scale = 0, insertable = false,
			updatable = false)
	private BigDecimal lineTotal;

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof OrderItem)) {
			return false;
		}
		return id != null && id.equals(((OrderItem) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "OrderItem[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public Order getOrder() {
		return order;
	}

	public void setOrder(Order order) {
		this.order = order;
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

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}

	public Integer getQty() {
		return qty;
	}

	public void setQty(Integer qty) {
		this.qty = qty;
	}

	public Integer getWarrantyMonths() { // @vy
		return warrantyMonths;
	}

	public void setWarrantyMonths(Integer warrantyMonths) { // @vy
		this.warrantyMonths = warrantyMonths;
	}

	/**
	 * Ngày hết hạn bảo hành = ngày giao + số tháng chụp lúc mua.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return ngày hết hạn; null nếu đơn chưa giao
	 */
	public LocalDate getWarrantyUntil() { // @vy
		if (order == null || order.getDeliveredAt() == null
				|| warrantyMonths == null) {
			return null;
		}
		return order.getDeliveredAt().toLocalDate().plusMonths(warrantyMonths);
	}

	/**
	 * Món còn trong hạn bảo hành (đúng ngày hết hạn vẫn còn hạn).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return true nếu còn bảo hành
	 */
	public boolean isUnderWarranty() { // @vy
		LocalDate until = getWarrantyUntil();
		return warrantyMonths != null && warrantyMonths > 0 && until != null
				&& !LocalDate.now().isAfter(until);
	}

	/**
	 * Hạn bảo hành dạng dd/MM/yyyy.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return chuỗi ngày; rỗng nếu chưa có hạn
	 */
	public String getWarrantyUntilText() { // @vy
		LocalDate until = getWarrantyUntil();
		return until == null ? ""
				: until.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	/** Do SQL Server tự tính (unit_price * qty), chỉ đọc. */
	public BigDecimal getLineTotal() {
		return lineTotal;
	}
}
