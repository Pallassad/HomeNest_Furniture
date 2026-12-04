//---------------------------- MAIN ----------------------------//
//  Filename		:	AdviceProduct.java
//  Purpose			:	San pham dang ban, gon nhe, gui kem cau hoi cho
//						AI tu van (F8)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * Một biến thể đang bán, kết quả của ProductCatalog.searchForAdvice.
 * F8 chuyển danh sách này thành JSON gửi cho AI; AI chỉ được gợi ý
 * trong danh sách này.
 * ĐOÁN: chọn các trường AI cần để gợi ý; Nhóm 2 có thể thêm bớt.
 * @author Nhom 6
 */
public class AdviceProduct implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long productId;
	private final Long variantId;
	private final String name;
	private final String variantDesc;
	private final String style;
	private final BigDecimal price;
	private final int stock;

	/**
	 * Tạo một dòng sản phẩm gợi ý.
	 * @author Nhom 6
	 * @param productId mã sản phẩm
	 * @param variantId mã biến thể
	 * @param name tên sản phẩm
	 * @param variantDesc mô tả biến thể (màu, chất liệu, kích thước)
	 * @param style phong cách (có thể null)
	 * @param price giá bán hiện tại (VND)
	 * @param stock số lượng còn trong kho
	 */
	public AdviceProduct(Long productId, Long variantId, String name,
			String variantDesc, String style, BigDecimal price, int stock) {
		this.productId = productId;
		this.variantId = variantId;
		this.name = name;
		this.variantDesc = variantDesc;
		this.style = style;
		this.price = price;
		this.stock = stock;
	}

	public Long getProductId() {
		return productId;
	}

	public Long getVariantId() {
		return variantId;
	}

	public String getName() {
		return name;
	}

	public String getVariantDesc() {
		return variantDesc;
	}

	public String getStyle() {
		return style;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public int getStock() {
		return stock;
	}
}
