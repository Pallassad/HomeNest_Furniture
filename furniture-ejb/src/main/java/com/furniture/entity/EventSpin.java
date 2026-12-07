//---------------------------- MAIN ----------------------------//
//  Filename		:	EventSpin.java
//  Purpose			:	Entity anh xa bang dbo.event_spins (luot quay)
//  Create date		:	07/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;


/**
 * Bảng dbo.event_spins: 1 lượt quay của 1 khách trong 1 sự kiện (mỗi
 * khách 1 lượt / sự kiện). Nhãn ô quà được chép lại để admin sửa ô
 * quà sau này cũng không làm sai lịch sử.
 * @author Nguyen Van Dang
 */
@Entity
@Table(name = "event_spins")
@NamedQueries({
	@NamedQuery(name = "EventSpin.findMine",
		query = "SELECT s FROM EventSpin s WHERE s.userId = :uid"
				+ " ORDER BY s.spunAt DESC"),
	@NamedQuery(name = "EventSpin.countMine",
		query = "SELECT COUNT(s) FROM EventSpin s"
				+ " WHERE s.event.id = :eid AND s.userId = :uid"),
	@NamedQuery(name = "EventSpin.deleteMine",
		query = "DELETE FROM EventSpin s"
				+ " WHERE s.event.id = :eid AND s.userId = :uid"),
	@NamedQuery(name = "EventSpin.countByEvent",
		query = "SELECT s.event.id, COUNT(s) FROM EventSpin s"
				+ " GROUP BY s.event.id")
})
public class EventSpin implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DISPLAY =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "event_id", nullable = false)
	private Event event;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@ManyToOne
	@JoinColumn(name = "coupon_id")
	private Coupon coupon;

	@Column(name = "prize_label", nullable = false, length = 100)
	private String prizeLabel;

	@Column(name = "spun_at", nullable = false)
	private LocalDateTime spunAt;

	/** Ô quà vừa trúng, để vòng quay dừng đúng ô (không lưu CSDL). */
	@Transient
	private Long prizeId;

	/**
	 * Tạo lượt quay rỗng (JPA cần).
	 * @author Nguyen Van Dang
	 */
	public EventSpin() {
	}

	/**
	 * Tạo lượt quay từ ô quà vừa trúng.
	 * @author Nguyen Van Dang
	 * @param prize ô quà trúng
	 * @param userId mã khách
	 */
	public EventSpin(EventPrize prize, Long userId) {
		this.event = prize.getEvent();
		this.userId = userId;
		this.coupon = prize.getCoupon();
		this.prizeLabel = prize.getLabel();
		this.prizeId = prize.getId();
		this.spunAt = LocalDateTime.now();
	}

	/**
	 * Thời điểm quay dạng dd/MM/yyyy HH:mm.
	 * @author Nguyen Van Dang
	 * @return thời điểm quay
	 */
	public String getSpunAtText() {
		return spunAt == null ? "" : spunAt.format(DISPLAY);
	}

	/**
	 * Hạn dùng của mã trúng dạng dd/MM/yyyy (rỗng nếu không trúng).
	 * @author Nguyen Van Dang
	 * @return hạn dùng
	 */
	public String getCouponEndText() {
		return coupon == null ? ""
				: coupon.getEndAt().format(DISPLAY).substring(0, 10);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof EventSpin)) {
			return false;
		}
		return id != null && id.equals(((EventSpin) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "EventSpin[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public Event getEvent() {
		return event;
	}

	public Long getUserId() {
		return userId;
	}

	public Coupon getCoupon() {
		return coupon;
	}

	public String getPrizeLabel() {
		return prizeLabel;
	}

	public LocalDateTime getSpunAt() {
		return spunAt;
	}

	public Long getPrizeId() {
		return prizeId;
	}
}
