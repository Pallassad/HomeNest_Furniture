//---------------------------- MAIN ----------------------------//
//  Filename		:	WarrantyServiceLocal.java
//  Purpose			:	Interface @Local cua WarrantyService (F12)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.WarrantyForm;
import com.furniture.entity.OrderItem;
import com.furniture.entity.WarrantyClaim;

import jakarta.ejb.Local;

import java.util.List;
import java.util.Map;


/**
 * Interface @Local: Nghiệp vụ bảo hành và lắp đặt (Nhóm 4, F12).
 * @author Nguyen Ngoc Tuong Vy
 */
@Local
public interface WarrantyServiceLocal {

	/** Số ảnh tối đa mỗi yêu cầu. */
	int MAX_IMAGES = 5;
	/** Độ dài tối đa mô tả. */
	int MAX_DESCRIPTION = 2000;
	/** Độ dài tối đa kết quả / lý do. */
	int MAX_NOTE = 1000;
	/** Giờ hẹn / ngày mong muốn tối đa tính từ hôm nay. */
	int MAX_DAYS_AHEAD = 60;

	/**
	 * Kiểm khách được gửi yêu cầu cho món này.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param orderItemId mã dòng đơn
	 * @param userId mã khách (từ session)
	 * @return dòng đơn đã nạp
	 */
	OrderItem prepare(Long orderItemId, Long userId);

	/**
	 * Lưu yêu cầu mới (NEW).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách (từ session)
	 * @param form dữ liệu form
	 * @param images link ảnh đã tải lên
	 * @return yêu cầu vừa lưu
	 */
	WarrantyClaim create(Long userId, WarrantyForm form,
			List<String> images);

	/**
	 * Yêu cầu của khách, mới nhất trước.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<WarrantyClaim> listMine(Long userId, int page, int size);

	/**
	 * Chi tiết yêu cầu của khách.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param userId mã khách
	 * @return yêu cầu, hoặc null nếu không phải của khách
	 */
	WarrantyClaim findMine(Long id, Long userId);

	/**
	 * Khách hủy yêu cầu còn NEW.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param userId mã khách
	 * @return yêu cầu đã hủy
	 */
	WarrantyClaim cancelMine(Long id, Long userId);

	/**
	 * Tìm cho trang quản trị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param keyword mã, mã đơn, sản phẩm, khách; có thể null
	 * @param status trạng thái, null = tất cả
	 * @param type loại yêu cầu, null = tất cả
	 * @param technicianId kỹ thuật viên, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<WarrantyClaim> search(String keyword, String status,
			String type, Long technicianId, int page, int size);

	/**
	 * Số yêu cầu theo trạng thái (khóa ALL là tổng).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return trạng thái -> số lượng
	 */
	Map<String, Long> countByStatus();

	/**
	 * Chi tiết yêu cầu cho quản trị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @return yêu cầu, hoặc null
	 */
	WarrantyClaim findById(Long id);

	/**
	 * Phân công kỹ thuật viên + giờ hẹn (NEW) hoặc đổi lịch (ASSIGNED).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param technicianId mã kỹ thuật viên
	 * @param date ngày hẹn yyyy-MM-dd
	 * @param time giờ hẹn HH:mm
	 * @param fee phí dự kiến (chỉ khi có tính phí), có thể trống
	 * @return yêu cầu đã phân công
	 */
	WarrantyClaim assign(Long id, Long technicianId, String date,
			String time, String fee);

	/**
	 * Bắt đầu xử lý (ASSIGNED, từ ngày hẹn).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @return yêu cầu đang xử lý
	 */
	WarrantyClaim start(Long id);

	/**
	 * Hoàn tất (IN_PROGRESS).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param resultNote kết quả, có thể trống
	 * @param fee phí chốt (bắt buộc khi có tính phí)
	 * @return yêu cầu đã hoàn tất
	 */
	WarrantyClaim complete(Long id, String resultNote, String fee);

	/**
	 * Từ chối kèm lý do (NEW, ASSIGNED, IN_PROGRESS).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã yêu cầu
	 * @param resultNote lý do, bắt buộc
	 * @return yêu cầu đã từ chối
	 */
	WarrantyClaim reject(Long id, String resultNote);
}
