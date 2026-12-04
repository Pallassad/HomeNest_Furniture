//---------------------------- MAIN ----------------------------//
//  Filename		:	AppointmentFacadeLocal.java
//  Purpose			:	Interface @Local cho AppointmentFacade (CRUD
//						Appointment)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Appointment;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean AppointmentFacade.
 * @author Nhom 6
 */
@Local
public interface AppointmentFacadeLocal {

	/**
	 * Thêm mới một Appointment.
	 * @author Nhom 6
	 * @param appointment Appointment cần thêm
	 */
	void create(Appointment appointment);

	/**
	 * Cập nhật một Appointment.
	 * @author Nhom 6
	 * @param appointment Appointment đã sửa
	 * @return Appointment sau khi cập nhật
	 */
	Appointment edit(Appointment appointment);

	/**
	 * Xóa một Appointment.
	 * @author Nhom 6
	 * @param appointment Appointment cần xóa
	 */
	void remove(Appointment appointment);

	/**
	 * Tìm Appointment theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Appointment tìm thấy, hoặc null
	 */
	Appointment find(Object id);

	/**
	 * Lấy tất cả Appointment.
	 * @author Nhom 6
	 * @return danh sách Appointment
	 */
	List<Appointment> findAll();

	/**
	 * Lấy Appointment theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Appointment trong khoảng
	 */
	List<Appointment> findRange(int[] range);

	/**
	 * Đếm số Appointment.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
