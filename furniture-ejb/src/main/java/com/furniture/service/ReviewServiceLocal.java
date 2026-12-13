//---------------------------- MAIN ----------------------------//
//  Filename		:	ReviewServiceLocal.java
//  Purpose			:	Interface @Local cua ReviewService (Nhom 4)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	12/12/2026
//  Content			:	Them nghiep vu danh gia that (F10)
//  ChangedSign		:	@vy

package com.furniture.service;

import com.furniture.dto.DeliveredItem;
import com.furniture.dto.PageResult;
import com.furniture.dto.RatingSummary;
import com.furniture.entity.Review;

import jakarta.ejb.Local;

import java.util.List;
import java.util.Map;


/**
 * Interface @Local: Nghiệp vụ đánh giá sản phẩm (Nhóm 4, F10).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nhom 6
 */
@Local
public interface ReviewServiceLocal {

	/** Số ảnh tối đa mỗi đánh giá. */
	int MAX_IMAGES = 5;
	/** Độ dài tối đa nhận xét. */
	int MAX_CONTENT = 2000;

	/**
	 * Điểm trung bình và số lượt đánh giá VISIBLE của sản phẩm,
	 * cho trang chi tiết sản phẩm. Nhóm 2 (F2) gọi.
	 * @author Nhom 6
	 * @param productId mã sản phẩm
	 * @return điểm trung bình và số lượt
	 */
	RatingSummary summary(Long productId);

	/**
	 * Số đánh giá VISIBLE theo từng mức sao (1 truy vấn GROUP BY).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param productId mã sản phẩm
	 * @return mảng 6 phần tử, chỉ số 1..5 là số lượt mỗi mức sao
	 */
	long[] starCounts(Long productId);

	/**
	 * Tính điểm trung bình từ số đếm theo sao, không truy vấn CSDL.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param counts mảng 6 phần tử như starCounts
	 * @return điểm trung bình và tổng số lượt
	 */
	static RatingSummary toSummary(long[] counts) {
		long count = 0;
		long sum = 0;
		for (int i = 1; i <= 5; i++) {
			count += counts[i];
			sum += i * counts[i];
		}
		return count == 0 ? new RatingSummary(0, 0)
				: new RatingSummary((double) sum / count, count);
	}

	/**
	 * Đánh giá đang hiện của sản phẩm, mới nhất trước.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param productId mã sản phẩm
	 * @param stars chỉ lấy mức sao này (1..5), null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Review> listForProduct(Long productId, Integer stars,
			int page, int size);

	/**
	 * Kiểm khách được phép đánh giá món này (đã giao, chưa đánh giá).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param orderItemId mã dòng đơn
	 * @param userId mã khách (từ session)
	 * @return thông tin món đã giao
	 */
	DeliveredItem prepare(Long orderItemId, Long userId);

	/**
	 * Lưu đánh giá mới (VISIBLE).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách (từ session)
	 * @param orderItemId mã dòng đơn
	 * @param rating số sao 1..5
	 * @param content nhận xét, có thể null
	 * @param images link ảnh đã tải lên
	 * @return đánh giá vừa lưu
	 */
	Review create(Long userId, Long orderItemId, Integer rating,
			String content, List<String> images);

	/**
	 * Đánh giá của khách trong 1 đơn.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param orderId mã đơn
	 * @param userId mã khách (từ session)
	 * @return mã dòng đơn -> đánh giá
	 */
	Map<Long, Review> mapByOrder(Long orderId, Long userId);

	/**
	 * Số món chưa đánh giá của từng đơn đã giao (1 truy vấn GROUP BY).
	 * Chỉ tính đơn của khách này; đơn không có món chờ thì không có trong
	 * kết quả.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách (từ session)
	 * @param orderIds mã các đơn cần đếm (thường là 1 trang danh sách)
	 * @return mã đơn -> số món chưa đánh giá
	 */
	Map<Long, Long> pendingByOrders(Long userId, List<Long> orderIds);

	/**
	 * Dòng đơn gần nhất của khách mà sản phẩm này đã giao nhưng chưa được
	 * đánh giá, để hiện nút Viết đánh giá ở trang sản phẩm.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách; null (chưa đăng nhập) thì trả null
	 * @param productId mã sản phẩm
	 * @return mã dòng đơn, hoặc null nếu không có
	 */
	Long pendingItemForProduct(Long userId, Long productId);

	/**
	 * Tìm đánh giá cho trang quản trị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param keyword tên sản phẩm, khách hoặc nội dung; có thể null
	 * @param stars mức sao, null = tất cả
	 * @param status VISIBLE / HIDDEN, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Review> search(String keyword, Integer stars, String status,
			int page, int size);

	/**
	 * Ẩn hoặc hiện lại đánh giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã đánh giá
	 * @param hidden true = ẩn
	 * @return đánh giá đã đổi
	 */
	Review setHidden(Long id, boolean hidden);
}
