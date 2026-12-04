//---------------------------- MAIN ----------------------------//
//  Filename		:	StockReceiptFacadeLocal.java
//  Purpose			:	Interface @Local cho StockReceiptFacade (CRUD
//						StockReceipt)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.StockReceipt;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean StockReceiptFacade.
 * @author Nhom 6
 */
@Local
public interface StockReceiptFacadeLocal {

	/**
	 * Thêm mới một StockReceipt.
	 * @author Nhom 6
	 * @param stockReceipt StockReceipt cần thêm
	 */
	void create(StockReceipt stockReceipt);

	/**
	 * Cập nhật một StockReceipt.
	 * @author Nhom 6
	 * @param stockReceipt StockReceipt đã sửa
	 * @return StockReceipt sau khi cập nhật
	 */
	StockReceipt edit(StockReceipt stockReceipt);

	/**
	 * Xóa một StockReceipt.
	 * @author Nhom 6
	 * @param stockReceipt StockReceipt cần xóa
	 */
	void remove(StockReceipt stockReceipt);

	/**
	 * Tìm StockReceipt theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return StockReceipt tìm thấy, hoặc null
	 */
	StockReceipt find(Object id);

	/**
	 * Lấy tất cả StockReceipt.
	 * @author Nhom 6
	 * @return danh sách StockReceipt
	 */
	List<StockReceipt> findAll();

	/**
	 * Lấy StockReceipt theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách StockReceipt trong khoảng
	 */
	List<StockReceipt> findRange(int[] range);

	/**
	 * Đếm số StockReceipt.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
