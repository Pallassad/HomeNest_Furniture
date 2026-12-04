//---------------------------- MAIN ----------------------------//
//  Filename		:	ShowroomServiceLocal.java
//  Purpose			:	Interface @Local cua ShowroomService (F11)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.ShowroomForm;
import com.furniture.entity.Showroom;

import jakarta.ejb.Local;

import java.util.List;


/**
 * Interface @Local: quản lý showroom (Nhóm 1, F11, UC29).
 * Đọc: ai cũng gọi được. Ghi: chỉ khu /admin/showrooms (ADMIN).
 * @author Nhom 6
 */
@Local
public interface ShowroomServiceLocal {

	/**
	 * Showroom đang hoạt động, xếp theo tỉnh rồi tên (trang khách).
	 * @author Nhom 6
	 * @return danh sách showroom ACTIVE
	 */
	List<Showroom> listActive();

	/**
	 * Mọi showroom kể cả đang ẩn (trang quản trị).
	 * @author Nhom 6
	 * @return danh sách showroom
	 */
	List<Showroom> listAll();

	/**
	 * Tìm showroom theo mã.
	 * @author Nhom 6
	 * @param id mã showroom
	 * @return showroom, hoặc null nếu không có
	 */
	Showroom findById(Long id);

	/**
	 * Đếm số lịch hẹn đã gắn với showroom (để báo trước khi xóa).
	 * @author Nhom 6
	 * @param id mã showroom
	 * @return số lịch hẹn
	 */
	long countAppointments(Long id);

	/**
	 * Thêm showroom.
	 * @author Nhom 6
	 * @param form dữ liệu form
	 * @return showroom vừa thêm
	 */
	Showroom create(ShowroomForm form);

	/**
	 * Sửa showroom.
	 * @author Nhom 6
	 * @param id mã showroom
	 * @param form dữ liệu form
	 * @return showroom sau khi sửa
	 */
	Showroom update(Long id, ShowroomForm form);

	/**
	 * Xóa showroom. Đã có lịch hẹn thì chỉ chuyển sang HIDDEN để giữ
	 * lịch sử.
	 * @author Nhom 6
	 * @param id mã showroom
	 * @return true nếu đã xóa hẳn, false nếu chỉ ẩn
	 */
	boolean delete(Long id);

	/**
	 * Ẩn / hiện lại showroom.
	 * @author Nhom 6
	 * @param id mã showroom
	 * @return showroom sau khi đổi trạng thái
	 */
	Showroom toggleVisibility(Long id);
}
