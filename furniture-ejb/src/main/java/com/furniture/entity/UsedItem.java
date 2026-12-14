//---------------------------- MAIN ----------------------------//
//  Filename		:	UsedItem.java
//  Purpose			:	Entity anh xa bang dbo.used_items (kho do cu)
//  Create date		:	14/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;


/**
 * Bảng dbo.used_items: Kho đồ cũ, tách hẳn khỏi tồn kho hàng mới
 * (Nhóm 1, F13). Loại và tình trạng đọc qua yêu cầu thu.
 * @author Pham Nhut Gia Huy
 */
@Entity
@Table(name = "used_items")
@NamedQuery(name = "UsedItem.findAll", query =
		"SELECT x FROM UsedItem x")
public class UsedItem implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String CHECKING = "CHECKING";
	public static final String STORED = "STORED";
	public static final String RECYCLED = "RECYCLED";
	public static final String LIQUIDATED = "LIQUIDATED";
	public static final String RETURNED = "RETURNED";
	/** Thứ tự các tab ở trang kho đồ cũ. */
	public static final List<String> STATUSES =
			List.of(CHECKING, STORED, RECYCLED, LIQUIDATED, RETURNED);
	private static final DateTimeFormatter DATE_TIME =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "request_id", nullable = false)
	private TradeInRequest request;

	@Column(name = "status", nullable = false, length = 12)
	private String status = CHECKING;

	@Column(name = "cost", precision = 18, scale = 0)
	private BigDecimal cost;

	@Column(name = "disposal_price", precision = 18, scale = 0)
	private BigDecimal disposalPrice;

	@Column(name = "note", length = 500)
	private String note;

	@Column(name = "received_at", nullable = false)
	private LocalDateTime receivedAt;

	@Column(name = "closed_at")
	private LocalDateTime closedAt;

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
	 * Ngày nhận dạng dd/MM/yyyy HH:mm.
	 * @author Pham Nhut Gia Huy
	 * @return chuỗi ngày giờ
	 */
	public String getReceivedAtText() {
		return receivedAt == null ? "" : receivedAt.format(DATE_TIME);
	}

	/**
	 * Ngày đóng dạng dd/MM/yyyy HH:mm.
	 * @author Pham Nhut Gia Huy
	 * @return chuỗi ngày giờ; rỗng nếu chưa đóng
	 */
	public String getClosedAtText() {
		return closedAt == null ? "" : closedAt.format(DATE_TIME);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof UsedItem)) {
			return false;
		}
		return id != null && id.equals(((UsedItem) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "UsedItem[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public TradeInRequest getRequest() {
		return request;
	}

	public void setRequest(TradeInRequest request) {
		this.request = request;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getCost() {
		return cost;
	}

	public void setCost(BigDecimal cost) {
		this.cost = cost;
	}

	public BigDecimal getDisposalPrice() {
		return disposalPrice;
	}

	public void setDisposalPrice(BigDecimal disposalPrice) {
		this.disposalPrice = disposalPrice;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public LocalDateTime getReceivedAt() {
		return receivedAt;
	}

	public void setReceivedAt(LocalDateTime receivedAt) {
		this.receivedAt = receivedAt;
	}

	public LocalDateTime getClosedAt() {
		return closedAt;
	}

	public void setClosedAt(LocalDateTime closedAt) {
		this.closedAt = closedAt;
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
