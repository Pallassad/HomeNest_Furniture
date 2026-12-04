//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteItemFacadeLocal.java
//  Purpose			:	Interface @Local cho QuoteItemFacade (CRUD
//						QuoteItem)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.QuoteItem;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean QuoteItemFacade.
 * @author Nhom 6
 */
@Local
public interface QuoteItemFacadeLocal {

	/**
	 * Thêm mới một QuoteItem.
	 * @author Nhom 6
	 * @param quoteItem QuoteItem cần thêm
	 */
	void create(QuoteItem quoteItem);

	/**
	 * Cập nhật một QuoteItem.
	 * @author Nhom 6
	 * @param quoteItem QuoteItem đã sửa
	 * @return QuoteItem sau khi cập nhật
	 */
	QuoteItem edit(QuoteItem quoteItem);

	/**
	 * Xóa một QuoteItem.
	 * @author Nhom 6
	 * @param quoteItem QuoteItem cần xóa
	 */
	void remove(QuoteItem quoteItem);

	/**
	 * Tìm QuoteItem theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return QuoteItem tìm thấy, hoặc null
	 */
	QuoteItem find(Object id);

	/**
	 * Lấy tất cả QuoteItem.
	 * @author Nhom 6
	 * @return danh sách QuoteItem
	 */
	List<QuoteItem> findAll();

	/**
	 * Lấy QuoteItem theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách QuoteItem trong khoảng
	 */
	List<QuoteItem> findRange(int[] range);

	/**
	 * Đếm số QuoteItem.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
