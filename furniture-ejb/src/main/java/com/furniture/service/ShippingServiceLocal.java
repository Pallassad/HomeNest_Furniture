//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingServiceLocal.java
//  Purpose			:	Interface @Local cua ShippingService (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Them cac method cau hinh vung giao hang (F7, UC27)
//  ChangedSign		:	@nhat

package com.furniture.service;

import com.furniture.dto.ShippingQuote;
import com.furniture.dto.ZoneForm;
import com.furniture.entity.ShippingZone;

import jakarta.ejb.Local;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * Interface @Local: Tính phí giao hàng theo tỉnh (Nhóm 3, F7).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nhom 6
 */
@Local
public interface ShippingServiceLocal {

	/**
	 * Phí giao = fee của vùng chứa tỉnh; miễn phí khi amount
	 * >= free_ship_min. Tỉnh chưa thuộc vùng nào thì ném
	 * BusinessException ("error.shipping.noZone").
	 * @author Nhom 6
	 * @param province tỉnh nhận hàng
	 * @param amount tổng tiền hàng (subtotal)
	 * @return vùng giao và phí giao
	 */
	ShippingQuote quote(String province, BigDecimal amount);

	// @nhat: cấu hình vùng giao hàng
	/**
	 * Mọi vùng kèm danh sách tỉnh, xếp theo phí tăng dần.
	 * @author Nguyen Si Minh Nhat
	 * @return danh sách vùng
	 */
	List<ShippingZone> listZones();

	/**
	 * Tìm vùng theo mã, kèm danh sách tỉnh.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã vùng
	 * @return vùng, hoặc null
	 */
	ShippingZone findZone(Long id);

	/**
	 * Tỉnh nào đang thuộc vùng nào.
	 * @author Nguyen Si Minh Nhat
	 * @return tên tỉnh -> tên vùng
	 */
	Map<String, String> provinceZones();

	/**
	 * Thêm hoặc sửa vùng. Tỉnh đang thuộc vùng khác được chuyển sang
	 * vùng này (mỗi tỉnh thuộc đúng 1 vùng).
	 * @author Nguyen Si Minh Nhat
	 * @param id mã vùng, null khi thêm
	 * @param form dữ liệu form
	 * @return vùng đã lưu
	 */
	ShippingZone saveZone(Long id, ZoneForm form);

	/**
	 * Xóa vùng; đã có đơn hàng / hợp đồng thuê dùng vùng thì báo lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã vùng
	 * @return tên vùng đã xóa
	 */
	String deleteZone(Long id);
}
