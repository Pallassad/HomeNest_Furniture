//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductVariant.java
//  Purpose			:	Entity anh xa bang dbo.product_variants
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Van Dang
//  Edit date		:	03/12/2026
//  Content			:	Them getLabel(), isActive() cho JSP va phieu nhap
//  ChangedSign		:	@nvdang

//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	04/12/2026
//  Content			:	Tach cot dimensions thanh length_cm, width_cm,
//						height_cm (dung cho khong gian 3D)
//  ChangedSign		:	@huy

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * Bảng dbo.product_variants: Biến thể sản phẩm: màu, chất liệu, kích thước
 * dài / ngang / cao (cm), giá, tồn kho (TV2).
 * @author Nhom 6
 */
@Entity
@Table(name = "product_variants")
@NamedQuery(name = "ProductVariant.findAll", query =
		"SELECT x FROM ProductVariant x")
public class ProductVariant implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@Column(name = "sku", nullable = false, length = 50)
	private String sku;

	@Column(name = "color", length = 50)
	private String color;

	@Column(name = "material", length = 100)
	private String material;

	// @huy: kích thước (cm) tách 3 cột để dựng mô hình 3D
	@Column(name = "length_cm")
	private Integer lengthCm;

	@Column(name = "width_cm")
	private Integer widthCm;

	@Column(name = "height_cm")
	private Integer heightCm;

	@Column(name = "price", nullable = false, precision = 18, scale = 0)
	private BigDecimal price;

	@Column(name = "stock", nullable = false)
	private Integer stock = 0;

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
		if (!(o instanceof ProductVariant)) {
			return false;
		}
		return id != null && id.equals(((ProductVariant) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "ProductVariant[id=" + id + "]";
	}

	// @nvdang: tiện ích cho JSP, phiếu nhập, gợi ý AI
	/**
	 * Mô tả biến thể: "Xám · Vải bố · 200 x 90 x 85 cm".
	 * @author Nguyen Van Dang
	 * @return mô tả, bỏ qua ô trống
	 */
	public String getLabel() {
		return Stream.of(color, material, getDimensions())
				.filter(s -> s != null && !s.isBlank())
				.collect(Collectors.joining(" · "));
	}

	public boolean isActive() {
		return "ACTIVE".equals(status);
	}

	// @huy: ghép lại chuỗi kích thước cho JSP như trước khi tách cột
	/**
	 * Kích thước dạng chữ: "200 x 90 x 85 cm", bỏ qua cạnh chưa nhập.
	 * @author Pham Nhut Gia Huy
	 * @return chuỗi kích thước, null nếu chưa nhập cạnh nào
	 */
	public String getDimensions() {
		String s = Stream.of(lengthCm, widthCm, heightCm)
				.filter(Objects::nonNull)
				.map(String::valueOf)
				.collect(Collectors.joining(" x "));

		return s.isEmpty() ? null : s + " cm";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

	public String getSku() {
		return sku;
	}

	public void setSku(String sku) {
		this.sku = sku;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public String getMaterial() {
		return material;
	}

	public void setMaterial(String material) {
		this.material = material;
	}

	public Integer getLengthCm() {
		return lengthCm;
	}

	public void setLengthCm(Integer lengthCm) {
		this.lengthCm = lengthCm;
	}

	public Integer getWidthCm() {
		return widthCm;
	}

	public void setWidthCm(Integer widthCm) {
		this.widthCm = widthCm;
	}

	public Integer getHeightCm() {
		return heightCm;
	}

	public void setHeightCm(Integer heightCm) {
		this.heightCm = heightCm;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Integer getStock() {
		return stock;
	}

	public void setStock(Integer stock) {
		this.stock = stock;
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

	public void setVersion(Integer version) {
		this.version = version;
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
}
