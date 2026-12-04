//---------------------------- MAIN ----------------------------//
//  Filename		:	BrandFacadeLocal.java
//  Purpose			:	Interface @Local cho BrandFacade (CRUD Brand)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Brand;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean BrandFacade.
 * @author Nhom 6
 */
@Local
public interface BrandFacadeLocal {

	/**
	 * Thêm mới một Brand.
	 * @author Nhom 6
	 * @param brand Brand cần thêm
	 */
	void create(Brand brand);

	/**
	 * Cập nhật một Brand.
	 * @author Nhom 6
	 * @param brand Brand đã sửa
	 * @return Brand sau khi cập nhật
	 */
	Brand edit(Brand brand);

	/**
	 * Xóa một Brand.
	 * @author Nhom 6
	 * @param brand Brand cần xóa
	 */
	void remove(Brand brand);

	/**
	 * Tìm Brand theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Brand tìm thấy, hoặc null
	 */
	Brand find(Object id);

	/**
	 * Lấy tất cả Brand.
	 * @author Nhom 6
	 * @return danh sách Brand
	 */
	List<Brand> findAll();

	/**
	 * Lấy Brand theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Brand trong khoảng
	 */
	List<Brand> findRange(int[] range);

	/**
	 * Đếm số Brand.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
