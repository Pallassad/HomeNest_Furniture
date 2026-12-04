//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductVariantFacadeLocal.java
//  Purpose			:	Interface @Local cho ProductVariantFacade
//						(CRUD ProductVariant)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.ProductVariant;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean ProductVariantFacade.
 * @author Nhom 6
 */
@Local
public interface ProductVariantFacadeLocal {

	/**
	 * Thêm mới một ProductVariant.
	 * @author Nhom 6
	 * @param productVariant ProductVariant cần thêm
	 */
	void create(ProductVariant productVariant);

	/**
	 * Cập nhật một ProductVariant.
	 * @author Nhom 6
	 * @param productVariant ProductVariant đã sửa
	 * @return ProductVariant sau khi cập nhật
	 */
	ProductVariant edit(ProductVariant productVariant);

	/**
	 * Xóa một ProductVariant.
	 * @author Nhom 6
	 * @param productVariant ProductVariant cần xóa
	 */
	void remove(ProductVariant productVariant);

	/**
	 * Tìm ProductVariant theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return ProductVariant tìm thấy, hoặc null
	 */
	ProductVariant find(Object id);

	/**
	 * Lấy tất cả ProductVariant.
	 * @author Nhom 6
	 * @return danh sách ProductVariant
	 */
	List<ProductVariant> findAll();

	/**
	 * Lấy ProductVariant theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách ProductVariant trong khoảng
	 */
	List<ProductVariant> findRange(int[] range);

	/**
	 * Đếm số ProductVariant.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
