//---------------------------- MAIN ----------------------------//
//  Filename		:	ShippingZoneFacade.java
//  Purpose			:	Session Bean CRUD cho entity ShippingZone
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.ShippingZone;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity ShippingZone.
 * @author Nhom 6
 */
@Stateless
public class ShippingZoneFacade extends AbstractFacade<ShippingZone>
		implements ShippingZoneFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity ShippingZone.
	 * @author Nhom 6
	 */
	public ShippingZoneFacade() {
		super(ShippingZone.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
