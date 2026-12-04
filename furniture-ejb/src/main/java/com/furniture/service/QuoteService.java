//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteService.java
//  Purpose			:	Nghiep vu bao gia doanh nghiep B2B (Nhom 4)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.entity.QuoteRequest;
import com.furniture.exception.BusinessException;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


/**
 * Nghiệp vụ báo giá doanh nghiệp B2B (Nhóm 4, F9).
 * BẢN KHUNG: method chưa làm ném BusinessException
 * ("error.notImplemented") để nhóm khác code song song.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class QuoteService implements QuoteServiceLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Lập yêu cầu báo giá (status NEW) sau khảo sát tại nhà.
	 * Nhóm 1 (F11) gọi.
	 * ĐOÁN: giữ chữ ký theo spec. Xem câu hỏi mở số 2: bảng
	 * appointments thiếu email và tên công ty mà quote_requests
	 * bắt buộc.
	 * TODO Nhóm 4 (F9): viết nghiệp vụ thật.
	 * @author Nhom 6
	 * @param appointmentId mã lịch khảo sát đã COMPLETED
	 * @return yêu cầu báo giá vừa tạo
	 */
	@Override
	public QuoteRequest createFromAppointment(Long appointmentId) {
		// Chức năng này đang được phát triển.
		throw new BusinessException("error.notImplemented");
	}
}
