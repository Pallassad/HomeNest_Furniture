//---------------------------- MAIN ----------------------------//
//  Filename		:	BannerFacadeLocal.java
//  Purpose			:	Interface @Local cho BannerFacade (CRUD
//						Banner)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Banner;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean BannerFacade.
 * @author Nhom 6
 */
@Local
public interface BannerFacadeLocal {

	/**
	 * Thêm mới một Banner.
	 * @author Nhom 6
	 * @param banner Banner cần thêm
	 */
	void create(Banner banner);

	/**
	 * Cập nhật một Banner.
	 * @author Nhom 6
	 * @param banner Banner đã sửa
	 * @return Banner sau khi cập nhật
	 */
	Banner edit(Banner banner);

	/**
	 * Xóa một Banner.
	 * @author Nhom 6
	 * @param banner Banner cần xóa
	 */
	void remove(Banner banner);

	/**
	 * Tìm Banner theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Banner tìm thấy, hoặc null
	 */
	Banner find(Object id);

	/**
	 * Lấy tất cả Banner.
	 * @author Nhom 6
	 * @return danh sách Banner
	 */
	List<Banner> findAll();

	/**
	 * Lấy Banner theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Banner trong khoảng
	 */
	List<Banner> findRange(int[] range);

	/**
	 * Đếm số Banner.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
