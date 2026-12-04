//---------------------------- MAIN ----------------------------//
//  Filename		:	ComboItemFacade.java
//  Purpose			:	Session Bean CRUD cho entity ComboItem
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.ComboItem;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity ComboItem.
 * @author Nhom 6
 */
@Stateless
public class ComboItemFacade extends AbstractFacade<ComboItem>
		implements ComboItemFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity ComboItem.
	 * @author Nhom 6
	 */
	public ComboItemFacade() {
		super(ComboItem.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
