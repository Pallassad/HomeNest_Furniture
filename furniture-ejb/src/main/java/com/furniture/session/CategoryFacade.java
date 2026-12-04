//---------------------------- MAIN ----------------------------//
//  Filename		:	CategoryFacade.java
//  Purpose			:	Session Bean CRUD cho entity Category
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Category;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Category.
 * @author Nhom 6
 */
@Stateless
public class CategoryFacade extends AbstractFacade<Category>
		implements CategoryFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Category.
	 * @author Nhom 6
	 */
	public CategoryFacade() {
		super(Category.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
