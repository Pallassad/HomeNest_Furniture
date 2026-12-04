//---------------------------- MAIN ----------------------------//
//  Filename		:	SpaceFacadeLocal.java
//  Purpose			:	Interface @Local cho SpaceFacade (CRUD Space)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Space;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean SpaceFacade.
 * @author Nhom 6
 */
@Local
public interface SpaceFacadeLocal {

	/**
	 * Thêm mới một Space.
	 * @author Nhom 6
	 * @param space Space cần thêm
	 */
	void create(Space space);

	/**
	 * Cập nhật một Space.
	 * @author Nhom 6
	 * @param space Space đã sửa
	 * @return Space sau khi cập nhật
	 */
	Space edit(Space space);

	/**
	 * Xóa một Space.
	 * @author Nhom 6
	 * @param space Space cần xóa
	 */
	void remove(Space space);

	/**
	 * Tìm Space theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Space tìm thấy, hoặc null
	 */
	Space find(Object id);

	/**
	 * Lấy tất cả Space.
	 * @author Nhom 6
	 * @return danh sách Space
	 */
	List<Space> findAll();

	/**
	 * Lấy Space theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Space trong khoảng
	 */
	List<Space> findRange(int[] range);

	/**
	 * Đếm số Space.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
