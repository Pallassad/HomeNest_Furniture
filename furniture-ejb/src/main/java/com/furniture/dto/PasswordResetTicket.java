//---------------------------- MAIN ----------------------------//
//  Filename		:	PasswordResetTicket.java
//  Purpose			:	Ket qua tao token quen mat khau de tang web
//						soan email
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;


/**
 * Kết quả UserService.issueResetToken: tầng web dùng để soạn email
 * (theo ngôn ngữ đang chọn) chứa link /reset-password?token=...
 * token là chuỗi GỐC, chỉ nằm trong email; CSDL chỉ lưu SHA-256.
 * Không ghi token ra log.
 * @author Pham Nhut Gia Huy
 */
public class PasswordResetTicket implements Serializable {

	private static final long serialVersionUID = 1L;

	private final String email;
	private final String fullName;
	private final String token;
	private final int minutes;

	/**
	 * Tạo kết quả.
	 * @author Pham Nhut Gia Huy
	 * @param email email nhận link
	 * @param fullName họ tên để chào trong email
	 * @param token token gốc (chưa băm)
	 * @param minutes số phút token còn hiệu lực
	 */
	public PasswordResetTicket(String email, String fullName, String token,
			int minutes) {
		this.email = email;
		this.fullName = fullName;
		this.token = token;
		this.minutes = minutes;
	}

	public String getEmail() {
		return email;
	}

	public String getFullName() {
		return fullName;
	}

	public String getToken() {
		return token;
	}

	public int getMinutes() {
		return minutes;
	}

	@Override
	public String toString() {
		// Không in token để lỡ ghi log cũng không lộ.
		return "PasswordResetTicket[email=" + email + "]";
	}
}
