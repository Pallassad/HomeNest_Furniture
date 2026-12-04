//---------------------------- MAIN ----------------------------//
//  Filename		:	Banner.java
//  Purpose			:	Entity anh xa bang dbo.banners
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	03/12/2026
//  Content			:	Them truy van banner dang chay, ham trang thai (F10)
//  ChangedSign		:	@vy

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;


/**
 * Bảng dbo.banners: banner trang chủ (Nhóm 4, F10, chỉ ADMIN quản lý).
 * Banner hiện cho khách khi đang bật và nằm trong [start_at, end_at).
 * @author Nhom 6
 */
@Entity
@Table(name = "banners")
@NamedQueries({
	@NamedQuery(name = "Banner.findAll", query = "SELECT x FROM Banner x"),
	@NamedQuery(name = "Banner.findAllOrdered",
		query = "SELECT b FROM Banner b ORDER BY b.sortOrder, b.id"),
	@NamedQuery(name = "Banner.findLive",
		query = "SELECT b FROM Banner b WHERE b.active = TRUE"
				+ " AND b.startAt <= :now"
				+ " AND (b.endAt IS NULL OR b.endAt > :now)"
				+ " ORDER BY b.sortOrder, b.id")
})
public class Banner implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DISPLAY =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "title", nullable = false, length = 200)
	private String title;

	@Column(name = "image_url", nullable = false, length = 500)
	private String imageUrl;

	@Column(name = "link_url", length = 500)
	private String linkUrl;

	@Column(name = "sort_order", nullable = false)
	private Integer sortOrder = 0;

	@Column(name = "start_at", nullable = false)
	private LocalDateTime startAt;

	@Column(name = "end_at")
	private LocalDateTime endAt;

	@Column(name = "is_active", nullable = false)
	private Boolean active = true;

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
		if (startAt == null) {
			startAt = now;
		}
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
	 * Trạng thái hiển thị lúc này: OFF (đã tắt), SCHEDULED (chưa tới
	 * giờ), EXPIRED (đã hết hạn) hoặc LIVE (khách đang thấy).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return mã trạng thái, dùng làm khóa i18n banner.state.*
	 */
	public String getState() {
		LocalDateTime now = LocalDateTime.now();
		if (!Boolean.TRUE.equals(active)) {
			return "OFF";
		}
		if (startAt != null && startAt.isAfter(now)) {
			return "SCHEDULED";
		}
		if (endAt != null && !endAt.isAfter(now)) {
			return "EXPIRED";
		}
		return "LIVE";
	}

	/**
	 * Thời điểm bắt đầu dạng dd/MM/yyyy HH:mm.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return thời điểm bắt đầu
	 */
	public String getStartAtText() {
		return startAt == null ? "" : startAt.format(DISPLAY);
	}

	/**
	 * Thời điểm kết thúc dạng dd/MM/yyyy HH:mm (rỗng nếu không hết hạn).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return thời điểm kết thúc
	 */
	public String getEndAtText() {
		return endAt == null ? "" : endAt.format(DISPLAY);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Banner)) {
			return false;
		}
		return id != null && id.equals(((Banner) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Banner[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public String getLinkUrl() {
		return linkUrl;
	}

	public void setLinkUrl(String linkUrl) {
		this.linkUrl = linkUrl;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(Integer sortOrder) {
		this.sortOrder = sortOrder;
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

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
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
