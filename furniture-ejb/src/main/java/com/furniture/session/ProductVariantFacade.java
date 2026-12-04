//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductVariantFacade.java
//  Purpose			:	Session Bean CRUD cho entity ProductVariant
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.ProductVariant;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity ProductVariant.
 * @author Nhom 6
 */
@Stateless
public class ProductVariantFacade extends AbstractFacade<ProductVariant>
		implements ProductVariantFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity ProductVariant.
	 * @author Nhom 6
	 */
	public ProductVariantFacade() {
		super(ProductVariant.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
