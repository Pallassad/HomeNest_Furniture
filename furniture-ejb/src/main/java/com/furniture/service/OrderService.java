//---------------------------- MAIN ----------------------------//
//  Filename		:	OrderService.java
//  Purpose			:	Nghiep vu don hang (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.DeliveredItem;
import com.furniture.entity.Order;
import com.furniture.exception.BusinessException;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Nghiệp vụ đơn hàng (Nhóm 3, F6).
 * BẢN KHUNG: method chưa làm ném BusinessException
 * ("error.notImplemented") để nhóm khác code song song.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class OrderService implements OrderServiceLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Tạo đơn từ báo giá B2B, dùng đơn giá trong báo giá.
	 * Nhóm 4 (F9) gọi, sau đó F9 chuyển báo giá sang CONVERTED.
	 * ĐOÁN: giữ chữ ký theo spec. Xem câu hỏi mở số 1: Nhóm 3
	 * cần đọc báo giá qua interface của Nhóm 4.
	 * TODO Nhóm 3 (F6): viết nghiệp vụ thật.
	 * @author Nhom 6
	 * @param quoteId mã yêu cầu báo giá đã ACCEPTED
	 * @return đơn hàng vừa tạo
	 */
	@Override
	public Order createFromQuote(Long quoteId) {
		// Chức năng này đang được phát triển.
		throw new BusinessException("error.notImplemented");
	}

	/**
	 * Kiểm tra món thuộc khách này và đơn đã giao (DELIVERED).
	 * Không thỏa thì ném BusinessException
	 * ("error.order.notDelivered"). Nhóm 4 (F10, F12) gọi.
	 * TODO Nhóm 3 (F6): viết nghiệp vụ thật.
	 * @author Nhom 6
	 * @param orderItemId mã dòng đơn
	 * @param userId mã khách đang đăng nhập
	 * @return thông tin món đã giao, có ngày giao
	 */
	@Override
	public DeliveredItem findDeliveredItem(Long orderItemId, Long userId) {
		// Chức năng này đang được phát triển.
		throw new BusinessException("error.notImplemented");
	}
}
