//---------------------------- MAIN ----------------------------//
//  Filename		:	BannerService.java
//  Purpose			:	Nghiep vu banner trang chu (F10, chi ADMIN)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.BannerForm;
import com.furniture.entity.Banner;
import com.furniture.exception.BusinessException;
import com.furniture.util.TextUtil;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Nghiệp vụ banner trang chủ (Nhóm 4, F10, chỉ ADMIN).
 *
 * Quy tắc:
 *  - Bắt buộc có tiêu đề và ảnh; link bấm vào để trống, https://...
 *    hoặc đường dẫn nội bộ "/...".
 *  - Thứ tự hiển thị từ 0 đến 9999 (CHECK ck_banners_order: >= 0).
 *  - Thời điểm kết thúc để trống (chạy mãi) hoặc sau thời điểm bắt
 *    đầu (CHECK ck_banners_time).
 * @author Nguyen Ngoc Tuong Vy
 */
@Stateless
public class BannerService implements BannerServiceLocal {

	private static final int MAX_TITLE = 200;
	private static final int MAX_ORDER = 9999;

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	// ===================== ĐỌC =====================

	/**
	 * Banner đang chạy.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return danh sách banner
	 */
	@Override
	public List<Banner> listLive() {
		return em.createNamedQuery("Banner.findLive", Banner.class)
				.setParameter("now", LocalDateTime.now())
				.getResultList();
	}

	/**
	 * Mọi banner.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return danh sách banner
	 */
	@Override
	public List<Banner> listAll() {
		return em.createNamedQuery("Banner.findAllOrdered", Banner.class)
				.getResultList();
	}

	/**
	 * Tìm banner theo mã.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã banner
	 * @return banner, hoặc null
	 */
	@Override
	public Banner findById(Long id) {
		return id == null ? null : em.find(Banner.class, id);
	}

	// ===================== GHI =====================

	/**
	 * Thêm banner.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param form dữ liệu form
	 * @return banner vừa thêm
	 */
	@Override
	public Banner create(BannerForm form) {
		Banner b = new Banner();
		apply(b, form);
		em.persist(b);
		em.flush();
		return b;
	}

	/**
	 * Sửa banner.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã banner
	 * @param form dữ liệu form
	 * @return banner sau khi sửa
	 */
	@Override
	public Banner update(Long id, BannerForm form) {
		Banner b = require(id);
		apply(b, form);
		em.flush();
		return b;
	}

	/**
	 * Bật / tắt banner.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã banner
	 * @return banner sau khi đổi
	 */
	@Override
	public Banner toggle(Long id) {
		Banner b = require(id);
		b.setActive(!Boolean.TRUE.equals(b.getActive()));
		return b;
	}

	/**
	 * Xóa banner.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã banner
	 * @return link ảnh của banner vừa xóa
	 */
	@Override
	public String delete(Long id) {
		Banner b = require(id);
		String image = b.getImageUrl();
		em.remove(b);
		return image;
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Kiểm tra form rồi chép vào entity. Lỗi ô nào báo ô đó.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param b banner cần ghi
	 * @param form dữ liệu form
	 */
	private static void apply(Banner b, BannerForm form) {
		if (form == null) {
			throw new BusinessException("error.validation");
		}
		form.normalize();
		Map<String, String> errors = new LinkedHashMap<>();

		if (form.getTitle() == null) {
			errors.put("title", "error.banner.titleRequired");
		} else if (form.getTitle().length() > MAX_TITLE) {
			errors.put("title", "error.banner.titleTooLong");
		}
		if (form.getImageUrl() == null) {
			errors.put("imageUrl", "error.banner.imageRequired");
		} else if (!TextUtil.isSafeUrl(form.getImageUrl(), true)) {
			errors.put("imageUrl", "error.banner.imageUrl");
		}
		if (!TextUtil.isSafeUrl(form.getLinkUrl(), true)) {
			errors.put("linkUrl", "error.banner.linkUrl");
		}
		Integer order = parseOrder(form.getSortOrder());
		if (order == null) {
			errors.put("sortOrder", "error.banner.sortOrder");
		}
		LocalDateTime start = parseTime(form.getStartAt());
		if (start == null) {
			errors.put("startAt", "error.banner.startAt");
		}
		LocalDateTime end = parseTime(form.getEndAt());
		if (form.getEndAt() != null && end == null) {
			errors.put("endAt", "error.banner.endAt");
		} else if (end != null && start != null && !end.isAfter(start)) {
			errors.put("endAt", "error.banner.endBeforeStart");
		}

		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		b.setTitle(form.getTitle());
		b.setImageUrl(form.getImageUrl());
		b.setLinkUrl(form.getLinkUrl());
		b.setSortOrder(order);
		b.setStartAt(start);
		b.setEndAt(end);
		b.setActive(form.isActive());
	}

	/**
	 * Đọc thứ tự hiển thị (để trống = 0).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param s chuỗi người dùng gõ
	 * @return số từ 0 đến 9999, hoặc null nếu sai
	 */
	private static Integer parseOrder(String s) {
		if (s == null) {
			return 0;
		}
		try {
			int n = Integer.parseInt(s);
			return n >= 0 && n <= MAX_ORDER ? n : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * Đọc thời điểm dạng "yyyy-MM-ddTHH:mm" (ô datetime-local).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param s chuỗi thời điểm
	 * @return thời điểm, hoặc null nếu trống / sai
	 */
	private static LocalDateTime parseTime(String s) {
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
	 * Lấy banner, không có thì báo lỗi.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã banner
	 * @return banner
	 */
	private Banner require(Long id) {
		Banner b = findById(id);
		if (b == null) {
			throw new BusinessException("error.banner.notFound");
		}
		return b;
	}
}
