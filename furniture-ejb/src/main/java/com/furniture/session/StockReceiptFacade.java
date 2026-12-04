//---------------------------- MAIN ----------------------------//
//  Filename		:	StockReceiptFacade.java
//  Purpose			:	Session Bean CRUD cho entity StockReceipt
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.StockReceipt;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity StockReceipt.
 * @author Nhom 6
 */
@Stateless
public class StockReceiptFacade extends AbstractFacade<StockReceipt>
		implements StockReceiptFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity StockReceipt.
	 * @author Nhom 6
	 */
	public StockReceiptFacade() {
		super(StockReceipt.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
