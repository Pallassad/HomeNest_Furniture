//---------------------------- MAIN ----------------------------//
//  Filename		:	ShowroomForm.java
//  Purpose			:	Du lieu tu form Them / Sua showroom (F11)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Showroom;

import java.io.Serializable;
import java.time.format.DateTimeFormatter;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu từ form Thêm / Sửa showroom (khu quản trị, chỉ ADMIN).
 * Giờ mở / đóng giữ dạng chuỗi "HH:mm" như người dùng gõ, EJB mới
 * đọc thành LocalTime để báo lỗi đúng ô khi gõ sai.
 * @author Nhom 6
 */
public class ShowroomForm implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter HOUR =
			DateTimeFormatter.ofPattern("HH:mm");

	private Long id;
	private String name;
	private String province;
	private String address;
	private String phone;
	private String openTime = "08:30";
	private String closeTime = "21:00";
	private String mapUrl;
	private String imageUrl;
	private String status = Showroom.ACTIVE;

	/**
	 * Đổ dữ liệu showroom có sẵn vào form sửa.
	 * @author Nhom 6
	 * @param s showroom cần sửa
	 * @return form đã điền sẵn
	 */
	public static ShowroomForm from(Showroom s) {
		ShowroomForm f = new ShowroomForm();
		f.id = s.getId();
		f.name = s.getName();
		f.province = s.getProvince();
		f.address = s.getAddress();
		f.phone = s.getPhone();
		f.openTime = s.getOpenTime() == null ? ""
				: s.getOpenTime().format(HOUR);
		f.closeTime = s.getCloseTime() == null ? ""
				: s.getCloseTime().format(HOUR);
		f.mapUrl = s.getMapUrl();
		f.imageUrl = s.getImageUrl();
		f.status = s.getStatus();
		return f;
	}

	/**
	 * Cắt khoảng trắng 2 đầu; ô trống thành null.
	 * @author Nhom 6
	 */
	public void normalize() {
		name = trimToNull(name);
		province = trimToNull(province);
		address = trimToNull(address);
		phone = trimToNull(phone);
		if (phone != null) {
			phone = phone.replaceAll("[\\s.\\-]", "");
		}
		openTime = trimToNull(openTime);
		closeTime = trimToNull(closeTime);
		mapUrl = trimToNull(mapUrl);
		imageUrl = trimToNull(imageUrl);
		status = trimToNull(status);
	}


	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public String getOpenTime() {
		return openTime;
	}

	public void setOpenTime(String openTime) {
		this.openTime = openTime;
	}

	public String getCloseTime() {
		return closeTime;
	}

	public void setCloseTime(String closeTime) {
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
}
