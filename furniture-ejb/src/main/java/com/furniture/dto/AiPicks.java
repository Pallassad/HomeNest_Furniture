//---------------------------- MAIN ----------------------------//
//  Filename		:	AiPicks.java
//  Purpose			:	Goi y du phong theo bo loc, khong goi AI (F8)
//  Create date		:	13/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;


/**
 * Gợi ý dự phòng: bộ lọc đã chuẩn hóa và các món tìm được.
 * @author Pham Nhut Gia Huy
 */
public class AiPicks implements Serializable {

	private static final long serialVersionUID = 1L;

	private final String group;
	private final String style;
	private final BigDecimal budget;
	private final List<AiSuggestion> items;

	/**
	 * Tạo kết quả dự phòng.
	 * @author Pham Nhut Gia Huy
	 * @param group nhóm không gian
	 * @param style phong cách (null = bất kỳ)
	 * @param budget ngân sách cả bộ (null = không giới hạn)
	 * @param items các món đã điền dữ liệu từ CSDL
	 */
	public AiPicks(String group, String style, BigDecimal budget,
			List<AiSuggestion> items) {
		this.group = group;
		this.style = style;
		this.budget = budget;
		this.items = items;
	}

	/**
	 * Tổng tiền các món còn bán được.
	 * @author Pham Nhut Gia Huy
	 * @return tổng tiền
	 */
	public BigDecimal getTotal() {
		return AiSuggestion.total(items);
	}

	/**
	 * Tổng vượt ngân sách (chỉ để cảnh báo).
	 * @author Pham Nhut Gia Huy
	 * @return true nếu có ngân sách và tổng lớn hơn
	 */
	public boolean isOverBudget() {
		return budget != null && getTotal().compareTo(budget) > 0;
	}

	public String getGroup() {
		return group;
	}

	public String getStyle() {
		return style;
	}

	public BigDecimal getBudget() {
		return budget;
	}

	public List<AiSuggestion> getItems() {
		return items;
	}
}
