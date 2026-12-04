//---------------------------- MAIN ----------------------------//
//  Filename		:	ShowroomFacade.java
//  Purpose			:	Session Bean CRUD cho entity Showroom
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Showroom;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Showroom.
 * @author Nhom 6
 */
@Stateless
public class ShowroomFacade extends AbstractFacade<Showroom>
		implements ShowroomFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Showroom.
	 * @author Nhom 6
	 */
	public ShowroomFacade() {
		super(Showroom.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
