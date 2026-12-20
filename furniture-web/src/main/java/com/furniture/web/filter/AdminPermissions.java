//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminPermissions.java
//  Purpose			:	Bang anh xa duong dan /admin/** -> chuc nang
//						(Permission), AuthFilter dung de chan
//  Create date		:	20/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.filter;

import com.furniture.entity.Permission;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;


/**
 * Bảng ánh xạ duy nhất: đường dẫn khu quản trị -> chức năng cần có.
 * Thêm module mới: thêm 1 dòng PATHS.put("/admin/xxx", Permission.XXX)
 * (và 1 dòng HOME nếu trang chính của module khác đường dẫn gốc).
 * Đường dẫn /admin/** không có trong bảng thì STAFF bị chặn (an toàn
 * khi quên khai báo), ADMIN vẫn vào được.
 * @author Pham Nhut Gia Huy
 */
public final class AdminPermissions {

	/** Tiền tố đường dẫn -> chức năng (khớp đúng tiền tố hoặc tiền tố
	 *  + "/..."). */
	private static final Map<String, Permission> PATHS =
			new LinkedHashMap<>();
	/** Trang chính của từng chức năng (để chuyển Staff tới). */
	private static final Map<Permission, String> HOME =
			new EnumMap<>(Permission.class);

	static {
		PATHS.put("/admin", Permission.DASHBOARD);
		PATHS.put("/admin/dashboard", Permission.DASHBOARD);
		PATHS.put("/admin/coupons", Permission.COUPONS);
		PATHS.put("/admin/events", Permission.EVENTS);
		PATHS.put("/admin/orders", Permission.ORDERS);
		PATHS.put("/admin/payments", Permission.PAYMENTS);
		PATHS.put("/admin/shipping", Permission.SHIPPING);
		PATHS.put("/admin/rentals", Permission.RENTALS);
		PATHS.put("/admin/products", Permission.PRODUCTS);
		PATHS.put("/admin/categories", Permission.CATEGORIES);
		PATHS.put("/admin/brands", Permission.BRANDS);
		PATHS.put("/admin/spaces", Permission.SPACES);
		PATHS.put("/admin/suppliers", Permission.SUPPLIERS);
		PATHS.put("/admin/stock-receipts", Permission.STOCK_RECEIPTS);
		PATHS.put("/admin/users", Permission.USERS);
		PATHS.put("/admin/ai-sessions", Permission.AI_SESSIONS);
		PATHS.put("/admin/quotes", Permission.QUOTES);
		PATHS.put("/admin/showrooms", Permission.SHOWROOMS);
		PATHS.put("/admin/appointments", Permission.APPOINTMENTS);
		PATHS.put("/admin/warranty", Permission.WARRANTY);
		PATHS.put("/admin/trade-ins", Permission.TRADE_IN);
		PATHS.put("/admin/posts", Permission.POSTS);
		PATHS.put("/admin/banners", Permission.BANNERS);
		PATHS.put("/admin/reviews", Permission.REVIEWS);

		// Trang chính = tiền tố đầu tiên khai báo cho chức năng đó
		for (Map.Entry<String, Permission> e : PATHS.entrySet()) {
			HOME.putIfAbsent(e.getValue(), e.getKey());
		}
	}

	/**
	 * Không tạo đối tượng (chỉ có hàm static).
	 * @author Pham Nhut Gia Huy
	 */
	private AdminPermissions() {
	}

	/**
	 * Chức năng cần có để vào đường dẫn (tiền tố dài nhất khớp).
	 * @author Pham Nhut Gia Huy
	 * @param path đường dẫn đã bỏ context path, VD /admin/orders/view
	 * @return chức năng, hoặc null nếu không thuộc /admin hoặc chưa
	 *   khai báo
	 */
	public static Permission of(String path) {
		if (path == null) {
			return null;
		}
		String p = path.length() > 1 && path.endsWith("/")
				? path.substring(0, path.length() - 1) : path;
		String best = null;
		for (String prefix : PATHS.keySet()) {
			boolean match = p.equals(prefix)
					|| p.startsWith(prefix + "/");
			if (match && (best == null
					|| prefix.length() > best.length())) {
				best = prefix;
			}
		}
		return best == null ? null : PATHS.get(best);
	}

	/**
	 * Đường dẫn thuộc khu quản trị (/admin hoặc /admin/...).
	 * @author Pham Nhut Gia Huy
	 * @param path đường dẫn đã bỏ context path
	 * @return true nếu là trang quản trị
	 */
	public static boolean isAdminPath(String path) {
		return path != null && (path.equals("/admin")
				|| path.startsWith("/admin/"));
	}

	/**
	 * Trang chính của chức năng.
	 * @author Pham Nhut Gia Huy
	 * @param permission chức năng
	 * @return đường dẫn (chưa có context path), mặc định /admin
	 */
	public static String homeOf(Permission permission) {
		return HOME.getOrDefault(permission, "/admin");
	}

	/**
	 * Toàn bộ bảng ánh xạ (chỉ đọc), để tra cứu hoặc kiểm tra.
	 * @author Pham Nhut Gia Huy
	 * @return map tiền tố -> chức năng
	 */
	public static Map<String, Permission> paths() {
		return Collections.unmodifiableMap(PATHS);
	}
}
