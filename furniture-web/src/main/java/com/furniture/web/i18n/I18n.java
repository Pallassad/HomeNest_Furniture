//---------------------------- MAIN ----------------------------//
//  Filename		:	I18n.java
//  Purpose			:	Tien ich lay chu theo khoa (da ngon ngu VI |
//						EN)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.i18n;

import com.furniture.exception.BusinessException;

import jakarta.servlet.http.HttpServletRequest;

import java.text.MessageFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;


/**
 * Đa ngôn ngữ (VI / EN).
 *
 * Chữ hiển thị nằm trong
 * furniture-web/src/main/resources/i18n/messages_vi.properties
 * và messages_en.properties (cùng khóa, khác nội dung).
 *  - Trong JSP:    <fmt:message key="common.users"/>
 *  - Trong Servlet: I18n.t(req, "flash.user.created", username)
 *
 * Ngôn ngữ đang dùng do LocaleFilter đặt vào request (attribute "lang") cho mỗi
 * request.
 * @author Nhom 6
 */
public final class I18n {

	/**
	 * Tên bundle (đường dẫn trong classpath, không có _vi/_en và .properties).
	 */
	public static final String BUNDLE = "i18n.messages";
	/** Tên attribute trong request và tên cookie lưu ngôn ngữ. */
	public static final String LANG = "lang";
	public static final String DEFAULT_LANG = "vi";
	public static final List<String> SUPPORTED = List.of("vi", "en");

	/**
	 * Attribute mà thư viện JSTL <fmt:...> đọc để biết locale của request
	 * (Config.FMT_LOCALE + ".request").
	 */
	static final String JSTL_LOCALE_ATTR =
			"jakarta.servlet.jsp.jstl.fmt.locale.request";

	/**
	 * Lớp tiện ích, không cho tạo đối tượng.
	 * @author Nhom 6
	 */
	private I18n() {
	}

	/**
	 * "vi"/"en" hợp lệ thì trả lại chính nó, còn lại trả null.
	 * @author Nhom 6
	 * @param lang mã ngôn ngữ (từ cookie hoặc tham số)
	 * @return "vi", "en" hoặc null
	 */
	public static String normalize(String lang) {
		if (lang == null) {
			return null;
		}
		String l = lang.trim().toLowerCase(Locale.ROOT);
		return SUPPORTED.contains(l) ? l : null;
	}

	/**
	 * Gắn ngôn ngữ cho request: JSP đọc ${lang}, thẻ <fmt:message> dùng
	 * locale này.
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @param lang "vi" hoặc "en"
	 */
	static void apply(HttpServletRequest req, String lang) {
		req.setAttribute(LANG, lang);
		req.setAttribute(JSTL_LOCALE_ATTR, Locale.forLanguageTag(lang));
	}

	/**
	 * Ngôn ngữ của request hiện tại (do LocaleFilter gán).
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @return "vi" hoặc "en"
	 */
	public static String lang(HttpServletRequest req) {
		Object l = req.getAttribute(LANG);
		return l == null ? DEFAULT_LANG : l.toString();
	}

	/**
	 * Locale tương ứng với ngôn ngữ của request.
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @return Locale vi hoặc en
	 */
	public static Locale locale(HttpServletRequest req) {
		return Locale.forLanguageTag(lang(req));
	}

	/**
	 * Lấy chữ theo khóa, có thể kèm tham số {0}, {1}...
	 * Không tìm thấy khóa thì trả lại nguyên chuỗi truyền vào
	 * (nên code cũ còn truyền thẳng câu tiếng Việt vẫn hiển thị được).
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @param key khóa trong messages_xx.properties
	 * @param args tham số chèn vào {0}, {1}...
	 * @return chữ đã dịch
	 */
	public static String t(HttpServletRequest req, String key, Object... args) {
		if (key == null) {
			return "";
		}
		Locale locale = locale(req);
		String pattern;
		try {
			pattern = bundle(locale).getString(key);
		} catch (MissingResourceException e) {
			pattern = key;
		}
		// Chỉ dùng MessageFormat khi có tham số (MessageFormat coi dấu ' là ký
		// tự đặc biệt)
		return args.length == 0 ? pattern : new MessageFormat(pattern, locale)
				.format(args);
	}

	/**
	 * Thông báo chung của BusinessException (EJB ném ra KHÓA, ở đây dịch
	 * ra chữ).
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @param e lỗi nghiệp vụ
	 * @return câu thông báo đã dịch
	 */
	public static String message(HttpServletRequest req, BusinessException e) {
		return t(req, e.getMessage(), e.getArgs());
	}

	/**
	 * Lỗi theo từng ô nhập: tên ô -> chữ đã dịch (dùng cho
	 * ${errors.email} trong JSP).
	 * @author Nhom 6
	 * @param req request hiện tại
	 * @param e lỗi nghiệp vụ
	 * @return tên ô -> câu lỗi đã dịch
	 */
	public static Map<String, String> fieldErrors(HttpServletRequest req,
			BusinessException e) {
		Map<String, String> out = new LinkedHashMap<>();
		e.getFieldErrors().forEach((field, key) -> out.put(field, t(req, key)));
		return out;
	}

	/**
	 * Gắn cả lỗi theo ô (${errors}) lẫn lỗi chung (${error}) vào request
	 * để form hiện lại.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param e lỗi nghiệp vụ
	 */
	public static void showErrors(HttpServletRequest req,
			BusinessException e) {
		req.setAttribute("errors", fieldErrors(req, e));
		req.setAttribute("error", message(req, e));
	}

	/**
	 * Nạp file messages_xx.properties theo locale (không rơi về locale
	 * của máy chủ).
	 * @author Nhom 6
	 * @param locale ngôn ngữ cần nạp
	 * @return bộ chữ của ngôn ngữ đó
	 */
	private static ResourceBundle bundle(Locale locale) {
		// NoFallbackControl: không rơi về locale mặc định của máy chủ (VD máy
		// cài tiếng Anh)
		ClassLoader loader = Thread.currentThread().getContextClassLoader();
		ResourceBundle.Control control = ResourceBundle.Control
				.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);
		return ResourceBundle.getBundle(BUNDLE, locale, loader, control);
	}
}
