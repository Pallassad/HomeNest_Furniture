//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteServiceLocal.java
//  Purpose			:	Interface @Local cua QuoteService (Nhom 4)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.entity.QuoteRequest;

import jakarta.ejb.Local;


/**
 * Interface @Local: Nghiệp vụ báo giá doanh nghiệp B2B (Nhóm 4, F9).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nhom 6
 */
@Local
public interface QuoteServiceLocal {

	/**
	 * Lập yêu cầu báo giá (status NEW) sau khảo sát tại nhà.
	 * Nhóm 1 (F11) gọi.
	 * ĐOÁN: giữ chữ ký theo spec. Xem câu hỏi mở số 2: bảng
	 * appointments thiếu email và tên công ty mà quote_requests
	 * bắt buộc.
	 * @author Nhom 6
	 * @param appointmentId mã lịch khảo sát đã COMPLETED
	 * @return yêu cầu báo giá vừa tạo
	 */
	QuoteRequest createFromAppointment(Long appointmentId);
}
