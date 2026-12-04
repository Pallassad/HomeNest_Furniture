//---------------------------- MAIN ----------------------------//
//  Filename		:	ReviewService.java
//  Purpose			:	Nghiep vu danh gia san pham (Nhom 4)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.RatingSummary;
import com.furniture.exception.BusinessException;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Nghiệp vụ đánh giá sản phẩm (Nhóm 4, F10).
 * BẢN KHUNG: method chưa làm ném BusinessException
 * ("error.notImplemented") để nhóm khác code song song.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class ReviewService implements ReviewServiceLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Điểm trung bình và số lượt đánh giá VISIBLE của sản phẩm,
	 * cho trang chi tiết sản phẩm. Nhóm 2 (F2) gọi.
	 * TODO Nhóm 4 (F10): viết nghiệp vụ thật.
	 * @author Nhom 6
	 * @param productId mã sản phẩm
	 * @return điểm trung bình và số lượt
	 */
	@Override
	public RatingSummary summary(Long productId) {
		// Chức năng này đang được phát triển.
		throw new BusinessException("error.notImplemented");
	}
}
