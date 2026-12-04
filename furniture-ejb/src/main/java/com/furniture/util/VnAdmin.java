//---------------------------- MAIN ----------------------------//
//  Filename		:	VnAdmin.java
//  Purpose			:	Danh muc don vi hanh chinh 2 cap (34 tinh,
//						3.321 phuong/xa) doc tu vn-admin.txt
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;


/**
 * Danh mục đơn vị hành chính Việt Nam 2 cấp (tỉnh/thành -> phường/xã/
 * đặc khu) theo Nghị quyết 202/2025/QH15, đọc 1 lần từ file
 * vn-admin.txt trong classpath của module EJB.
 *
 * Server dùng lớp này để kiểm tra địa chỉ; trình duyệt nhận cùng dữ
 * liệu qua GET /data/vn-admin.json (toJson) nên 2 bên luôn khớp nhau.
 *
 * Ví dụ:
 *     VnAdmin.provinces();                      // 34 tỉnh, xếp ABC
 *     VnAdmin.wards("Thành phố Hồ Chí Minh");   // 168 phường/xã
 *     VnAdmin.isWard("Thành phố Hà Nội", "Phường Hoàn Kiếm"); // true
 *
 * Danh sách trả về là bất biến (không sửa được), dùng chung an toàn
 * giữa nhiều luồng.
 * @author Nhom 6
 */
public final class VnAdmin {

	private static final String RESOURCE = "/vn-admin.txt";
	private static final String[] PREFIXES = {
		"Thành phố ", "Tỉnh ", "Phường ", "Xã ", "Đặc khu "
	};
	/** Bảng chữ cái tiếng Việt theo thứ tự từ điển (kèm f j w z). */
	private static final String ALPHABET =
			"aăâbcdđeêfghijklmnoôơpqrstuưvwxyz";
	/** Dấu thanh theo thứ tự từ điển: huyền, hỏi, ngã, sắc, nặng. */
	private static final String TONES = "\u0300\u0309\u0303\u0301\u0323";
	private static final char BREVE = '\u0306';
	private static final char CIRCUMFLEX = '\u0302';
	private static final char HORN = '\u031b';
	private static final char WORD_SEP = '\u0000';
	private static final char TONE_SEP = '\u0001';

	/**
	 * Lớp tiện ích, không cho tạo đối tượng.
	 * @author Nhom 6
	 */
	private VnAdmin() {
	}

	/**
	 * Danh sách 34 tỉnh/thành, xếp theo ABC tiếng Việt (bỏ qua chữ
	 * "Thành phố" ở đầu khi so sánh).
	 * @author Nhom 6
	 * @return danh sách tên tỉnh (bất biến)
	 */
	public static List<String> provinces() {
		return Data.PROVINCES;
	}

	/**
	 * Danh sách phường/xã/đặc khu của 1 tỉnh, xếp ABC tiếng Việt.
	 * @author Nhom 6
	 * @param province tên tỉnh đúng như trong provinces()
	 * @return danh sách phường (bất biến), rỗng nếu tỉnh không có
	 */
	public static List<String> wards(String province) {
		List<String> list = province == null ? null
				: Data.WARDS.get(province);
		return list == null ? Collections.emptyList() : list;
	}

	/**
	 * Kiểm tra tên tỉnh có nằm trong 34 tỉnh không.
	 * @author Nhom 6
	 * @param province tên tỉnh
	 * @return true nếu hợp lệ
	 */
	public static boolean isProvince(String province) {
		return province != null && Data.WARDS.containsKey(province);
	}

	/**
	 * Kiểm tra phường có thuộc đúng tỉnh đó không.
	 * @author Nhom 6
	 * @param province tên tỉnh
	 * @param ward tên phường/xã/đặc khu
	 * @return true nếu phường thuộc tỉnh
	 */
	public static boolean isWard(String province, String ward) {
		return province != null && ward != null
				&& Data.WARD_KEYS.contains(province + "|" + ward);
	}

