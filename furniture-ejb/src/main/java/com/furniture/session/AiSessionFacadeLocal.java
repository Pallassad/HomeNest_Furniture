//---------------------------- MAIN ----------------------------//
//  Filename		:	AiSessionFacadeLocal.java
//  Purpose			:	Interface @Local cho AiSessionFacade (CRUD
//						AiSession)
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.AiSession;
import jakarta.ejb.Local;
import java.util.List;


/**
 * Interface @Local của Session Bean AiSessionFacade.
 * @author Nhom 6
 */
@Local
public interface AiSessionFacadeLocal {

	/**
	 * Thêm mới một AiSession.
	 * @author Nhom 6
	 * @param aiSession AiSession cần thêm
	 */
	void create(AiSession aiSession);

	/**
	 * Cập nhật một AiSession.
	 * @author Nhom 6
	 * @param aiSession AiSession đã sửa
	 * @return AiSession sau khi cập nhật
	 */
	AiSession edit(AiSession aiSession);

	/**
	 * Xóa một AiSession.
	 * @author Nhom 6
	 * @param aiSession AiSession cần xóa
	 */
	void remove(AiSession aiSession);

	/**
	 * Tìm AiSession theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return AiSession tìm thấy, hoặc null
	 */
	AiSession find(Object id);

	/**
	 * Lấy tất cả AiSession.
	 * @author Nhom 6
	 * @return danh sách AiSession
	 */
	List<AiSession> findAll();

	/**
	 * Lấy AiSession theo khoảng (phân trang).
	 * @author Nhom 6
	 * @param range mảng {từ, đến}, không gồm "đến"
	 * @return danh sách AiSession trong khoảng
	 */
	List<AiSession> findRange(int[] range);

	/**
	 * Đếm số AiSession.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	int count();
}
