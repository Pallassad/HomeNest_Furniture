//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteServiceLocal.java
//  Purpose			:	Interface @Local cua QuoteService (Nhom 4)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	13/12/2026
//  Content			:	Them ham gui, bao gia, tra loi, chuyen don (F9)
//  ChangedSign		:	@vy

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.QuoteDelivery;
import com.furniture.dto.QuoteForm;
import com.furniture.dto.QuoteLine;
import com.furniture.dto.SessionUser;
import com.furniture.entity.QuoteRequest;

import jakarta.ejb.Local;

import java.util.List;
import java.util.Map;


/**
 * Interface @Local: Nghiệp vụ báo giá doanh nghiệp B2B (Nhóm 4, F9).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nguyen Ngoc Tuong Vy
 */
@Local
public interface QuoteServiceLocal {

	/** Giảm quá mức này (%) so với giá lẻ thì chỉ ADMIN được gửi. */
	int DEEP_DISCOUNT_PERCENT = 20;
	/** Số dòng tối đa của 1 báo giá. */
	int MAX_LINES = 30;
	/** Hiệu lực báo giá tối đa (ngày kể từ hôm nay). */
	int MAX_VALID_DAYS = 90;
	/** Hiệu lực mặc định khi gửi (ngày). */
	int DEFAULT_VALID_DAYS = 14;
	/** Độ dài tối đa lý do từ chối. */
	int MAX_REASON = 500;

	/**
	 * Lập yêu cầu báo giá (status NEW) sau khảo sát tại nhà, điền sẵn
	 * từ lịch hẹn. Email để trống nếu khách vãng lai: nhân viên bổ sung
	 * trước khi gửi báo giá. Nhóm 1 (F11) gọi.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param appointmentId mã lịch khảo sát đã COMPLETED
	 * @return yêu cầu báo giá vừa tạo
	 */
	QuoteRequest createFromAppointment(Long appointmentId);

	/**
	 * Lưu yêu cầu báo giá mới (NEW).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param form dữ liệu form
	 * @param userIdOrNull mã khách đăng nhập, null nếu vãng lai
	 * @return yêu cầu vừa lưu
	 */
	QuoteRequest submit(QuoteForm form, Long userIdOrNull);

	/**
	 * Nhân viên sửa thông tin yêu cầu (chỉ khi NEW).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param form dữ liệu form
	 * @return yêu cầu đã sửa
	 */
	QuoteRequest update(Long id, QuoteForm form);

	/**
	 * Tìm cho trang quản trị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param keyword mã, công ty, liên hệ, email, SĐT; có thể null
	 * @param status trạng thái, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<QuoteRequest> search(String keyword, String status,
			int page, int size);

	/**
	 * Số yêu cầu theo trạng thái (khóa ALL là tổng).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return trạng thái -> số lượng
	 */
	Map<String, Long> countByStatus();

	/**
	 * Chi tiết cho quản trị, kèm dòng báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @return yêu cầu, hoặc null
	 */
	QuoteRequest findDetail(Long id);

	/**
	 * Báo giá đã tạo từ 1 lịch hẹn.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param appointmentId mã lịch hẹn
	 * @return yêu cầu, hoặc null nếu chưa có
	 */
	QuoteRequest findByAppointment(Long appointmentId);

	/**
	 * Thay toàn bộ dòng báo giá (chỉ khi NEW).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param lines các dòng nhân viên nhập
	 */
	void saveLines(Long id, List<QuoteLine> lines);

	/**
	 * Gửi báo giá cho khách (NEW sang QUOTED).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param validUntil hạn báo giá dạng yyyy-MM-dd
	 * @param actor nhân viên đang thao tác (từ session)
	 * @return token thô để dựng link gửi khách (CSDL chỉ lưu SHA-256)
	 */
	String send(Long id, String validUntil, SessionUser actor);

	/**
	 * Báo giá lại: về NEW, link cũ hết hiệu lực.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @return yêu cầu đã về NEW
	 */
	QuoteRequest reopen(Long id);

	/**
	 * Từ chối yêu cầu NEW, bắt buộc lý do.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param reason lý do gửi cho khách
	 * @return yêu cầu đã từ chối
	 */
	QuoteRequest decline(Long id, String reason);

	/**
	 * Báo giá của khách, mới nhất trước.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách (từ session)
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<QuoteRequest> listMine(Long userId, int page, int size);

	/**
	 * Chi tiết báo giá của khách.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param userId mã khách (từ session)
	 * @return yêu cầu, hoặc null nếu không phải của khách
	 */
	QuoteRequest findMine(Long id, Long userId);

	/**
	 * Xem báo giá bằng link có token.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param code mã yêu cầu
	 * @param token token thô trong link
	 * @return yêu cầu, hoặc null nếu mã / token sai
	 */
	QuoteRequest findByToken(String code, String token);

	/**
	 * Khách đăng nhập đồng ý / từ chối báo giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param userId mã khách (từ session)
	 * @param stamp dấu phiên bản lúc khách mở trang
	 * @param accept true = đồng ý, false = từ chối
	 * @param reason lý do từ chối (không bắt buộc)
	 * @return yêu cầu sau khi trả lời
	 */
	QuoteRequest respondMine(Long id, Long userId, long stamp,
			boolean accept, String reason);

	/**
	 * Khách vãng lai đồng ý / từ chối bằng link token.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param code mã yêu cầu
	 * @param token token thô trong link
	 * @param stamp dấu phiên bản lúc khách mở trang
	 * @param accept true = đồng ý, false = từ chối
	 * @param reason lý do từ chối (không bắt buộc)
	 * @return yêu cầu sau khi trả lời
	 */
	QuoteRequest respondByToken(String code, String token, long stamp,
			boolean accept, String reason);

	/**
	 * Chuyển báo giá ACCEPTED thành đơn hàng trong 1 transaction.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param delivery địa chỉ giao hàng nhân viên nhập
	 * @return yêu cầu đã CONVERTED (có đơn)
	 */
	QuoteRequest convert(Long id, QuoteDelivery delivery);
}
