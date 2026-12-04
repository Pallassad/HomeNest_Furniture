//---------------------------- MAIN ----------------------------//
//  Filename		:	BannerForm.java
//  Purpose			:	Du lieu tu form Them / Sua banner (F10)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Banner;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu từ form Thêm / Sửa banner (khu quản trị, chỉ ADMIN).
 * Thứ tự và thời gian giữ dạng chuỗi như người dùng gõ (ô
 * datetime-local gửi "yyyy-MM-ddTHH:mm"), EJB mới đọc để báo lỗi đúng
 * ô khi gõ sai.
 * @author Nguyen Ngoc Tuong Vy
 */
public class BannerForm implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter INPUT =
			DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

	private Long id;
	private String title;
	private String imageUrl;
	private String linkUrl;
	private String sortOrder = "0";
	private String startAt = LocalDateTime.now().format(INPUT);
	private String endAt;
	private boolean active = true;

	/**
	 * Đổ dữ liệu banner có sẵn vào form sửa.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param b banner cần sửa
	 * @return form đã điền sẵn
	 */
	public static BannerForm from(Banner b) {
		BannerForm f = new BannerForm();
		f.id = b.getId();
		f.title = b.getTitle();
		f.imageUrl = b.getImageUrl();
		f.linkUrl = b.getLinkUrl();
		f.sortOrder = String.valueOf(b.getSortOrder());
		f.startAt = b.getStartAt() == null ? ""
				: b.getStartAt().format(INPUT);
		f.endAt = b.getEndAt() == null ? "" : b.getEndAt().format(INPUT);
		f.active = Boolean.TRUE.equals(b.getActive());
		return f;
	}

	/**
	 * Cắt khoảng trắng 2 đầu; ô trống thành null.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	public void normalize() {
		title = trimToNull(title);
		imageUrl = trimToNull(imageUrl);
		linkUrl = trimToNull(linkUrl);
		sortOrder = trimToNull(sortOrder);
		startAt = trimToNull(startAt);
		endAt = trimToNull(endAt);
	}


	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public String getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(String sortOrder) {
		this.sortOrder = sortOrder;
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
}
