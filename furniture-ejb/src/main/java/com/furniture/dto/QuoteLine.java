//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteLine.java
//  Purpose			:	Mot dong bao gia nhan vien nhap (F9)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;


/**
 * Một dòng báo giá do nhân viên nhập. Số lượng và đơn giá còn là chữ
 * để service tự kiểm tra và báo lỗi từng dòng.
 * @author Nguyen Ngoc Tuong Vy
 */
public class QuoteLine implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long variantId;
	private final String qty;
	private final String unitPrice;

	/**
	 * Tạo dòng báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param variantId mã biến thể (null nếu chưa chọn)
	 * @param qty số lượng nhập
	 * @param unitPrice đơn giá báo nhập
	 */
	public QuoteLine(Long variantId, String qty, String unitPrice) {
		this.variantId = variantId;
		this.qty = qty;
		this.unitPrice = unitPrice;
	}

	public Long getVariantId() {
		return variantId;
	}

	public String getQty() {
		return qty;
	}

	public String getUnitPrice() {
		return unitPrice;
	}
}
