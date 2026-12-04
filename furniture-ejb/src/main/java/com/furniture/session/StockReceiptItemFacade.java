//---------------------------- MAIN ----------------------------//
//  Filename		:	StockReceiptItemFacade.java
//  Purpose			:	Session Bean CRUD cho entity StockReceiptItem
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.StockReceiptItem;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity StockReceiptItem.
 * @author Nhom 6
 */
@Stateless
public class StockReceiptItemFacade extends AbstractFacade<StockReceiptItem>
		implements StockReceiptItemFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity StockReceiptItem.
	 * @author Nhom 6
	 */
	public StockReceiptItemFacade() {
		super(StockReceiptItem.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
