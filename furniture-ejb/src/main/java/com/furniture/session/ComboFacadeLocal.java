//---------------------------- MAIN ----------------------------//
//  Filename		:	ComboFacadeLocal.java
//  Purpose			:	Interface @Local cho ComboFacade (CRUD Combo)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Combo;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean ComboFacade.
 * @author Nhom 6
 */
@Local
public interface ComboFacadeLocal {

	/**
	 * Thêm mới một Combo.
	 * @author Nhom 6
	 * @param combo Combo cần thêm
	 */
	void create(Combo combo);

	/**
	 * Cập nhật một Combo.
	 * @author Nhom 6
	 * @param combo Combo đã sửa
	 * @return Combo sau khi cập nhật
	 */
	Combo edit(Combo combo);

	/**
	 * Xóa một Combo.
	 * @author Nhom 6
	 * @param combo Combo cần xóa
	 */
	void remove(Combo combo);

	/**
	 * Tìm Combo theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Combo tìm thấy, hoặc null
	 */
	Combo find(Object id);

	/**
	 * Lấy tất cả Combo.
	 * @author Nhom 6
	 * @return danh sách Combo
	 */
	List<Combo> findAll();

	/**
	 * Lấy Combo theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Combo trong khoảng
	 */
	List<Combo> findRange(int[] range);

	/**
	 * Đếm số Combo.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
