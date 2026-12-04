//---------------------------- MAIN ----------------------------//
//  Filename		:	StockReceiptServiceLocal.java
//  Purpose			:	Interface @Local quan ly phieu nhap kho (F4)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.ReceiptForm;
import com.furniture.entity.StockReceipt;

import jakarta.ejb.Local;

import java.util.Map;


/**
 * Interface @Local: phiếu nhập kho. STAFF lập / sửa / hủy phiếu nháp
 * của mình; ADMIN duyệt phiếu (UC25) và hủy mọi phiếu nháp.
 * @author Nguyen Van Dang
 */
@Local
public interface StockReceiptServiceLocal {

	/**
	 * Tìm phiếu theo mã phiếu / tên nhà cung cấp, lọc trạng thái và nhà
	 * cung cấp; mới nhất trước.
	 * @author Nguyen Van Dang
	 * @param keyword từ khóa (null = bỏ qua)
	 * @param status DRAFT | CONFIRMED | CANCELLED (null = mọi trạng thái)
	 * @param supplierId mã nhà cung cấp (null = mọi nhà cung cấp)
	 * @param page trang cần lấy (từ 1)
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<StockReceipt> search(String keyword, String status,
			Long supplierId, int page, int size);

	/**
	 * Số phiếu theo từng trạng thái (cho các tab lọc nhanh).
	 * @author Nguyen Van Dang
	 * @return trạng thái -> số phiếu, thêm khóa "ALL" = tổng
	 */
	Map<String, Long> countByStatus();

	/**
	 * Tìm phiếu theo mã, kèm các dòng hàng.
	 * @author Nguyen Van Dang
	 * @param id mã phiếu
	 * @return phiếu, hoặc null
	 */
	StockReceipt findById(Long id);

	/**
	 * Lập phiếu nháp (DRAFT). Tồn kho chưa đổi.
	 * @author Nguyen Van Dang
	 * @param form dữ liệu form
	 * @param userId người lập phiếu
	 * @return phiếu vừa lập
	 */
	StockReceipt create(ReceiptForm form, Long userId);

	/**
	 * Sửa phiếu nháp (chỉ người lập hoặc ADMIN).
	 * @author Nguyen Van Dang
	 * @param id mã phiếu
	 * @param form dữ liệu form
	 * @param actorId người thao tác
	 * @param admin người thao tác là ADMIN
	 * @return phiếu sau khi sửa
	 */
	StockReceipt update(Long id, ReceiptForm form, Long actorId,
			boolean admin);

	/**
	 * Duyệt phiếu (UC25, ADMIN) trong 1 transaction: CONFIRMED, ghi
	 * confirmed_at rồi cộng tồn kho từng dòng qua adjustStock. Dòng nào
	 * lỗi thì hủy toàn bộ.
	 * @author Nguyen Van Dang
	 * @param id mã phiếu
	 * @return phiếu đã duyệt
	 */
	StockReceipt confirm(Long id);

	/**
	 * Hủy phiếu nháp (CANCELLED), tồn kho không đổi.
	 * @author Nguyen Van Dang
	 * @param id mã phiếu
	 * @param actorId người thao tác
	 * @param admin người thao tác là ADMIN
	 * @return phiếu đã hủy
	 */
	StockReceipt cancel(Long id, Long actorId, boolean admin);
}
