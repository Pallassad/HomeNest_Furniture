//---------------------------- MAIN ----------------------------//
//  Filename		:	CouponFacade.java
//  Purpose			:	Session Bean CRUD cho entity Coupon
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Coupon;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Coupon.
 * @author Nhom 6
 */
@Stateless
public class CouponFacade extends AbstractFacade<Coupon>
		implements CouponFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Coupon.
	 * @author Nhom 6
	 */
	public CouponFacade() {
		super(Coupon.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
