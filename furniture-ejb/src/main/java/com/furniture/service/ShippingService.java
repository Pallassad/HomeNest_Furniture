//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingService.java
//  Purpose			:	Tinh phi giao hang theo tinh (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Viet nghiep vu that: tinh phi giao, cau hinh vung
//						va tinh thuoc vung (F7, UC27)
//  ChangedSign		:	@nhat

package com.furniture.service;

import com.furniture.dto.ShippingQuote;
import com.furniture.dto.ZoneForm;
import com.furniture.entity.ShippingZone;
import com.furniture.entity.ShippingZoneProvince;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.TextUtil;
import com.furniture.util.VnAdmin;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Tính phí giao hàng và cấu hình vùng giao (Nhóm 3, F7).
 *
 * Quy tắc:
 *  - Mỗi tỉnh thuộc đúng 1 vùng (uq_szp_province); tên tỉnh phải có
 *    trong VnAdmin (34 tỉnh sau sắp xếp 2025).
 *  - Phí giao = fee của vùng; miễn phí khi tiền hàng >= free_ship_min.
 *  - Vùng đã có đơn hàng / hợp đồng thuê dùng thì không xóa được.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class ShippingService implements ShippingServiceLocal {

	private static final int MAX_NAME = 100;

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Phí giao của tỉnh cho đơn có tổng tiền hàng amount.
	 * @author Nguyen Si Minh Nhat
	 * @param province tỉnh nhận hàng
	 * @param amount tổng tiền hàng (subtotal)
	 * @return vùng giao và phí giao
	 */
	@Override
	public ShippingQuote quote(String province, BigDecimal amount) {
		List<ShippingZone> list = em.createQuery("SELECT p.zone FROM"
				+ " ShippingZoneProvince p WHERE p.province = :p",
				ShippingZone.class)
				.setParameter("p", TextUtil.trimToNull(province))
				.getResultList();
		ShippingZone z;
		boolean free;

		if (list.isEmpty()) {
			throw new BusinessException("error.shipping.noZone");
		}
		z = list.get(0);
		free = z.getFreeShipMin() != null && amount != null
				&& amount.compareTo(z.getFreeShipMin()) >= 0;
		return new ShippingQuote(z.getId(), free ? BigDecimal.ZERO
				: z.getFee(), free);
	}

	/**
	 * Mọi vùng kèm danh sách tỉnh, xếp theo phí tăng dần.
	 * @author Nguyen Si Minh Nhat
	 * @return danh sách vùng
	 */
	@Override
	public List<ShippingZone> listZones() {
		return em.createQuery("SELECT DISTINCT z FROM ShippingZone z"
				+ " LEFT JOIN FETCH z.provinces ORDER BY z.fee, z.name",
				ShippingZone.class).getResultList();
	}

	/**
	 * Tìm vùng theo mã, kèm danh sách tỉnh.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã vùng
	 * @return vùng, hoặc null
	 */
	@Override
	public ShippingZone findZone(Long id) {
		ShippingZone z = id == null ? null : em.find(ShippingZone.class, id);

		if (z != null) {
			z.getProvinces().size();
		}
		return z;
	}

	/**
	 * Tỉnh nào đang thuộc vùng nào.
	 * @author Nguyen Si Minh Nhat
	 * @return tên tỉnh -> tên vùng
	 */
	@Override
	public Map<String, String> provinceZones() {
		Map<String, String> out = new HashMap<>();

		for (Object[] row : em.createQuery("SELECT p.province, p.zone.name"
				+ " FROM ShippingZoneProvince p", Object[].class)
				.getResultList()) {
			out.put((String) row[0], (String) row[1]);
		}
		return out;
	}

	/**
	 * Thêm hoặc sửa vùng; tỉnh đang thuộc vùng khác được chuyển sang.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã vùng, null khi thêm
	 * @param form dữ liệu form
	 * @return vùng đã lưu
	 */
	@Override
	public ShippingZone saveZone(Long id, ZoneForm form) {
		ShippingZone z = id == null ? new ShippingZone() : requireZone(id);
		Map<String, String> errors = new LinkedHashMap<>();
		BigDecimal fee;
		BigDecimal freeMin;

		form.normalize();
		if (form.getName() == null) {
			errors.put("name", "error.shipping.nameRequired");
		} else if (form.getName().length() > MAX_NAME) {
			errors.put("name", "error.shipping.nameTooLong");
		} else if (em.createQuery("SELECT COUNT(x) FROM ShippingZone x"
				+ " WHERE LOWER(x.name) = :n AND x.id <> :id", Long.class)
				.setParameter("n", form.getName().toLowerCase())
				.setParameter("id", id == null ? 0L : id)
				.getSingleResult() > 0) {
			errors.put("name", "error.shipping.nameTaken");
		}
		fee = CatalogUtil.parseMoney(form.getFee());
		if (fee == null) {
			errors.put("fee", "error.shipping.fee");
		}
		freeMin = CatalogUtil.parseMoney(form.getFreeShipMin());
		if (form.getFreeShipMin() != null
				&& (freeMin == null || freeMin.signum() <= 0)) {
			errors.put("freeShipMin", "error.shipping.freeShipMin");
		}
		if (form.getProvinces().stream()
				.anyMatch(p -> !VnAdmin.isProvince(p))) {
			errors.put("provinces", "error.validation");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		z.setName(form.getName());
		z.setFee(fee);
		z.setFreeShipMin(freeMin);
		if (id == null) {
			em.persist(z);
		}
		em.flush();
		moveProvinces(z, form);
		return z;
	}

	/**
	 * Xóa vùng chưa được dùng.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã vùng
	 * @return tên vùng đã xóa
	 */
	@Override
	public String deleteZone(Long id) {
		ShippingZone z = requireZone(id);

		for (String entity : new String[] {"Orders", "Rental"}) {
			if (em.createQuery("SELECT COUNT(x) FROM " + entity
					+ " x WHERE x.shippingZone.id = :id", Long.class)
					.setParameter("id", id).getSingleResult() > 0) {
				throw new BusinessException("error.shipping.zoneInUse");
			}
		}
		em.remove(z);
		return z.getName();
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Gán đúng các tỉnh đã chọn cho vùng: bỏ tỉnh không chọn, gỡ tỉnh
	 * được chọn khỏi vùng khác rồi thêm vào vùng này.
	 * @author Nguyen Si Minh Nhat
	 * @param z vùng đã lưu (có id)
	 * @param form dữ liệu form
	 */
	private void moveProvinces(ShippingZone z, ZoneForm form) {
		List<ShippingZoneProvince> own = z.getProvinces();

		own.removeIf(p -> !form.getProvinces().contains(p.getProvince()));
		if (!form.getProvinces().isEmpty()) {
			em.createQuery("DELETE FROM ShippingZoneProvince p WHERE"
					+ " p.province IN :ps AND p.zone.id <> :id")
					.setParameter("ps", form.getProvinces())
					.setParameter("id", z.getId()).executeUpdate();
			// Lệnh DELETE hàng loạt không cập nhật cache của JPA: bỏ cache
			// vùng để vùng cũ không còn hiện tỉnh vừa chuyển đi.
			em.getEntityManagerFactory().getCache()
					.evict(ShippingZone.class);
		}
		for (String name : form.getProvinces()) {
			if (own.stream().noneMatch(p -> p.getProvince().equals(name))) {
				ShippingZoneProvince p = new ShippingZoneProvince();
				p.setZone(z);
				p.setProvince(name);
				own.add(p);
			}
		}
		em.flush();
	}

	/**
	 * Lấy vùng, không có thì báo lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã vùng
	 * @return vùng
	 */
	private ShippingZone requireZone(Long id) {
		ShippingZone z = findZone(id);

		if (z == null) {
			throw new BusinessException("error.shipping.zoneNotFound");
		}
		return z;
	}
}
