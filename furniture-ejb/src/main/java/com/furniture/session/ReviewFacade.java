//---------------------------- MAIN ----------------------------//
//  Filename		:	ReviewFacade.java
//  Purpose			:	Session Bean CRUD cho entity Review
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Review;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Review.
 * @author Nhom 6
 */
@Stateless
public class ReviewFacade extends AbstractFacade<Review>
		implements ReviewFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Review.
	 * @author Nhom 6
	 */
	public ReviewFacade() {
		super(Review.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
