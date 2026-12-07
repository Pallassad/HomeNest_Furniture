//---------------------------- MAIN ----------------------------//
//  Filename		:	EventPrize.java
//  Purpose			:	Entity anh xa bang dbo.event_prizes (o qua)
//  Create date		:	07/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;


/**
 * Bảng dbo.event_prizes: 1 ô trên vòng quay. coupon = null là ô
 * "Chúc may mắn lần sau". weight là tỉ lệ trúng tương đối.
 * @author Nguyen Van Dang
 */
@Entity
@Table(name = "event_prizes")
public class EventPrize implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "event_id", nullable = false)
	private Event event;

	@ManyToOne
	@JoinColumn(name = "coupon_id")
	private Coupon coupon;

	@Column(name = "label", nullable = false, length = 100)
	private String label;

	@Column(name = "weight", nullable = false)
	private Integer weight = 10;

	/**
	 * Tạo ô quà rỗng (JPA cần).
	 * @author Nguyen Van Dang
	 */
	public EventPrize() {
	}

	/**
	 * Tạo ô quà của 1 sự kiện.
	 * @author Nguyen Van Dang
	 * @param event sự kiện
	 * @param coupon mã giảm giá, null nếu là ô không trúng
	 * @param label chữ hiện trên ô
	 * @param weight tỉ lệ trúng tương đối
	 */
	public EventPrize(Event event, Coupon coupon, String label,
			int weight) {
		this.event = event;
		this.coupon = coupon;
		this.label = label;
		this.weight = weight;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof EventPrize)) {
			return false;
		}
		return id != null && id.equals(((EventPrize) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "EventPrize[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public Event getEvent() {
		return event;
	}

	public Coupon getCoupon() {
		return coupon;
	}

	public String getLabel() {
		return label;
	}

	public Integer getWeight() {
		return weight;
	}
}
