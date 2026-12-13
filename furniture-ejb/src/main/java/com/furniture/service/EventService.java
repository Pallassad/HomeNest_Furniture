//---------------------------- MAIN ----------------------------//
//  Filename		:	EventService.java
//  Purpose			:	Nghiep vu su kien vong quay may man
//  Create date		:	07/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	13/12/2026
//  Content			:	Chi cho chon ma dung chung (user_id IS NULL) lam o qua
//  ChangedSign		:	@huy

package com.furniture.service;

import com.furniture.dto.EventForm;
import com.furniture.entity.Coupon;
import com.furniture.entity.Event;
import com.furniture.entity.EventPrize;
import com.furniture.entity.EventSpin;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Nghiệp vụ sự kiện vòng quay may mắn.
 *
 * Quy tắc:
 *  - Sự kiện có 2–8 ô quà; ô quà gắn 1 mã giảm giá có sẵn hoặc để
 *    trống mã (ô "Chúc may mắn lần sau"). Tỉ lệ trúng 1–1000.
 *  - Khách quay khi sự kiện đang bật và trong thời gian chạy; mỗi khách
 *    1 lượt / sự kiện (uq_es_event_user chặn cả khi bấm 2 lần cùng lúc).
 *    Khi UNLIMITED_SPINS = true (đang test): quay tiếp thoải mái, lượt
 *    mới xóa rồi thay lượt cũ nên vẫn giữ được uq_es_event_user.
 *  - Ô có mã đã tắt / hết hạn / hết lượt dùng thì không được chọn.
 *  - Sự kiện đã có người quay thì không xóa được, chỉ tắt.
 * @author Nguyen Van Dang
 */
@Stateless
public class EventService implements EventServiceLocal {

	private static final int MAX_TITLE = 200;
	private static final int MAX_DESC = 1000;
	private static final int MAX_LABEL = 100;
	private static final int MIN_PRIZES = 2;
	private static final int MAX_WEIGHT = 1000;
	private static final int DEFAULT_WEIGHT = 10;
	private static final SecureRandom RANDOM = new SecureRandom();

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	// ===================== ĐỌC =====================

	/**
	 * Sự kiện đang chạy.
	 * @author Nguyen Van Dang
	 * @return danh sách sự kiện
	 */
	@Override
	public List<Event> listLive() {
		return withPrizes(em.createNamedQuery("Event.findLive", Event.class)
				.setParameter("now", LocalDateTime.now())
				.getResultList());
	}

	/**
	 * Mọi sự kiện.
	 * @author Nguyen Van Dang
	 * @return danh sách sự kiện
	 */
	@Override
	public List<Event> listAll() {
		return withPrizes(em.createNamedQuery("Event.findAllOrdered",
				Event.class).getResultList());
	}

	/**
	 * Số lượt quay theo sự kiện.
	 * @author Nguyen Van Dang
	 * @return mã sự kiện -> số lượt
	 */
	@Override
	public Map<Long, Long> spinCounts() {
		Map<Long, Long> counts = new HashMap<>();
		for (Object[] row : em.createNamedQuery("EventSpin.countByEvent",
				Object[].class).getResultList()) {
			counts.put((Long) row[0], (Long) row[1]);
		}
		return counts;
	}

	/**
	 * Tìm sự kiện theo mã.
	 * @author Nguyen Van Dang
	 * @param id mã sự kiện
	 * @return sự kiện, hoặc null
	 */
	@Override
	public Event findById(Long id) {
		Event e = id == null ? null : em.find(Event.class, id);
		if (e != null) {
			e.getPrizes().size();
		}
		return e;
	}

	/**
	 * Mã giảm giá để chọn làm ô quà.
	 * @author Nguyen Van Dang
	 * @return danh sách mã giảm giá
	 */
	@Override
	public List<Coupon> listCoupons() {
		// @huy: chỉ mã dùng chung
		return em.createQuery("SELECT c FROM Coupon c WHERE c.user IS NULL "
				+ "ORDER BY c.code", Coupon.class).getResultList();
	}

	/**
	 * Lượt quay của 1 khách.
	 * @author Nguyen Van Dang
	 * @param userId mã khách
	 * @return danh sách lượt quay
	 */
	@Override
	public List<EventSpin> listMySpins(Long userId) {
		return em.createNamedQuery("EventSpin.findMine", EventSpin.class)
				.setParameter("uid", userId)
				.getResultList();
	}

