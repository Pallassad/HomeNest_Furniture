//---------------------------- MAIN ----------------------------//
//  Filename		:	StockReceipt.java
//  Purpose			:	Entity anh xa bang dbo.stock_receipts
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Van Dang
//  Edit date		:	03/12/2026
//  Content			:	Them tong so luong, tong tien, ngay dang chuoi
//						cho JSP va phieu in
//  ChangedSign		:	@nvdang

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * Bảng dbo.stock_receipts: Phiếu nhập kho (TV2).
 * @author Nhom 6
 */
@Entity
@Table(name = "stock_receipts")
@NamedQuery(name = "StockReceipt.findAll", query =
		"SELECT x FROM StockReceipt x")
public class StockReceipt implements Serializable {

	private static final long serialVersionUID = 1L;

	// @nvdang: trạng thái phiếu (CHECK ck_receipts_status)
	public static final String DRAFT = "DRAFT";
	public static final String CONFIRMED = "CONFIRMED";
	public static final String CANCELLED = "CANCELLED";
	private static final DateTimeFormatter DISPLAY =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "code", nullable = false, length = 20)
	private String code;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "supplier_id", nullable = false)
	private Supplier supplier;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "created_by", nullable = false)
	private User createdBy;

	@Column(name = "status", nullable = false, length = 10)
	private String status = "DRAFT";

	@Column(name = "note", length = 500)
	private String note;

	@Column(name = "confirmed_at")
	private LocalDateTime confirmedAt;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval =
			true)
	@OrderBy("id ASC")
	private List<StockReceiptItem> items = new ArrayList<>();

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
		if (!(o instanceof StockReceipt)) {
			return false;
		}
		return id != null && id.equals(((StockReceipt) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "StockReceipt[id=" + id + "]";
	}

	// @nvdang: tiện ích cho JSP và phiếu in
	/**
	 * Tổng số lượng của mọi dòng.
	 * @author Nguyen Van Dang
	 * @return tổng số lượng
	 */
	public int getTotalQty() {
		return items.stream().mapToInt(StockReceiptItem::getQty).sum();
	}

	/**
	 * Tổng tiền nhập = tổng (số lượng x đơn giá).
	 * @author Nguyen Van Dang
	 * @return tổng tiền
	 */
	public BigDecimal getTotalCost() {
		return items.stream().map(StockReceiptItem::getLineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	public boolean isDraft() {
		return DRAFT.equals(status);
	}

	public String getCreatedAtText() {
		return createdAt == null ? "" : createdAt.format(DISPLAY);
	}

	public String getConfirmedAtText() {
		return confirmedAt == null ? "" : confirmedAt.format(DISPLAY);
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

	public Supplier getSupplier() {
		return supplier;
	}

	public void setSupplier(Supplier supplier) {
		this.supplier = supplier;
	}

	public User getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(User createdBy) {
		this.createdBy = createdBy;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public LocalDateTime getConfirmedAt() {
		return confirmedAt;
	}

	public void setConfirmedAt(LocalDateTime confirmedAt) {
		this.confirmedAt = confirmedAt;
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

	public List<StockReceiptItem> getItems() {
		return items;
	}

	public void setItems(List<StockReceiptItem> items) {
		this.items = items;
	}
}
