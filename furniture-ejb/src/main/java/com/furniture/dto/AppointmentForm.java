//---------------------------- MAIN ----------------------------//
//  Filename		:	AppointmentForm.java
//  Purpose			:	Du lieu tu form Dat lich hen showroom / khao
//						sat tai nha (F11)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu từ form Đặt lịch hẹn (/appointments/new). Khách vãng lai
 * cũng đặt được.
 *
 * Không có userId: người đặt luôn lấy từ session (chống IDOR).
 * Ngày và giờ giữ dạng chuỗi ("yyyy-MM-dd", "HH:mm") như trình duyệt
 * gửi lên; EJB mới đọc để báo lỗi đúng ô.
 * Email KHÔNG lưu vào bảng appointments (bảng không có cột này), chỉ
 * dùng để gửi email xác nhận cho khách vãng lai.
 * @author Nhom 6
 */
public class AppointmentForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private String type;
	private Long showroomId;
	private String visitAddress;
	private String contactName;
	private String phone;
	private String email;
	private String spaceGroup;
	private String date;
	private String time;
	private String note;

	/**
	 * Cắt khoảng trắng 2 đầu; ô trống thành null. Số điện thoại bỏ dấu
	 * cách, dấu chấm, gạch ngang.
	 * @author Nhom 6
	 */
	public void normalize() {
		type = trimToNull(type);
		visitAddress = trimToNull(visitAddress);
		contactName = trimToNull(contactName);
		phone = trimToNull(phone);
		if (phone != null) {
			phone = phone.replaceAll("[\\s.\\-]", "");
		}
		email = trimToNull(email);
		spaceGroup = trimToNull(spaceGroup);
		date = trimToNull(date);
		time = trimToNull(time);
		note = trimToNull(note);
	}


	// ---- Getter / Setter ----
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

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getSpaceGroup() {
		return spaceGroup;
	}

	public void setSpaceGroup(String spaceGroup) {
		this.spaceGroup = spaceGroup;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getTime() {
		return time;
	}

	public void setTime(String time) {
		this.time = time;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
}
