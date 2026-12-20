//---------------------------- MAIN ----------------------------//
//  Filename		:	PermissionStamps.java
//  Purpose			:	Danh dau tai khoan vua bi Admin sua (vai tro,
//						quyen, trang thai) de AuthFilter nap lai phien
//  Create date		:	20/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.util;

import jakarta.servlet.http.HttpSession;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;


/**
 * Mỗi lần Admin sửa / khóa / xóa 1 tài khoản thì ghi "dấu" mới cho
 * tài khoản đó. Phiên nào giữ dấu cũ hơn thì AuthFilter nạp lại
 * SessionUser ở request kế tiếp, nên quyền mới có hiệu lực ngay mà
 * không phải đăng nhập lại.
 *
 * Lưu trong bộ nhớ (1 máy chủ GlassFish). Khởi động lại máy chủ thì
 * mọi phiên cũng mất, nên không cần lưu xuống CSDL.
 * @author Pham Nhut Gia Huy
 */
public final class PermissionStamps {

	/** Thuộc tính session giữ dấu của lần nạp quyền gần nhất. */
	public static final String SESSION_ATTR = "permStamp";

	private static final AtomicLong CLOCK = new AtomicLong();
	private static final Map<Long, Long> CHANGED = new ConcurrentHashMap<>();

	/**
	 * Không tạo đối tượng (chỉ có hàm static).
	 * @author Pham Nhut Gia Huy
	 */
	private PermissionStamps() {
	}

	/**
	 * Ghi nhận tài khoản vừa bị sửa.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã người dùng (null thì bỏ qua)
	 */
	public static void touch(Long userId) {
		if (userId != null) {
			CHANGED.put(userId, CLOCK.incrementAndGet());
		}
	}

	/**
	 * Dấu mới nhất của tài khoản (0 nếu chưa bị sửa lần nào). Lấy
	 * TRƯỚC khi nạp lại để không bỏ sót lần sửa xảy ra trong lúc nạp.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã người dùng
	 * @return dấu mới nhất
	 */
	public static long latest(Long userId) {
		return userId == null ? 0L : CHANGED.getOrDefault(userId, 0L);
	}

	/**
	 * Phiên hiện tại có giữ dấu cũ hơn dấu mới nhất không.
	 * @author Pham Nhut Gia Huy
	 * @param session phiên đang đăng nhập
	 * @param latest dấu mới nhất (từ latest())
	 * @return true nếu cần nạp lại thông tin người dùng
	 */
	public static boolean isStale(HttpSession session, long latest) {
		if (latest == 0L) {
			return false;
		}
		Object seen = session.getAttribute(SESSION_ATTR);
		return !(seen instanceof Long) || (Long) seen < latest;
	}

	/**
	 * Ghi vào phiên là đã nạp lại theo dấu này.
	 * @author Pham Nhut Gia Huy
	 * @param session phiên đang đăng nhập
	 * @param stamp dấu đã lấy trước khi nạp lại
	 */
	public static void markFresh(HttpSession session, long stamp) {
		session.setAttribute(SESSION_ATTR, stamp);
	}
}
