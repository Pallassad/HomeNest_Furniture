//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductFacadeLocal.java
//  Purpose			:	Interface @Local cho ProductFacade (CRUD
//						Product)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Product;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean ProductFacade.
 * @author Nhom 6
 */
@Local
public interface ProductFacadeLocal {

	/**
	 * Thêm mới một Product.
	 * @author Nhom 6
	 * @param product Product cần thêm
	 */
	void create(Product product);

	/**
	 * Cập nhật một Product.
	 * @author Nhom 6
	 * @param product Product đã sửa
	 * @return Product sau khi cập nhật
	 */
	Product edit(Product product);

	/**
	 * Xóa một Product.
	 * @author Nhom 6
	 * @param product Product cần xóa
	 */
	void remove(Product product);

	/**
	 * Tìm Product theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Product tìm thấy, hoặc null
	 */
	Product find(Object id);

	/**
	 * Lấy tất cả Product.
	 * @author Nhom 6
	 * @return danh sách Product
	 */
	List<Product> findAll();

	/**
	 * Lấy Product theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Product trong khoảng
	 */
	List<Product> findRange(int[] range);

	/**
	 * Đếm số Product.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
