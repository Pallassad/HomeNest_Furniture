//---------------------------- MAIN ----------------------------//
//  Filename		:	BannerFacade.java
//  Purpose			:	Session Bean CRUD cho entity Banner
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Banner;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Banner.
 * @author Nhom 6
 */
@Stateless
public class BannerFacade extends AbstractFacade<Banner>
		implements BannerFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Banner.
	 * @author Nhom 6
	 */
	public BannerFacade() {
		super(Banner.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
