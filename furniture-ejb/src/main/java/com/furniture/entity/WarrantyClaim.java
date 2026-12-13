//---------------------------- MAIN ----------------------------//
//  Filename		:	WarrantyClaim.java
//  Purpose			:	Entity anh xa bang dbo.warranty_claims
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	13/12/2026
//  Content			:	Hang trang thai, named query, ham doc cho JSP (F12)
//  ChangedSign		:	@vy

package com.furniture.entity;

import com.furniture.util.JsonUtil;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Set;


/**
 * Bảng dbo.warranty_claims: Yêu cầu sửa chữa, bảo trì, lắp đặt
 * cho một món đã mua (Nhóm 4, F12).
 * @author Nhom 6
 */
@Entity
@Table(name = "warranty_claims")
@NamedQueries({
	@NamedQuery(name = "WarrantyClaim.findAll", query =
			"SELECT x FROM WarrantyClaim x"),
	@NamedQuery(name = "WarrantyClaim.countOpenByItem", query =
			"SELECT COUNT(x) FROM WarrantyClaim x WHERE x.orderItem.id"
			+ " = :item AND x.status IN ('NEW','ASSIGNED','IN_PROGRESS')"),
	@NamedQuery(name = "WarrantyClaim.countTechBusy", query =
			"SELECT COUNT(x) FROM WarrantyClaim x WHERE x.technician.id"
			+ " = :staffId AND x.status IN ('ASSIGNED','IN_PROGRESS')"
			+ " AND x.scheduledAt > :from AND x.scheduledAt < :to"
			+ " AND x.id <> :excludeId")
})
public class WarrantyClaim implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String NEW = "NEW";
	public static final String ASSIGNED = "ASSIGNED";
	public static final String IN_PROGRESS = "IN_PROGRESS";
	public static final String DONE = "DONE";
	public static final String REJECTED = "REJECTED";
	public static final String CANCELLED = "CANCELLED";
	public static final Set<String> TYPES =
			Set.of("REPAIR", "MAINTENANCE", "ASSEMBLY");
	/** Thứ tự các tab ở trang quản trị. */
	public static final List<String> STATUSES =
			List.of(NEW, ASSIGNED, IN_PROGRESS, DONE, REJECTED, CANCELLED);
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

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_item_id", nullable = false)
	private OrderItem orderItem;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Column(name = "type", nullable = false, length = 12)
	private String type;

	@Column(name = "description", nullable = false, length = 2000)
	private String description;

	@Column(name = "images")
	private String images;

	@Column(name = "service_address", nullable = false, length = 500)
	private String serviceAddress;

	@Column(name = "preferred_date")
	private LocalDate preferredDate;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "technician_id", nullable = true)
	private User technician;

	@Column(name = "scheduled_at")
	private LocalDateTime scheduledAt;

	@Column(name = "is_paid", nullable = false)
	private Boolean paid = false;

	@Column(name = "fee", nullable = false, precision = 18, scale = 0)
	private BigDecimal fee = BigDecimal.ZERO;

	@Column(name = "status", nullable = false, length = 12)
	private String status = NEW;

	@Column(name = "result_note", length = 1000)
	private String resultNote;

	@Column(name = "completed_at")
	private LocalDateTime completedAt;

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

	// ---- Hàm đọc cho JSP (@vy) ----

	/**
	 * Danh sách link ảnh đọc từ cột images.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return link ảnh; rỗng nếu không có
	 */
	public List<String> getImageList() {
		return JsonUtil.toList(images);
	}

	/**
	 * Yêu cầu còn đang mở (chưa xong, chưa bị từ chối / hủy).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return true nếu NEW, ASSIGNED hoặc IN_PROGRESS
	 */
	public boolean isOpen() {
		return NEW.equals(status) || ASSIGNED.equals(status)
				|| IN_PROGRESS.equals(status);
	}

	/**
	 * Ngày gửi dạng dd/MM/yyyy HH:mm.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return chuỗi ngày giờ
	 */
	public String getCreatedAtText() {
		return createdAt == null ? "" : createdAt.format(DATE_TIME);
	}

	/**
	 * Giờ hẹn dạng dd/MM/yyyy HH:mm.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return chuỗi ngày giờ; rỗng nếu chưa hẹn
	 */
	public String getScheduledAtText() {
		return scheduledAt == null ? "" : scheduledAt.format(DATE_TIME);
	}

	/**
	 * Giờ hoàn tất dạng dd/MM/yyyy HH:mm.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return chuỗi ngày giờ; rỗng nếu chưa xong
	 */
	public String getCompletedAtText() {
		return completedAt == null ? "" : completedAt.format(DATE_TIME);
	}

	/**
	 * Ngày khách mong muốn dạng dd/MM/yyyy.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return chuỗi ngày; rỗng nếu không nhập
	 */
	public String getPreferredDateText() {
		return preferredDate == null ? "" : preferredDate.format(DATE);
	}

	/**
	 * Ngày hẹn dạng yyyy-MM-dd (điền sẵn ô input type=date).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return chuỗi ngày; rỗng nếu chưa hẹn
	 */
	public String getScheduledDateIso() {
		return scheduledAt == null ? "" : scheduledAt.toLocalDate().toString();
	}

	/**
	 * Đã tới giờ hẹn chưa (so tới phút; không phải cột CSDL).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return true nếu giờ hẹn không sau thời điểm hiện tại
	 */
	public boolean isStarted() {
		return scheduledAt != null
				&& !scheduledAt.truncatedTo(ChronoUnit.MINUTES).isAfter(
				LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
	}

	/**
	 * Giờ hẹn dạng HH:mm (điền sẵn ô input type=time).
	 * @author Nguyen Ngoc Tuong Vy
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
		if (!(o instanceof WarrantyClaim)) {
			return false;
		}
		return id != null && id.equals(((WarrantyClaim) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "WarrantyClaim[id=" + id + "]";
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

	public OrderItem getOrderItem() {
		return orderItem;
	}

	public void setOrderItem(OrderItem orderItem) {
		this.orderItem = orderItem;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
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

	public String getServiceAddress() {
		return serviceAddress;
	}

	public void setServiceAddress(String serviceAddress) {
		this.serviceAddress = serviceAddress;
	}

	public LocalDate getPreferredDate() {
		return preferredDate;
	}

	public void setPreferredDate(LocalDate preferredDate) {
		this.preferredDate = preferredDate;
	}

	public User getTechnician() {
		return technician;
	}

	public void setTechnician(User technician) {
		this.technician = technician;
	}

	public LocalDateTime getScheduledAt() {
		return scheduledAt;
	}

	public void setScheduledAt(LocalDateTime scheduledAt) {
		this.scheduledAt = scheduledAt;
	}

	public Boolean getPaid() {
		return paid;
	}

	public void setPaid(Boolean paid) {
		this.paid = paid;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getResultNote() {
		return resultNote;
	}

	public void setResultNote(String resultNote) {
		this.resultNote = resultNote;
	}

	public LocalDateTime getCompletedAt() {
		return completedAt;
	}

	public void setCompletedAt(LocalDateTime completedAt) {
		this.completedAt = completedAt;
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
