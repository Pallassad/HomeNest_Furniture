//---------------------------- MAIN ----------------------------//
//  Filename		:	ShowroomService.java
//  Purpose			:	Nghiep vu quan ly showroom (F11, UC29)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	03/12/2026
//  Content			:	Dung TextUtil.isSafeUrl thay ham isUrl rieng
//  ChangedSign		:	@vy

package com.furniture.service;

import com.furniture.dto.ShowroomForm;
import com.furniture.entity.Showroom;
import com.furniture.exception.BusinessException;
import com.furniture.util.TextUtil;
import com.furniture.util.VnAdmin;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;


/**
 * Nghiệp vụ quản lý showroom (Nhóm 1, F11, UC29).
 *
 * Quy tắc:
 *  - Tên showroom không trùng (không phân biệt hoa thường), khớp
 *    UNIQUE uq_showrooms_name.
 *  - Tỉnh/thành phải nằm trong danh mục VnAdmin.provinces().
 *  - Giờ đóng cửa phải sau giờ mở cửa (CHECK ck_showrooms_hours).
 *  - Đã có lịch hẹn thì không xóa hẳn mà chuyển HIDDEN, giữ lịch sử.
 * @author Nhom 6
 */
@Stateless
public class ShowroomService implements ShowroomServiceLocal {

	private static final int MAX_NAME = 150;
	private static final int MAX_ADDRESS = 255;
	/** Di động / cố định 10 số, hoặc tổng đài 1800 / 1900. */
	private static final Pattern PHONE =
			Pattern.compile("^(0\\d{9}|1[89]00\\d{4,6})$");

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	// ===================== ĐỌC =====================

	/**
	 * Showroom đang hoạt động, xếp theo tỉnh rồi tên.
	 * @author Nhom 6
	 * @return danh sách showroom ACTIVE
	 */
	@Override
	public List<Showroom> listActive() {
		return em.createNamedQuery("Showroom.findActive", Showroom.class)
				.getResultList();
	}

	/**
	 * Mọi showroom: đang hoạt động trước, đang ẩn sau.
	 * @author Nhom 6
	 * @return danh sách showroom
	 */
	@Override
	public List<Showroom> listAll() {
		return em.createNamedQuery("Showroom.findAllOrdered", Showroom.class)
				.getResultList();
	}

	/**
	 * Tìm showroom theo mã.
	 * @author Nhom 6
	 * @param id mã showroom
	 * @return showroom, hoặc null
	 */
	@Override
	public Showroom findById(Long id) {
		return id == null ? null : em.find(Showroom.class, id);
	}

	/**
	 * Đếm lịch hẹn đã gắn với showroom.
	 * @author Nhom 6
	 * @param id mã showroom
	 * @return số lịch hẹn
	 */
	@Override
	public long countAppointments(Long id) {
		if (id == null) {
			return 0;
		}
		return em.createNamedQuery("Appointment.countByShowroom", Long.class)
				.setParameter("showroomId", id)
				.getSingleResult();
	}

	// ===================== GHI =====================

	/**
	 * Thêm showroom mới.
	 * @author Nhom 6
	 * @param form dữ liệu form
	 * @return showroom vừa thêm
	 */
	@Override
	public Showroom create(ShowroomForm form) {
		Showroom s = new Showroom();
		apply(s, form, 0L);
		em.persist(s);
		em.flush();
		return s;
	}

	/**
	 * Sửa showroom.
	 * @author Nhom 6
	 * @param id mã showroom
	 * @param form dữ liệu form
	 * @return showroom sau khi sửa
	 */
	@Override
	public Showroom update(Long id, ShowroomForm form) {
		Showroom s = require(id);
		apply(s, form, id);
		em.flush();
		return s;
	}

	/**
	 * Xóa showroom; đã có lịch hẹn thì chỉ ẩn.
	 * @author Nhom 6
	 * @param id mã showroom
	 * @return true nếu xóa hẳn, false nếu chỉ chuyển HIDDEN
	 */
	@Override
	public boolean delete(Long id) {
		Showroom s = require(id);
		if (countAppointments(id) > 0) {
			s.setStatus(Showroom.HIDDEN);
			return false;
		}
		em.remove(s);
		return true;
	}

