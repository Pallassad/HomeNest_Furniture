//---------------------------- MAIN ----------------------------//
//  Filename		:	BrandFacade.java
//  Purpose			:	Session Bean CRUD cho entity Brand
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Brand;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Brand.
 * @author Nhom 6
 */
@Stateless
public class BrandFacade extends AbstractFacade<Brand>
		implements BrandFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Brand.
	 * @author Nhom 6
	 */
	public BrandFacade() {
		super(Brand.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
