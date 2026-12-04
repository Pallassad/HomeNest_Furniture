//---------------------------- MAIN ----------------------------//
//  Filename		:	AiMessageFacadeLocal.java
//  Purpose			:	Interface @Local cho AiMessageFacade (CRUD
//						AiMessage)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.AiMessage;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean AiMessageFacade.
 * @author Nhom 6
 */
@Local
public interface AiMessageFacadeLocal {

	/**
	 * Thêm mới một AiMessage.
	 * @author Nhom 6
	 * @param aiMessage AiMessage cần thêm
	 */
	void create(AiMessage aiMessage);

	/**
	 * Cập nhật một AiMessage.
	 * @author Nhom 6
	 * @param aiMessage AiMessage đã sửa
	 * @return AiMessage sau khi cập nhật
	 */
	AiMessage edit(AiMessage aiMessage);

	/**
	 * Xóa một AiMessage.
	 * @author Nhom 6
	 * @param aiMessage AiMessage cần xóa
	 */
	void remove(AiMessage aiMessage);

	/**
	 * Tìm AiMessage theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return AiMessage tìm thấy, hoặc null
	 */
	AiMessage find(Object id);

	/**
	 * Lấy tất cả AiMessage.
	 * @author Nhom 6
	 * @return danh sách AiMessage
	 */
	List<AiMessage> findAll();

	/**
	 * Lấy AiMessage theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách AiMessage trong khoảng
	 */
	List<AiMessage> findRange(int[] range);

	/**
	 * Đếm số AiMessage.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