	/**
	 * ACTIVE thành HIDDEN và ngược lại. Lịch hẹn cũ giữ nguyên; khách
	 * chỉ không chọn được showroom đang ẩn khi đặt lịch mới.
	 * @author Nhom 6
	 * @param id mã showroom
	 * @return showroom sau khi đổi
	 */
	@Override
	public Showroom toggleVisibility(Long id) {
		Showroom s = require(id);
		s.setStatus(s.isActive() ? Showroom.HIDDEN : Showroom.ACTIVE);
		return s;
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Kiểm tra form rồi chép vào entity. Lỗi ô nào báo ô đó.
	 * @author Nhom 6
	 * @param s showroom cần ghi
	 * @param form dữ liệu form
	 * @param excludeId mã showroom đang sửa (0 khi thêm mới), để
	 *     không tự báo trùng tên với chính nó
	 */
	private void apply(Showroom s, ShowroomForm form, Long excludeId) {
		if (form == null) {
			throw new BusinessException("error.validation");
		}
		form.normalize();
		Map<String, String> errors = new LinkedHashMap<>();

		String name = form.getName();
		if (name == null) {
			errors.put("name", "error.showroom.nameRequired");
		} else if (name.length() > MAX_NAME) {
			errors.put("name", "error.showroom.nameTooLong");
		} else if (nameTaken(name, excludeId)) {
			errors.put("name", "error.showroom.nameTaken");
		}

		if (form.getProvince() == null) {
			errors.put("province", "error.province.required");
		} else if (!VnAdmin.isProvince(form.getProvince())) {
			errors.put("province", "error.province.invalid");
		}
		if (form.getAddress() == null) {
			errors.put("address", "error.showroom.addressRequired");
		} else if (form.getAddress().length() > MAX_ADDRESS) {
			errors.put("address", "error.showroom.addressTooLong");
		}
		if (form.getPhone() == null) {
			errors.put("phone", "error.phone.required");
		} else if (!PHONE.matcher(form.getPhone()).matches()) {
			errors.put("phone", "error.showroom.phone");
		}

		LocalTime open = parseTime(form.getOpenTime());
		LocalTime close = parseTime(form.getCloseTime());
		if (open == null) {
			errors.put("openTime", "error.showroom.time");
		}
		if (close == null) {
			errors.put("closeTime", "error.showroom.time");
		} else if (open != null && !close.isAfter(open)) {
			errors.put("closeTime", "error.showroom.closeBeforeOpen");
		}

		if (!TextUtil.isSafeUrl(form.getMapUrl(), false)) {
			errors.put("mapUrl", "error.showroom.mapUrl");
		}
		if (!TextUtil.isSafeUrl(form.getImageUrl(), true)) {
			errors.put("imageUrl", "error.showroom.imageUrl");
		}
		String status = form.getStatus() == null
				? Showroom.ACTIVE : form.getStatus();
		if (!Showroom.ACTIVE.equals(status)
				&& !Showroom.HIDDEN.equals(status)) {
			errors.put("status", "error.validation");
		}

		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		s.setName(name);
		s.setProvince(form.getProvince());
		s.setAddress(form.getAddress());
		s.setPhone(form.getPhone());
		s.setOpenTime(open);
		s.setCloseTime(close);
		s.setMapUrl(form.getMapUrl());
		s.setImageUrl(form.getImageUrl());
		s.setStatus(status);
	}

	/**
	 * Tên đã có showroom khác dùng chưa (không phân biệt hoa thường).
	 * @author Nhom 6
	 * @param name tên cần kiểm tra
	 * @param excludeId mã showroom đang sửa
	 * @return true nếu đã bị dùng
	 */
	private boolean nameTaken(String name, Long excludeId) {
		long n = em.createNamedQuery("Showroom.countByName", Long.class)
				.setParameter("name", name.toLowerCase())
				.setParameter("excludeId", excludeId)
				.getSingleResult();
		return n > 0;
	}

	/**
	 * Đọc giờ dạng "HH:mm" (ô input type=time gửi lên).
	 * @author Nhom 6
	 * @param s chuỗi giờ
	 * @return giờ đọc được, hoặc null nếu sai
	 */
	private static LocalTime parseTime(String s) {
		if (s == null) {
			return null;
		}
		try {
			return LocalTime.parse(s).withSecond(0).withNano(0);
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	/**
	 * Lấy showroom, không có thì báo lỗi.
	 * @author Nhom 6
	 * @param id mã showroom
	 * @return showroom
	 */
	private Showroom require(Long id) {
		Showroom s = findById(id);
		if (s == null) {
			throw new BusinessException("error.showroom.notFound");
		}
		return s;
	}
}
