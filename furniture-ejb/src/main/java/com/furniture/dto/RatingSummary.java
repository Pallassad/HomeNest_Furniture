//---------------------------- MAIN ----------------------------//
//  Filename		:	RatingSummary.java
//  Purpose			:	Diem danh gia trung binh va so luot cua mot san
//						pham (F10 cung cap cho F2)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	14/12/2026
//  Content			:	Them RatingSummary.of (chuyen tu ReviewServiceLocal)
//  ChangedSign		:	@vy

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

	/**
	 * Tính điểm trung bình từ số đếm theo sao, không truy vấn CSDL.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param counts mảng 6 phần tử, chỉ số 1..5 là số lượt mỗi mức sao
	 * @return điểm trung bình và tổng số lượt
	 */
	public static RatingSummary of(long[] counts) {
		long count = 0;
		long sum = 0;
		for (int i = 1; i <= 5; i++) {
			count += counts[i];
			sum += i * counts[i];
		}
		return count == 0 ? new RatingSummary(0, 0)
				: new RatingSummary((double) sum / count, count);
	}

	public double getAverage() {
		return average;
	}

	public long getCount() {
		return count;
	}
}
