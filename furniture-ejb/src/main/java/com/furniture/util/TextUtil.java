//---------------------------- MAIN ----------------------------//
//  Filename		:	TextUtil.java
//  Purpose			:	Ham xu ly chuoi dung chung (cat khoang trang,
//						kiem tra email, mau LIKE)
//  Create date		:	03/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	03/12/2026
//  Content			:	Them slugify, isSafeUrl (F10, dung chung)
//  ChangedSign		:	@vy
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Nguyen Van Dang
//  Edit date		:	07/12/2026
//  Content			:	Them parseDateTime (gom ban chep o BannerService,
//						dung chung cho EventService)
//  ChangedSign		:	@dang
//---------------------------- EDIT3 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	12/12/2026
//  Content			:	Them maskName (che ten nguoi danh gia, F10)
//  ChangedSign		:	@vy
//---------------------------- EDIT4 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	13/12/2026
//  Content			:	Them randomToken, sha256 (chuyen tu UserService,
//						dung chung cho link bao gia F9)
//  ChangedSign		:	@vy

package com.furniture.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.regex.Pattern;


/**
 * Hàm xử lý chuỗi dùng chung cho các service và form, để không phải
 * viết lại isBlank / trim / escapeLike / kiểm tra email ở mỗi lớp.
 * @author Pham Nhut Gia Huy
 */
public final class TextUtil {

	/** Độ dài tối đa cột email trong CSDL. */
	public static final int MAX_EMAIL = 255;
	/** Độ dài tối đa các cột link (image_url, link_url...). */
	public static final int MAX_URL = 500;

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final Pattern EMAIL =
			Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

	/**
	 * Lớp tiện ích, không cho tạo đối tượng.
	 * @author Pham Nhut Gia Huy
	 */
	private TextUtil() {
	}

	/**
	 * Chuỗi null hoặc chỉ có khoảng trắng.
	 * @author Pham Nhut Gia Huy
	 * @param s chuỗi cần kiểm tra
	 * @return true nếu rỗng
	 */
	public static boolean isBlank(String s) {
		return s == null || s.isBlank();
	}

	/**
	 * Cắt khoảng trắng 2 đầu; chuỗi rỗng thành null.
	 * @author Pham Nhut Gia Huy
	 * @param s chuỗi gốc
	 * @return chuỗi đã cắt, hoặc null
	 */
	public static String trimToNull(String s) {
		return isBlank(s) ? null : s.trim();
	}

	/**
	 * Email đúng định dạng và không quá độ dài cột.
	 * @author Pham Nhut Gia Huy
	 * @param email email đã cắt khoảng trắng
	 * @return true nếu hợp lệ
	 */
	public static boolean isEmail(String email) {
		return email != null && email.length() <= MAX_EMAIL
				&& EMAIL.matcher(email).matches();
	}

	/**
	 * Mẫu cho "LIKE :kw ESCAPE '\'": chữ thường, thoát \ % _ rồi bọc
	 * %...%, để tìm "50%" không bị hiểu là ký tự đại diện.
	 * @author Pham Nhut Gia Huy
	 * @param keyword từ khóa đã cắt khoảng trắng
	 * @return mẫu tìm kiếm
	 */
	public static String likePattern(String keyword) {
		String s = keyword.toLowerCase().replace("\\", "\\\\")
				.replace("%", "\\%").replace("_", "\\_");
		return "%" + s + "%";
	}

