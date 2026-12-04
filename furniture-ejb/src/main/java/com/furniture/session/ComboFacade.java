//---------------------------- MAIN ----------------------------//
//  Filename		:	ComboFacade.java
//  Purpose			:	Session Bean CRUD cho entity Combo
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Combo;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Combo.
 * @author Nhom 6
 */
@Stateless
public class ComboFacade extends AbstractFacade<Combo>
		implements ComboFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Combo.
	 * @author Nhom 6
	 */
	public ComboFacade() {
		super(Combo.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
