//---------------------------- MAIN ----------------------------//
//  Filename		:	EventForm.java
//  Purpose			:	Du lieu tu form Them / Sua su kien vong quay
//  Create date		:	07/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Event;
import com.furniture.entity.EventPrize;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu từ form Thêm / Sửa sự kiện (chỉ ADMIN). Form luôn có đủ
 * MAX_PRIZES dòng ô quà; dòng để trống bị bỏ qua khi lưu.
 * @author Nguyen Van Dang
 */
public class EventForm implements Serializable {

	public static final int MAX_PRIZES = 8;

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter INPUT =
			DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

	private String title;
	private String description;
	private String startAt = LocalDateTime.now().format(INPUT);
	private String endAt = LocalDateTime.now().plusDays(30).format(INPUT);
	private boolean active = true;
	private List<PrizeRow> prizes = new ArrayList<>();

	/**
	 * Đổ dữ liệu sự kiện có sẵn vào form sửa.
	 * @author Nguyen Van Dang
	 * @param e sự kiện cần sửa
	 * @return form đã điền sẵn
	 */
	public static EventForm from(Event e) {
		EventForm f = new EventForm();
		f.title = e.getTitle();
		f.description = e.getDescription();
		f.startAt = e.getStartAt().format(INPUT);
		f.endAt = e.getEndAt().format(INPUT);
		f.active = Boolean.TRUE.equals(e.getActive());
		for (EventPrize p : e.getPrizes()) {
			f.prizes.add(new PrizeRow(p.getLabel(), p.getCoupon() == null
					? null : String.valueOf(p.getCoupon().getId()),
					String.valueOf(p.getWeight())));
		}
		return f;
	}

	/**
	 * Cắt khoảng trắng 2 đầu; ô trống thành null; bỏ dòng ô quà trống.
	 * @author Nguyen Van Dang
	 */
	public void normalize() {
		List<PrizeRow> filled = new ArrayList<>();
		title = trimToNull(title);
		description = trimToNull(description);
		startAt = trimToNull(startAt);
		endAt = trimToNull(endAt);
		for (PrizeRow r : prizes) {
			r.normalize();
			if (r.label != null || r.couponId != null) {
				filled.add(r);
			}
		}
		prizes = filled;
	}

	/**
	 * Dòng ô quà để hiện trên form: các dòng đã có rồi thêm dòng trống
	 * cho đủ MAX_PRIZES.
	 * @author Nguyen Van Dang
	 * @return danh sách dòng
	 */
	public List<PrizeRow> getPrizeRows() {
		List<PrizeRow> rows = new ArrayList<>(prizes);
		while (rows.size() < MAX_PRIZES) {
			rows.add(new PrizeRow(null, null, null));
		}
		return rows;
	}


	// ---- Getter / Setter ----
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

	public String getStartAt() {
		return startAt;
	}

	public void setStartAt(String startAt) {
		this.startAt = startAt;
	}

	public String getEndAt() {
		return endAt;
	}

	public void setEndAt(String endAt) {
		this.endAt = endAt;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public List<PrizeRow> getPrizes() {
		return prizes;
	}

	public void setPrizes(List<PrizeRow> prizes) {
		this.prizes = prizes;
	}


	/**
	 * 1 dòng ô quà trên form, giữ dạng chuỗi như người dùng gõ.
	 * @author Nguyen Van Dang
	 */
	public static class PrizeRow implements Serializable {

		private static final long serialVersionUID = 1L;

		private String label;
		private String couponId;
		private String weight;

		/**
		 * Tạo 1 dòng ô quà.
		 * @author Nguyen Van Dang
		 * @param label chữ trên ô
		 * @param couponId mã coupon (chuỗi), null = không trúng
		 * @param weight tỉ lệ trúng
		 */
		public PrizeRow(String label, String couponId, String weight) {
			this.label = label;
			this.couponId = couponId;
			this.weight = weight;
		}

		/**
		 * Cắt khoảng trắng; ô trống thành null.
		 * @author Nguyen Van Dang
		 */
		void normalize() {
			label = trimToNull(label);
			couponId = trimToNull(couponId);
			weight = trimToNull(weight);
		}

		public String getLabel() {
			return label;
		}

		public String getCouponId() {
			return couponId;
		}

		public String getWeight() {
			return weight;
		}
	}
}
