//---------------------------- MAIN ----------------------------//
//  Filename		:	Order.java
//  Purpose			:	Entity anh xa bang dbo.orders
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Them return_reason, shipped_at, tracking_code (F6, F7)
//						va isCancellable / isReturnable / isAwaitingPayment
//						va ngay dang chu cho JSP
//  ChangedSign		:	@nhat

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
 * Bảng dbo.orders: Đơn hàng (TV4). Tên entity trong JPQL là "Orders".
 * @author Nhom 6
 */
@Entity(name = "Orders")
@Table(name = "orders")
@NamedQuery(name = "Order.findAll", query = "SELECT x FROM Orders x")
public class Order implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DISPLAY =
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

	@Column(name = "payment_method", nullable = false, length = 10)
	private String paymentMethod;

	@Column(name = "receiver_name", nullable = false, length = 100)
	private String receiverName;

	@Column(name = "receiver_phone", nullable = false, length = 15)
	private String receiverPhone;

	@Column(name = "province", nullable = false, length = 100)
	private String province;

	@Column(name = "shipping_address", nullable = false, length = 500)
	private String shippingAddress;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "shipping_zone_id", nullable = true)
	private ShippingZone shippingZone;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "coupon_id", nullable = true)
	private Coupon coupon;

	@Column(name = "subtotal", nullable = false, precision = 18, scale = 0)
	private BigDecimal subtotal;

	@Column(name = "discount", nullable = false, precision = 18, scale = 0)
	private BigDecimal discount = BigDecimal.ZERO;

	@Column(name = "shipping_fee", nullable = false, precision = 18, scale = 0)
	private BigDecimal shippingFee = BigDecimal.ZERO;

	@Column(name = "total", nullable = false, precision = 18, scale = 0)
	private BigDecimal total;

	@Column(name = "note", length = 500)
	private String note;

	@Column(name = "cancel_reason", length = 500)
	private String cancelReason;

	// @nhat: lý do trả hàng, thông tin giao hàng (F7)
	@Column(name = "return_reason", length = 500)
	private String returnReason;

	@Column(name = "shipped_at")
	private LocalDateTime shippedAt;

	@Column(name = "tracking_code", length = 50)
	private String trackingCode;

	@Column(name = "delivered_at")
	private LocalDateTime deliveredAt;

	@Version
	@Column(name = "version", nullable = false)
	private Integer version;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@OneToMany(mappedBy = "order", cascade = {CascadeType.PERSIST,
			CascadeType.MERGE})
	@OrderBy("id ASC")
	private List<OrderItem> items = new ArrayList<>();

	@OneToMany(mappedBy = "order", cascade = {CascadeType.PERSIST,
			CascadeType.MERGE})
	@OrderBy("createdAt ASC")
	private List<Payment> payments = new ArrayList<>();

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
		if (!(o instanceof Order)) {
			return false;
		}
		return id != null && id.equals(((Order) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Order[id=" + id + "]";
	}

	// @nhat: khách tự hủy (PENDING) / yêu cầu trả (7 ngày sau giao)
	/**
	 * Khách còn tự hủy được: đơn đang chờ xác nhận.
	 * @author Nguyen Si Minh Nhat
	 * @return true nếu hủy được
	 */
	public boolean isCancellable() {
		return "PENDING".equals(status);
	}

	/**
	 * Khách còn yêu cầu trả hàng được: đã giao, chưa quá 7 ngày.
	 * @author Nguyen Si Minh Nhat
	 * @return true nếu yêu cầu trả được
	 */
	public boolean isReturnable() {
		return "DELIVERED".equals(status) && deliveredAt != null
				&& LocalDateTime.now().isBefore(deliveredAt.plusDays(7));
	}

	/**
	 * Đơn VNPAY chưa có lần thanh toán thành công.
	 * @author Nguyen Si Minh Nhat
	 * @return true nếu còn chờ khách trả tiền qua VNPAY
	 */
	public boolean isAwaitingPayment() {
		return "VNPAY".equals(paymentMethod) && "PENDING".equals(status)
				&& payments.stream()
						.noneMatch(p -> "SUCCESS".equals(p.getStatus()));
	}

	// @nhat: ngày dạng chữ cho JSP
	public String getCreatedAtText() {
		return format(createdAt);
	}

	public String getShippedAtText() {
		return format(shippedAt);
	}

	public String getDeliveredAtText() {
		return format(deliveredAt);
	}

	/**
	 * Định dạng ngày giờ "dd/MM/yyyy HH:mm".
	 * @author Nguyen Si Minh Nhat
	 * @param t thời điểm, có thể null
	 * @return chuỗi, rỗng khi null
	 */
	private static String format(LocalDateTime t) {
		return t == null ? "" : t.format(DISPLAY);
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

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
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

	public Coupon getCoupon() {
		return coupon;
	}

	public void setCoupon(Coupon coupon) {
		this.coupon = coupon;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(BigDecimal subtotal) {
		this.subtotal = subtotal;
	}

	public BigDecimal getDiscount() {
		return discount;
	}

	public void setDiscount(BigDecimal discount) {
		this.discount = discount;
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

	public String getReturnReason() {
		return returnReason;
	}

	public void setReturnReason(String returnReason) {
		this.returnReason = returnReason;
	}

	public LocalDateTime getShippedAt() {
		return shippedAt;
	}

	public void setShippedAt(LocalDateTime shippedAt) {
		this.shippedAt = shippedAt;
	}

	public String getTrackingCode() {
		return trackingCode;
	}

	public void setTrackingCode(String trackingCode) {
		this.trackingCode = trackingCode;
	}

	public LocalDateTime getDeliveredAt() {
		return deliveredAt;
	}

	public void setDeliveredAt(LocalDateTime deliveredAt) {
		this.deliveredAt = deliveredAt;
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

	public List<OrderItem> getItems() {
		return items;
	}

	public void setItems(List<OrderItem> items) {
		this.items = items;
	}

	public List<Payment> getPayments() {
		return payments;
	}

	public void setPayments(List<Payment> payments) {
		this.payments = payments;
	}
}
