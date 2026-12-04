//---------------------------- MAIN ----------------------------//
//  Filename		:	ComboItemFacadeLocal.java
//  Purpose			:	Interface @Local cho ComboItemFacade (CRUD
//						ComboItem)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.ComboItem;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean ComboItemFacade.
 * @author Nhom 6
 */
@Local
public interface ComboItemFacadeLocal {

	/**
	 * Thêm mới một ComboItem.
	 * @author Nhom 6
	 * @param comboItem ComboItem cần thêm
	 */
	void create(ComboItem comboItem);

	/**
	 * Cập nhật một ComboItem.
	 * @author Nhom 6
	 * @param comboItem ComboItem đã sửa
	 * @return ComboItem sau khi cập nhật
	 */
	ComboItem edit(ComboItem comboItem);

	/**
	 * Xóa một ComboItem.
	 * @author Nhom 6
	 * @param comboItem ComboItem cần xóa
	 */
	void remove(ComboItem comboItem);

	/**
	 * Tìm ComboItem theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return ComboItem tìm thấy, hoặc null
	 */
	ComboItem find(Object id);

	/**
	 * Lấy tất cả ComboItem.
	 * @author Nhom 6
	 * @return danh sách ComboItem
	 */
	List<ComboItem> findAll();

	/**
	 * Lấy ComboItem theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách ComboItem trong khoảng
	 */
	List<ComboItem> findRange(int[] range);

	/**
	 * Đếm số ComboItem.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
