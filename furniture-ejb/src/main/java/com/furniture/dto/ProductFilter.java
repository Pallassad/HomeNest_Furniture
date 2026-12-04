//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductFilter.java
//  Purpose			:	Bo loc trang san pham cua khach (F2, UC04)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;


/**
 * Bộ lọc trang Sản phẩm của khách: từ khóa, danh mục, không gian, phong
 * cách, khoảng giá, cách sắp xếp. Giá giữ dạng chuỗi như trên URL; EJB
 * đọc thành số, sai thì bỏ qua điều kiện đó.
 * @author Nguyen Van Dang
 */
public class ProductFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Sắp xếp: mới nhất (mặc định) hoặc theo tên A-Z. */
	public static final String SORT_NEW = "new";
	public static final String SORT_NAME = "name";

	private String keyword;
	private Long categoryId;
	private Long spaceId;
	private String style;
	private String minPrice;
	private String maxPrice;
	private String sort = SORT_NEW;

	/**
	 * Có đang lọc gì không (để hiện nút Bỏ lọc).
	 * @author Nguyen Van Dang
	 * @return true nếu có ít nhất 1 điều kiện
	 */
	public boolean isActive() {
		return keyword != null || categoryId != null || spaceId != null
				|| style != null || minPrice != null || maxPrice != null;
	}


	// ---- Getter / Setter ----
	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public Long getSpaceId() {
		return spaceId;
	}

	public void setSpaceId(Long spaceId) {
		this.spaceId = spaceId;
	}

	public String getStyle() {
		return style;
	}

	public void setStyle(String style) {
		this.style = style;
	}

	public String getMinPrice() {
		return minPrice;
	}

	public void setMinPrice(String minPrice) {
		this.minPrice = minPrice;
	}

	public String getMaxPrice() {
		return maxPrice;
	}

	public void setMaxPrice(String maxPrice) {
		this.maxPrice = maxPrice;
	}

	public String getSort() {
		return sort;
	}

	public void setSort(String sort) {
		this.sort = sort;
	}
}
