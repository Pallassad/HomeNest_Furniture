//---------------------------- MAIN ----------------------------//
//  Filename		:	ShopUtil.java
//  Purpose			:	Ham dung chung cho ma giam gia, don hang, cho thue
//						(F5, F6, F7): tim khach, sinh ma, dem trang thai
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.util;

import com.furniture.entity.User;

import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


/**
 * Hàm dùng chung của nhóm 3 (mã giảm giá, đơn hàng, cho thuê).
 * @author Nguyen Si Minh Nhat
 */
public final class ShopUtil {

	private static final DateTimeFormatter DAY =
			DateTimeFormatter.ofPattern("yyyyMMdd");

	/**
	 * Không tạo đối tượng.
	 * @author Nguyen Si Minh Nhat
	 */
	private ShopUtil() {
	}

	/**
	 * Tìm người dùng theo tên đăng nhập hoặc email (không phân biệt
	 * hoa thường).
	 * @author Nguyen Si Minh Nhat
	 * @param em EntityManager
	 * @param login tên đăng nhập hoặc email
	 * @return người dùng, hoặc null
	 */
	public static User findUser(EntityManager em, String login) {
		String key = TextUtil.trimToNull(login);
		List<User> list;

		if (key == null) {
			return null;
		}
		list = em.createQuery("SELECT u FROM User u WHERE"
				+ " LOWER(u.username) = :k OR LOWER(u.email) = :k",
				User.class)
				.setParameter("k", key.toLowerCase(Locale.ROOT))
				.setMaxResults(1).getResultList();
		return list.isEmpty() ? null : list.get(0);
	}

	/**
	 * Mã chứng từ tiếp theo trong ngày, dạng PREFIX20261208-0001.
	 * @author Nguyen Si Minh Nhat
	 * @param em EntityManager
	 * @param entity tên entity có cột code (VD "Rental")
	 * @param prefix tiền tố 2 chữ (VD "RT")
	 * @return mã mới
	 */
	public static String nextCode(EntityManager em, String entity,
			String prefix) {
		String head = prefix + LocalDate.now().format(DAY) + "-";
		String last = em.createQuery("SELECT MAX(x.code) FROM " + entity
				+ " x WHERE x.code LIKE :p", String.class)
				.setParameter("p", head + "%").getSingleResult();
		int next = last == null ? 1
				: Integer.parseInt(last.substring(head.length())) + 1;

		return head + String.format("%04d", next);
	}

	/**
	 * Đếm bản ghi theo cột status, kèm khóa "ALL" là tổng.
	 * @author Nguyen Si Minh Nhat
	 * @param em EntityManager
	 * @param entity tên entity có cột status
	 * @return status -> số bản ghi
	 */
	public static Map<String, Long> countByStatus(EntityManager em,
			String entity) {
		Map<String, Long> out = new HashMap<>();
		long all = 0;

		for (Object[] row : em.createQuery("SELECT x.status, COUNT(x) FROM "
				+ entity + " x GROUP BY x.status", Object[].class)
				.getResultList()) {
			out.put((String) row[0], (Long) row[1]);
			all += (Long) row[1];
		}
		out.put("ALL", all);
		return out;
	}
}
