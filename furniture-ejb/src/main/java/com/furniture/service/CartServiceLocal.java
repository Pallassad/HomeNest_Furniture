//---------------------------- MAIN ----------------------------//
//  Filename		:	CartServiceLocal.java
//  Purpose			:	Interface @Local cua CartService (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.CartLine;

import jakarta.ejb.Local;

import java.util.List;


/**
 * Interface @Local: Nghiệp vụ giỏ hàng (Nhóm 3, F6).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nhom 6
 */
@Local
public interface CartServiceLocal {

	/**
	 * Thêm nhiều món vào giỏ một lần (nút "Thêm tất cả vào giỏ"
	 * của F8). Món đã có thì cộng dồn, tối đa 99 mỗi món.
	 * @author Nhom 6
	 * @param userId mã khách hàng
	 * @param lines các dòng cần thêm
	 */
	void addItems(Long userId, List<CartLine> lines);
}
