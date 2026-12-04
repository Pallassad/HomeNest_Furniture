//---------------------------- MAIN ----------------------------//
//  Filename		:	DeliveredItem.java
//  Purpose			:	Thong tin mot mon cua don da giao, cho danh gia
//						(F10) va bao hanh (F12)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * Kết quả của OrderService.findDeliveredItem.
 * ĐOÁN: spec ghi "trả về ngày giao". Trả thêm variantId và tên sản phẩm
 * để F12 tính hạn bảo hành (qua ProductCatalog.findVariant) mà không
 * phải đọc thẳng bảng order_items của Nhóm 3.
 * @author Nhom 6
 */
public class DeliveredItem implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long orderItemId;
	private final Long orderId;
	private final Long variantId;
	private final String productName;
	private final LocalDateTime deliveredAt;

	/**
	 * Tạo thông tin món đã giao.
	 * @author Nhom 6
	 * @param orderItemId mã dòng đơn (order_items.id)
	 * @param orderId mã đơn hàng
	 * @param variantId mã biến thể đã mua
	 * @param productName tên sản phẩm chụp lúc mua
	 * @param deliveredAt thời điểm giao (orders.delivered_at)
	 */
	public DeliveredItem(Long orderItemId, Long orderId, Long variantId,
			String productName, LocalDateTime deliveredAt) {
		this.orderItemId = orderItemId;
		this.orderId = orderId;
		this.variantId = variantId;
		this.productName = productName;
		this.deliveredAt = deliveredAt;
	}

	public Long getOrderItemId() {
		return orderItemId;
	}

	public Long getOrderId() {
		return orderId;
	}

	public Long getVariantId() {
		return variantId;
	}

	public String getProductName() {
		return productName;
	}

	public LocalDateTime getDeliveredAt() {
		return deliveredAt;
	}
}
