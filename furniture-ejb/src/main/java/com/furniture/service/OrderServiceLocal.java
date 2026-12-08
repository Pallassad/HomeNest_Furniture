//---------------------------- MAIN ----------------------------//
//  Filename		:	OrderServiceLocal.java
//  Purpose			:	Interface @Local cua OrderService (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Them cac method quan tri don hang: tim, xem, xac
//						nhan, giao, huy, nhan hang tra (F6, F7)
//  ChangedSign		:	@nhat

package com.furniture.service;

import com.furniture.dto.DeliveredItem;
import com.furniture.dto.PageResult;
import com.furniture.entity.Order;

import jakarta.ejb.Local;

import java.util.Map;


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

	// @nhat: quản trị đơn hàng
	/**
	 * Tìm đơn có phân trang, mới nhất trước.
	 * @author Nguyen Si Minh Nhat
	 * @param keyword mã đơn, tên / điện thoại người nhận, email khách
	 * @param status trạng thái, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Order> search(String keyword, String status, int page,
			int size);

	/**
	 * Đếm đơn theo trạng thái, khóa "ALL" là tổng.
	 * @author Nguyen Si Minh Nhat
	 * @return trạng thái -> số đơn
	 */
	Map<String, Long> countByStatus();

	/**
	 * Đơn kèm khách, các dòng hàng và lần thanh toán.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @return đơn, hoặc null
	 */
	Order findDetail(Long id);

	/**
	 * PENDING -> CONFIRMED.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @return đơn sau khi đổi
	 */
	Order confirm(Long id);

	/**
	 * CONFIRMED -> SHIPPING: ghi lúc giao và mã vận đơn (F7).
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param trackingCode mã vận đơn, có thể trống
	 * @return đơn sau khi đổi
	 */
	Order ship(Long id, String trackingCode);

	/**
	 * SHIPPING -> DELIVERED: ghi ngày giao; đơn COD ghi thanh toán
	 * thành công.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @return đơn sau khi đổi
	 */
	Order deliver(Long id);

	/**
	 * PENDING -> CANCELLED: ghi lý do, cộng lại tồn kho, hoàn lượt mã
	 * giảm giá.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param reason lý do hủy (bắt buộc)
	 * @return đơn sau khi đổi
	 */
	Order cancel(Long id, String reason);

	/**
	 * RETURN_REQUESTED -> RETURNED: cộng lại tồn kho, thanh toán thành
	 * công chuyển sang REFUNDED.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @return đơn sau khi đổi
	 */
	Order completeReturn(Long id);
}
