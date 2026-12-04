//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductImageFacadeLocal.java
//  Purpose			:	Interface @Local cho ProductImageFacade (CRUD
//						ProductImage)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.ProductImage;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean ProductImageFacade.
 * @author Nhom 6
 */
@Local
public interface ProductImageFacadeLocal {

	/**
	 * Thêm mới một ProductImage.
	 * @author Nhom 6
	 * @param productImage ProductImage cần thêm
	 */
	void create(ProductImage productImage);

	/**
	 * Cập nhật một ProductImage.
	 * @author Nhom 6
	 * @param productImage ProductImage đã sửa
	 * @return ProductImage sau khi cập nhật
	 */
	ProductImage edit(ProductImage productImage);

	/**
	 * Xóa một ProductImage.
	 * @author Nhom 6
	 * @param productImage ProductImage cần xóa
	 */
	void remove(ProductImage productImage);

	/**
	 * Tìm ProductImage theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return ProductImage tìm thấy, hoặc null
	 */
	ProductImage find(Object id);

	/**
	 * Lấy tất cả ProductImage.
	 * @author Nhom 6
	 * @return danh sách ProductImage
	 */
	List<ProductImage> findAll();

	/**
	 * Lấy ProductImage theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách ProductImage trong khoảng
	 */
	List<ProductImage> findRange(int[] range);

	/**
	 * Đếm số ProductImage.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
