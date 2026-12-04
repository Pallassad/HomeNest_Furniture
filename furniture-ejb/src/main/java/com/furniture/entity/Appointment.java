//---------------------------- MAIN ----------------------------//
//  Filename		:	Appointment.java
//  Purpose			:	Entity anh xa bang dbo.appointments (F11)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;


/**
 * Ánh xạ bảng dbo.appointments: lịch hẹn xem showroom (SHOWROOM)
 * hoặc khảo sát tại nhà (HOME_VISIT) (Nhóm 1, F11).
 * user_id được phép null vì khách vãng lai cũng đặt được lịch.
 * Vòng đời: PENDING -> CONFIRMED -> COMPLETED, hoặc CANCELLED
 * (kèm cancel_reason).
 * @author Nhom 6
 */
@Entity
@Table(name = "appointments")
@NamedQueries({
	@NamedQuery(name = "Appointment.findByUser",
		query = "SELECT a FROM Appointment a LEFT JOIN FETCH a.showroom"
				+ " LEFT JOIN FETCH a.staff WHERE a.user.id = :userId"
				+ " ORDER BY a.scheduledAt DESC, a.id DESC"),
	@NamedQuery(name = "Appointment.findOwned",
		query = "SELECT a FROM Appointment a WHERE a.id = :id"
				+ " AND a.user.id = :userId"),
	@NamedQuery(name = "Appointment.countInSlot",
		query = "SELECT COUNT(a) FROM Appointment a"
				+ " WHERE a.showroom.id = :showroomId"
				+ " AND a.scheduledAt >= :from AND a.scheduledAt < :to"
				+ " AND a.status IN ('PENDING', 'CONFIRMED')"
				+ " AND a.id <> :excludeId"),
	@NamedQuery(name = "Appointment.countStaffBusy",
		query = "SELECT COUNT(a) FROM Appointment a"
				+ " WHERE a.staff.id = :staffId AND a.status = 'CONFIRMED'"
				+ " AND a.scheduledAt > :from AND a.scheduledAt < :to"
				+ " AND a.id <> :excludeId"),
	@NamedQuery(name = "Appointment.countByShowroom",
		query = "SELECT COUNT(a) FROM Appointment a"
				+ " WHERE a.showroom.id = :showroomId"),
	@NamedQuery(name = "Appointment.maxCodeLike",
		query = "SELECT MAX(a.code) FROM Appointment a"
				+ " WHERE a.code LIKE :prefix"),
	@NamedQuery(name = "Appointment.countByStatus",
		query = "SELECT COUNT(a) FROM Appointment a"
				+ " WHERE a.status = :status")
})
public class Appointment implements Serializable {

