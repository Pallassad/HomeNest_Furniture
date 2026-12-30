//---------------------------- MAIN ----------------------------//
//  Filename		:	AppointmentServiceLocal.java
//  Purpose			:	Interface @Local cua AppointmentService (F11)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.AppointmentFilter;
import com.furniture.dto.AppointmentForm;
import com.furniture.dto.PageResult;
import com.furniture.dto.SessionUser;
import com.furniture.entity.Appointment;
import com.furniture.entity.QuoteRequest;

import jakarta.ejb.Local;

import java.util.List;


/**
 * Interface @Local: lịch hẹn xem showroom / khảo sát tại nhà (Nhóm 1,
 * F11, UC11 đặt lịch, UC21 xác nhận lịch).
 * @author Nhom 6
 */
@Local
public interface AppointmentServiceLocal {

	/** Số lịch tối đa của 1 showroom trong cùng 1 khung 1 giờ. */
	int MAX_PER_SLOT = 3;

	/** Đặt trước tối đa bao nhiêu ngày. */
	int MAX_DAYS_AHEAD = 60;

	/**
	 * Đặt lịch hẹn (UC11). Web chỉ cho CUSTOMER đã đăng nhập.
	 * @author Nhom 6
	 * @param form dữ liệu form
	 * @param userIdOrNull mã khách lấy từ SESSION, null nếu chưa đăng
	 *     nhập
	 * @return lịch hẹn vừa tạo (status PENDING, có mã APyyyyMMdd-nnnn)
	 */
	Appointment book(AppointmentForm form, Long userIdOrNull);

	/**
	 * Xác nhận lịch và gán nhân viên phụ trách (UC21). Chỉ từ PENDING.
	 * Nhân viên không được có lịch CONFIRMED khác trong vòng ±60 phút.
	 * @author Nhom 6
	 * @param id mã lịch hẹn
	 * @param staffId mã nhân viên (STAFF hoặc ADMIN đang hoạt động)
	 * @return lịch hẹn sau khi xác nhận
	 */
	Appointment confirm(Long id, Long staffId);

	/**
	 * Đánh dấu đã hoàn tất. Chỉ từ CONFIRMED.
	 * @author Nhom 6
	 * @param id mã lịch hẹn
	 * @return lịch hẹn sau khi hoàn tất
	 */
	Appointment complete(Long id);

	/**
	 * Hủy lịch, bắt buộc có lý do. Khách chỉ hủy được lịch của chính
	 * mình; mọi người chỉ hủy được lịch PENDING hoặc CONFIRMED.
	 * @author Nhom 6
	 * @param id mã lịch hẹn
	 * @param reason lý do hủy
	 * @param actor người đang thao tác (lấy từ SESSION)
	 * @return lịch hẹn sau khi hủy
	 */
	Appointment cancel(Long id, String reason, SessionUser actor);

	/**
	 * Đổi giờ hẹn. STAFF / ADMIN đổi được lịch PENDING hoặc CONFIRMED;
	 * khách chỉ đổi được lịch PENDING của chính mình. Giờ mới phải qua
	 * đủ quy tắc như lúc đặt; lịch CONFIRMED kiểm tra thêm nhân viên
	 * phụ trách không bận trong vòng 60 phút.
	 * @author Pham Nhut Gia Huy
	 * @param id mã lịch hẹn
	 * @param date ngày mới "yyyy-MM-dd"
	 * @param time giờ mới "HH:mm"
	 * @param actor người đang thao tác (từ SESSION)
	 * @return lịch hẹn sau khi đổi giờ
	 */
	Appointment reschedule(Long id, String date, String time,
			SessionUser actor);

	/**
	 * Lịch hẹn của 1 khách, mới nhất trước.
	 * @author Nhom 6
	 * @param userId mã khách (lấy từ SESSION)
	 * @return danh sách lịch hẹn
	 */
	List<Appointment> listMine(Long userId);

	/**
	 * Lấy 1 lịch hẹn kèm showroom, khách và nhân viên (trang quản trị).
	 * @author Nhom 6
	 * @param id mã lịch hẹn
	 * @return lịch hẹn, hoặc null
	 */
	Appointment findById(Long id);

	/**
	 * Tìm lịch hẹn cho nhân viên: lọc + phân trang, lịch sắp tới trước.
	 * @author Nhom 6
	 * @param filter bộ lọc (null = không lọc)
	 * @param page trang cần xem, bắt đầu từ 1
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Appointment> search(AppointmentFilter filter, int page,
			int size);

	/**
	 * Đếm lịch theo trạng thái (số trên các tab lọc nhanh).
	 * @author Nhom 6
	 * @param status PENDING | CONFIRMED | COMPLETED | CANCELLED
	 * @return số lịch
	 */
	long countByStatus(String status);

	/**
	 * Lập yêu cầu báo giá sau khảo sát tại nhà đã hoàn tất. Gọi sang
	 * QuoteServiceLocal.createFromAppointment của Nhóm 4 (F9).
	 * @author Nhom 6
	 * @param id mã lịch hẹn (HOME_VISIT, COMPLETED)
	 * @return yêu cầu báo giá vừa tạo
	 */
	QuoteRequest requestQuote(Long id);
}
