//---------------------------- MAIN ----------------------------//
//  Filename		:	HtmlUtil.java
//  Purpose			:	Loc HTML bai viet chong XSS (F10)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;


/**
 * Lọc HTML do nhân viên soạn (nội dung bài viết) trước khi lưu, để
 * khi in thẳng ra trang khách không chạy được script (chống XSS).
 * Chỉ giữ thẻ định dạng thường dùng (đoạn, tiêu đề, danh sách, đậm,
 * nghiêng, link, ảnh, trích dẫn, bảng); bỏ script, style, iframe,
 * thuộc tính on*, link javascript:.
 * @author Nguyen Ngoc Tuong Vy
 */
public final class HtmlUtil {

	/** Gốc giả để jsoup kiểm tra link tương đối như "/uploads/...". */
	private static final String BASE = "http://homenest.local/";
	private static final Safelist SAFE = Safelist.relaxed()
			.addEnforcedAttribute("a", "rel", "nofollow noopener")
			.preserveRelativeLinks(true);

	/**
	 * Lớp tiện ích, không cho tạo đối tượng.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	private HtmlUtil() {
	}

	/**
	 * Lọc HTML theo danh sách thẻ an toàn.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param html HTML gốc, có thể null
	 * @return HTML đã lọc (chuỗi rỗng nếu null)
	 */
	public static String clean(String html) {
		if (html == null) {
			return "";
		}
		Document.OutputSettings out = new Document.OutputSettings()
				.prettyPrint(false);
		return Jsoup.clean(html, BASE, SAFE, out).trim();
	}

	/**
	 * HTML có nội dung thật không (có chữ hoặc có ảnh), để chặn bài chỉ
	 * gồm thẻ rỗng như "&lt;p&gt;&lt;/p&gt;".
	 * @author Nguyen Ngoc Tuong Vy
	 * @param html HTML đã lọc
	 * @return true nếu có chữ hoặc ảnh
	 */
	public static boolean hasContent(String html) {
		if (html == null || html.isBlank()) {
			return false;
		}
		Document doc = Jsoup.parseBodyFragment(html);
		return !doc.text().isBlank() || !doc.select("img[src]").isEmpty();
	}
}
