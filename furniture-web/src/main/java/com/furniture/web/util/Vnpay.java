//---------------------------- MAIN ----------------------------//
//  Filename		:	Vnpay.java
//  Purpose			:	Tao link thanh toan VNPAY sandbox va kiem chu ky
//						ket qua tra ve (F6)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.util;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;


/**
 * VNPAY sandbox (API 2.1.0). Mã merchant và khóa bí mật KHÔNG nằm trong
 * code (HomeNest_Spec.md mục 10): đặt bằng JVM option của GlassFish
 *  -Dhomenest.vnpay.tmnCode=...   -Dhomenest.vnpay.hashSecret=...
 *  -Dhomenest.vnpay.payUrl=...    (không bắt buộc, mặc định sandbox)
 * Chưa đặt thì isConfigured() = false và trang thanh toán ẩn VNPAY.
 * @author Nguyen Si Minh Nhat
 */
public final class Vnpay {

	private static final String DEFAULT_URL =
			"https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
	private static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");
	private static final DateTimeFormatter TIME =
			DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
	private static final int EXPIRE_MINUTES = 15;

	/**
	 * Không tạo đối tượng.
	 * @author Nguyen Si Minh Nhat
	 */
	private Vnpay() {
	}

	/**
	 * Đã cấu hình mã merchant và khóa bí mật chưa.
	 * @author Nguyen Si Minh Nhat
	 * @return true nếu dùng được VNPAY
	 */
	public static boolean isConfigured() {
		return config("tmnCode") != null && config("hashSecret") != null;
	}

	/**
	 * Link chuyển khách sang trang thanh toán VNPAY.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại (lấy IP, địa chỉ trả về)
	 * @param txnRef mã giao dịch (duy nhất)
	 * @param amount số tiền (đồng)
	 * @param orderInfo nội dung thanh toán
	 * @return link đầy đủ kèm chữ ký
	 */
	public static String payUrl(HttpServletRequest req, String txnRef,
			BigDecimal amount, String orderInfo) {
		Map<String, String> p = new TreeMap<>();
		ZonedDateTime now = ZonedDateTime.now(VN);
		String url = config("payUrl");
		String query;

		p.put("vnp_Version", "2.1.0");
		p.put("vnp_Command", "pay");
		p.put("vnp_TmnCode", config("tmnCode"));
		p.put("vnp_Amount", amount.multiply(BigDecimal.valueOf(100))
				.toBigInteger().toString());
		p.put("vnp_CurrCode", "VND");
		p.put("vnp_TxnRef", txnRef);
		p.put("vnp_OrderInfo", orderInfo);
		p.put("vnp_OrderType", "other");
		p.put("vnp_Locale", "vn");
		p.put("vnp_ReturnUrl", req.getScheme() + "://" + req.getServerName()
				+ ":" + req.getServerPort() + req.getContextPath()
				+ "/checkout/vnpay-return");
		p.put("vnp_IpAddr", req.getRemoteAddr());
		p.put("vnp_CreateDate", now.format(TIME));
		p.put("vnp_ExpireDate", now.plusMinutes(EXPIRE_MINUTES).format(TIME));
		query = join(p);
		return (url == null ? DEFAULT_URL : url) + "?" + query
				+ "&vnp_SecureHash=" + sign(query);
	}

	/**
	 * Kiểm chữ ký các tham số VNPAY gửi về (trang trả về hoặc IPN).
	 * @author Nguyen Si Minh Nhat
	 * @param params toàn bộ tham số vnp_*
	 * @return true nếu chữ ký đúng
	 */
	public static boolean verify(Map<String, String> params) {
		Map<String, String> p = new TreeMap<>(params);
		String hash = p.remove("vnp_SecureHash");

		p.remove("vnp_SecureHashType");
		return hash != null && isConfigured() && MessageDigest.isEqual(
				sign(join(p)).getBytes(StandardCharsets.US_ASCII),
				hash.toLowerCase().getBytes(StandardCharsets.US_ASCII));
	}

	/**
	 * Các tham số vnp_* của request.
	 * @author Nguyen Si Minh Nhat
	 * @param req request VNPAY gửi về
	 * @return tên -> giá trị (bỏ ô trống)
	 */
	public static Map<String, String> params(HttpServletRequest req) {
		Map<String, String> p = new TreeMap<>();

		req.getParameterMap().forEach((k, v) -> {
			if (k.startsWith("vnp_") && v.length > 0 && !v[0].isEmpty()) {
				p.put(k, v[0]);
			}
		});
		return p;
	}

	/**
	 * VNPAY báo giao dịch thành công (mã phản hồi và trạng thái đều 00).
	 * @author Nguyen Si Minh Nhat
	 * @param p tham số vnp_*
	 * @return true nếu thành công
	 */
	public static boolean isSuccess(Map<String, String> p) {
		return "00".equals(p.get("vnp_ResponseCode"))
				&& "00".equals(p.get("vnp_TransactionStatus"));
	}

	/**
	 * Số tiền VNPAY báo, đổi về đồng (vnp_Amount = số tiền x 100).
	 * @author Nguyen Si Minh Nhat
	 * @param p tham số vnp_*
	 * @return số tiền, -1 nếu thiếu / sai dạng
	 */
	public static long amount(Map<String, String> p) {
		try {
			return Long.parseLong(p.get("vnp_Amount")) / 100;
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Ghép tham số đã sắp xếp: key=value&... (giá trị mã hóa URL).
	 * @author Nguyen Si Minh Nhat
	 * @param p tham số đã sắp theo tên
	 * @return chuỗi query, cũng là dữ liệu để ký
	 */
	private static String join(Map<String, String> p) {
		StringJoiner sj = new StringJoiner("&");

		p.forEach((k, v) -> {
			if (v != null && !v.isEmpty()) {
				sj.add(enc(k) + "=" + enc(v));
			}
		});
		return sj.toString();
	}

	/**
	 * HMAC-SHA512 bằng khóa bí mật, dạng hex chữ thường.
	 * @author Nguyen Si Minh Nhat
	 * @param data dữ liệu cần ký
	 * @return chữ ký
	 */
	private static String sign(String data) {
		try {
			Mac mac = Mac.getInstance("HmacSHA512");
			mac.init(new SecretKeySpec(config("hashSecret")
					.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
			return HexFormat.of().formatHex(
					mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException(e);
		}
	}

	/**
	 * Mã hóa URL theo kiểu VNPAY (US-ASCII, khoảng trắng thành +).
	 * @author Nguyen Si Minh Nhat
	 * @param s chuỗi gốc
	 * @return chuỗi đã mã hóa
	 */
	private static String enc(String s) {
		return URLEncoder.encode(s, StandardCharsets.US_ASCII);
	}

	/**
	 * Đọc cấu hình homenest.vnpay.* (JVM option), ô trống = null.
	 * @author Nguyen Si Minh Nhat
	 * @param key tmnCode | hashSecret | payUrl
	 * @return giá trị, hoặc null
	 */
	private static String config(String key) {
		String v = System.getProperty("homenest.vnpay." + key);

		return v == null || v.isBlank() ? null : v.trim();
	}
}
