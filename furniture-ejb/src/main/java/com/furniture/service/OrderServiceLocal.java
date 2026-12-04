//---------------------------- MAIN ----------------------------//
//  Filename		:	OrderServiceLocal.java
//  Purpose			:	Interface @Local cua OrderService (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.DeliveredItem;
import com.furniture.entity.Order;

import jakarta.ejb.Local;


/**
 * Interface @Local: Nghiệp vụ đơn hàng (Nhóm 3, F6).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nhom 6
 */
@Local
public interface OrderServiceLocal {

	/**
	 * Tạo đơn từ báo giá B2B, dùng đơn giá trong báo giá.
	 * Nhóm 4 (F9) gọi, sau đó F9 chuyển báo giá sang CONVERTED.
	 * ĐOÁN: giữ chữ ký theo spec. Xem câu hỏi mở số 1: Nhóm 3
	 * cần đọc báo giá qua interface của Nhóm 4.
	 * @author Nhom 6
	 * @param quoteId mã yêu cầu báo giá đã ACCEPTED
	 * @return đơn hàng vừa tạo
	 */
	Order createFromQuote(Long quoteId);

	/**
	 * Kiểm tra món thuộc khách này và đơn đã giao (DELIVERED).
	 * Không thỏa thì ném BusinessException
	 * ("error.order.notDelivered"). Nhóm 4 (F10, F12) gọi.
	 * @author Nhom 6
	 * @param orderItemId mã dòng đơn
	 * @param userId mã khách đang đăng nhập
	 * @return thông tin món đã giao, có ngày giao
	 */
	DeliveredItem findDeliveredItem(Long orderItemId, Long userId);
}
