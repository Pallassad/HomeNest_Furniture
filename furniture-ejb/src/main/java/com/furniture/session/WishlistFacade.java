//---------------------------- MAIN ----------------------------//
//  Filename		:	WishlistFacade.java
//  Purpose			:	Session Bean CRUD cho entity Wishlist
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Wishlist;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Wishlist.
 * @author Nhom 6
 */
@Stateless
public class WishlistFacade extends AbstractFacade<Wishlist>
		implements WishlistFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Wishlist.
	 * @author Nhom 6
	 */
	public WishlistFacade() {
		super(Wishlist.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
