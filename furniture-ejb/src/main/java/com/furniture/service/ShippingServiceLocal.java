//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingServiceLocal.java
//  Purpose			:	Interface @Local cua ShippingService (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.ShippingQuote;

import jakarta.ejb.Local;

import java.math.BigDecimal;


/**
 * Interface @Local: Tính phí giao hàng theo tỉnh (Nhóm 3, F7).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nhom 6
 */
@Local
public interface ShippingServiceLocal {

	/**
	 * Phí giao = fee của vùng chứa tỉnh; miễn phí khi amount
	 * >= free_ship_min. Tỉnh chưa thuộc vùng nào thì ném
	 * BusinessException ("error.shipping.noZone").
	 * @author Nhom 6
	 * @param province tỉnh nhận hàng
	 * @param amount tổng tiền hàng (subtotal)
	 * @return vùng giao và phí giao
	 */
	ShippingQuote quote(String province, BigDecimal amount);
}
