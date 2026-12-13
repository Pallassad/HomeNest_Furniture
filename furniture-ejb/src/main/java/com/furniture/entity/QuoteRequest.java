//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteRequest.java
//  Purpose			:	Entity anh xa bang dbo.quote_requests
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	13/12/2026
//  Content			:	Them cot F9 (appointment, token, ly do tu choi,
//						dia chi giao), email NULL, ham tinh tong, het han
//  ChangedSign		:	@vy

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
 * Bảng dbo.quote_requests: Yêu cầu báo giá doanh nghiệp (TV5).
 * @author Nhom 6
 */
@Entity
@Table(name = "quote_requests")
@NamedQuery(name = "QuoteRequest.findAll", query =
		"SELECT x FROM QuoteRequest x")
@NamedQuery(name = "QuoteRequest.findByCode", query =
		"SELECT x FROM QuoteRequest x WHERE x.code = :code")
@NamedQuery(name = "QuoteRequest.findByAppointment", query =
		"SELECT x FROM QuoteRequest x WHERE x.appointment.id = :appt")
public class QuoteRequest implements Serializable {

	/** Trạng thái: mới gửi, chờ báo giá. */
	public static final String NEW = "NEW";
	/** Trạng thái: đã gửi báo giá cho khách. */
	public static final String QUOTED = "QUOTED";
	/** Trạng thái: khách đồng ý. */
	public static final String ACCEPTED = "ACCEPTED";
	/** Trạng thái: bị từ chối (bởi nhân viên hoặc khách). */
	public static final String REJECTED = "REJECTED";
	/** Trạng thái: quá hạn báo giá. */
	public static final String EXPIRED = "EXPIRED";
	/** Trạng thái: đã tạo đơn hàng. */
	public static final String CONVERTED = "CONVERTED";
	/** Mọi trạng thái, theo thứ tự hiện trên tab. */
	public static final List<String> STATUSES = List.of(NEW, QUOTED,
			ACCEPTED, CONVERTED, REJECTED, EXPIRED);

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DATE_TIME =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
	private static final DateTimeFormatter DATE =
			DateTimeFormatter.ofPattern("dd/MM/yyyy");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "code", nullable = false, length = 20)
	private String code;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "user_id", nullable = true)
	private User user;

	@Column(name = "company_name", nullable = false, length = 200)
	private String companyName;

	@Column(name = "contact_name", nullable = false, length = 100)
	private String contactName;

	@Column(name = "phone", nullable = false, length = 15)
	private String phone;

	@Column(name = "email", length = 255)
	private String email;

	@Column(name = "space_group", nullable = false, length = 12)
	private String spaceGroup;

	@Column(name = "area_m2", precision = 8, scale = 1)
	private BigDecimal areaM2;

	@Column(name = "budget", precision = 18, scale = 0)
	private BigDecimal budget;

	@Column(name = "requirement", nullable = false)
	private String requirement;

	@Column(name = "status", nullable = false, length = 10)
	private String status = "NEW";

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "staff_id", nullable = true)
	private User staff;

	@Column(name = "quoted_total", precision = 18, scale = 0)
	private BigDecimal quotedTotal;

	@Column(name = "valid_until")
	private LocalDate validUntil;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "order_id", nullable = true)
	private Order order;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "appointment_id", nullable = true)
	private Appointment appointment;

	@Column(name = "access_token", length = 64)
	private String accessToken;

	@Column(name = "reject_reason", length = 500)
	private String rejectReason;

	@Column(name = "receiver_name", length = 100)
	private String receiverName;

	@Column(name = "receiver_phone", length = 15)
	private String receiverPhone;

	@Column(name = "province", length = 100)
	private String province;

	@Column(name = "shipping_address", length = 400)
	private String shippingAddress;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@OneToMany(mappedBy = "quote", cascade = CascadeType.ALL, orphanRemoval =
			true)
	@OrderBy("id ASC")
	private List<QuoteItem> items = new ArrayList<>();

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

	/**
	 * Tổng tiền theo giá báo.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return tổng thành tiền các dòng
	 */
	public BigDecimal getItemsTotal() {
		return items.stream().map(QuoteItem::getLineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	/**
	 * Tổng tiền theo giá lẻ hiện tại.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return tổng giá lẻ x số lượng
	 */
	public BigDecimal getRetailTotal() {
		return items.stream().map(QuoteItem::getRetailLineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	/**
	 * Phần trăm giảm so với giá lẻ (làm tròn xuống).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return 0 nếu chưa có giá lẻ hoặc không giảm
	 */
	public int getDiscountPercent() {
		BigDecimal retail = getRetailTotal();
		if (retail.signum() <= 0) {
			return 0;
		}
		return Math.max(0, retail.subtract(getItemsTotal())
				.multiply(BigDecimal.valueOf(100))
				.divide(retail, 0, java.math.RoundingMode.DOWN).intValue());
	}

	/**
	 * Báo giá đã gửi nhưng quá hạn hiệu lực.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return true nếu QUOTED và hạn trước hôm nay
	 */
	public boolean isOverdue() {
		return QUOTED.equals(status) && validUntil != null
				&& validUntil.isBefore(LocalDate.now());
	}

	/**
	 * Trạng thái hiển thị: quá hạn thì EXPIRED dù timer chưa chạy.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return trạng thái hiển thị
	 */
	public String getDisplayStatus() {
		return isOverdue() ? EXPIRED : status;
	}

	/**
	 * Dấu phiên bản (updated_at, mili giây) để phát hiện báo giá đã đổi.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return epoch mili giây của updated_at
	 */
	public long getStamp() {
		return updatedAt == null ? 0
				: updatedAt.atZone(java.time.ZoneId.systemDefault())
				.toInstant().toEpochMilli();
	}

	/**
	 * Ngày gửi dạng dd/MM/yyyy HH:mm.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return chữ ngày gửi
	 */
	public String getCreatedAtText() {
		return createdAt == null ? "" : createdAt.format(DATE_TIME);
	}

	/**
	 * Hạn báo giá dạng dd/MM/yyyy.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return chữ hạn, rỗng nếu chưa có
	 */
	public String getValidUntilText() {
		return validUntil == null ? "" : validUntil.format(DATE);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof QuoteRequest)) {
			return false;
		}
		return id != null && id.equals(((QuoteRequest) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "QuoteRequest[id=" + id + "]";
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

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getContactName() {
		return contactName;
	}

	public void setContactName(String contactName) {
		this.contactName = contactName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getSpaceGroup() {
		return spaceGroup;
	}

	public void setSpaceGroup(String spaceGroup) {
		this.spaceGroup = spaceGroup;
	}

	public BigDecimal getAreaM2() {
		return areaM2;
	}

	public void setAreaM2(BigDecimal areaM2) {
		this.areaM2 = areaM2;
	}

	public BigDecimal getBudget() {
		return budget;
	}

	public void setBudget(BigDecimal budget) {
		this.budget = budget;
	}

	public String getRequirement() {
		return requirement;
	}

	public void setRequirement(String requirement) {
		this.requirement = requirement;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public User getStaff() {
		return staff;
	}

	public void setStaff(User staff) {
		this.staff = staff;
	}

	public BigDecimal getQuotedTotal() {
		return quotedTotal;
	}

	public void setQuotedTotal(BigDecimal quotedTotal) {
		this.quotedTotal = quotedTotal;
	}

	public LocalDate getValidUntil() {
		return validUntil;
	}

	public void setValidUntil(LocalDate validUntil) {
		this.validUntil = validUntil;
	}

	public Order getOrder() {
		return order;
	}

	public void setOrder(Order order) {
		this.order = order;
	}

	public Appointment getAppointment() {
		return appointment;
	}

	public void setAppointment(Appointment appointment) {
		this.appointment = appointment;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getRejectReason() {
		return rejectReason;
	}

	public void setRejectReason(String rejectReason) {
		this.rejectReason = rejectReason;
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

	public List<QuoteItem> getItems() {
		return items;
	}

	public void setItems(List<QuoteItem> items) {
		this.items = items;
	}
}