	/**
	 * Tạo slug cho URL: bỏ dấu tiếng Việt, chữ thường, ký tự khác chữ
	 * và số thành "-". VD "Bàn ăn cho phòng 50m²" thành
	 * "ban-an-cho-phong-50m2".
	 * @author Nguyen Ngoc Tuong Vy
	 * @param text chuỗi gốc (thường là tiêu đề)
	 * @param maxLength độ dài tối đa của slug
	 * @return slug, hoặc chuỗi rỗng nếu không còn ký tự dùng được
	 */
	public static String slugify(String text, int maxLength) {
		if (text == null) {
			return "";
		}
		String s = Normalizer.normalize(text.replace('đ', 'd')
				.replace('Đ', 'D'), Normalizer.Form.NFKD)
				.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT)
				.replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
		if (s.length() > maxLength) {
			s = s.substring(0, maxLength).replaceAll("-+$", "");
		}
		return s;
	}

	/**
	 * Link an toàn để lưu rồi in ra trang: để trống, https://..., hoặc
	 * (nếu cho phép) đường dẫn nội bộ bắt đầu bằng "/". Chặn
	 * javascript:, data: và các giao thức lạ (chống XSS qua href/src).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param url link đã cắt khoảng trắng
	 * @param allowLocal cho phép đường dẫn nội bộ "/..."
	 * @return true nếu dùng được
	 */
	public static boolean isSafeUrl(String url, boolean allowLocal) {
		if (url == null) {
			return true;
		}
		if (url.length() > MAX_URL || url.contains(" ")) {
			return false;
		}
		if (url.toLowerCase(Locale.ROOT).startsWith("https://")
				&& url.length() > 8) {
			return true;
		}
		return allowLocal && url.startsWith("/") && !url.startsWith("//")
				&& !url.startsWith("/\\");
	}

	/**
	 * Đọc thời điểm dạng "yyyy-MM-ddTHH:mm" (ô datetime-local), bỏ giây.
	 * @author Nguyen Van Dang
	 * @param s chuỗi đã cắt khoảng trắng
	 * @return thời điểm, hoặc null nếu trống / sai
	 */
	public static LocalDateTime parseDateTime(String s) {
		if (s == null) {
			return null;
		}
		try {
			return LocalDateTime.parse(s).withSecond(0).withNano(0);
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	/**
	 * Che họ tên khi hiện công khai. Chuẩn hóa NFC, cắt khoảng trắng, đếm
	 * theo ký tự (code point, không cắt đôi cặp surrogate). Dài hơn 6 ký
	 * tự: 5 ký tự đầu + ".." + ký tự cuối ("Nguyen Van A" thành
	 * "Nguye..A"). 2 đến 6 ký tự: ký tự đầu + ".." + ký tự cuối ("Minh"
	 * thành "M..h"). 1 ký tự giữ nguyên. Khoảng trắng ngay trước ".." bị
	 * bỏ ("Minh Le" thành "Minh..e").
	 * @author Nguyen Ngoc Tuong Vy
	 * @param fullName họ tên đầy đủ
	 * @return tên đã che, hoặc null nếu rỗng
	 */
	public static String maskName(String fullName) {
		String name = trimToNull(fullName);
		if (name == null) {
			return null;
		}
		int[] cps = Normalizer.normalize(name, Normalizer.Form.NFC).trim()
				.codePoints().toArray();
		if (cps.length == 1) {
			return new String(cps, 0, 1);
		}
		int head = cps.length > 6 ? 5 : 1;
		String start = new String(cps, 0, head).stripTrailing();
		return start + ".." + new String(cps, cps.length - 1, 1);
	}

	/**
	 * Chuỗi ngẫu nhiên an toàn (SecureRandom), mã hóa Base64 dùng được
	 * trên URL. Dùng cho token quên mật khẩu, link báo giá và mật khẩu
	 * tạo hộ khách.
	 * @author Pham Nhut Gia Huy
	 * @param bytes số byte ngẫu nhiên
	 * @return chuỗi ngẫu nhiên
	 */
	public static String randomToken(int bytes) {
		byte[] b = new byte[bytes];
		RANDOM.nextBytes(b);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
	}

	/**
	 * Băm SHA-256, trả 64 ký tự hex thường (cột CHAR(64)).
	 * @author Pham Nhut Gia Huy
	 * @param s chuỗi cần băm
	 * @return chuỗi hex 64 ký tự
	 */
	public static String sha256(String s) {
		try {
			return HexFormat.of().formatHex(MessageDigest
					.getInstance("SHA-256")
					.digest(s.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			// JDK nào cũng có SHA-256, không thể xảy ra.
			throw new IllegalStateException(e);
		}
	}
}
