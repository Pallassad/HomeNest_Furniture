//---------------------------- MAIN ----------------------------//
//  Filename		:	RatingSummary.java
//  Purpose			:	Diem danh gia trung binh va so luot cua mot san
//						pham (F10 cung cap cho F2)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;


/**
 * Kết quả của ReviewService.summary. Chỉ tính đánh giá VISIBLE.
 * Chưa có đánh giá nào thì average = 0 và count = 0.
 * @author Nhom 6
 */
public class RatingSummary implements Serializable {

	private static final long serialVersionUID = 1L;

	private final double average;
	private final long count;

	/**
	 * Tạo kết quả tổng hợp đánh giá.
	 * @author Nhom 6
	 * @param average điểm trung bình (0 đến 5)
	 * @param count số lượt đánh giá
	 */
	public RatingSummary(double average, long count) {
		this.average = average;
		this.count = count;
	}

	public double getAverage() {
		return average;
	}

	public long getCount() {
		return count;
	}
}
