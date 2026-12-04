//---------------------------- MAIN ----------------------------//
//  Filename		:	SpaceFacade.java
//  Purpose			:	Session Bean CRUD cho entity Space
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Space;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Space.
 * @author Nhom 6
 */
@Stateless
public class SpaceFacade extends AbstractFacade<Space>
		implements SpaceFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Space.
	 * @author Nhom 6
	 */
	public SpaceFacade() {
		super(Space.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
