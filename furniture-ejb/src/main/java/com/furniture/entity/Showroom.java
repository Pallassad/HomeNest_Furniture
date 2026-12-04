//---------------------------- MAIN ----------------------------//
//  Filename		:	Showroom.java
//  Purpose			:	Entity anh xa bang dbo.showrooms (F11)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;


/**
 * Ánh xạ bảng dbo.showrooms: showroom trưng bày (Nhóm 1, F11).
 * Trạng thái ACTIVE (đang mở) hoặc HIDDEN (ẩn, thay cho xóa khi
 * showroom đã có lịch hẹn).
 * @author Nhom 6
 */
@Entity
@Table(name = "showrooms")
@NamedQueries({
	@NamedQuery(name = "Showroom.findActive",
		query = "SELECT s FROM Showroom s WHERE s.status = 'ACTIVE'"
				+ " ORDER BY s.province, s.name"),
	@NamedQuery(name = "Showroom.findAllOrdered",
		query = "SELECT s FROM Showroom s ORDER BY s.status, s.province,"
				+ " s.name"),
	@NamedQuery(name = "Showroom.countByName",
		query = "SELECT COUNT(s) FROM Showroom s WHERE LOWER(s.name) ="
				+ " :name AND s.id <> :excludeId")
})
public class Showroom implements Serializable {

	/** Trạng thái: đang mở, khách thấy và đặt lịch được. */
	public static final String ACTIVE = "ACTIVE";
	/** Trạng thái: đã ẩn, khách không thấy. */
	public static final String HIDDEN = "HIDDEN";

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter HOUR =
			DateTimeFormatter.ofPattern("HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "name", nullable = false, length = 150)
	private String name;

	@Column(name = "province", nullable = false, length = 100)
	private String province;

	@Column(name = "address", nullable = false, length = 255)
	private String address;

	@Column(name = "phone", nullable = false, length = 15)
	private String phone;

	@Column(name = "open_time", nullable = false)
	private LocalTime openTime = LocalTime.of(8, 30);

	@Column(name = "close_time", nullable = false)
	private LocalTime closeTime = LocalTime.of(21, 0);

	@Column(name = "map_url", length = 500)
	private String mapUrl;

	@Column(name = "image_url", length = 500)
	private String imageUrl;

	@Column(name = "status", nullable = false, length = 10)
	private String status = ACTIVE;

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
	 * Cho biết showroom có đang mở cho khách đặt lịch không.
	 * @author Nhom 6
	 * @return true nếu status = ACTIVE
	 */
	public boolean isActive() {
		return ACTIVE.equals(status);
	}

	/**
	 * Kiểm tra một giờ có nằm trong giờ mở cửa không
	 * (openTime &lt;= time &lt; closeTime).
	 * @author Nhom 6
	 * @param time giờ cần kiểm tra
	 * @return true nếu showroom đang mở vào giờ đó
	 */
	public boolean isOpenAt(LocalTime time) {
		if (time == null || openTime == null || closeTime == null) {
			return false;
		}
		return !time.isBefore(openTime) && time.isBefore(closeTime);
	}

	/**
	 * Giờ mở cửa dạng "08:30 - 21:00" để hiện trên trang.
	 * @author Nhom 6
	 * @return chuỗi giờ mở - giờ đóng
	 */
	public String getHoursText() {
		if (openTime == null || closeTime == null) {
			return "";
		}
		return openTime.format(HOUR) + " - " + closeTime.format(HOUR);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Showroom)) {
			return false;
		}
		return id != null && id.equals(((Showroom) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Showroom[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public LocalTime getOpenTime() {
		return openTime;
	}

	public void setOpenTime(LocalTime openTime) {
		this.openTime = openTime;
	}

	public LocalTime getCloseTime() {
		return closeTime;
	}

	public void setCloseTime(LocalTime closeTime) {
		this.closeTime = closeTime;
	}

	public String getMapUrl() {
		return mapUrl;
	}

	public void setMapUrl(String mapUrl) {
		this.mapUrl = mapUrl;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}
}
