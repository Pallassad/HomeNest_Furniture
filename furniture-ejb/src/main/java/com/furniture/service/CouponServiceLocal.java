//---------------------------- MAIN ----------------------------//
//  Filename		:	CouponServiceLocal.java
//  Purpose			:	Interface @Local cua CouponService (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Them cac method quan tri ma giam gia (F5)
//  ChangedSign		:	@nhat
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	14/12/2026
//  Content			:	Them issuePersonal, khoa ma da phat, ma thu cu khong
//						dung chung (Thu cu doi moi)
//  ChangedSign		:	@huy

package com.furniture.service;

import com.furniture.dto.CouponForm;
import com.furniture.dto.CouponResult;
import com.furniture.dto.PageResult;
import com.furniture.entity.Coupon;

import jakarta.ejb.Local;

import java.math.BigDecimal;
import java.util.Map;


/**
 * Interface @Local: Nghiệp vụ mã giảm giá (Nhóm 3, F5).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nhom 6
 */
@Local
public interface CouponServiceLocal {

	// @huy: tiền tố mã cá nhân -> nguồn phát (cột coupons.source)
	Map<String, String> PERSONAL_SOURCES =
			Map.of("THUCU", "TRADE_IN", "LUCKY", "EVENT");

	/**
	 * Kiểm điều kiện và tính số tiền giảm. KHÔNG ghi gì vào CSDL.
	 * Mã không dùng được thì ném BusinessException.
	 * @author Nhom 6
	 * @param code mã khách nhập (không phân biệt hoa/thường)
	 * @param userId mã khách hàng
	 * @param subtotal tổng tiền hàng
	 * @return kết quả áp mã
	 */
	// @huy: khi F5 cho nhập nhiều mã, thêm kiểm mã TRADE_IN đi một mình
	// tại đây (nhận danh sách mã); hiện chỉ có 1 mã nên chưa có gì để kiểm.
	CouponResult preview(String code, Long userId, BigDecimal subtotal);

	/**
	 * Áp mã trong transaction đặt hàng: tăng used_count, ghi
	 * coupon_usages. Mỗi khách dùng 1 mã một lần.
	 * Đơn phải được lưu (flush) trước khi gọi vì coupon_usages.order_id
	 * là NOT NULL.
	 * @author Nhom 6
	 * @param code mã khách nhập
	 * @param userId mã khách hàng
	 * @param orderId mã đơn vừa lưu
	 * @param subtotal tổng tiền hàng
	 * @return kết quả áp mã
	 */
	CouponResult apply(String code, Long userId, Long orderId,
			BigDecimal subtotal);

	/**
	 * Hoàn lượt dùng mã khi đơn bị hủy: giảm used_count, xóa
	 * coupon_usages của đơn. Đơn không dùng mã thì bỏ qua.
	 * @author Nhom 6
	 * @param orderId mã đơn bị hủy
	 */
	void release(Long orderId);

	// @nhat: quản trị mã giảm giá
	/**
	 * Tìm mã có phân trang.
	 * @author Nguyen Si Minh Nhat
	 * @param keyword từ khóa (mã, mô tả)
	 * @param state RUNNING | UPCOMING | EXPIRED | OFF, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Coupon> search(String keyword, String state, int page,
			int size);

	/**
	 * Đếm mã theo từng trạng thái, khóa "ALL" là tổng.
	 * @author Nguyen Si Minh Nhat
	 * @return trạng thái -> số mã
	 */
	Map<String, Long> countByState();

	/**
	 * Tìm theo mã số.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã số coupon
	 * @return coupon, hoặc null
	 */
	Coupon findById(Long id);

	/**
	 * Thêm hoặc sửa mã giảm giá.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã số coupon, null khi thêm
	 * @param form dữ liệu form
	 * @return coupon đã lưu
	 */
	Coupon save(Long id, CouponForm form);

	/**
	 * Bật / tắt mã.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã số coupon
	 * @return coupon sau khi đổi
	 */
	Coupon toggleActive(Long id);

	/**
	 * Xóa mã; đã được dùng hoặc gắn vào sự kiện thì chỉ tắt.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã số coupon
	 * @return true nếu xóa hẳn
	 */
	boolean delete(Long id);

	// @huy: phát mã cá nhân
	/**
	 * Phát mã giảm tiền cá nhân dùng 1 lần (thu cũ đổi mới). Vòng quay
	 * may mắn dùng lại: issuePersonal(userId, "LUCKY", số tiền, số ngày,
	 * tên sự kiện). Chạy trong transaction của bên gọi.
	 * @author Pham Nhut Gia Huy
	 * @param userId chủ mã
	 * @param prefix khóa của PERSONAL_SOURCES (THUCU, LUCKY)
	 * @param amount số tiền giảm, từ 1
	 * @param validDays số ngày dùng được, 1 đến 365
	 * @param description ghi chú nguồn (VD mã yêu cầu thu cũ)
	 * @return mã vừa phát
	 */
	Coupon issuePersonal(Long userId, String prefix, BigDecimal amount,
			int validDays, String description);
}
