//---------------------------- MAIN ----------------------------//
//  Filename		:	WarrantyClaimFacade.java
//  Purpose			:	Session Bean CRUD cho entity WarrantyClaim
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.WarrantyClaim;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity WarrantyClaim.
 * @author Nhom 6
 */
@Stateless
public class WarrantyClaimFacade extends AbstractFacade<WarrantyClaim>
		implements WarrantyClaimFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity WarrantyClaim.
	 * @author Nhom 6
	 */
	public WarrantyClaimFacade() {
		super(WarrantyClaim.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
