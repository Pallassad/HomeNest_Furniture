//---------------------------- MAIN ----------------------------//
//  Filename		:	Product.java
//  Purpose			:	Entity anh xa bang dbo.products
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Van Dang
//  Edit date		:	03/12/2026
//  Content			:	Them getter tien ich cho JSP (ton kho,
//						khoang gia, anh dai dien)
//  ChangedSign		:	@nvdang

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;


/**
 * Bảng dbo.products: Sản phẩm (TV2).
 * @author Nhom 6
 */
@Entity
@Table(name = "products")
@NamedQuery(name = "Product.findAll", query = "SELECT x FROM Product x")
public class Product implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "category_id", nullable = false)
	private Category category;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "brand_id", nullable = true)
	private Brand brand;

	@Column(name = "name", nullable = false, length = 200)
	private String name;

	@Column(name = "slug", nullable = false, length = 220)
	private String slug;

	@Column(name = "description")
	private String description;

	@Column(name = "style", length = 50)
	private String style;

	/** Thời hạn bảo hành (tháng), 0 = không bảo hành, tối đa 120. */
	@Column(name = "warranty_months", nullable = false)
	private Integer warrantyMonths = 12;

	@Column(name = "status", nullable = false, length = 10)
	private String status = "ACTIVE";

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@OneToMany(mappedBy = "product", cascade = {CascadeType.PERSIST,
			CascadeType.MERGE})
	@OrderBy("id ASC")
	private List<ProductVariant> variants = new ArrayList<>();

	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval =
			true)
	@OrderBy("sortOrder ASC")
	private List<ProductImage> images = new ArrayList<>();

	@ManyToMany
	@JoinTable(name = "product_spaces",
			   joinColumns = @JoinColumn(name = "product_id"),
			   inverseJoinColumns = @JoinColumn(name = "space_id"))
	private Set<Space> spaces = new HashSet<>();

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
		if (!(o instanceof Product)) {
			return false;
		}
		return id != null && id.equals(((Product) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Product[id=" + id + "]";
	}

	// @nvdang: tiện ích cho JSP
	/**
	 * Tổng tồn kho của mọi biến thể.
	 * @author Nguyen Van Dang
	 * @return tổng tồn kho
	 */
	public int getTotalStock() {
		return variants.stream().mapToInt(ProductVariant::getStock).sum();
	}

	/**
	 * Giá thấp nhất trong các biến thể đang bán.
	 * @author Nguyen Van Dang
	 * @return giá thấp nhất, hoặc null nếu chưa có biến thể
	 */
	public BigDecimal getMinPrice() {
		return variants.stream().filter(ProductVariant::isActive)
				.map(ProductVariant::getPrice).min(BigDecimal::compareTo)
				.orElse(null);
	}

	/**
	 * Giá cao nhất trong các biến thể đang bán.
	 * @author Nguyen Van Dang
	 * @return giá cao nhất, hoặc null nếu chưa có biến thể
	 */
	public BigDecimal getMaxPrice() {
		return variants.stream().filter(ProductVariant::isActive)
				.map(ProductVariant::getPrice).max(BigDecimal::compareTo)
				.orElse(null);
	}

	/**
	 * Link ảnh đại diện (is_primary), không có thì ảnh đầu tiên.
	 * @author Nguyen Van Dang
	 * @return link ảnh, hoặc null nếu chưa có ảnh
	 */
	public String getPrimaryImageUrl() {
		return images.stream().filter(ProductImage::getPrimary).findFirst()
				.or(() -> images.stream().findFirst())
				.map(ProductImage::getUrl).orElse(null);
	}

	public boolean isActive() {
		return "ACTIVE".equals(status);
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	public Brand getBrand() {
		return brand;
	}

	public void setBrand(Brand brand) {
		this.brand = brand;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getStyle() {
		return style;
	}

	public void setStyle(String style) {
		this.style = style;
	}

	public Integer getWarrantyMonths() {
		return warrantyMonths;
	}

	public void setWarrantyMonths(Integer warrantyMonths) {
		this.warrantyMonths = warrantyMonths;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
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

	public List<ProductVariant> getVariants() {
		return variants;
	}

	public void setVariants(List<ProductVariant> variants) {
		this.variants = variants;
	}

	public List<ProductImage> getImages() {
		return images;
	}

	public void setImages(List<ProductImage> images) {
		this.images = images;
	}

	public Set<Space> getSpaces() {
		return spaces;
	}

	public void setSpaces(Set<Space> spaces) {
		this.spaces = spaces;
	}
}
