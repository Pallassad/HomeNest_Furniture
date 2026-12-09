//---------------------------- MAIN ----------------------------//
//  Filename		:	Rental.java
//  Purpose			:	Entity anh xa bang dbo.rentals (hop dong thue)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * Bảng dbo.rentals: hợp đồng thuê nội thất theo tháng. Địa chỉ được
 * chụp lại lúc lập như orders. end_date = start_date + months.
 * total = rent_total + deposit_total + shipping_fee (khách trả khi
 * nhận đồ); khi trả đồ, cọc trừ phí hư hỏng rồi hoàn lại.
 * @author Nguyen Si Minh Nhat
 */
@Entity
@Table(name = "rentals")
public class Rental implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DAY =
			DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter TIME =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "code", nullable = false, length = 20)
	private String code;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Column(name = "status", nullable = false, length = 20)
	private String status = "PENDING";

	@Column(name = "receiver_name", nullable = false, length = 100)
	private String receiverName;

	@Column(name = "receiver_phone", nullable = false, length = 15)
	private String receiverPhone;

	@Column(name = "province", nullable = false, length = 100)
	private String province;

	@Column(name = "shipping_address", nullable = false, length = 500)
	private String shippingAddress;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "shipping_zone_id")
	private ShippingZone shippingZone;

	@Column(name = "start_date", nullable = false)
	private LocalDate startDate;

	@Column(name = "months", nullable = false)
	private Integer months;

	@Column(name = "end_date", nullable = false)
	private LocalDate endDate;

	@Column(name = "rent_total", nullable = false, precision = 18, scale = 0)
	private BigDecimal rentTotal;

	@Column(name = "deposit_total", nullable = false, precision = 18,
			scale = 0)
	private BigDecimal depositTotal = BigDecimal.ZERO;

	@Column(name = "shipping_fee", nullable = false, precision = 18,
			scale = 0)
	private BigDecimal shippingFee = BigDecimal.ZERO;

	@Column(name = "total", nullable = false, precision = 18, scale = 0)
	private BigDecimal total;

	@Column(name = "damage_fee", nullable = false, precision = 18, scale = 0)
	private BigDecimal damageFee = BigDecimal.ZERO;

	@Column(name = "deposit_refund", precision = 18, scale = 0)
	private BigDecimal depositRefund;

	@Column(name = "note", length = 500)
	private String note;

	@Column(name = "cancel_reason", length = 500)
	private String cancelReason;

	@Column(name = "paid_at")
	private LocalDateTime paidAt;

	@Column(name = "delivered_at")
	private LocalDateTime deliveredAt;

	@Column(name = "returned_at")
	private LocalDateTime returnedAt;

	@Version
	@Column(name = "version", nullable = false)
	private Integer version;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@OneToMany(mappedBy = "rental", cascade = CascadeType.PERSIST)
	@OrderBy("id ASC")
	private List<RentalItem> items = new ArrayList<>();

	/**
	 * Gán thời điểm tạo trước khi lưu lần đầu (@PrePersist).
	 * @author Nguyen Si Minh Nhat
	 */
	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
		updatedAt = createdAt;
	}

	/**
	 * Cập nhật updated_at trước khi lưu thay đổi (@PreUpdate).
	 * @author Nguyen Si Minh Nhat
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
		if (!(o instanceof Rental)) {
			return false;
		}
		return id != null && id.equals(((Rental) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Rental[id=" + id + ", code=" + code + "]";
	}

	/**
	 * Đang thuê mà đã quá ngày kết thúc.
	 * @author Nguyen Si Minh Nhat
	 * @return true nếu quá hạn trả đồ
	 */
	public boolean isOverdue() {
		return "RENTING".equals(status) && endDate != null
				&& LocalDate.now().isAfter(endDate);
	}

	public String getStartDateText() {
		return startDate == null ? "" : startDate.format(DAY);
	}

	public String getEndDateText() {
		return endDate == null ? "" : endDate.format(DAY);
	}

	public String getCreatedAtText() {
		return createdAt == null ? "" : createdAt.format(TIME);
	}

	public String getDeliveredAtText() {
		return deliveredAt == null ? "" : deliveredAt.format(TIME);
	}

	public String getReturnedAtText() {
		return returnedAt == null ? "" : returnedAt.format(TIME);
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

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getReceiverName() {
		return receiverName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public String getReceiverPhone() {
		return receiverPhone;
	}

	public void setReceiverPhone(String receiverPhone) {
		this.receiverPhone = receiverPhone;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getShippingAddress() {
		return shippingAddress;
	}

	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}

	public ShippingZone getShippingZone() {
		return shippingZone;
	}

	public void setShippingZone(ShippingZone shippingZone) {
		this.shippingZone = shippingZone;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public Integer getMonths() {
		return months;
	}

	public void setMonths(Integer months) {
		this.months = months;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public BigDecimal getRentTotal() {
		return rentTotal;
	}

	public void setRentTotal(BigDecimal rentTotal) {
		this.rentTotal = rentTotal;
	}

	public BigDecimal getDepositTotal() {
		return depositTotal;
	}

	public void setDepositTotal(BigDecimal depositTotal) {
		this.depositTotal = depositTotal;
	}

	public BigDecimal getShippingFee() {
		return shippingFee;
	}

	public void setShippingFee(BigDecimal shippingFee) {
		this.shippingFee = shippingFee;
	}

	public BigDecimal getTotal() {
		return total;
	}

	public void setTotal(BigDecimal total) {
		this.total = total;
	}

	public BigDecimal getDamageFee() {
		return damageFee;
	}

	public void setDamageFee(BigDecimal damageFee) {
		this.damageFee = damageFee;
	}

	public BigDecimal getDepositRefund() {
		return depositRefund;
	}

	public void setDepositRefund(BigDecimal depositRefund) {
		this.depositRefund = depositRefund;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getCancelReason() {
		return cancelReason;
	}

	public void setCancelReason(String cancelReason) {
		this.cancelReason = cancelReason;
	}

	public LocalDateTime getPaidAt() {
		return paidAt;
	}

	public void setPaidAt(LocalDateTime paidAt) {
		this.paidAt = paidAt;
	}

	public LocalDateTime getDeliveredAt() {
		return deliveredAt;
	}

	public void setDeliveredAt(LocalDateTime deliveredAt) {
		this.deliveredAt = deliveredAt;
	}

	public LocalDateTime getReturnedAt() {
		return returnedAt;
	}

	public void setReturnedAt(LocalDateTime returnedAt) {
		this.returnedAt = returnedAt;
	}

	public Integer getVersion() {
		return version;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public List<RentalItem> getItems() {
		return items;
	}
}
