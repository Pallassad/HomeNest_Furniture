//---------------------------- MAIN ----------------------------//
//  Filename		:	Coupon.java
//  Purpose			:	Entity anh xa bang dbo.coupons
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Them chu ma ca nhan (user_id), trang thai hien thi,
//						ngay dang chu cho JSP (F5)
//  ChangedSign		:	@nhat
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	14/12/2026
//  Content			:	Them cot source (MANUAL / TRADE_IN / EVENT) cho ma do he thong
//						phat (Thu cu doi moi)
//  ChangedSign		:	@huy

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;


/**
 * Bảng dbo.coupons: Mã giảm giá (TV3).
 * @author Nhom 6
 */
@Entity
@Table(name = "coupons")
@NamedQuery(name = "Coupon.findAll", query = "SELECT x FROM Coupon x")
public class Coupon implements Serializable {

	private static final long serialVersionUID = 1L;
	// @huy: nguồn phát mã
	public static final String MANUAL = "MANUAL";
	public static final String TRADE_IN = "TRADE_IN";
	public static final String EVENT = "EVENT";
	private static final DateTimeFormatter DISPLAY =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "code", nullable = false, length = 30)
	private String code;

	@Column(name = "description", length = 255)
	private String description;

	@Column(name = "type", nullable = false, length = 10)
	private String type;

	@Column(name = "value", nullable = false, precision = 18, scale = 0)
	private BigDecimal value;

	@Column(name = "max_discount", precision = 18, scale = 0)
	private BigDecimal maxDiscount;

	@Column(name = "min_order", nullable = false, precision = 18, scale = 0)
	private BigDecimal minOrder = BigDecimal.ZERO;

	@Column(name = "start_at", nullable = false)
	private LocalDateTime startAt;

	@Column(name = "end_at", nullable = false)
	private LocalDateTime endAt;

	@Column(name = "usage_limit", nullable = false)
	private Integer usageLimit;

	@Column(name = "used_count", nullable = false)
	private Integer usedCount = 0;

	@Column(name = "is_active", nullable = false)
	private Boolean active = true;

	// @nhat: mã cá nhân, NULL = mã dùng chung
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	// @huy: MANUAL = Admin tạo; TRADE_IN, EVENT = hệ thống phát
	@Column(name = "source", nullable = false, length = 10)
	private String source = MANUAL;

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
		if (!(o instanceof Coupon)) {
			return false;
		}
		return id != null && id.equals(((Coupon) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Coupon[id=" + id + "]";
	}

	// @nhat: tiện ích cho JSP và CouponService
	/**
	 * Trạng thái để hiển thị: OFF (đã tắt), UPCOMING (chưa tới ngày),
	 * EXPIRED (hết hạn), USED_UP (hết lượt), RUNNING (đang dùng được).
	 * @author Nguyen Si Minh Nhat
	 * @return mã trạng thái
	 */
	public String getState() {
		LocalDateTime now = LocalDateTime.now();

		if (!Boolean.TRUE.equals(active)) {
			return "OFF";
		}
		if (now.isBefore(startAt)) {
			return "UPCOMING";
		}
		if (!now.isBefore(endAt)) {
			return "EXPIRED";
		}
		return usedCount >= usageLimit ? "USED_UP" : "RUNNING";
	}

	public boolean isPercent() {
		return "PERCENT".equals(type);
	}

	// @huy
	public boolean isTradeIn() {
		return TRADE_IN.equals(source);
	}

	// @huy: mã do hệ thống phát, Admin không sửa được
	public boolean isIssued() {
		return !MANUAL.equals(source);
	}

	public String getStartAtText() {
		return startAt == null ? "" : startAt.format(DISPLAY);
	}

	public String getEndAtText() {
		return endAt == null ? "" : endAt.format(DISPLAY);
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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public BigDecimal getValue() {
		return value;
	}

	public void setValue(BigDecimal value) {
		this.value = value;
	}

	public BigDecimal getMaxDiscount() {
		return maxDiscount;
	}

	public void setMaxDiscount(BigDecimal maxDiscount) {
		this.maxDiscount = maxDiscount;
	}

	public BigDecimal getMinOrder() {
		return minOrder;
	}

	public void setMinOrder(BigDecimal minOrder) {
		this.minOrder = minOrder;
	}

	public LocalDateTime getStartAt() {
		return startAt;
	}

	public void setStartAt(LocalDateTime startAt) {
		this.startAt = startAt;
	}

	public LocalDateTime getEndAt() {
		return endAt;
	}

	public void setEndAt(LocalDateTime endAt) {
		this.endAt = endAt;
	}

	public Integer getUsageLimit() {
		return usageLimit;
	}

	public void setUsageLimit(Integer usageLimit) {
		this.usageLimit = usageLimit;
	}

	public Integer getUsedCount() {
		return usedCount;
	}

	public void setUsedCount(Integer usedCount) {
		this.usedCount = usedCount;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	// @huy
	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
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
