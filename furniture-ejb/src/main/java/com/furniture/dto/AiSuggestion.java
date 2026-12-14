//---------------------------- MAIN ----------------------------//
//  Filename		:	AiSuggestion.java
//  Purpose			:	Mot mon goi y cua AI trong ai_messages (F8)
//  Create date		:	13/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;


/**
 * Món AI gợi ý. Bốn trường đầu được lưu ở suggested_products (JSON);
 * các trường còn lại luôn do server đọc từ CSDL theo variantId,
 * không bao giờ lấy từ AI.
 * @author Pham Nhut Gia Huy
 */
public class AiSuggestion implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long productId;
	private final Long variantId;
	private final int qty;
	private final String reason;

	private String name;
	private String variantLabel;
	private BigDecimal price;
	private String slug;
	private String imageUrl;
	private boolean available;
	private boolean found;

	/**
	 * Tạo món gợi ý.
	 * @author Pham Nhut Gia Huy
	 * @param productId mã sản phẩm
	 * @param variantId mã biến thể
	 * @param qty số lượng
	 * @param reason lý do AI viết (có thể null)
	 */
	public AiSuggestion(Long productId, Long variantId, int qty,
			String reason) {
		this.productId = productId;
		this.variantId = variantId;
		this.qty = qty;
		this.reason = reason;
	}

	/**
	 * Tổng tiền các món còn bán được.
	 * @author Pham Nhut Gia Huy
	 * @param items danh sách món đã điền dữ liệu từ CSDL
	 * @return tổng tiền (giá × số lượng)
	 */
	public static BigDecimal total(List<AiSuggestion> items) {
		return items.stream().filter(AiSuggestion::isAvailable)
				.map(AiSuggestion::getLineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	/**
	 * Thành tiền của dòng.
	 * @author Pham Nhut Gia Huy
	 * @return giá × số lượng (0 nếu biến thể không còn)
	 */
	public BigDecimal getLineTotal() {
		return price == null ? BigDecimal.ZERO
				: price.multiply(BigDecimal.valueOf(qty));
	}

	/**
	 * Điền dữ liệu hiển thị lấy từ CSDL.
	 * @author Pham Nhut Gia Huy
	 * @param name tên sản phẩm
	 * @param variantLabel mô tả biến thể
	 * @param price giá hiện tại
	 * @param slug slug sản phẩm
	 * @param imageUrl ảnh đại diện
	 * @param available còn bán được
	 */
	public void fill(String name, String variantLabel, BigDecimal price,
			String slug, String imageUrl, boolean available) {
		this.name = name;
		this.variantLabel = variantLabel;
		this.price = price;
		this.slug = slug;
		this.imageUrl = imageUrl;
		this.available = available;
		this.found = true;
	}

	public Long getProductId() {
		return productId;
	}

	public Long getVariantId() {
		return variantId;
	}

	public int getQty() {
		return qty;
	}

	public String getReason() {
		return reason;
	}

	public String getName() {
		return name;
	}

	public String getVariantLabel() {
		return variantLabel;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public String getSlug() {
		return slug;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public boolean isAvailable() {
		return available;
	}

	public boolean isFound() {
		return found;
	}
}
