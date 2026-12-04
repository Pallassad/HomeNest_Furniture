//---------------------------- MAIN ----------------------------//
//  Filename		:	AppointmentFacade.java
//  Purpose			:	Session Bean CRUD cho entity Appointment
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import com.furniture.entity.Appointment;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Session Bean CRUD cơ bản cho entity Appointment.
 * @author Nhom 6
 */
@Stateless
public class AppointmentFacade extends AbstractFacade<Appointment>
		implements AppointmentFacadeLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Khởi tạo Facade cho entity Appointment.
	 * @author Nhom 6
	 */
	public AppointmentFacade() {
		super(Appointment.class);
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}
}
