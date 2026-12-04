//---------------------------- MAIN ----------------------------//
//  Filename		:	ReviewServiceLocal.java
//  Purpose			:	Interface @Local cua ReviewService (Nhom 4)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.RatingSummary;

import jakarta.ejb.Local;


/**
 * Interface @Local: Nghiệp vụ đánh giá sản phẩm (Nhóm 4, F10).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nhom 6
 */
@Local
public interface ReviewServiceLocal {

	/**
	 * Điểm trung bình và số lượt đánh giá VISIBLE của sản phẩm,
	 * cho trang chi tiết sản phẩm. Nhóm 2 (F2) gọi.
	 * @author Nhom 6
	 * @param productId mã sản phẩm
	 * @return điểm trung bình và số lượt
	 */
	RatingSummary summary(Long productId);
}