	/**
	 * Toàn bộ dữ liệu dạng JSON cho trình duyệt:
	 * {"provinces":[{"name":"...","wards":["...",...]},...]}.
	 * Chuỗi được tạo 1 lần rồi dùng lại.
	 * @author Nhom 6
	 * @return chuỗi JSON (UTF-8)
	 */
	public static String toJson() {
		return Data.JSON;
	}

	/**
	 * Khóa so sánh: bỏ tiền tố "Phường", "Xã", "Thành phố"... để
	 * "Phường Ba Đình" và "Xã Ba Vì" đứng cạnh nhau theo chữ B.
	 * @author Nhom 6
	 * @param name tên đầy đủ
	 * @return tên đã bỏ tiền tố
	 */
	private static String sortKey(String name) {
		for (String p : PREFIXES) {
			if (name.startsWith(p)) {
				return name.substring(p.length());
			}
		}
		return name;
	}

	/**
	 * Khóa xếp ABC tiếng Việt, so từng từ một:
	 *  - chữ cái theo thứ tự a ă â b c d đ e ê ... o ô ơ ... u ư ...
	 *  - cùng chữ thì so dấu thanh: ngang, huyền, hỏi, ngã, sắc, nặng.
	 * Nhờ so từng từ nên "Ba Đình" đứng trước "Bạch Mai" ("Ba" ngắn
	 * hơn "Bạch"). Collator có sẵn của JDK không làm đúng việc này.
	 * @author Nhom 6
	 * @param name tên cần xếp
	 * @return chuỗi khóa, so sánh bằng String.compareTo
	 */
	static String viKey(String name) {
		String s = Normalizer.normalize(name.toLowerCase(Locale.ROOT),
				Normalizer.Form.NFD);
		StringBuilder out = new StringBuilder(s.length() + 8);
		StringBuilder word = new StringBuilder();
		int tone = 0;
		for (int i = 0; i <= s.length(); i++) {
			char c = i < s.length() ? s.charAt(i) : ' ';
			if (c == ' ') {
				if (word.length() > 0) {
					if (out.length() > 0) {
						out.append(WORD_SEP);
					}
					out.append(word).append(TONE_SEP)
							.append((char) ('0' + tone));
				}
				word.setLength(0);
				tone = 0;
				continue;
			}
			int t = TONES.indexOf(c);
			if (t >= 0) {
				tone = t + 1;
				continue;
			}
			int last = word.length() - 1;
			char prev = last >= 0 ? word.charAt(last) : 0;
			if (c == BREVE || c == CIRCUMFLEX || c == HORN) {
				char merged = mark(prev, c);
				if (merged != 0) {
					word.setCharAt(last, merged);
				}
				continue;
			}
			word.append(ALPHABET.indexOf(c) >= 0 ? rank(c) : c);
		}
		return out.toString();
	}

	/**
	 * Ghép dấu mũ/dấu trăng/dấu móc vào chữ đứng trước (a + ˘ = ă).
	 * @author Nhom 6
	 * @param prev chữ đứng trước (đã đổi sang hạng)
	 * @param mark dấu cần ghép
	 * @return hạng của chữ mới, hoặc 0 nếu không ghép được
	 */
	private static char mark(char prev, char mark) {
		String pair = "";
		if (mark == BREVE) {
			pair = "aă";
		} else if (mark == CIRCUMFLEX) {
			pair = "aâeêoô";
		} else if (mark == HORN) {
			pair = "oơuư";
		}
		for (int i = 0; i + 1 < pair.length(); i += 2) {
			if (prev == rank(pair.charAt(i))) {
				return rank(pair.charAt(i + 1));
			}
		}
		return 0;
	}

	/**
	 * Đổi chữ cái sang ký tự mã hóa thứ hạng (lớn hơn mọi chữ số và
	 * dấu câu ASCII nên số/dấu câu luôn đứng trước chữ).
	 * @author Nhom 6
	 * @param c chữ cái thường có trong ALPHABET
	 * @return ký tự thứ hạng
	 */
	private static char rank(char c) {
		return (char) (0x100 + ALPHABET.indexOf(c));
	}

