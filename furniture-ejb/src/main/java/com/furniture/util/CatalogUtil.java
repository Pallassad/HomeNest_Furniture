//---------------------------- MAIN ----------------------------//
//  Filename		:	CatalogUtil.java
//  Purpose			:	Ham dung chung cho F2, F3, F4: slug khong trung,
//						doc so, kiem tra gia tri
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	04/12/2026
//  Content			:	Bo slugify, isImageUrl, MAX_URL (trung TextUtil)
//  ChangedSign		:	@huy

package com.furniture.util;

import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.util.Set;


/**
 * Hàm dùng chung cho sản phẩm, nhà cung cấp và nhập kho.
 * @author Nguyen Van Dang
 */
public final class CatalogUtil {

	/** Giới hạn tiền: DECIMAL(18,0). */
	public static final BigDecimal MAX_MONEY = new BigDecimal("1e15");

	/**
	 * Lớp tiện ích, không cho tạo đối tượng.
	 * @author Nguyen Van Dang
	 */
	private CatalogUtil() {
	}

	/**
	 * Slug chưa bị bản ghi khác của cùng entity dùng; trùng thì thêm
	 * hậu tố -2, -3...
	 * @author Nguyen Van Dang
	 * @param em EntityManager của service gọi
	 * @param entity tên entity có thuộc tính slug (VD "Product")
	 * @param text chuỗi gốc để tạo slug
	 * @param maxLength độ dài cột slug
	 * @param excludeId mã bản ghi đang sửa (0 khi thêm mới)
	 * @return slug duy nhất
	 */
	public static String uniqueSlug(EntityManager em, String entity,
			String text, int maxLength, Long excludeId) {
		String base = TextUtil.slugify(text, maxLength - 4);
		String slug;
		String jpql = "SELECT COUNT(x) FROM " + entity
				+ " x WHERE x.slug = :slug AND x.id <> :id";
		int n = 2;

		if (base.isEmpty()) {
			base = "item";
		}
		slug = base;
		while (em.createQuery(jpql, Long.class).setParameter("slug", slug)
				.setParameter("id", excludeId).getSingleResult() > 0) {
			slug = base + "-" + n++;
		}
		return slug;
	}

	/**
	 * Đọc số tiền VND (bỏ dấu chấm, phẩy, khoảng trắng ngăn cách).
	 * @author Nguyen Van Dang
	 * @param s chuỗi người dùng nhập
	 * @return số tiền, hoặc null nếu trống / sai định dạng
	 */
	public static BigDecimal parseMoney(String s) {
		if (TextUtil.isBlank(s)) {
			return null;
		}
		String digits = s.replaceAll("[\\s.,]", "");
		if (!digits.matches("\\d{1,16}")) {
			return null;
		}
		return new BigDecimal(digits);
	}

	/**
	 * Đọc số nguyên, sai định dạng trả null.
	 * @author Nguyen Van Dang
	 * @param s chuỗi người dùng nhập
	 * @return số nguyên, hoặc null
	 */
	public static Integer parseInt(String s) {
		if (TextUtil.isBlank(s) || !s.trim().matches("-?\\d{1,9}")) {
			return null;
		}
		return Integer.valueOf(s.trim());
	}

	/**
	 * Giá trị nằm trong tập cho phép. Kiểm tra null trước vì Set.of
	 * ném NullPointerException khi gọi contains(null).
	 * @author Nguyen Van Dang
	 * @param allowed tập giá trị hợp lệ
	 * @param value giá trị cần kiểm tra (có thể null)
	 * @return true nếu hợp lệ
	 */
	public static boolean isOneOf(Set<String> allowed, String value) {
		return value != null && allowed.contains(value);
	}

	/**
	 * Chuỗi vượt quá độ dài cột.
	 * @author Nguyen Van Dang
	 * @param s chuỗi đã cắt khoảng trắng (có thể null)
	 * @param max độ dài tối đa
	 * @return true nếu quá dài
	 */
	public static boolean tooLong(String s, int max) {
		return s != null && s.length() > max;
	}
}