	/** Loại lịch: xem tại showroom. */
	public static final String TYPE_SHOWROOM = "SHOWROOM";
	/** Loại lịch: khảo sát tại nhà khách. */
	public static final String TYPE_HOME_VISIT = "HOME_VISIT";
	/** Trạng thái: mới đặt, chờ nhân viên xác nhận. */
	public static final String PENDING = "PENDING";
	/** Trạng thái: đã xác nhận và gán nhân viên. */
	public static final String CONFIRMED = "CONFIRMED";
	/** Trạng thái: đã hoàn tất buổi hẹn. */
	public static final String COMPLETED = "COMPLETED";
	/** Trạng thái: đã hủy, có lý do. */
	public static final String CANCELLED = "CANCELLED";

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DISPLAY =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "code", nullable = false, length = 20,
			updatable = false)
	private String code;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@Column(name = "type", nullable = false, length = 10)
	private String type;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "showroom_id")
	private Showroom showroom;

	@Column(name = "visit_address", length = 500)
	private String visitAddress;

	@Column(name = "contact_name", nullable = false, length = 100)
	private String contactName;

	@Column(name = "phone", nullable = false, length = 15)
	private String phone;

	@Column(name = "space_group", length = 12)
	private String spaceGroup;

	@Column(name = "scheduled_at", nullable = false)
	private LocalDateTime scheduledAt;

	@Column(name = "note", length = 1000)
	private String note;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "staff_id")
	private User staff;

	@Column(name = "status", nullable = false, length = 10)
	private String status = PENDING;

	@Column(name = "cancel_reason", length = 500)
	private String cancelReason;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	/**
	 * Gán thời điểm tạo trước khi lưu lần đầu (@PrePersist).
	 * @author Nhom 6
	 */
	@PrePersist
	void onCreate() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;
	}

	/**
	 * Cập nhật updated_at trước khi lưu thay đổi (@PreUpdate).
	 * @author Nhom 6
	 */
	@PreUpdate
	void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	// ---- Tiện ích cho JSP và EJB ----

	/**
	 * Lịch còn hủy được không (đang PENDING hoặc CONFIRMED).
	 * @author Nhom 6
	 * @return true nếu còn hủy được
	 */
	public boolean isCancellable() {
		return PENDING.equals(status) || CONFIRMED.equals(status);
	}

	/**
	 * Lịch có phải khảo sát tại nhà không.
	 * @author Nhom 6
	 * @return true nếu type = HOME_VISIT
	 */
	public boolean isHomeVisit() {
		return TYPE_HOME_VISIT.equals(type);
	}

	/**
	 * Giờ hẹn dạng dd/MM/yyyy HH:mm để hiện trên trang.
	 * @author Nhom 6
	 * @return chuỗi giờ hẹn, hoặc rỗng
	 */
	public String getScheduledAtText() {
		return scheduledAt == null ? "" : scheduledAt.format(DISPLAY);
	}

	/**
	 * Đã tới giờ hẹn chưa (không phải cột CSDL). Dùng để chặn hoàn tất
	 * lịch trước giờ hẹn và ẩn nút Hoàn tất trên trang chi tiết.
	 * @author Pham Nhut Gia Huy
	 * @return true nếu giờ hẹn không sau thời điểm hiện tại
	 */
	public boolean isStarted() {
		return scheduledAt != null
				&& !scheduledAt.isAfter(LocalDateTime.now());
	}

	/**
	 * Ngày hẹn dạng yyyy-MM-dd để điền sẵn ô input type=date
	 * (không phải cột CSDL).
	 * @author Pham Nhut Gia Huy
	 * @return ngày hẹn, hoặc rỗng
	 */
	public String getScheduledDateIso() {
		return scheduledAt == null ? ""
				: scheduledAt.toLocalDate().toString();
	}

	/**
	 * Giờ hẹn dạng HH:mm để điền sẵn ô input type=time
	 * (không phải cột CSDL).
	 * @author Pham Nhut Gia Huy
	 * @return giờ hẹn, hoặc rỗng
	 */
	public String getScheduledTimeIso() {
		return scheduledAt == null ? ""
				: String.format("%02d:%02d", scheduledAt.getHour(),
						scheduledAt.getMinute());
	}

	/**
	 * Ngày tạo dạng dd/MM/yyyy HH:mm để hiện trên trang.
	 * @author Nhom 6
	 * @return chuỗi ngày tạo, hoặc rỗng
	 */
	public String getCreatedAtText() {
		return createdAt == null ? "" : createdAt.format(DISPLAY);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Appointment)) {
			return false;
		}
		return id != null && id.equals(((Appointment) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Appointment[id=" + id + ", code=" + code + "]";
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

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Showroom getShowroom() {
		return showroom;
	}

	public void setShowroom(Showroom showroom) {
		this.showroom = showroom;
	}

	public String getVisitAddress() {
		return visitAddress;
	}

	public void setVisitAddress(String visitAddress) {
		this.visitAddress = visitAddress;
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

	public String getSpaceGroup() {
		return spaceGroup;
	}

	public void setSpaceGroup(String spaceGroup) {
		this.spaceGroup = spaceGroup;
	}

	public LocalDateTime getScheduledAt() {
		return scheduledAt;
	}

	public void setScheduledAt(LocalDateTime scheduledAt) {
		this.scheduledAt = scheduledAt;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public User getStaff() {
		return staff;
	}

	public void setStaff(User staff) {
		this.staff = staff;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCancelReason() {
		return cancelReason;
	}

	public void setCancelReason(String cancelReason) {
		this.cancelReason = cancelReason;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}
}
