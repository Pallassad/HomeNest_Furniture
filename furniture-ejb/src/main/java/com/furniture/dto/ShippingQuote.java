//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingQuote.java
//  Purpose			:	Ket qua tinh phi giao hang theo tinh (F7)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * Kết quả của ShippingService.quote.
 * ĐOÁN: trả thêm zoneId vì orders.shipping_zone_id cần nó; spec chỉ
 * ghi "phí giao".
 * @author Nhom 6
 */
public class ShippingQuote implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long zoneId;
	private final BigDecimal fee;
	private final boolean freeShip;

	/**
	 * Tạo kết quả tính phí giao.
	 * @author Nhom 6
	 * @param zoneId mã vùng giao hàng (shipping_zones.id)
	 * @param fee phí giao (VND), bằng 0 khi được miễn phí
	 * @param freeShip true nếu đơn đủ mức free_ship_min
	 */
	public ShippingQuote(Long zoneId, BigDecimal fee, boolean freeShip) {
		this.zoneId = zoneId;
		this.fee = fee;
		this.freeShip = freeShip;
	}

	public Long getZoneId() {
		return zoneId;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public boolean isFreeShip() {
		return freeShip;
	}
}
