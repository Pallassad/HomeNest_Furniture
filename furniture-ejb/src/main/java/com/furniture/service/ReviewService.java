//---------------------------- MAIN ----------------------------//
//  Filename		:	ReviewService.java
//  Purpose			:	Nghiep vu danh gia san pham (Nhom 4)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	12/12/2026
//  Content			:	Viet nghiep vu danh gia that (F10)
//  ChangedSign		:	@vy

package com.furniture.service;

import com.furniture.dto.DeliveredItem;
import com.furniture.dto.PageResult;
import com.furniture.dto.RatingSummary;
import com.furniture.entity.OrderItem;
import com.furniture.entity.Review;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Nghiệp vụ đánh giá sản phẩm (Nhóm 4, F10).
 *
 * Quy tắc: chỉ món của đơn đã giao, mỗi món 1 đánh giá (UNIQUE
 * uq_reviews_item), đánh giá VISIBLE ngay khi gửi; Admin ẩn / hiện.
 * Hàm đọc chạy SUPPORTS để lỗi nghiệp vụ không làm hỏng transaction.
 * @author Nguyen Ngoc Tuong Vy
 */
@Stateless
public class ReviewService implements ReviewServiceLocal {

	private static final String IMAGE_PREFIX = "/uploads/reviews/";
	private static final String VISIBLE_OF_PRODUCT =
			" WHERE r.status = 'VISIBLE'"
			+ " AND r.orderItem.variant.product.id = :p";
	/** Trạng thái đơn còn được đánh giá, khớp findDeliveredItem. */
	private static final List<String> DELIVERED =
			List.of("DELIVERED", "RETURN_REQUESTED", "RETURNED");
	private static final String PENDING = " WHERE i.order.user.id = :u"
			+ " AND i.order.deliveredAt IS NOT NULL"
			+ " AND i.order.status IN :sts AND NOT EXISTS"
			+ " (SELECT r.id FROM Review r WHERE r.orderItem = i)";
	private static final Set<String> STATUSES =
			Set.of(Review.STATUS_VISIBLE, Review.STATUS_HIDDEN);

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	@EJB
	private OrderServiceLocal orderService;

	// ===================== ĐỌC =====================

