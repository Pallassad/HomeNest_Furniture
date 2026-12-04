//---------------------------- MAIN ----------------------------//
//  Filename		:	OrderFacade.java
//  Purpose			:	Session Bean CRUD cho entity Order
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Order;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Order.
 * @author Nhom 6
 */
@Stateless
public class OrderFacade extends AbstractFacade<Order>
		implements OrderFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Order.
	 * @author Nhom 6
	 */
	public OrderFacade() {
		super(Order.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
