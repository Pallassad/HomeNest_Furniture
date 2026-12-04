//---------------------------- MAIN ----------------------------//
//  Filename		:	CartItemFacade.java
//  Purpose			:	Session Bean CRUD cho entity CartItem
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.CartItem;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity CartItem.
 * @author Nhom 6
 */
@Stateless
public class CartItemFacade extends AbstractFacade<CartItem>
		implements CartItemFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity CartItem.
	 * @author Nhom 6
	 */
	public CartItemFacade() {
		super(CartItem.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