	// ===================== GHI =====================

	/**
	 * Thêm sự kiện.
	 * @author Nguyen Van Dang
	 * @param form dữ liệu form
	 * @return sự kiện vừa thêm
	 */
	@Override
	public Event create(EventForm form) {
		Event e = new Event();
		apply(e, form);
		em.persist(e);
		em.flush();
		return e;
	}

	/**
	 * Sửa sự kiện.
	 * @author Nguyen Van Dang
	 * @param id mã sự kiện
	 * @param form dữ liệu form
	 * @return sự kiện sau khi sửa
	 */
	@Override
	public Event update(Long id, EventForm form) {
		Event e = require(id);
		apply(e, form);
		em.flush();
		return e;
	}

	/**
	 * Bật / tắt sự kiện.
	 * @author Nguyen Van Dang
	 * @param id mã sự kiện
	 * @return sự kiện sau khi đổi
	 */
	@Override
	public Event toggle(Long id) {
		Event e = require(id);
		e.setActive(!Boolean.TRUE.equals(e.getActive()));
		return e;
	}

	/**
	 * Xóa sự kiện (ô quà xóa theo nhờ cascade).
	 * @author Nguyen Van Dang
	 * @param id mã sự kiện
	 */
	@Override
	public void delete(Long id) {
		Event e = require(id);
		if (spinCounts().containsKey(id)) {
			throw new BusinessException("error.event.hasSpins");
		}
		em.remove(e);
	}

