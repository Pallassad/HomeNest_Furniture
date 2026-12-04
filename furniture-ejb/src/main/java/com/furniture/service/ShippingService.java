//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingService.java
//  Purpose			:	Tinh phi giao hang theo tinh (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.ShippingQuote;
import com.furniture.exception.BusinessException;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;


/**
 * Tính phí giao hàng theo tỉnh (Nhóm 3, F7).
 * BẢN KHUNG: method chưa làm ném BusinessException
 * ("error.notImplemented") để nhóm khác code song song.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class ShippingService implements ShippingServiceLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Phí giao = fee của vùng chứa tỉnh; miễn phí khi amount
	 * >= free_ship_min. Tỉnh chưa thuộc vùng nào thì ném
	 * BusinessException ("error.shipping.noZone").
	 * TODO Nhóm 3 (F7): viết nghiệp vụ thật.
	 * @author Nhom 6
	 * @param province tỉnh nhận hàng
	 * @param amount tổng tiền hàng (subtotal)
	 * @return vùng giao và phí giao
	 */
	@Override
	public ShippingQuote quote(String province, BigDecimal amount) {
		// Chức năng này đang được phát triển.
		throw new BusinessException("error.notImplemented");
	}
}
