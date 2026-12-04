//---------------------------- MAIN ----------------------------//
//  Filename		:	WarrantyClaimFacadeLocal.java
//  Purpose			:	Interface @Local cho WarrantyClaimFacade (CRUD
//						WarrantyClaim)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.WarrantyClaim;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean WarrantyClaimFacade.
 * @author Nhom 6
 */
@Local
public interface WarrantyClaimFacadeLocal {

	/**
	 * Thêm mới một WarrantyClaim.
	 * @author Nhom 6
	 * @param warrantyClaim WarrantyClaim cần thêm
	 */
	void create(WarrantyClaim warrantyClaim);

	/**
	 * Cập nhật một WarrantyClaim.
	 * @author Nhom 6
	 * @param warrantyClaim WarrantyClaim đã sửa
	 * @return WarrantyClaim sau khi cập nhật
	 */
	WarrantyClaim edit(WarrantyClaim warrantyClaim);

	/**
	 * Xóa một WarrantyClaim.
	 * @author Nhom 6
	 * @param warrantyClaim WarrantyClaim cần xóa
	 */
	void remove(WarrantyClaim warrantyClaim);

	/**
	 * Tìm WarrantyClaim theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return WarrantyClaim tìm thấy, hoặc null
	 */
	WarrantyClaim find(Object id);

	/**
	 * Lấy tất cả WarrantyClaim.
	 * @author Nhom 6
	 * @return danh sách WarrantyClaim
	 */
	List<WarrantyClaim> findAll();

	/**
	 * Lấy WarrantyClaim theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách WarrantyClaim trong khoảng
	 */
	List<WarrantyClaim> findRange(int[] range);

	/**
	 * Đếm số WarrantyClaim.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
