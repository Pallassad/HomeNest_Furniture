//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteRequestFacade.java
//  Purpose			:	Session Bean CRUD cho entity QuoteRequest
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.QuoteRequest;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity QuoteRequest.
 * @author Nhom 6
 */
@Stateless
public class QuoteRequestFacade extends AbstractFacade<QuoteRequest>
		implements QuoteRequestFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity QuoteRequest.
	 * @author Nhom 6
	 */
	public QuoteRequestFacade() {
		super(QuoteRequest.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
