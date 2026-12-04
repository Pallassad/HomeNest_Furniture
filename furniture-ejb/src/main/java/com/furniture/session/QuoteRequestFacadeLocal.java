//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteRequestFacadeLocal.java
//  Purpose			:	Interface @Local cho QuoteRequestFacade (CRUD
//						QuoteRequest)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.QuoteRequest;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean QuoteRequestFacade.
 * @author Nhom 6
 */
@Local
public interface QuoteRequestFacadeLocal {

	/**
	 * Thêm mới một QuoteRequest.
	 * @author Nhom 6
	 * @param quoteRequest QuoteRequest cần thêm
	 */
	void create(QuoteRequest quoteRequest);

	/**
	 * Cập nhật một QuoteRequest.
	 * @author Nhom 6
	 * @param quoteRequest QuoteRequest đã sửa
	 * @return QuoteRequest sau khi cập nhật
	 */
	QuoteRequest edit(QuoteRequest quoteRequest);

	/**
	 * Xóa một QuoteRequest.
	 * @author Nhom 6
	 * @param quoteRequest QuoteRequest cần xóa
	 */
	void remove(QuoteRequest quoteRequest);

	/**
	 * Tìm QuoteRequest theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return QuoteRequest tìm thấy, hoặc null
	 */
	QuoteRequest find(Object id);

	/**
	 * Lấy tất cả QuoteRequest.
	 * @author Nhom 6
	 * @return danh sách QuoteRequest
	 */
	List<QuoteRequest> findAll();

	/**
	 * Lấy QuoteRequest theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách QuoteRequest trong khoảng
	 */
	List<QuoteRequest> findRange(int[] range);

	/**
	 * Đếm số QuoteRequest.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
