//---------------------------- MAIN ----------------------------//
//  Filename		:	OrderService.java
//  Purpose			:	Nghiep vu don hang (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Viet findDeliveredItem va nghiep vu quan tri don:
//						tim, xem, xac nhan, giao, huy, nhan hang tra
//  ChangedSign		:	@nhat

package com.furniture.service;

import com.furniture.dto.DeliveredItem;
import com.furniture.dto.PageResult;
import com.furniture.entity.Order;
import com.furniture.entity.OrderItem;
import com.furniture.entity.Payment;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.ShopUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Nghiệp vụ đơn hàng (Nhóm 3, F6).
 *
 * Vòng đời (HomeNest_Spec.md mục 5, F6):
 *  PENDING -> CONFIRMED -> SHIPPING -> DELIVERED -> RETURN_REQUESTED
 *  -> RETURNED; PENDING -> CANCELLED. Đổi sai bước thì báo
 *  error.order.badStatus.
 * Tồn kho chỉ đổi qua ProductCatalog.adjustStock (hợp đồng EJB).
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class OrderService implements OrderServiceLocal {

	private static final int MAX_REASON = 500;
	private static final int MAX_TRACKING = 50;
	private static final Set<String> STATUSES = Set.of("PENDING",
			"CONFIRMED", "SHIPPING", "DELIVERED", "CANCELLED",
			"RETURN_REQUESTED", "RETURNED");

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	@EJB
	private ProductCatalogLocal productCatalog;

	@EJB
	private CouponServiceLocal couponService;

	/**
	 * Tạo đơn từ báo giá B2B, dùng đơn giá trong báo giá.
	 * TODO Nhóm 3 (F6): chờ Nhóm 4 (F9) công bố cách đọc báo giá.
	 * @author Nhom 6
	 * @param quoteId mã yêu cầu báo giá đã ACCEPTED
	 * @return đơn hàng vừa tạo
	 */
	@Override
	public Order createFromQuote(Long quoteId) {
		throw new BusinessException("error.notImplemented");
	}

	/**
	 * Kiểm món thuộc khách này và đơn đã giao.
	 * @author Nguyen Si Minh Nhat
	 * @param orderItemId mã dòng đơn
	 * @param userId mã khách đang đăng nhập
	 * @return thông tin món đã giao, có ngày giao
	 */
	@Override
	public DeliveredItem findDeliveredItem(Long orderItemId, Long userId) {
		OrderItem it = orderItemId == null ? null
				: em.find(OrderItem.class, orderItemId);
		Order o = it == null ? null : it.getOrder();

		if (o == null || !o.getUser().getId().equals(userId)
				|| o.getDeliveredAt() == null
				|| !Set.of("DELIVERED", "RETURN_REQUESTED", "RETURNED")
						.contains(o.getStatus())) {
			throw new BusinessException("error.order.notDelivered");
		}
		return new DeliveredItem(it.getId(), o.getId(),
				it.getVariant().getId(), it.getProductName(),
				o.getDeliveredAt());
	}

	// ===================== QUẢN TRỊ: ĐỌC =====================

	/**
	 * Tìm đơn có phân trang, mới nhất trước.
	 * @author Nguyen Si Minh Nhat
	 * @param keyword mã đơn, tên / điện thoại người nhận, email khách
	 * @param status trạng thái, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Order> search(String keyword, String status,
			int page, int size) {
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		Map<String, Object> params = new HashMap<>();
		String kw = TextUtil.trimToNull(keyword);

		if (kw != null) {
			where.append(" AND (LOWER(o.code) LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(o.receiverName) LIKE :kw ESCAPE '\\'"
					+ " OR o.receiverPhone LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(o.user.email) LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (CatalogUtil.isOneOf(STATUSES, status)) {
			where.append(" AND o.status = :st");
			params.put("st", status);
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(o) FROM Orders o" + where,
						Long.class),
				em.createQuery("SELECT o FROM Orders o JOIN FETCH o.user"
						+ where + " ORDER BY o.createdAt DESC", Order.class),
				params, page, size);
	}

	/**
	 * Đếm đơn theo trạng thái, khóa "ALL" là tổng.
	 * @author Nguyen Si Minh Nhat
	 * @return trạng thái -> số đơn
	 */
	@Override
	public Map<String, Long> countByStatus() {
		return ShopUtil.countByStatus(em, "Orders");
	}

	/**
	 * Đơn kèm khách, các dòng hàng và lần thanh toán.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @return đơn, hoặc null
	 */
	@Override
	public Order findDetail(Long id) {
		Order o = id == null ? null : em.find(Order.class, id);

		if (o != null) {
			o.getUser().getFullName();
			o.getItems().size();
			o.getPayments().size();
			if (o.getCoupon() != null) {
				o.getCoupon().getCode();
			}
			if (o.getShippingZone() != null) {
				o.getShippingZone().getName();
			}
		}
		return o;
	}

	// ===================== QUẢN TRỊ: ĐỔI TRẠNG THÁI =====================

	/**
	 * PENDING -> CONFIRMED.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @return đơn sau khi đổi
	 */
	@Override
	public Order confirm(Long id) {
		return move(id, "PENDING", "CONFIRMED");
	}

	/**
	 * CONFIRMED -> SHIPPING.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param trackingCode mã vận đơn, có thể trống
	 * @return đơn sau khi đổi
	 */
	@Override
	public Order ship(Long id, String trackingCode) {
		String code = TextUtil.trimToNull(trackingCode);
		Order o;

		if (CatalogUtil.tooLong(code, MAX_TRACKING)) {
			throw BusinessException.field("trackingCode",
					"error.order.trackingTooLong");
		}
		o = move(id, "CONFIRMED", "SHIPPING");
		o.setShippedAt(LocalDateTime.now());
		o.setTrackingCode(code);
		return o;
	}

	/**
	 * SHIPPING -> DELIVERED; đơn COD ghi 1 lần thanh toán thành công.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @return đơn sau khi đổi
	 */
	@Override
	public Order deliver(Long id) {
		Order o = move(id, "SHIPPING", "DELIVERED");
		LocalDateTime now = LocalDateTime.now();

		o.setDeliveredAt(now);
		if ("COD".equals(o.getPaymentMethod()) && o.getPayments().stream()
				.noneMatch(p -> "SUCCESS".equals(p.getStatus()))) {
			Payment p = new Payment();
			p.setOrder(o);
			p.setMethod("COD");
			p.setAmount(o.getTotal());
			p.setStatus("SUCCESS");
			p.setPaidAt(now);
			o.getPayments().add(p);
			em.persist(p);
		}
		return o;
	}

	/**
	 * PENDING -> CANCELLED, cộng lại tồn kho, hoàn lượt mã giảm giá.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param reason lý do hủy (bắt buộc)
	 * @return đơn sau khi đổi
	 */
	@Override
	public Order cancel(Long id, String reason) {
		String why = TextUtil.trimToNull(reason);
		Order o;

		if (why == null || why.length() > MAX_REASON) {
			throw BusinessException.field("reason", why == null
					? "error.order.reasonRequired"
					: "error.order.reasonTooLong");
		}
		o = move(id, "PENDING", "CANCELLED");
		o.setCancelReason(why);
		restock(o);
		couponService.release(o.getId());
		return o;
	}

	/**
	 * RETURN_REQUESTED -> RETURNED, cộng lại tồn kho, hoàn tiền.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @return đơn sau khi đổi
	 */
	@Override
	public Order completeReturn(Long id) {
		Order o = move(id, "RETURN_REQUESTED", "RETURNED");

		restock(o);
		for (Payment p : o.getPayments()) {
			if ("SUCCESS".equals(p.getStatus())) {
				p.setStatus("REFUNDED");
			}
		}
		return o;
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Đổi trạng thái đơn; đơn không ở trạng thái from thì báo lỗi.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param from trạng thái hiện tại bắt buộc
	 * @param to trạng thái mới
	 * @return đơn sau khi đổi
	 */
	private Order move(Long id, String from, String to) {
		Order o = id == null ? null : em.find(Order.class, id);

		if (o == null) {
			throw new BusinessException("error.order.notFound");
		}
		if (!from.equals(o.getStatus())) {
			throw new BusinessException("error.order.badStatus", o.getCode());
		}
		o.setStatus(to);
		return o;
	}

	/**
	 * Cộng lại tồn kho cho mọi dòng hàng của đơn.
	 * @author Nguyen Si Minh Nhat
	 * @param o đơn hàng
	 */
	private void restock(Order o) {
		List<OrderItem> items = o.getItems();

		for (OrderItem it : items) {
			productCatalog.adjustStock(it.getVariant().getId(), it.getQty());
		}
	}
}
