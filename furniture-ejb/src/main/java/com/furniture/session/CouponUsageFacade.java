//---------------------------- MAIN ----------------------------//
//  Filename		:	CouponUsageFacade.java
//  Purpose			:	Session Bean CRUD cho entity CouponUsage
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.CouponUsage;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity CouponUsage.
 * @author Nhom 6
 */
@Stateless
public class CouponUsageFacade extends AbstractFacade<CouponUsage>
		implements CouponUsageFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity CouponUsage.
	 * @author Nhom 6
	 */
	public CouponUsageFacade() {
		super(CouponUsage.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
