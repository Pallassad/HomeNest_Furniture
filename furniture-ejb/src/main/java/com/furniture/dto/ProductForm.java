//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductForm.java
//  Purpose			:	Du lieu form Them / Sua san pham (F2)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.Product;
import com.furniture.entity.Space;

import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Set;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form Thêm / Sửa sản phẩm. Số bảo hành giữ dạng chuỗi như
 * người dùng gõ để EJB báo lỗi đúng ô.
 * @author Nguyen Van Dang
 */
public class ProductForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long categoryId;
	private Long brandId;
	private String name;
	private String description;
	private String style;
	private String warrantyMonths = "12";
	private String status = "ACTIVE";
	private Set<Long> spaceIds = new LinkedHashSet<>();

	/**
	 * Đổ dữ liệu sản phẩm có sẵn vào form sửa.
	 * @author Nguyen Van Dang
	 * @param p sản phẩm cần sửa
	 * @return form đã điền sẵn
	 */
	public static ProductForm from(Product p) {
		ProductForm f = new ProductForm();

		f.categoryId = p.getCategory().getId();
		f.brandId = p.getBrand() == null ? null : p.getBrand().getId();
		f.name = p.getName();
		f.description = p.getDescription();
		f.style = p.getStyle();
		f.warrantyMonths = String.valueOf(p.getWarrantyMonths());
		f.status = p.getStatus();
		for (Space s : p.getSpaces()) {
			f.spaceIds.add(s.getId());
		}
		return f;
	}

	/**
	 * Cắt khoảng trắng 2 đầu; ô trống thành null.
	 * @author Nguyen Van Dang
	 */
	public void normalize() {
		name = trimToNull(name);
		description = trimToNull(description);
		style = trimToNull(style);
		warrantyMonths = trimToNull(warrantyMonths);
		status = trimToNull(status);
	}


	// ---- Getter / Setter ----
	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public Long getBrandId() {
		return brandId;
	}

	public void setBrandId(Long brandId) {
		this.brandId = brandId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getStyle() {
		return style;
	}

	public void setStyle(String style) {
		this.style = style;
	}

	public String getWarrantyMonths() {
		return warrantyMonths;
	}

	public void setWarrantyMonths(String warrantyMonths) {
		this.warrantyMonths = warrantyMonths;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Set<Long> getSpaceIds() {
		return spaceIds;
	}

	public void setSpaceIds(Set<Long> spaceIds) {
		this.spaceIds = spaceIds;
	}
}
