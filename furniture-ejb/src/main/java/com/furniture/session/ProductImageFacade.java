//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductImageFacade.java
//  Purpose			:	Session Bean CRUD cho entity ProductImage
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.ProductImage;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity ProductImage.
 * @author Nhom 6
 */
@Stateless
public class ProductImageFacade extends AbstractFacade<ProductImage>
		implements ProductImageFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity ProductImage.
	 * @author Nhom 6
	 */
	public ProductImageFacade() {
		super(ProductImage.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
