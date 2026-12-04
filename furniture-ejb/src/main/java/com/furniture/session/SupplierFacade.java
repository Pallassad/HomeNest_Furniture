//---------------------------- MAIN ----------------------------//
//  Filename		:	SupplierFacade.java
//  Purpose			:	Session Bean CRUD cho entity Supplier
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Supplier;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Supplier.
 * @author Nhom 6
 */
@Stateless
public class SupplierFacade extends AbstractFacade<Supplier>
		implements SupplierFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Supplier.
	 * @author Nhom 6
	 */
	public SupplierFacade() {
		super(Supplier.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
