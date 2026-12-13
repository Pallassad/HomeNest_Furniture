//---------------------------- MAIN ----------------------------//
//  Filename		:	WebUtils.java
//  Purpose			:	Ham tien ich dung chung cho tang web
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	03/12/2026
//  Content			:	Them action(req), gom 3 ban chep o servlet admin
//  ChangedSign		:	@vy
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	13/12/2026
//  Content			:	Them baseUrl(req) (chuyen tu ForgotPasswordServlet,
//						dung chung cho link bao gia F9)
//  ChangedSign		:	@vy

package com.furniture.web.util;

import com.furniture.dto.SessionUser;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.Map;


/**
 * Hàm tiện ích dùng chung cho Servlet.
 * @author Nhom 6
 */
public final class WebUtils {

	public static final String SESSION_USER = "currentUser";
	public static final String SESSION_FLASH = "flash";
	/** Tên biến môi trường chứa địa chỉ gốc của website. */
	public static final String BASE_URL_ENV = "HOMENEST_BASE_URL";

	/**
	 * Lớp tiện ích, không cho tạo đối tượng.
	 * @author Nhom 6
	 */
	private WebUtils() {
	}

	/**
	 * Người đang đăng nhập, hoặc null.
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @return người đang đăng nhập, hoặc null
	 */
	public static SessionUser currentUser(HttpServletRequest req) {
		HttpSession session = req.getSession(false);
		return session == null ? null
				: (SessionUser) session.getAttribute(SESSION_USER);
	}

	/**
	 * Thông báo hiện 1 lần ở trang kế tiếp (sau redirect).
	 * @param type success | danger | warning | info (màu alert của Bootstrap)
	 * @author Nhom 6
	 * @param req request hiện tại
	 */
	public static void flash(HttpServletRequest req, String type,
			String message) {
		req.getSession().setAttribute(SESSION_FLASH, Map.of("type", type,
				"message", message));
	}

	/**
	 * Đổi chuỗi sang Long, sai định dạng thì trả null.
	 * @author Nhom 6
	 * @param s chuỗi cần đổi
	 * @return giá trị Long hoặc null
	 */
	public static Long parseLong(String s) {
		try {
			return s == null ? null : Long.valueOf(s.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * Đổi chuỗi sang int, sai định dạng thì dùng giá trị mặc định.
	 * @author Nhom 6
	 * @param s chuỗi cần đổi
	 * @param defaultValue giá trị khi đổi lỗi
	 * @return giá trị int
	 */
	public static int parseInt(String s, int defaultValue) {
		try {
			return s == null ? defaultValue : Integer.parseInt(s.trim());
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	/**
	 * Chuyển chuỗi thành enum, sai/trống thì trả null (không ném lỗi).
	 * @author Nhom 6
	 * @param type lớp enum
	 * @param value chuỗi cần đọc
	 * @return giá trị enum, hoặc null nếu sai
	 */
	public static <E extends Enum<E>> E parseEnum(Class<E> type, String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return Enum.valueOf(type, value.trim());
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	/**
	 * Chỉ cho phép quay lại đường dẫn nội bộ ("/admin/users"),
	 * chặn "//evil.com" hoặc "https://evil.com" (lỗ hổng Open Redirect).
	 * @author Nhom 6
	 * @param path đường dẫn cần kiểm tra
	 * @return true nếu là đường dẫn nội bộ
	 */
	public static boolean isSafeRedirect(String path) {
		return path != null
				&& path.startsWith("/")
				&& !path.startsWith("//")
				&& !path.contains("\\")
				&& !path.contains("\r")
				&& !path.contains("\n");
	}

	/**
	 * Phần đường dẫn sau mẫu "/xxx/*" của servlet (VD "/edit"), dùng
	 * để điều hướng trong các servlet quản trị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @return đường dẫn con, mặc định "/"
	 */
	public static String action(HttpServletRequest req) {
		String p = req.getPathInfo();
		return (p == null || p.isEmpty()) ? "/" : p;
	}

	/**
	 * Địa chỉ gốc của website (không có dấu / ở cuối). Nên đặt biến môi
	 * trường HOMENEST_BASE_URL khi chạy thật, vì header Host do trình
	 * duyệt gửi có thể bị giả để link trỏ sang trang lạ.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @return VD http://localhost:8080/furniture
	 */
	public static String baseUrl(HttpServletRequest req) {
		String env = System.getenv(BASE_URL_ENV);
		if (env != null && !env.isBlank()) {
			String b = env.trim();
			return b.endsWith("/") ? b.substring(0, b.length() - 1) : b;
		}
		String scheme = req.getScheme();
		int port = req.getServerPort();
		boolean defaultPort = ("http".equals(scheme) && port == 80)
				|| ("https".equals(scheme) && port == 443);
		return scheme + "://" + req.getServerName()
				+ (defaultPort ? "" : ":" + port) + req.getContextPath();
	}
}
