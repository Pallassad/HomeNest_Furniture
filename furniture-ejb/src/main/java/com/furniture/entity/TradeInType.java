//---------------------------- MAIN ----------------------------//
//  Filename		:	TradeInType.java
//  Purpose			:	Entity anh xa bang dbo.trade_in_types (khung gia thu cu)
//  Create date		:	14/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;


/**
 * Bảng dbo.trade_in_types: Khung giá thu cũ, mỗi loại đồ có 4 giá A đến D
 * (Nhóm 1, F13).
 * @author Pham Nhut Gia Huy
 */
@Entity
@Table(name = "trade_in_types")
@NamedQuery(name = "TradeInType.findAll", query =
		"SELECT x FROM TradeInType x")
public class TradeInType implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "code", nullable = false, length = 20)
	private String code;

	@Column(name = "name", nullable = false, length = 100)
	private String name;

	@Column(name = "price_a", nullable = false, precision = 18, scale = 0)
	private BigDecimal priceA = BigDecimal.ZERO;

	@Column(name = "price_b", nullable = false, precision = 18, scale = 0)
	private BigDecimal priceB = BigDecimal.ZERO;

	@Column(name = "price_c", nullable = false, precision = 18, scale = 0)
	private BigDecimal priceC = BigDecimal.ZERO;

	@Column(name = "price_d", nullable = false, precision = 18, scale = 0)
	private BigDecimal priceD = BigDecimal.ZERO;

	@Column(name = "sort_order", nullable = false)
	private Integer sortOrder = 0;

	@Column(name = "is_active", nullable = false)
	private Boolean active = true;

	@Version
	@Column(name = "version", nullable = false)
	private Integer version;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	/**
	 * Gán thời điểm tạo trước khi lưu lần đầu (@PrePersist).
	 * @author Pham Nhut Gia Huy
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
	 * @author Pham Nhut Gia Huy
	 */
	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	/**
	 * Giá thu theo tình trạng.
	 * @author Pham Nhut Gia Huy
	 * @param grade A, B, C hoặc D
	 * @return giá trong khung
	 */
	public BigDecimal priceOf(String grade) {
		return switch (grade) {
			case "A" -> priceA;
			case "B" -> priceB;
			case "C" -> priceC;
			case "D" -> priceD;
			default -> throw new IllegalArgumentException(grade);
		};
	}

	/**
	 * Bốn giá A đến D theo thứ tự, cho JSP lặp.
	 * @author Pham Nhut Gia Huy
	 * @return tình trạng -> giá
	 */
	public Map<String, BigDecimal> getPrices() {
		Map<String, BigDecimal> out = new LinkedHashMap<>();

		out.put("A", priceA);
		out.put("B", priceB);
		out.put("C", priceC);
		out.put("D", priceD);
		return out;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof TradeInType)) {
			return false;
		}
		return id != null && id.equals(((TradeInType) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "TradeInType[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public BigDecimal getPriceA() {
		return priceA;
	}

	public void setPriceA(BigDecimal priceA) {
		this.priceA = priceA;
	}

	public BigDecimal getPriceB() {
		return priceB;
	}

	public void setPriceB(BigDecimal priceB) {
		this.priceB = priceB;
	}

	public BigDecimal getPriceC() {
		return priceC;
	}

	public void setPriceC(BigDecimal priceC) {
		this.priceC = priceC;
	}

	public BigDecimal getPriceD() {
		return priceD;
	}

	public void setPriceD(BigDecimal priceD) {
		this.priceD = priceD;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(Integer sortOrder) {
		this.sortOrder = sortOrder;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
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
