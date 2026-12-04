//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductFacade.java
//  Purpose			:	Session Bean CRUD cho entity Product
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Product;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Product.
 * @author Nhom 6
 */
@Stateless
public class ProductFacade extends AbstractFacade<Product>
		implements ProductFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Product.
	 * @author Nhom 6
	 */
	public ProductFacade() {
		super(Product.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