	/**
	 * Quay 1 lần.
	 * @author Nguyen Van Dang
	 * @param eventId mã sự kiện
	 * @param userId mã khách
	 * @return lượt quay vừa lưu
	 */
	@Override
	public EventSpin spin(Long eventId, Long userId) {
		Event e = findById(eventId);
		LocalDateTime now = LocalDateTime.now();
		List<EventPrize> pool = new ArrayList<>();
		int total = 0;
		EventSpin s;

		if (e == null || !"LIVE".equals(e.getState())) {
			throw new BusinessException("error.event.notLive");
		}
		if (UNLIMITED_SPINS) {
			em.createNamedQuery("EventSpin.deleteMine")
					.setParameter("eid", eventId).setParameter("uid", userId)
					.executeUpdate();
		} else if (em.createNamedQuery("EventSpin.countMine", Long.class)
				.setParameter("eid", eventId).setParameter("uid", userId)
				.getSingleResult() > 0) {
			throw new BusinessException("error.event.alreadySpun");
		}
		for (EventPrize p : e.getPrizes()) {
			if (p.getCoupon() == null || usable(p.getCoupon(), now)) {
				pool.add(p);
				total += p.getWeight();
			}
		}
		if (pool.isEmpty()) {
			throw new BusinessException("error.event.noPrize");
		}
		s = new EventSpin(pick(pool, RANDOM.nextInt(total)), userId);
		try {
			em.persist(s);
			em.flush();
		} catch (PersistenceException ex) {
			// Bấm 2 lần cùng lúc: lượt sau vướng uq_es_event_user
			throw new BusinessException("error.event.alreadySpun");
		}
		return s;
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Kiểm tra form rồi chép vào entity (thay toàn bộ ô quà).
	 * @author Nguyen Van Dang
	 * @param e sự kiện cần ghi
	 * @param form dữ liệu form
	 */
	private void apply(Event e, EventForm form) {
		Map<String, String> errors = new LinkedHashMap<>();
		List<EventPrize> prizes = new ArrayList<>();
		LocalDateTime start;
		LocalDateTime end;
		String prizeError;

		if (form == null) {
			throw new BusinessException("error.validation");
		}
		form.normalize();
		if (form.getTitle() == null) {
			errors.put("title", "error.event.titleRequired");
		} else if (CatalogUtil.tooLong(form.getTitle(), MAX_TITLE)) {
			errors.put("title", "error.event.titleTooLong");
		}
		if (CatalogUtil.tooLong(form.getDescription(), MAX_DESC)) {
			errors.put("description", "error.event.descTooLong");
		}
		start = TextUtil.parseDateTime(form.getStartAt());
		end = TextUtil.parseDateTime(form.getEndAt());
		if (start == null) {
			errors.put("startAt", "error.event.startAt");
		}
		if (end == null) {
			errors.put("endAt", "error.event.endAt");
		} else if (start != null && !end.isAfter(start)) {
			errors.put("endAt", "error.event.endBeforeStart");
		}
		prizeError = readPrizes(e, form, prizes);
		if (prizeError != null) {
			errors.put("prizes", prizeError);
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		e.setTitle(form.getTitle());
		e.setDescription(form.getDescription());
		e.setStartAt(start);
		e.setEndAt(end);
		e.setActive(form.isActive());
		e.getPrizes().clear();
		e.getPrizes().addAll(prizes);
	}

	/**
	 * Đọc các dòng ô quà của form thành entity.
	 * @author Nguyen Van Dang
	 * @param e sự kiện chứa ô quà
	 * @param form form đã normalize
	 * @param out danh sách nhận ô quà hợp lệ
	 * @return khóa lỗi đầu tiên gặp, hoặc null nếu hợp lệ
	 */
	private String readPrizes(Event e, EventForm form,
			List<EventPrize> out) {
		int count = form.getPrizes().size();

		if (count < MIN_PRIZES || count > EventForm.MAX_PRIZES) {
			return "error.event.prizeCount";
		}
		for (EventForm.PrizeRow r : form.getPrizes()) {
			Coupon coupon = null;
			Integer weight = r.getWeight() == null ? DEFAULT_WEIGHT
					: CatalogUtil.parseInt(r.getWeight());
			String label = r.getLabel();

			if (r.getCouponId() != null) {
				Long cid = parseId(r.getCouponId());
				coupon = cid == null ? null : em.find(Coupon.class, cid);
				if (coupon == null || coupon.getUser() != null) { // @huy
					return "error.event.prizeCoupon";
				}
			}
			if (label == null && coupon != null) {
				label = coupon.getCode();
			}
			if (label == null || label.length() > MAX_LABEL) {
				return "error.event.prizeLabel";
			}
			if (weight == null || weight < 1 || weight > MAX_WEIGHT) {
				return "error.event.prizeWeight";
			}
			out.add(new EventPrize(e, coupon, label, weight));
		}
		return null;
	}

	/**
	 * Chọn ô quà theo tỉ lệ: ô nào có weight lớn thì chiếm khoảng
	 * [0, tổng) rộng hơn.
	 * @author Nguyen Van Dang
	 * @param pool các ô được phép trúng
	 * @param roll số ngẫu nhiên trong [0, tổng weight)
	 * @return ô trúng
	 */
	private static EventPrize pick(List<EventPrize> pool, int roll) {
		int left = roll;
		for (EventPrize p : pool) {
			left -= p.getWeight();
			if (left < 0) {
				return p;
			}
		}
		return pool.get(pool.size() - 1);
	}

	/**
	 * Mã giảm giá còn dùng được lúc này.
	 * @author Nguyen Van Dang
	 * @param c mã giảm giá
	 * @param now thời điểm hiện tại
	 * @return true nếu đang bật, trong hạn và còn lượt
	 */
	private static boolean usable(Coupon c, LocalDateTime now) {
		return Boolean.TRUE.equals(c.getActive())
				&& !c.getStartAt().isAfter(now) && c.getEndAt().isAfter(now)
				&& c.getUsedCount() < c.getUsageLimit();
	}

	/**
	 * Đổi chuỗi sang Long, sai thì null.
	 * @author Nguyen Van Dang
	 * @param s chuỗi số
	 * @return số, hoặc null
	 */
	private static Long parseId(String s) {
		try {
			return Long.valueOf(s);
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	/**
	 * Nạp sẵn ô quà để JSP đọc được sau khi transaction đóng.
	 * @author Nguyen Van Dang
	 * @param events danh sách sự kiện
	 * @return chính danh sách đó
	 */
	private static List<Event> withPrizes(List<Event> events) {
		for (Event e : events) {
			e.getPrizes().size();
		}
		return events;
	}

	/**
	 * Lấy sự kiện, không có thì báo lỗi.
	 * @author Nguyen Van Dang
	 * @param id mã sự kiện
	 * @return sự kiện
	 */
	private Event require(Long id) {
		Event e = findById(id);
		if (e == null) {
			throw new BusinessException("error.event.notFound");
		}
		return e;
	}
}
