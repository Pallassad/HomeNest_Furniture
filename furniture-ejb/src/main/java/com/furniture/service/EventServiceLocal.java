//---------------------------- MAIN ----------------------------//
//  Filename		:	EventServiceLocal.java
//  Purpose			:	Interface @Local cua EventService (vong quay)
//  Create date		:	07/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.EventForm;
import com.furniture.entity.Coupon;
import com.furniture.entity.Event;
import com.furniture.entity.EventSpin;

import jakarta.ejb.Local;

import java.util.List;
import java.util.Map;


/**
 * Interface @Local: sự kiện vòng quay may mắn.
 * Khách: /events (phải đăng nhập). Quản trị: /admin/events (ADMIN).
 * @author Nguyen Van Dang
 */
@Local
public interface EventServiceLocal {

	/**
	 * ĐANG TEST: true = khách quay bao nhiêu lần cũng được, lượt mới
	 * thay kết quả cũ của sự kiện đó. Nộp bài / chạy thật thì đổi về
	 * false (mỗi khách 1 lượt / sự kiện).
	 */
	boolean UNLIMITED_SPINS = true;

	/**
	 * Sự kiện khách đang quay được, kèm ô quà.
	 * @author Nguyen Van Dang
	 * @return danh sách sự kiện
	 */
	List<Event> listLive();

	/**
	 * Mọi sự kiện (trang quản trị), mới nhất trước, kèm ô quà.
	 * @author Nguyen Van Dang
	 * @return danh sách sự kiện
	 */
	List<Event> listAll();

	/**
	 * Số lượt quay của từng sự kiện.
	 * @author Nguyen Van Dang
	 * @return mã sự kiện -> số lượt
	 */
	Map<Long, Long> spinCounts();

	/**
	 * Tìm sự kiện theo mã, kèm ô quà.
	 * @author Nguyen Van Dang
	 * @param id mã sự kiện
	 * @return sự kiện, hoặc null
	 */
	Event findById(Long id);

	/**
	 * Mã giảm giá để admin chọn làm ô quà, xếp theo mã.
	 * @author Nguyen Van Dang
	 * @return danh sách mã giảm giá
	 */
	List<Coupon> listCoupons();

	/**
	 * Thêm sự kiện.
	 * @author Nguyen Van Dang
	 * @param form dữ liệu form
	 * @return sự kiện vừa thêm
	 */
	Event create(EventForm form);

	/**
	 * Sửa sự kiện (thay toàn bộ ô quà).
	 * @author Nguyen Van Dang
	 * @param id mã sự kiện
	 * @param form dữ liệu form
	 * @return sự kiện sau khi sửa
	 */
	Event update(Long id, EventForm form);

	/**
	 * Bật / tắt sự kiện.
	 * @author Nguyen Van Dang
	 * @param id mã sự kiện
	 * @return sự kiện sau khi đổi
	 */
	Event toggle(Long id);

	/**
	 * Xóa sự kiện chưa có ai quay.
	 * @author Nguyen Van Dang
	 * @param id mã sự kiện
	 */
	void delete(Long id);

	/**
	 * Các lượt quay của 1 khách, mới nhất trước.
	 * @author Nguyen Van Dang
	 * @param userId mã khách
	 * @return danh sách lượt quay
	 */
	List<EventSpin> listMySpins(Long userId);

	/**
	 * Quay 1 lần: chọn ngẫu nhiên 1 ô quà theo tỉ lệ rồi lưu lại.
	 * Mỗi khách 1 lượt / sự kiện, trừ khi UNLIMITED_SPINS = true.
	 * @author Nguyen Van Dang
	 * @param eventId mã sự kiện
	 * @param userId mã khách (lấy từ session)
	 * @return lượt quay vừa lưu (getPrizeId() = ô trúng)
	 */
	EventSpin spin(Long eventId, Long userId);
}
