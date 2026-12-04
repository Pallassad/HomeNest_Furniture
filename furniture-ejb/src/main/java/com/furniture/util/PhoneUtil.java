//---------------------------- MAIN ----------------------------//
//  Filename		:	PhoneUtil.java
//  Purpose			:	Chuan hoa va kiem tra so dien thoai Viet Nam
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.util;

import java.util.regex.Pattern;


/**
 * Chuẩn hóa và kiểm tra số điện thoại Việt Nam dùng chung cho hồ sơ,
 * sổ địa chỉ và lịch hẹn.
 * Quy tắc: 10 chữ số, bắt đầu bằng 0. Khách gõ "090 123.45-67" thì
 * tự bỏ khoảng trắng, dấu chấm, dấu gạch thành "0901234567".
 * @author Nhom 6
 */
public final class PhoneUtil {

	private static final Pattern VALID = Pattern.compile("^0\\d{9}$");
	private static final Pattern SEPARATORS = Pattern.compile("[\\s.\\-]");

	/**
	 * Lớp tiện ích, không cho tạo đối tượng.
	 * @author Nhom 6
	 */
	private PhoneUtil() {
	}

	/**
	 * Bỏ khoảng trắng, dấu chấm, dấu gạch trong số điện thoại.
	 * @author Nhom 6
	 * @param raw số khách nhập (có thể null)
	 * @return số đã bỏ ký tự ngăn cách, hoặc null nếu rỗng
	 */
	public static String normalize(String raw) {
		if (raw == null) {
			return null;
		}
		String s = SEPARATORS.matcher(raw).replaceAll("");
		return s.isEmpty() ? null : s;
	}

	/**
	 * Kiểm tra số đã chuẩn hóa có đúng 10 số, bắt đầu bằng 0 không.
	 * @author Nhom 6
	 * @param phone số đã qua normalize
	 * @return true nếu hợp lệ
	 */
	public static boolean isValid(String phone) {
		return phone != null && VALID.matcher(phone).matches();
	}
}
