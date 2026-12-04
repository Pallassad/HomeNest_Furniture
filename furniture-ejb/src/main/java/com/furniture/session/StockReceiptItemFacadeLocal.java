//---------------------------- MAIN ----------------------------//
//  Filename		:	StockReceiptItemFacadeLocal.java
//  Purpose			:	Interface @Local cho StockReceiptItemFacade
//						(CRUD StockReceiptItem)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.StockReceiptItem;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean StockReceiptItemFacade.
 * @author Nhom 6
 */
@Local
public interface StockReceiptItemFacadeLocal {

	/**
	 * Thêm mới một StockReceiptItem.
	 * @author Nhom 6
	 * @param stockReceiptItem StockReceiptItem cần thêm
	 */
	void create(StockReceiptItem stockReceiptItem);

	/**
	 * Cập nhật một StockReceiptItem.
	 * @author Nhom 6
	 * @param stockReceiptItem StockReceiptItem đã sửa
	 * @return StockReceiptItem sau khi cập nhật
	 */
	StockReceiptItem edit(StockReceiptItem stockReceiptItem);

	/**
	 * Xóa một StockReceiptItem.
	 * @author Nhom 6
	 * @param stockReceiptItem StockReceiptItem cần xóa
	 */
	void remove(StockReceiptItem stockReceiptItem);

	/**
	 * Tìm StockReceiptItem theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return StockReceiptItem tìm thấy, hoặc null
	 */
	StockReceiptItem find(Object id);

	/**
	 * Lấy tất cả StockReceiptItem.
	 * @author Nhom 6
	 * @return danh sách StockReceiptItem
	 */
	List<StockReceiptItem> findAll();

	/**
	 * Lấy StockReceiptItem theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách StockReceiptItem trong khoảng
	 */
	List<StockReceiptItem> findRange(int[] range);

	/**
	 * Đếm số StockReceiptItem.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
