//---------------------------- MAIN ----------------------------//
//  Filename		:	AppointmentFilter.java
//  Purpose			:	Bo loc danh sach lich hen trong khu quan tri
//						(F11)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;
import java.time.LocalDate;


/**
 * Bộ lọc trang /admin/appointments. Ô nào null là không lọc theo ô đó.
 * @author Nhom 6
 */
public class AppointmentFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Tìm theo mã lịch, tên hoặc số điện thoại người liên hệ. */
	private String keyword;
	private String status;
	private String type;
	private Long showroomId;
	private Long staffId;
	/** Từ ngày (tính cả ngày này). */
	private LocalDate from;
	/** Đến ngày (tính cả ngày này). */
	private LocalDate to;

	/**
	 * Có đang lọc theo ô nào không (để hiện nút Xóa bộ lọc).
	 * @author Nhom 6
	 * @return true nếu có ít nhất 1 ô lọc
	 */
	public boolean isActive() {
		return (keyword != null && !keyword.isBlank()) || status != null
				|| type != null || showroomId != null || staffId != null
				|| from != null || to != null;
	}

	// ---- Getter / Setter ----
	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Long getShowroomId() {
		return showroomId;
	}

	public void setShowroomId(Long showroomId) {
		this.showroomId = showroomId;
	}

	public Long getStaffId() {
		return staffId;
	}

	public void setStaffId(Long staffId) {
		this.staffId = staffId;
	}

	public LocalDate getFrom() {
		return from;
	}

	public void setFrom(LocalDate from) {
		this.from = from;
	}

	public LocalDate getTo() {
		return to;
	}

	public void setTo(LocalDate to) {
		this.to = to;
	}
}
