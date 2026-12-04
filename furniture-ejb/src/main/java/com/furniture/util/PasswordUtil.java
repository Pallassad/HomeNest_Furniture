//---------------------------- MAIN ----------------------------//
//  Filename		:	PasswordUtil.java
//  Purpose			:	Bam va kiem tra mat khau bang BCrypt. Khong
//						bao gio luu mat khau goc
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.util;

import org.mindrot.jbcrypt.BCrypt;


/**
 * Băm và kiểm tra mật khẩu bằng BCrypt. Không bao giờ lưu mật khẩu gốc.
 * @author Pham Nhut Gia Huy
 */
public final class PasswordUtil {

	private static final int COST = 10;

	/**
	 * Hash giả dùng khi không tìm thấy user, để thời gian phản hồi giống nhau
	 * (chống dò username).
	 */
	private static final String DUMMY_HASH = BCrypt.hashpw("dummy-password",
			BCrypt.gensalt(COST));

	/**
	 * Lớp tiện ích, không cho tạo đối tượng.
	 * @author Pham Nhut Gia Huy
	 */
	private PasswordUtil() {
	}

	/**
	 * Băm mật khẩu bằng BCrypt (cost 10).
	 * @author Pham Nhut Gia Huy
	 * @param rawPassword mật khẩu gốc người dùng nhập
	 * @return chuỗi hash 60 ký tự để lưu vào cột password_hash
	 */
	public static String hash(String rawPassword) {
		return BCrypt.hashpw(rawPassword, BCrypt.gensalt(COST));
	}

	/**
	 * Kiểm tra mật khẩu nhập vào có khớp với hash trong CSDL không.
	 * @author Pham Nhut Gia Huy
	 * @param rawPassword mật khẩu người dùng nhập
	 * @param hash hash BCrypt lưu trong CSDL
	 * @return true nếu khớp; false nếu sai hoặc hash sai định dạng
	 */
	public static boolean matches(String rawPassword, String hash) {
		if (rawPassword == null || hash == null) {
			return false;
		}
		try {
			return BCrypt.checkpw(rawPassword, hash);
		} catch (IllegalArgumentException e) {
			// Hash trong CSDL sai định dạng (VD: tiền tố $2b$ jBCrypt không đọc
			// được)
			return false;
		}
	}

	/**
	 * Gọi khi không có user, tốn thời gian tương đương một lần kiểm tra
	 * thật.
	 * @author Pham Nhut Gia Huy
	 * @param rawPassword mật khẩu người dùng nhập
	 */
	public static void burnTime(String rawPassword) {
		matches(rawPassword == null ? "" : rawPassword, DUMMY_HASH);
	}
}
