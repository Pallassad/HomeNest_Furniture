//---------------------------- MAIN ----------------------------//
//  Filename		:	PasswordResetTokenFacade.java
//  Purpose			:	Session Bean CRUD cho entity
//						PasswordResetToken
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.PasswordResetToken;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity PasswordResetToken.
 * @author Nhom 6
 */
@Stateless
public class PasswordResetTokenFacade extends AbstractFacade<PasswordResetToken>
		implements PasswordResetTokenFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity PasswordResetToken.
	 * @author Nhom 6
	 */
	public PasswordResetTokenFacade() {
		super(PasswordResetToken.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
