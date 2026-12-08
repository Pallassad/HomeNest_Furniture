//---------------------------- MAIN ----------------------------//
//  Filename		:	ZoneForm.java
//  Purpose			:	Du lieu form Them / Sua vung giao hang (F7)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.ShippingZone;
import com.furniture.entity.ShippingZoneProvince;

import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Set;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form vùng giao hàng: tên, phí, mức miễn phí và các tỉnh.
 * @author Nguyen Si Minh Nhat
 */
public class ZoneForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private String name;
	private String fee;
	private String freeShipMin;
	private Set<String> provinces = new LinkedHashSet<>();

	/**
	 * Đổ dữ liệu vùng có sẵn vào form sửa.
	 * @author Nguyen Si Minh Nhat
	 * @param z vùng cần sửa
	 * @return form đã điền sẵn
	 */
	public static ZoneForm from(ShippingZone z) {
		ZoneForm f = new ZoneForm();

		f.name = z.getName();
		f.fee = z.getFee().toPlainString();
		f.freeShipMin = z.getFreeShipMin() == null ? null
				: z.getFreeShipMin().toPlainString();
		for (ShippingZoneProvince p : z.getProvinces()) {
			f.provinces.add(p.getProvince());
		}
		return f;
	}

	/**
	 * Cắt khoảng trắng, ô trống thành null.
	 * @author Nguyen Si Minh Nhat
	 */
	public void normalize() {
		name = trimToNull(name);
		fee = trimToNull(fee);
		freeShipMin = trimToNull(freeShipMin);
	}


	// ---- Getter / Setter ----
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getFee() {
		return fee;
	}

	public void setFee(String fee) {
		this.fee = fee;
	}

	public String getFreeShipMin() {
		return freeShipMin;
	}

	public void setFreeShipMin(String freeShipMin) {
		this.freeShipMin = freeShipMin;
	}

	public Set<String> getProvinces() {
		return provinces;
	}

	public void setProvinces(Set<String> provinces) {
		this.provinces = provinces;
	}
}
