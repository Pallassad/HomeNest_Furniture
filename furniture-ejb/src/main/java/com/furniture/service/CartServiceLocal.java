//---------------------------- MAIN ----------------------------//
//  Filename		:	CartServiceLocal.java
//  Purpose			:	Interface @Local cua CartService (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Them xem gio, them, sua so luong, xoa, dem mon (F6)
//  ChangedSign		:	@nhat

package com.furniture.service;

import com.furniture.dto.CartLine;
import com.furniture.entity.CartItem;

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

	/** Số lượng tối đa của 1 món trong giỏ (ck_cart_qty). */
	int MAX_QTY = 99;

	/**
	 * Thêm nhiều món vào giỏ một lần (nút "Thêm tất cả vào giỏ"
	 * của F8). Món đã có thì cộng dồn, tối đa 99 mỗi món.
	 * @author Nhom 6
	 * @param userId mã khách hàng
	 * @param lines các dòng cần thêm
	 */
	void addItems(Long userId, List<CartLine> lines);

	// @nhat: giỏ hàng của khách
	/**
	 * Các món trong giỏ, kèm biến thể và sản phẩm (giá đọc lại mỗi lần).
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @return các dòng giỏ, mới thêm trước
	 */
	List<CartItem> list(Long userId);

	/**
	 * Thêm 1 món; đã có thì cộng dồn (tối đa 99, không quá tồn kho).
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param variantId mã biến thể
	 * @param qty số lượng thêm
	 * @return tổng số món trong giỏ sau khi thêm
	 */
	int add(Long userId, Long variantId, int qty);

	/**
	 * Đổi số lượng 1 món; 0 là xóa khỏi giỏ.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param variantId mã biến thể
	 * @param qty số lượng mới (0–99)
	 * @return tổng số món trong giỏ sau khi đổi
	 */
	int update(Long userId, Long variantId, int qty);

	/**
	 * Tổng số món (cộng số lượng) trong giỏ, cho đầu trang.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @return tổng số lượng
	 */
	int count(Long userId);
}
