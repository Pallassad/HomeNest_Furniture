//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteItemFacade.java
//  Purpose			:	Session Bean CRUD cho entity QuoteItem
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.QuoteItem;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity QuoteItem.
 * @author Nhom 6
 */
@Stateless
public class QuoteItemFacade extends AbstractFacade<QuoteItem>
		implements QuoteItemFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity QuoteItem.
	 * @author Nhom 6
	 */
	public QuoteItemFacade() {
		super(QuoteItem.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
