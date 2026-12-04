//---------------------------- MAIN ----------------------------//
//  Filename		:	PaymentFacadeLocal.java
//  Purpose			:	Interface @Local cho PaymentFacade (CRUD
//						Payment)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Payment;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean PaymentFacade.
 * @author Nhom 6
 */
@Local
public interface PaymentFacadeLocal {

	/**
	 * Thêm mới một Payment.
	 * @author Nhom 6
	 * @param payment Payment cần thêm
	 */
	void create(Payment payment);

	/**
	 * Cập nhật một Payment.
	 * @author Nhom 6
	 * @param payment Payment đã sửa
	 * @return Payment sau khi cập nhật
	 */
	Payment edit(Payment payment);

	/**
	 * Xóa một Payment.
	 * @author Nhom 6
	 * @param payment Payment cần xóa
	 */
	void remove(Payment payment);

	/**
	 * Tìm Payment theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return Payment tìm thấy, hoặc null
	 */
	Payment find(Object id);

	/**
	 * Lấy tất cả Payment.
	 * @author Nhom 6
	 * @return danh sách Payment
	 */
	List<Payment> findAll();

	/**
	 * Lấy Payment theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách Payment trong khoảng
	 */
	List<Payment> findRange(int[] range);

	/**
	 * Đếm số Payment.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