	/**
	 * Điểm trung bình và số lượt đánh giá VISIBLE của sản phẩm,
	 * cho trang chi tiết sản phẩm. Nhóm 2 (F2) gọi.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param productId mã sản phẩm
	 * @return điểm trung bình và số lượt
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public RatingSummary summary(Long productId) {
		return ReviewServiceLocal.toSummary(starCounts(productId));
	}

	/**
	 * Số đánh giá VISIBLE theo từng mức sao (1 truy vấn GROUP BY).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param productId mã sản phẩm
	 * @return mảng 6 phần tử, chỉ số 1..5 là số lượt mỗi mức sao
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public long[] starCounts(Long productId) {
		long[] counts = new long[6];
		if (productId == null) {
			return counts;
		}
		List<Object[]> rows = em.createNamedQuery("Review.countByStars",
				Object[].class).setParameter("p", productId).getResultList();
		for (Object[] row : rows) {
			counts[((Number) row[0]).intValue()] = (Long) row[1];
		}
		return counts;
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
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public PageResult<Review> listForProduct(Long productId, Integer stars,
			int page, int size) {
		Map<String, Object> params = new HashMap<>();
		params.put("p", productId);
		StringBuilder where = new StringBuilder(VISIBLE_OF_PRODUCT);
		addStars(where, params, stars);
		return fetch(where, params, page, size);
	}

	/**
	 * Kiểm khách được phép đánh giá món này (đã giao, chưa đánh giá).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param orderItemId mã dòng đơn
	 * @param userId mã khách (từ session)
	 * @return thông tin món đã giao
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public DeliveredItem prepare(Long orderItemId, Long userId) {
		DeliveredItem item = orderService.findDeliveredItem(orderItemId,
				userId);
		if (exists(orderItemId)) {
			throw new BusinessException("error.review.exists");
		}
		return item;
	}

	/**
	 * Đánh giá của khách trong 1 đơn.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param orderId mã đơn
	 * @param userId mã khách (từ session)
	 * @return mã dòng đơn -> đánh giá
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public Map<Long, Review> mapByOrder(Long orderId, Long userId) {
		Map<Long, Review> map = new LinkedHashMap<>();
		em.createNamedQuery("Review.findByOrder", Review.class)
				.setParameter("o", orderId).setParameter("u", userId)
				.getResultList()
				.forEach(r -> map.put(r.getOrderItem().getId(), r));
		return map;
	}

	/**
	 * Số món chưa đánh giá của từng đơn đã giao (1 truy vấn GROUP BY).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách (từ session)
	 * @param orderIds mã các đơn cần đếm
	 * @return mã đơn -> số món chưa đánh giá
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public Map<Long, Long> pendingByOrders(Long userId,
			List<Long> orderIds) {
		Map<Long, Long> map = new HashMap<>();
		if (userId == null || orderIds == null || orderIds.isEmpty()) {
			return map;
		}
		em.createQuery("SELECT i.order.id, COUNT(i) FROM OrderItem i"
				+ PENDING + " AND i.order.id IN :ids GROUP BY i.order.id",
				Object[].class).setParameter("u", userId)
				.setParameter("sts", DELIVERED).setParameter("ids", orderIds)
				.getResultList()
				.forEach(row -> map.put((Long) row[0], (Long) row[1]));
		return map;
	}

	/**
	 * Dòng đơn đã giao gần nhất của sản phẩm mà khách chưa đánh giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param userId mã khách; null thì trả null
	 * @param productId mã sản phẩm
	 * @return mã dòng đơn, hoặc null nếu không có
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public Long pendingItemForProduct(Long userId, Long productId) {
		if (userId == null || productId == null) {
			return null;
		}
		List<Long> ids = em.createQuery("SELECT i.id FROM OrderItem i"
				+ PENDING + " AND i.variant.product.id = :p"
				+ " ORDER BY i.order.deliveredAt DESC, i.id DESC",
				Long.class).setParameter("u", userId)
				.setParameter("sts", DELIVERED).setParameter("p", productId)
				.setMaxResults(1).getResultList();
		return ids.isEmpty() ? null : ids.get(0);
	}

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
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public PageResult<Review> search(String keyword, Integer stars,
			String status, int page, int size) {
		Map<String, Object> params = new HashMap<>();
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		String kw = TextUtil.trimToNull(keyword);
		if (kw != null) {
			where.append(" AND (LOWER(i.productName) LIKE :kw ESCAPE '\\'")
					.append(" OR LOWER(u.username) LIKE :kw ESCAPE '\\'")
					.append(" OR LOWER(u.fullName) LIKE :kw ESCAPE '\\'")
					.append(" OR LOWER(r.content) LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (CatalogUtil.isOneOf(STATUSES, status)) {
			where.append(" AND r.status = :status");
			params.put("status", status);
		}
		addStars(where, params, stars);
		return fetch(where, params, page, size);
	}

	// ===================== GHI =====================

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
	@Override
	public Review create(Long userId, Long orderItemId, Integer rating,
			String content, List<String> images) {
		DeliveredItem item = orderService.findDeliveredItem(orderItemId,
				userId);
		String text = TextUtil.trimToNull(content);
		Map<String, String> errors = new HashMap<>();
		if (rating == null || rating < 1 || rating > 5) {
			errors.put("rating", "error.review.rating");
		}
		if (CatalogUtil.tooLong(text, MAX_CONTENT)) {
			errors.put("content", "error.review.contentTooLong");
		}
		if (images.size() > MAX_IMAGES) {
			errors.put("images", "error.review.tooManyImages");
		} else if (images.stream()
				.anyMatch(u -> !u.startsWith(IMAGE_PREFIX))) {
			errors.put("images", "error.review.image");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		if (exists(orderItemId)) {
			throw new BusinessException("error.review.exists");
		}
		Review r = new Review();
		r.setUser(em.getReference(User.class, userId));
		r.setOrderItem(em.getReference(OrderItem.class,
				item.getOrderItemId()));
		r.setRating(rating.shortValue());
		r.setContent(text);
		r.setImages(toJson(images));
		em.persist(r);
		try {
			em.flush();
		} catch (PersistenceException e) {
			// Bấm gửi 2 lần cùng lúc: lượt sau vướng uq_reviews_item.
			throw new BusinessException("error.review.exists");
		}
		return r;
	}

	/**
	 * Ẩn hoặc hiện lại đánh giá.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã đánh giá
	 * @param hidden true = ẩn
	 * @return đánh giá đã đổi
	 */
	@Override
	public Review setHidden(Long id, boolean hidden) {
		Review r = id == null ? null : em.find(Review.class, id);
		if (r == null) {
			throw new BusinessException("error.review.notFound");
		}
		r.setStatus(hidden ? Review.STATUS_HIDDEN : Review.STATUS_VISIBLE);
		return r;
	}

	// ===================== HÀM PHỤ =====================

	private boolean exists(Long orderItemId) {
		return !em.createNamedQuery("Review.findByItem", Review.class)
				.setParameter("item", orderItemId).setMaxResults(1)
				.getResultList().isEmpty();
	}

	private void addStars(StringBuilder where, Map<String, Object> params,
			Integer stars) {
		if (stars != null && stars >= 1 && stars <= 5) {
			where.append(" AND r.rating = :s");
			params.put("s", stars.shortValue());
		}
	}

	private PageResult<Review> fetch(StringBuilder where,
			Map<String, Object> params, int page, int size) {
		String from = " FROM Review r JOIN %s r.orderItem i JOIN %s r.user u";
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(r)"
						+ from.formatted("", "") + where, Long.class),
				em.createQuery("SELECT r"
						+ from.formatted("FETCH", "FETCH") + where
						+ " ORDER BY r.createdAt DESC, r.id DESC",
						Review.class),
				params, page, size);
	}

	private String toJson(List<String> images) {
		if (images.isEmpty()) {
			return null;
		}
		JsonArrayBuilder array = Json.createArrayBuilder();
		images.forEach(array::add);
		return array.build().toString();
	}
}
