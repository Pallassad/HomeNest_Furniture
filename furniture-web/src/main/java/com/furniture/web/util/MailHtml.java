//---------------------------- MAIN ----------------------------//
//  Filename		:	MailHtml.java
//  Purpose			:	Ghep noi dung email HTML an toan (thoat ky tu
//						HTML, khung email chung cua HomeNest)
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.util;


/**
 * Ghép email HTML. Mọi chữ lấy từ người dùng (họ tên, địa chỉ, ghi
 * chú...) phải đi qua escape() trước khi ghép để không chèn được thẻ
 * HTML vào email.
 * @author Pham Nhut Gia Huy
 */
public final class MailHtml {

	private static final String OPEN = "<div style=\"font-family:Arial,"
			+ "sans-serif;font-size:15px;line-height:1.5;color:#141414;"
			+ "max-width:520px\">";
	private static final String CLOSE = "</div>";

	/**
	 * Không tạo đối tượng.
	 * @author Pham Nhut Gia Huy
	 */
	private MailHtml() {
	}

	/**
	 * Bọc nội dung vào khung email chung.
	 * @author Pham Nhut Gia Huy
	 * @param body nội dung HTML đã thoát ký tự
	 * @return email HTML hoàn chỉnh
	 */
	public static String wrap(String body) {
		return OPEN + body + CLOSE;
	}

	/**
	 * Một đoạn văn &lt;p&gt; đã thoát ký tự.
	 * @author Pham Nhut Gia Huy
	 * @param text chữ thường
	 * @return đoạn HTML
	 */
	public static String p(String text) {
		return "<p>" + escape(text) + "</p>";
	}

	/**
	 * Một dòng "Nhãn: giá trị" trong bảng thông tin.
	 * @author Pham Nhut Gia Huy
	 * @param label nhãn
	 * @param value giá trị
	 * @return dòng &lt;tr&gt;
	 */
	public static String row(String label, String value) {
		return "<tr><td style=\"padding:4px 16px 4px 0;color:#6f6f6f;"
				+ "vertical-align:top\">" + escape(label) + "</td>"
				+ "<td style=\"padding:4px 0\"><b>" + escape(value)
				+ "</b></td></tr>";
	}

	/**
	 * Thoát ký tự đặc biệt HTML (&lt; &gt; &amp; &quot; &#39;).
	 * @author Pham Nhut Gia Huy
	 * @param s chuỗi gốc
	 * @return chuỗi an toàn để chèn vào HTML
	 */
	public static String escape(String s) {
		if (s == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder(s.length() + 16);
		for (char c : s.toCharArray()) {
			switch (c) {
				case '<':
					sb.append("&lt;");
					break;
				case '>':
					sb.append("&gt;");
					break;
				case '&':
					sb.append("&amp;");
					break;
				case '"':
					sb.append("&quot;");
					break;
				case '\'':
					sb.append("&#39;");
					break;
				default:
					sb.append(c);
					break;
			}
		}
		return sb.toString();
	}
}
