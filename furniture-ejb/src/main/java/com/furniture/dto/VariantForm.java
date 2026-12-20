//---------------------------- MAIN ----------------------------//
//  Filename		:	VariantForm.java
//  Purpose			:	Du lieu form Them / Sua bien the san pham (F2)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	04/12/2026
//  Content			:	Thay o dimensions bang 3 o dai, ngang, cao (cm)
//  ChangedSign		:	@huy

package com.furniture.dto;

import com.furniture.entity.ProductVariant;

import java.io.Serializable;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form biến thể. Không có ô tồn kho: tồn kho chỉ đổi qua
 * phiếu nhập (F4) và đơn hàng (F6) bằng ProductCatalog.adjustStock.
 * @author Nguyen Van Dang
 */
public class VariantForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private String sku;
	private String color;
	private String material;
	private String length;
	private String width;
	private String height;
	private String price;
	private String status = "ACTIVE";

	/**
	 * Đổ dữ liệu biến thể có sẵn vào form sửa.
	 * @author Nguyen Van Dang
	 * @param v biến thể cần sửa
	 * @return form đã điền sẵn
	 */
	public static VariantForm from(ProductVariant v) {
		VariantForm f = new VariantForm();

		f.id = v.getId();
		f.sku = v.getSku();
		f.color = v.getColor();
		f.material = v.getMaterial();
		f.length = toText(v.getLengthCm());
		f.width = toText(v.getWidthCm());
		f.height = toText(v.getHeightCm());
		f.price = v.getPrice().toPlainString();
		f.status = v.getStatus();
		return f;
	}

	/**
	 * Cắt khoảng trắng; SKU viết HOA để tránh trùng kiểu "ab-1" / "AB-1".
	 * @author Nguyen Van Dang
	 */
	public void normalize() {
		sku = trimToNull(sku);
		if (sku != null) {
			sku = sku.toUpperCase();
		}
		color = trimToNull(color);
		material = trimToNull(material);
		length = trimToNull(length);
		width = trimToNull(width);
		height = trimToNull(height);
		price = trimToNull(price);
		status = trimToNull(status);
	}

	/**
	 * Số -> chữ cho ô nhập (null giữ nguyên).
	 * @author Pham Nhut Gia Huy
	 * @param n số cần đổi
	 * @return chữ, hoặc null
	 */
	private static String toText(Integer n) {
		return n == null ? null : n.toString();
	}


	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSku() {
		return sku;
	}

	public void setSku(String sku) {
		this.sku = sku;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public String getMaterial() {
		return material;
	}

	public void setMaterial(String material) {
		this.material = material;
	}

	public String getLength() {
		return length;
	}

	public void setLength(String length) {
		this.length = length;
	}

	public String getWidth() {
		return width;
	}

	public void setWidth(String width) {
		this.width = width;
	}

	public String getHeight() {
		return height;
	}

	public void setHeight(String height) {
		this.height = height;
	}

	public String getPrice() {
		return price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
}
