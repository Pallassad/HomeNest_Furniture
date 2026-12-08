//---------------------------- MAIN ----------------------------//
//  Filename		:	RentalServiceLocal.java
//  Purpose			:	Interface @Local cua RentalService (cho thue)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.RentalForm;
import com.furniture.dto.RentalVariantForm;
import com.furniture.entity.Rental;
import com.furniture.entity.RentalVariant;

import jakarta.ejb.Local;

import java.util.Map;


/**
 * Interface @Local: Nghiệp vụ cho thuê nội thất (Nhóm 3).
 * @author Nguyen Si Minh Nhat
 */
@Local
public interface RentalServiceLocal {

	// ===================== SẢN PHẨM CHO THUÊ =====================

	/**
	 * Tìm biến thể cho thuê có phân trang.
	 * @author Nguyen Si Minh Nhat
	 * @param keyword SKU hoặc tên sản phẩm
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<RentalVariant> searchVariants(String keyword, int page,
			int size);

	/**
	 * Tìm cấu hình cho thuê theo mã.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã rental_variants
	 * @return cấu hình, hoặc null
	 */
	RentalVariant findVariant(Long id);

	/**
	 * Thêm hoặc sửa giá thuê của 1 biến thể. Đổi tổng số món thì số
	 * món còn trong kho đổi theo.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã rental_variants, null khi thêm
	 * @param form dữ liệu form
	 * @return cấu hình đã lưu
	 */
	RentalVariant saveVariant(Long id, RentalVariantForm form);

	/**
	 * Mở / ngừng cho thuê.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã rental_variants
	 * @return cấu hình sau khi đổi
	 */
	RentalVariant toggleVariant(Long id);

	// ===================== HỢP ĐỒNG THUÊ =====================

	/**
	 * Tìm hợp đồng có phân trang, mới nhất trước.
	 * @author Nguyen Si Minh Nhat
	 * @param keyword mã hợp đồng, người nhận, điện thoại, email
	 * @param status trạng thái, OVERDUE = đang thuê quá hạn, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Rental> search(String keyword, String status, int page,
			int size);

	/**
	 * Đếm hợp đồng theo trạng thái, kèm "ALL" và "OVERDUE".
	 * @author Nguyen Si Minh Nhat
	 * @return trạng thái -> số hợp đồng
	 */
	Map<String, Long> countByStatus();

	/**
	 * Hợp đồng kèm khách và các món.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @return hợp đồng, hoặc null
	 */
	Rental findDetail(Long id);

	/**
	 * Nhân viên lập hợp đồng (PENDING) cho khách đã có tài khoản.
	 * @author Nguyen Si Minh Nhat
	 * @param form dữ liệu form
	 * @return hợp đồng vừa lập
	 */
	Rental create(RentalForm form);

	/**
	 * PENDING -> CONFIRMED: giữ đồ trong kho cho thuê.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @return hợp đồng sau khi đổi
	 */
	Rental confirm(Long id);

	/**
	 * CONFIRMED -> RENTING: đã giao đồ và thu tiền.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @return hợp đồng sau khi đổi
	 */
	Rental deliver(Long id);

	/**
	 * RENTING -> RETURNING: khách báo trả / hết hạn, chờ nhận đồ về.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @return hợp đồng sau khi đổi
	 */
	Rental startReturn(Long id);

	/**
	 * RETURNING -> RETURNED: nhận đồ về kho, trừ phí hư hỏng vào cọc.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @param damageFee phí hư hỏng (chữ), trống = 0
	 * @return hợp đồng sau khi đổi
	 */
	Rental completeReturn(Long id, String damageFee);

	/**
	 * PENDING | CONFIRMED -> CANCELLED: ghi lý do, trả đồ đã giữ về kho.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã hợp đồng
	 * @param reason lý do hủy
	 * @return hợp đồng sau khi đổi
	 */
	Rental cancel(Long id, String reason);
}
