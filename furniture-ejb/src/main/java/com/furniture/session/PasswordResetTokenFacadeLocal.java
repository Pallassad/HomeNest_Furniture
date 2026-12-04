//---------------------------- MAIN ----------------------------//
//  Filename		:	PasswordResetTokenFacadeLocal.java
//  Purpose			:	Interface @Local cho PasswordResetTokenFacade
//						(CRUD PasswordResetToken)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.PasswordResetToken;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean PasswordResetTokenFacade.
 * @author Nhom 6
 */
@Local
public interface PasswordResetTokenFacadeLocal {

	/**
	 * Thêm mới một PasswordResetToken.
	 * @author Nhom 6
	 * @param passwordResetToken PasswordResetToken cần thêm
	 */
	void create(PasswordResetToken passwordResetToken);

	/**
	 * Cập nhật một PasswordResetToken.
	 * @author Nhom 6
	 * @param passwordResetToken PasswordResetToken đã sửa
	 * @return PasswordResetToken sau khi cập nhật
	 */
	PasswordResetToken edit(PasswordResetToken passwordResetToken);

	/**
	 * Xóa một PasswordResetToken.
	 * @author Nhom 6
	 * @param passwordResetToken PasswordResetToken cần xóa
	 */
	void remove(PasswordResetToken passwordResetToken);

	/**
	 * Tìm PasswordResetToken theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return PasswordResetToken tìm thấy, hoặc null
	 */
	PasswordResetToken find(Object id);

	/**
	 * Lấy tất cả PasswordResetToken.
	 * @author Nhom 6
	 * @return danh sách PasswordResetToken
	 */
	List<PasswordResetToken> findAll();

	/**
	 * Lấy PasswordResetToken theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách PasswordResetToken trong khoảng
	 */
	List<PasswordResetToken> findRange(int[] range);

	/**
	 * Đếm số PasswordResetToken.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
