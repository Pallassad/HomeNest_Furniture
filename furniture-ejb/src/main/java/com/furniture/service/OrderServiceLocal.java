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
//						nhan, giao, huy, nhan hang tra (F6, F7); dat hang,
//						don cua toi, VNPAY, danh sach thanh toan
//  ChangedSign		:	@nhat

package com.furniture.service;

import com.furniture.dto.CheckoutForm;
import com.furniture.dto.CheckoutSummary;
import com.furniture.dto.DeliveredItem;
import com.furniture.dto.PageResult;
import com.furniture.entity.Order;
import com.furniture.entity.Payment;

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

	// @nhat: khách đặt hàng và theo dõi đơn
	/**
	 * Tóm tắt đơn ở trang thanh toán, KHÔNG ghi gì vào CSDL. Mã giảm
	 * giá / tỉnh không hợp lệ thì ghi lỗi vào kết quả, không ném lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param addressId địa chỉ chọn, null = địa chỉ mặc định
	 * @param couponCode mã giảm giá khách nhập, có thể trống
	 * @return tóm tắt đơn
	 */
	CheckoutSummary summarize(Long userId, Long addressId,
			String couponCode);

	/**
	 * Đặt hàng từ giỏ trong 1 transaction: kiểm giá + tồn kho, tính phí
	 * giao, áp mã, lưu đơn PENDING, trừ kho, xóa giỏ. Đơn VNPAY tạo sẵn
	 * 1 lần thanh toán PENDING.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param form địa chỉ, mã giảm giá, cách thanh toán, ghi chú
	 * @return đơn vừa tạo
	 */
	Order placeOrder(Long userId, CheckoutForm form);

	/**
	 * Đơn của khách, mới nhất trước.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Order> listMine(Long userId, int page, int size);

	/**
	 * Đơn của khách kèm món và thanh toán; đơn của người khác trả null.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param userId mã khách hàng
	 * @return đơn, hoặc null
	 */
	Order findMine(Long id, Long userId);

	/**
	 * Khách hủy đơn đang chờ xác nhận.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param userId mã khách hàng
	 * @param reason lý do hủy
	 * @return đơn sau khi hủy
	 */
	Order cancelMine(Long id, Long userId, String reason);

	/**
	 * Khách yêu cầu trả hàng, trong 7 ngày sau khi giao.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param userId mã khách hàng
	 * @param reason lý do trả hàng
	 * @return đơn sau khi đổi
	 */
	Order requestReturn(Long id, Long userId, String reason);

	/**
	 * Tạo lần thanh toán VNPAY mới cho đơn chưa trả tiền (mã giao dịch
	 * mới; lần PENDING cũ chuyển FAILED).
	 * @author Nguyen Si Minh Nhat
	 * @param orderId mã đơn
	 * @param userId mã khách hàng
	 * @return lần thanh toán vừa tạo
	 */
	Payment newVnpayPayment(Long orderId, Long userId);

	/**
	 * Lần thanh toán VNPAY theo mã giao dịch, kèm đơn.
	 * @author Nguyen Si Minh Nhat
	 * @param txnRef mã giao dịch (vnp_TxnRef)
	 * @return lần thanh toán, hoặc null
	 */
	Payment findPayment(String txnRef);

	/**
	 * Ghi kết quả VNPAY (đã kiểm chữ ký ở tầng web). Gọi lại nhiều lần
	 * không sao: lần đã xử lý thì trả "02".
	 * @author Nguyen Si Minh Nhat
	 * @param txnRef mã giao dịch
	 * @param amount số tiền VNPAY báo (đồng)
	 * @param success true nếu VNPAY báo thành công
	 * @param bankCode mã ngân hàng
	 * @param raw chuỗi tham số VNPAY gửi về
	 * @return mã trả lời theo chuẩn IPN: 00 xong, 01 không có giao
	 *         dịch, 02 đã xử lý, 04 sai số tiền
	 */
	String confirmVnpay(String txnRef, long amount, boolean success,
			String bankCode, String raw);

	/**
	 * Tìm các lần thanh toán (khu quản trị), mới nhất trước.
	 * @author Nguyen Si Minh Nhat
	 * @param keyword mã đơn hoặc mã giao dịch
	 * @param status trạng thái, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Payment> searchPayments(String keyword, String status,
			int page, int size);

	/**
	 * Đếm lần thanh toán theo trạng thái, khóa "ALL" là tổng.
	 * @author Nguyen Si Minh Nhat
	 * @return trạng thái -> số lần
	 */
	Map<String, Long> countPayments();
}
