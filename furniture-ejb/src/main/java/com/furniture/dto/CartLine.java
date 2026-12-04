//---------------------------- MAIN ----------------------------//
//  Filename		:	CartLine.java
//  Purpose			:	Mot dong hang (bien the + so luong) truyen giua
//						cac nhom: goi y AI, tach combo, them vao gio
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;


/**
 * Một dòng hàng gồm biến thể và số lượng.
 * Dùng cho ProductCatalog.comboLines (Nhóm 2) và CartService.addItems
 * (Nhóm 3, F8 gọi). Không mang giá: giá luôn đọc lại lúc thanh toán.
 * @author Nhom 6
 */
public class CartLine implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long variantId;
	private final int qty;

	/**
	 * Tạo một dòng hàng.
	 * @author Nhom 6
	 * @param variantId mã biến thể (product_variants.id)
	 * @param qty số lượng (từ 1)
	 */
	public CartLine(Long variantId, int qty) {
		this.variantId = variantId;
		this.qty = qty;
	}

	public Long getVariantId() {
		return variantId;
	}

	public int getQty() {
		return qty;
	}

	@Override
	public String toString() {
		return "CartLine[variantId=" + variantId + ", qty=" + qty + "]";
	}
}
