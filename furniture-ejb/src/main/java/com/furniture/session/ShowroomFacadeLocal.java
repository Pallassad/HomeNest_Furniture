//---------------------------- MAIN ----------------------------//
//  Filename		:	ShowroomFacadeLocal.java
//  Purpose			:	Interface @Local cho ShowroomFacade (CRUD Showroom)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Showroom;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean ShowroomFacade.
 * @author Nhom 6
 */
@Local
public interface ShowroomFacadeLocal {

	/**
	 * Thêm mới một Showroom.
	 * @author Nhom 6
	 * @param showroom Showroom cần thêm
	 */
	void create(Showroom showroom);

	/**
	 * Cập nhật một Showroom.
	 * @author Nhom 6
	 * @param showroom Showroom đã sửa
	 * @return Showroom sau khi cập nhật
	 */
	Showroom edit(Showroom showroom);

	/**
	 * Xóa một Showroom.
	 * @author Nhom 6
	 * @param showroom Showroom cần xóa
	 */
	void remove(Showroom showroom);

	/**
	 * Tìm Showroom theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Showroom tìm thấy, hoặc null
	 */
	Showroom find(Object id);

	/**
	 * Lấy tất cả Showroom.
	 * @author Nhom 6
	 * @return danh sách Showroom
	 */
	List<Showroom> findAll();

	/**
	 * Lấy Showroom theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Showroom trong khoảng
	 */
	List<Showroom> findRange(int[] range);

	/**
	 * Đếm số Showroom.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
