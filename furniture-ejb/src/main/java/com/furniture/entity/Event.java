//---------------------------- MAIN ----------------------------//
//  Filename		:	Event.java
//  Purpose			:	Entity anh xa bang dbo.events (vong quay may man)
//  Create date		:	07/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * Bảng dbo.events: sự kiện vòng quay may mắn. Khách quay khi sự kiện
 * đang bật và nằm trong [start_at, end_at).
 * @author Nguyen Van Dang
 */
@Entity
@Table(name = "events")
@NamedQueries({
	@NamedQuery(name = "Event.findAllOrdered",
		query = "SELECT e FROM Event e ORDER BY e.startAt DESC, e.id DESC"),
	@NamedQuery(name = "Event.findLive",
		query = "SELECT e FROM Event e WHERE e.active = TRUE"
				+ " AND e.startAt <= :now AND e.endAt > :now"
				+ " ORDER BY e.endAt, e.id")
})
public class Event implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DISPLAY =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "title", nullable = false, length = 200)
	private String title;

	@Column(name = "description", length = 1000)
	private String description;

	@Column(name = "start_at", nullable = false)
	private LocalDateTime startAt;

	@Column(name = "end_at", nullable = false)
	private LocalDateTime endAt;

	@Column(name = "is_active", nullable = false)
	private Boolean active = true;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@OneToMany(mappedBy = "event", cascade = CascadeType.ALL,
			orphanRemoval = true)
	@OrderBy("id")
	private List<EventPrize> prizes = new ArrayList<>();

	/**
	 * Gán thời điểm tạo trước khi lưu lần đầu (@PrePersist).
	 * @author Nguyen Van Dang
	 */
	@PrePersist
	protected void onCreate() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;
	}

	/**
	 * Cập nhật updated_at trước khi lưu thay đổi (@PreUpdate).
	 * @author Nguyen Van Dang
	 */
	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	/**
	 * Trạng thái lúc này: OFF, SCHEDULED, EXPIRED hoặc LIVE (khách
	 * quay được). Dùng chung khóa i18n banners.state.*.
	 * @author Nguyen Van Dang
	 * @return mã trạng thái
	 */
	public String getState() {
		LocalDateTime now = LocalDateTime.now();
		if (!Boolean.TRUE.equals(active)) {
			return "OFF";
		}
		if (startAt.isAfter(now)) {
			return "SCHEDULED";
		}
		if (!endAt.isAfter(now)) {
			return "EXPIRED";
		}
		return "LIVE";
	}

	/**
	 * Tổng trọng số các ô quà (để tính % trúng).
	 * @author Nguyen Van Dang
	 * @return tổng weight
	 */
	public int getTotalWeight() {
		int total = 0;
		for (EventPrize p : prizes) {
			total += p.getWeight();
		}
		return total;
	}

	/**
	 * Thời điểm bắt đầu dạng dd/MM/yyyy HH:mm.
	 * @author Nguyen Van Dang
	 * @return thời điểm bắt đầu
	 */
	public String getStartAtText() {
		return startAt == null ? "" : startAt.format(DISPLAY);
	}

	/**
	 * Thời điểm kết thúc dạng dd/MM/yyyy HH:mm.
	 * @author Nguyen Van Dang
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
		if (!(o instanceof Event)) {
			return false;
		}
		return id != null && id.equals(((Event) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Event[id=" + id + "]";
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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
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

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public List<EventPrize> getPrizes() {
		return prizes;
	}
}
