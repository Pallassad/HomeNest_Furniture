//---------------------------- MAIN ----------------------------//
//  Filename		:	TradeInRequest.java
//  Purpose			:	Entity anh xa bang dbo.trade_in_requests (yeu cau thu cu)
//  Create date		:	14/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import com.furniture.util.JsonUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;


/**
 * Bảng dbo.trade_in_requests: Yêu cầu thu đồ cũ, 1 yêu cầu = 1 món
 * (Nhóm 1, F13).
 * @author Pham Nhut Gia Huy
 */
@Entity
@Table(name = "trade_in_requests")
@NamedQuery(name = "TradeInRequest.findAll", query =
		"SELECT x FROM TradeInRequest x")
public class TradeInRequest implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String NEW = "NEW";
	public static final String SCHEDULED = "SCHEDULED";
	public static final String RECEIVED = "RECEIVED";
	public static final String OFFERED = "OFFERED";
	public static final String COMPLETED = "COMPLETED";
	public static final String DECLINED = "DECLINED";
	public static final String REJECTED = "REJECTED";
	public static final String CANCELLED = "CANCELLED";
	public static final String SHOWROOM = "SHOWROOM";
	public static final String PICKUP = "PICKUP";
	public static final String AI = "AI";
	public static final String CUSTOMER = "CUSTOMER";
	/** Thứ tự các tab ở trang quản trị. */
	public static final List<String> STATUSES = List.of(NEW, SCHEDULED,
			RECEIVED, OFFERED, COMPLETED, DECLINED, REJECTED, CANCELLED);
	private static final DateTimeFormatter DATE_TIME =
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

	@Column(name = "description", nullable = false, length = 1000)
	private String description;

	@Column(name = "images", nullable = false)
	private String images;

	@Column(name = "phone", nullable = false, length = 15)
	private String phone;

	@Column(name = "method", nullable = false, length = 10)
	private String method;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "showroom_id")
	private Showroom showroom;

	@Column(name = "pickup_address", length = 500)
	private String pickupAddress;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "type_id")
	private TradeInType type;

	@Column(name = "grade", length = 1)
	private String grade;

	@Column(name = "classified_by", length = 10)
	private String classifiedBy;

	@Column(name = "ai_note", length = 500)
	private String aiNote;

	@Column(name = "est_price", precision = 18, scale = 0)
	private BigDecimal estPrice;

	@Column(name = "scheduled_at")
	private LocalDateTime scheduledAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "staff_id")
	private User staff;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "final_type_id")
	private TradeInType finalType;

	@Column(name = "final_grade", length = 1)
	private String finalGrade;

	@Column(name = "final_price", precision = 18, scale = 0)
	private BigDecimal finalPrice;

	@Column(name = "inspect_note", length = 500)
	private String inspectNote;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "coupon_id")
	private Coupon coupon;

	@Column(name = "status", nullable = false, length = 12)
	private String status = NEW;

	@Column(name = "reason", length = 500)
	private String reason;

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
	 * Danh sách link ảnh đọc từ cột images.
	 * @author Pham Nhut Gia Huy
	 * @return link ảnh; rỗng nếu không có
	 */
	public List<String> getImageList() {
		return JsonUtil.toList(images);
	}

	/**
	 * Yêu cầu còn đang xử lý (NEW đến OFFERED).
	 * @author Pham Nhut Gia Huy
	 * @return true nếu chưa kết thúc
	 */
	public boolean isOpen() {
		return NEW.equals(status) || SCHEDULED.equals(status)
				|| RECEIVED.equals(status) || OFFERED.equals(status);
	}

	/**
	 * Đã có phân loại dự kiến (do AI hoặc khách chọn).
	 * @author Pham Nhut Gia Huy
	 * @return true nếu có loại đồ
	 */
	public boolean isClassified() {
		return type != null;
	}

	/**
	 * Khách hủy được (NEW hoặc SCHEDULED).
	 * @author Pham Nhut Gia Huy
	 * @return true nếu còn hủy được
	 */
	public boolean isCancellable() {
		return NEW.equals(status) || SCHEDULED.equals(status);
	}

	/**
	 * Giá hiển thị: giá chốt nếu đã có, ngược lại giá dự kiến.
	 * @author Pham Nhut Gia Huy
	 * @return giá, hoặc null nếu chưa phân loại
	 */
	public BigDecimal getShownPrice() {
		return finalPrice != null ? finalPrice : estPrice;
	}

	/**
	 * Ngày gửi dạng dd/MM/yyyy HH:mm.
	 * @author Pham Nhut Gia Huy
	 * @return chuỗi ngày giờ
	 */
	public String getCreatedAtText() {
		return createdAt == null ? "" : createdAt.format(DATE_TIME);
	}

	/**
	 * Giờ hẹn nhận đồ dạng dd/MM/yyyy HH:mm.
	 * @author Pham Nhut Gia Huy
	 * @return chuỗi ngày giờ; rỗng nếu chưa hẹn
	 */
	public String getScheduledAtText() {
		return scheduledAt == null ? "" : scheduledAt.format(DATE_TIME);
	}

	/**
	 * Ngày hẹn dạng yyyy-MM-dd (điền sẵn ô input type=date).
	 * @author Pham Nhut Gia Huy
	 * @return chuỗi ngày; rỗng nếu chưa hẹn
	 */
	public String getScheduledDateIso() {
		return scheduledAt == null ? "" : scheduledAt.toLocalDate().toString();
	}

	/**
	 * Giờ hẹn dạng HH:mm (điền sẵn ô input type=time).
	 * @author Pham Nhut Gia Huy
	 * @return chuỗi giờ; rỗng nếu chưa hẹn
	 */
	public String getScheduledTimeIso() {
		return scheduledAt == null ? ""
				: scheduledAt.toLocalTime().toString().substring(0, 5);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof TradeInRequest)) {
			return false;
		}
		return id != null && id.equals(((TradeInRequest) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "TradeInRequest[id=" + id + "]";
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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getImages() {
		return images;
	}

	public void setImages(String images) {
		this.images = images;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getMethod() {
		return method;
	}

	public void setMethod(String method) {
		this.method = method;
	}

	public Showroom getShowroom() {
		return showroom;
	}

	public void setShowroom(Showroom showroom) {
		this.showroom = showroom;
	}

	public String getPickupAddress() {
		return pickupAddress;
	}

	public void setPickupAddress(String pickupAddress) {
		this.pickupAddress = pickupAddress;
	}

	public TradeInType getType() {
		return type;
	}

	public void setType(TradeInType type) {
		this.type = type;
	}

	public String getGrade() {
		return grade;
	}

	public void setGrade(String grade) {
		this.grade = grade;
	}

	public String getClassifiedBy() {
		return classifiedBy;
	}

	public void setClassifiedBy(String classifiedBy) {
		this.classifiedBy = classifiedBy;
	}

	public String getAiNote() {
		return aiNote;
	}

	public void setAiNote(String aiNote) {
		this.aiNote = aiNote;
	}

	public BigDecimal getEstPrice() {
		return estPrice;
	}

	public void setEstPrice(BigDecimal estPrice) {
		this.estPrice = estPrice;
	}

	public LocalDateTime getScheduledAt() {
		return scheduledAt;
	}

	public void setScheduledAt(LocalDateTime scheduledAt) {
		this.scheduledAt = scheduledAt;
	}

	public User getStaff() {
		return staff;
	}

	public void setStaff(User staff) {
		this.staff = staff;
	}

	public TradeInType getFinalType() {
		return finalType;
	}

	public void setFinalType(TradeInType finalType) {
		this.finalType = finalType;
	}

	public String getFinalGrade() {
		return finalGrade;
	}

	public void setFinalGrade(String finalGrade) {
		this.finalGrade = finalGrade;
	}

	public BigDecimal getFinalPrice() {
		return finalPrice;
	}

	public void setFinalPrice(BigDecimal finalPrice) {
		this.finalPrice = finalPrice;
	}

	public String getInspectNote() {
		return inspectNote;
	}

	public void setInspectNote(String inspectNote) {
		this.inspectNote = inspectNote;
	}

	public Coupon getCoupon() {
		return coupon;
	}

	public void setCoupon(Coupon coupon) {
		this.coupon = coupon;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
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
