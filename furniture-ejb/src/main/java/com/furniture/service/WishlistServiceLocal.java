//---------------------------- MAIN ----------------------------//
//  Filename		:	WishlistServiceLocal.java
//  Purpose			:	Interface @Local cua WishlistService (F6)
//  Create date		:	15/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.entity.Product;

import jakarta.ejb.Local;

import java.util.List;
import java.util.Set;


/**
 * Interface @Local: danh sách yêu thích của khách (Nhóm 3, F6).
 * @author Nguyen Si Minh Nhat
 */
@Local
public interface WishlistServiceLocal {

	/** Số sản phẩm tối đa trong danh sách yêu thích của 1 khách. */
	int MAX_ITEMS = 100;

	/**
	 * Mã các sản phẩm khách đã thích (để tô nút tim).
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @return tập mã sản phẩm
	 */
	Set<Long> productIds(Long userId);

	/**
	 * Các sản phẩm khách đã thích, mới thích trước. Có cả sản phẩm đã
	 * ngừng bán để khách biết và tự bỏ.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @return danh sách sản phẩm (đã nạp biến thể và ảnh)
	 */
	List<Product> list(Long userId);

	/**
	 * Thích / bỏ thích 1 sản phẩm. Chỉ thích được sản phẩm đang bán.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param productId mã sản phẩm
	 * @return true nếu sau khi gọi sản phẩm nằm trong danh sách
	 */
	boolean toggle(Long userId, Long productId);

	/**
	 * Bỏ 1 sản phẩm khỏi danh sách (không có thì thôi).
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param productId mã sản phẩm
	 */
	void remove(Long userId, Long productId);
}
