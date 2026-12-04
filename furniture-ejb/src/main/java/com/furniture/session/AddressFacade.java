//---------------------------- MAIN ----------------------------//
//  Filename		:	AddressFacade.java
//  Purpose			:	Session Bean CRUD cho entity Address
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Address;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Address.
 * @author Nhom 6
 */
@Stateless
public class AddressFacade extends AbstractFacade<Address>
		implements AddressFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Address.
	 * @author Nhom 6
	 */
	public AddressFacade() {
		super(Address.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
