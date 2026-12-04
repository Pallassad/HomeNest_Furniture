//---------------------------- MAIN ----------------------------//
//  Filename		:	CartService.java
//  Purpose			:	Nghiep vu gio hang (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.CartLine;
import com.furniture.exception.BusinessException;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;


/**
 * Nghiệp vụ giỏ hàng (Nhóm 3, F6).
 * BẢN KHUNG: method chưa làm ném BusinessException
 * ("error.notImplemented") để nhóm khác code song song.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class CartService implements CartServiceLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Thêm nhiều món vào giỏ một lần (nút "Thêm tất cả vào giỏ"
	 * của F8). Món đã có thì cộng dồn, tối đa 99 mỗi món.
	 * TODO Nhóm 3 (F6): viết nghiệp vụ thật.
	 * @author Nhom 6
	 * @param userId mã khách hàng
	 * @param lines các dòng cần thêm
	 */
	@Override
	public void addItems(Long userId, List<CartLine> lines) {
		// Chức năng này đang được phát triển.
		throw new BusinessException("error.notImplemented");
	}
}
