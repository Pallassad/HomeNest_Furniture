//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingZoneProvinceFacade.java
//  Purpose			:	Session Bean CRUD cho entity
//						ShippingZoneProvince
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.ShippingZoneProvince;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity ShippingZoneProvince.
 * @author Nhom 6
 */
@Stateless
public class ShippingZoneProvinceFacade
		extends AbstractFacade<ShippingZoneProvince>
		implements ShippingZoneProvinceFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity ShippingZoneProvince.
	 * @author Nhom 6
	 */
	public ShippingZoneProvinceFacade() {
		super(ShippingZoneProvince.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
