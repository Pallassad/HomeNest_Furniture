//---------------------------- MAIN ----------------------------//
//  Filename		:	PaymentFacade.java
//  Purpose			:	Session Bean CRUD cho entity Payment
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Payment;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Payment.
 * @author Nhom 6
 */
@Stateless
public class PaymentFacade extends AbstractFacade<Payment>
		implements PaymentFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Payment.
	 * @author Nhom 6
	 */
	public PaymentFacade() {
		super(Payment.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