	/**
	 * Thoát ký tự đặc biệt của JSON (dấu ", dấu \ và ký tự điều khiển).
	 * @author Nhom 6
	 * @param s chuỗi gốc
	 * @return chuỗi JSON có cặp dấu nháy kép bao ngoài
	 */
	private static String quote(String s) {
		StringBuilder sb = new StringBuilder(s.length() + 2).append('"');
		for (char c : s.toCharArray()) {
			if (c == '"' || c == '\\') {
				sb.append('\\').append(c);
			} else if (c < 0x20) {
				sb.append(String.format("\\u%04x", (int) c));
			} else {
				sb.append(c);
			}
		}
		return sb.append('"').toString();
	}

	/**
	 * Nạp dữ liệu lười (lazy holder): chỉ đọc file khi có người dùng
	 * VnAdmin lần đầu, JVM bảo đảm chỉ nạp 1 lần dù nhiều luồng.
	 * @author Nhom 6
	 */
	private static final class Data {

		static final List<String> PROVINCES;
		static final Map<String, List<String>> WARDS;
		static final Set<String> WARD_KEYS;
		static final String JSON;

		static {
			Map<String, String> codeToName = new LinkedHashMap<>();
			Map<String, List<String>> raw = new LinkedHashMap<>();
			read(codeToName, raw);

			Comparator<String> byName = Comparator
					.comparing((String n) -> viKey(sortKey(n)))
					.thenComparing(Comparator.naturalOrder());

			List<String> provinces = new ArrayList<>(codeToName.values());
			provinces.sort(byName);

			Map<String, List<String>> wards = new LinkedHashMap<>();
			Set<String> keys = new HashSet<>();
			StringBuilder json = new StringBuilder("{\"provinces\":[");
			for (int i = 0; i < provinces.size(); i++) {
				String province = provinces.get(i);
				List<String> list = new ArrayList<>(raw.get(province));
				list.sort(byName);
				wards.put(province, Collections.unmodifiableList(list));
				if (i > 0) {
					json.append(',');
				}
				json.append("{\"name\":").append(quote(province))
						.append(",\"wards\":[");
				for (int j = 0; j < list.size(); j++) {
					keys.add(province + "|" + list.get(j));
					if (j > 0) {
						json.append(',');
					}
					json.append(quote(list.get(j)));
				}
				json.append("]}");
			}
			json.append("]}");

			PROVINCES = Collections.unmodifiableList(provinces);
			WARDS = Collections.unmodifiableMap(wards);
			WARD_KEYS = Collections.unmodifiableSet(keys);
			JSON = json.toString();
		}

		/**
		 * Không cho tạo đối tượng.
		 * @author Nhom 6
		 */
		private Data() {
		}

		/**
		 * Đọc vn-admin.txt. Dòng "P|mã|tên tỉnh", "W|mã tỉnh|tên phường",
		 * dòng bắt đầu bằng # là ghi chú.
		 * @author Nhom 6
		 * @param codeToName nơi nhận mã tỉnh -> tên tỉnh
		 * @param raw nơi nhận tên tỉnh -> danh sách phường (chưa xếp)
		 */
		private static void read(Map<String, String> codeToName,
				Map<String, List<String>> raw) {
			InputStream in = VnAdmin.class.getResourceAsStream(RESOURCE);
			if (in == null) {
				throw new IllegalStateException("Khong tim thay " + RESOURCE);
			}
			try (BufferedReader br = new BufferedReader(
					new InputStreamReader(in, StandardCharsets.UTF_8))) {
				String line;
				while ((line = br.readLine()) != null) {
					String[] p = line.trim().split("\\|", 3);
					if (p.length < 3 || line.startsWith("#")) {
						continue;
					}
					if ("P".equals(p[0])) {
						codeToName.put(p[1], p[2]);
						raw.put(p[2], new ArrayList<>());
					} else if ("W".equals(p[0])) {
						String province = codeToName.get(p[1]);
						if (province != null) {
							raw.get(province).add(p[2]);
						}
					}
				}
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
	}
}
