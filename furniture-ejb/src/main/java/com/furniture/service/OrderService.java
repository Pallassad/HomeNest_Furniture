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
//						tim, xem, xac nhan, giao, huy, nhan hang tra; dat
//						hang tu gio, don cua toi, VNPAY, thanh toan
//  ChangedSign		:	@nhat
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	13/12/2026
//  Content			:	Chup warranty_months vao order_items (F12)
//  ChangedSign		:	@vy
//---------------------------- EDIT3 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	13/12/2026
//  Content			:	Viet createFromQuote (F9); tach newItem nhan don gia
//  ChangedSign		:	@vy
//---------------------------- EDIT4 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	15/12/2026
//  Content			:	Trang thanh toan hien ma giam gia viet hoa (khach go
//						chu thuong van ra LUCKY10)
//  ChangedSign		:	@nhat

package com.furniture.service;

import com.furniture.dto.CheckoutForm;
import com.furniture.dto.CheckoutSummary;
import com.furniture.dto.CouponResult;
import com.furniture.dto.DeliveredItem;
import com.furniture.dto.PageResult;
import com.furniture.dto.ShippingQuote;
import com.furniture.entity.Address;
import com.furniture.entity.CartItem;
import com.furniture.entity.Coupon;
import com.furniture.entity.Order;
import com.furniture.entity.OrderItem;
import com.furniture.entity.Payment;
import com.furniture.entity.ProductVariant;
import com.furniture.entity.QuoteItem;
import com.furniture.entity.QuoteRequest;
import com.furniture.entity.ShippingZone;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.util.CatalogUtil;
import com.furniture.util.ShopUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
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
	private static final Set<String> PAY_STATUSES =
			Set.of("PENDING", "SUCCESS", "FAILED", "REFUNDED");
	private static final Set<String> STATUSES = Set.of("PENDING",
			"CONFIRMED", "SHIPPING", "DELIVERED", "CANCELLED",
			"RETURN_REQUESTED", "RETURNED");

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	@EJB
	private ProductCatalogLocal productCatalog;

	@EJB
	private CouponServiceLocal couponService;

	@EJB
	private CartServiceLocal cartService;

	@EJB
	private ShippingServiceLocal shippingService;

	@EJB
	private AddressServiceLocal addressService;

	/**
	 * Tạo đơn từ báo giá B2B đã được khách đồng ý: giá theo báo giá,
	 * COD, phí giao 0, trừ kho. Địa chỉ giao đọc từ báo giá. Chạy chung
	 * transaction với QuoteService.convert, thiếu kho thì hủy cả hai.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param quoteId mã yêu cầu báo giá đã ACCEPTED
	 * @return đơn hàng vừa tạo
	 */
	@Override
	public Order createFromQuote(Long quoteId) {
		QuoteRequest q = quoteId == null ? null
				: em.find(QuoteRequest.class, quoteId);
		Order o = new Order();

		if (q == null || !QuoteRequest.ACCEPTED.equals(q.getStatus())
				|| q.getUser() == null || q.getReceiverName() == null
				|| q.getReceiverPhone() == null || q.getProvince() == null
				|| q.getShippingAddress() == null) {
			throw new BusinessException("error.quote.badStatus",
					q == null ? "" : q.getCode());
		}
		for (QuoteItem i : q.getItems()) {
			if (!i.getVariant().isActive()) {
				throw new BusinessException("error.checkout.unavailable",
						i.getVariant().getSku());
			}
			o.getItems().add(newItem(o, i.getVariant(), i.getQty(),
					i.getUnitPrice()));
		}
		o.setCode(ShopUtil.nextCode(em, "Orders", "OD"));
		o.setUser(q.getUser());
		o.setStatus("PENDING");
		o.setPaymentMethod("COD");
		o.setReceiverName(q.getReceiverName());
		o.setReceiverPhone(q.getReceiverPhone());
		o.setProvince(q.getProvince());
		o.setShippingAddress(q.getShippingAddress() + ", "
				+ q.getProvince());
		o.setSubtotal(q.getItemsTotal());
		o.setDiscount(BigDecimal.ZERO);
		o.setShippingFee(BigDecimal.ZERO);
		o.setTotal(o.getSubtotal());
		o.setNote("B2B " + q.getCode());
		em.persist(o);
		em.flush();
		for (QuoteItem i : q.getItems()) {
			productCatalog.adjustStock(i.getVariant().getId(), -i.getQty());
		}
		em.flush();
		return o;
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
		String why = reason(reason);

		return doCancel(move(id, "PENDING", "CANCELLED"), why);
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

	// ===================== KHÁCH: ĐẶT HÀNG =====================

	/**
	 * Tóm tắt đơn ở trang thanh toán, không ghi CSDL. Chạy ngoài
	 * transaction (SUPPORTS) để lỗi mã giảm giá không làm hỏng cả trang.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param addressId địa chỉ chọn, null = địa chỉ mặc định
	 * @param couponCode mã giảm giá, có thể trống
	 * @return tóm tắt đơn
	 */
	@Override
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public CheckoutSummary summarize(Long userId, Long addressId,
			String couponCode) {
		CheckoutSummary sum = new CheckoutSummary();
		Address a = addressId == null ? addressService.getDefault(userId)
				: addressService.findOwned(addressId, userId);
		String code = TextUtil.trimToNull(couponCode);

		// @nhat: mã lưu viết hoa, hiện lại đúng mã khách đã áp
		code = code == null ? null : code.toUpperCase(Locale.ROOT);
		sum.setItems(cartService.list(userId));
		sum.setAddress(a);
		sum.setSubtotal(subtotal(sum.getItems()));
		sum.setCouponCode(code);
		if (code != null) {
			try {
				sum.setDiscount(couponService.preview(code, userId,
						sum.getSubtotal()).getDiscount());
			} catch (BusinessException e) {
				sum.setCouponError(e.getMessage(), e.getArgs());
			}
		}
		if (a != null) {
			try {
				ShippingQuote q = shippingService.quote(a.getProvince(),
						sum.getSubtotal());
				sum.setShippingFee(q.getFee());
				sum.setFreeShip(q.isFreeShip());
			} catch (BusinessException e) {
				sum.setShippingError(e.getMessage());
			}
		}
		return sum;
	}

	/**
	 * Đặt hàng từ giỏ trong 1 transaction (HomeNest_Spec.md F6).
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param form địa chỉ, mã giảm giá, cách thanh toán, ghi chú
	 * @return đơn vừa tạo
	 */
	@Override
	public Order placeOrder(Long userId, CheckoutForm form) {
		Address a;
		List<CartItem> cart;
		BigDecimal sub;
		ShippingQuote ship;
		CouponResult coupon = null;
		Order o = new Order();

		form.normalize();
		if (!Set.of("COD", "VNPAY").contains(form.getPaymentMethod())) {
			throw BusinessException.field("paymentMethod",
					"error.validation");
		}
		if (CatalogUtil.tooLong(form.getNote(), MAX_REASON)) {
			throw BusinessException.field("note", "error.checkout.note");
		}
		a = addressService.findOwned(form.getAddressId(), userId);
		if (a == null) {
			throw BusinessException.field("addressId",
					"error.checkout.address");
		}
		cart = cartService.list(userId);
		if (cart.isEmpty()) {
			throw new BusinessException("error.cart.empty");
		}
		for (CartItem c : cart) {
			if (!c.isAvailable()) {
				throw new BusinessException("error.checkout.unavailable",
						c.getVariant().getSku());
			}
		}
		sub = subtotal(cart);
		ship = shippingService.quote(a.getProvince(), sub);
		if (form.getCouponCode() != null) {
			coupon = couponService.preview(form.getCouponCode(), userId, sub);
		}

		o.setCode(ShopUtil.nextCode(em, "Orders", "OD"));
		o.setUser(em.getReference(User.class, userId));
		o.setStatus("PENDING");
		o.setPaymentMethod(form.getPaymentMethod());
		o.setReceiverName(a.getReceiver());
		o.setReceiverPhone(a.getPhone());
		o.setProvince(a.getProvince());
		o.setShippingAddress(a.getFullText());
		o.setShippingZone(em.getReference(ShippingZone.class,
				ship.getZoneId()));
		o.setSubtotal(sub);
		o.setDiscount(coupon == null ? BigDecimal.ZERO : coupon.getDiscount());
		o.setShippingFee(ship.getFee());
		o.setTotal(sub.subtract(o.getDiscount()).add(ship.getFee()));
		o.setNote(form.getNote());
		if (coupon != null) {
			o.setCoupon(em.getReference(Coupon.class, coupon.getCouponId()));
		}
		if ("VNPAY".equals(o.getPaymentMethod())
				&& o.getTotal().signum() <= 0) {
			throw BusinessException.field("paymentMethod",
					"error.checkout.zeroVnpay");
		}
		for (CartItem c : cart) {
			o.getItems().add(newItem(o, c.getVariant(), c.getQty(),
					c.getVariant().getPrice()));
		}
		em.persist(o);
		em.flush();

		if (coupon != null) {
			couponService.apply(form.getCouponCode(), userId, o.getId(), sub);
		}
		for (CartItem c : cart) {
			productCatalog.adjustStock(c.getVariant().getId(), -c.getQty());
			em.remove(c);
		}
		if ("VNPAY".equals(o.getPaymentMethod())) {
			addVnpayPayment(o);
		}
		em.flush();
		return o;
	}

	// ===================== KHÁCH: ĐƠN CỦA TÔI =====================

	/**
	 * Đơn của khách, mới nhất trước.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Order> listMine(Long userId, int page, int size) {
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(o) FROM Orders o WHERE"
						+ " o.user.id = :u", Long.class),
				em.createQuery("SELECT o FROM Orders o WHERE o.user.id = :u"
						+ " ORDER BY o.createdAt DESC", Order.class),
				Map.of("u", userId), page, size);
	}

	/**
	 * Đơn của khách kèm món và thanh toán.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param userId mã khách hàng
	 * @return đơn, hoặc null nếu không phải của khách này
	 */
	@Override
	public Order findMine(Long id, Long userId) {
		Order o = findDetail(id);

		return o != null && o.getUser().getId().equals(userId) ? o : null;
	}

	/**
	 * Khách hủy đơn đang chờ xác nhận.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param userId mã khách hàng
	 * @param reason lý do hủy
	 * @return đơn sau khi hủy
	 */
	@Override
	public Order cancelMine(Long id, Long userId, String reason) {
		String why = reason(reason);

		requireMine(id, userId);
		return doCancel(move(id, "PENDING", "CANCELLED"), why);
	}

	/**
	 * Khách yêu cầu trả hàng trong 7 ngày sau khi giao.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param userId mã khách hàng
	 * @param reason lý do trả hàng
	 * @return đơn sau khi đổi
	 */
	@Override
	public Order requestReturn(Long id, Long userId, String reason) {
		String why = reason(reason);
		Order o = requireMine(id, userId);

		if (!o.isReturnable()) {
			throw new BusinessException("error.order.returnExpired");
		}
		o.setStatus("RETURN_REQUESTED");
		o.setReturnReason(why);
		return o;
	}

	// ===================== VNPAY =====================

	/**
	 * Tạo lần thanh toán VNPAY mới cho đơn chưa trả tiền.
	 * @author Nguyen Si Minh Nhat
	 * @param orderId mã đơn
	 * @param userId mã khách hàng
	 * @return lần thanh toán vừa tạo
	 */
	@Override
	public Payment newVnpayPayment(Long orderId, Long userId) {
		Order o = requireMine(orderId, userId);

		if (!o.isAwaitingPayment()) {
			throw new BusinessException("error.payment.notAwaiting");
		}
		for (Payment p : o.getPayments()) {
			if ("PENDING".equals(p.getStatus())) {
				p.setStatus("FAILED");
			}
		}
		return addVnpayPayment(o);
	}

	/**
	 * Lần thanh toán theo mã giao dịch, kèm đơn.
	 * @author Nguyen Si Minh Nhat
	 * @param txnRef mã giao dịch
	 * @return lần thanh toán, hoặc null
	 */
	@Override
	public Payment findPayment(String txnRef) {
		List<Payment> list = txnRef == null ? List.of()
				: em.createQuery("SELECT p FROM Payment p JOIN FETCH p.order"
						+ " WHERE p.txnRef = :t", Payment.class)
						.setParameter("t", txnRef).getResultList();

		return list.isEmpty() ? null : list.get(0);
	}

	/**
	 * Ghi kết quả VNPAY; khóa dòng để IPN và trang trả về không ghi 2 lần.
	 * @author Nguyen Si Minh Nhat
	 * @param txnRef mã giao dịch
	 * @param amount số tiền VNPAY báo (đồng)
	 * @param success true nếu thành công
	 * @param bankCode mã ngân hàng
	 * @param raw chuỗi tham số VNPAY gửi về
	 * @return mã trả lời IPN (00, 01, 02, 04)
	 */
	@Override
	public String confirmVnpay(String txnRef, long amount, boolean success,
			String bankCode, String raw) {
		Payment p = findPayment(txnRef);

		if (p == null) {
			return "01";
		}
		p = em.find(Payment.class, p.getId(), LockModeType.PESSIMISTIC_WRITE);
		if (p.getAmount().longValue() != amount) {
			return "04";
		}
		if (!"PENDING".equals(p.getStatus())) {
			return "02";
		}
		p.setBankCode(CatalogUtil.tooLong(bankCode, 20) ? null : bankCode);
		p.setRawResponse(raw);
		if (success && p.getOrder().isAwaitingPayment()) {
			p.setStatus("SUCCESS");
			p.setPaidAt(LocalDateTime.now());
		} else {
			p.setStatus("FAILED");
		}
		return "00";
	}

	// ===================== QUẢN TRỊ: THANH TOÁN =====================

	/**
	 * Tìm các lần thanh toán, mới nhất trước.
	 * @author Nguyen Si Minh Nhat
	 * @param keyword mã đơn hoặc mã giao dịch
	 * @param status trạng thái, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Payment> searchPayments(String keyword, String status,
			int page, int size) {
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		Map<String, Object> params = new HashMap<>();
		String kw = TextUtil.trimToNull(keyword);

		if (kw != null) {
			where.append(" AND (LOWER(p.order.code) LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(p.txnRef) LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (CatalogUtil.isOneOf(PAY_STATUSES, status)) {
			where.append(" AND p.status = :st");
			params.put("st", status);
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(p) FROM Payment p" + where,
						Long.class),
				em.createQuery("SELECT p FROM Payment p JOIN FETCH p.order"
						+ where + " ORDER BY p.createdAt DESC", Payment.class),
				params, page, size);
	}

	/**
	 * Đếm lần thanh toán theo trạng thái.
	 * @author Nguyen Si Minh Nhat
	 * @return trạng thái -> số lần, "ALL" là tổng
	 */
	@Override
	public Map<String, Long> countPayments() {
		return ShopUtil.countByStatus(em, "Payment");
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

	/**
	 * Hủy đơn: ghi lý do, cộng lại kho, hoàn lượt mã giảm giá; tiền đã
	 * trả qua VNPAY chuyển REFUNDED (hoàn tay), lần chờ trả thì FAILED.
	 * @author Nguyen Si Minh Nhat
	 * @param o đơn đã chuyển sang CANCELLED
	 * @param why lý do hủy
	 * @return đơn sau khi hủy
	 */
	private Order doCancel(Order o, String why) {
		o.setCancelReason(why);
		restock(o);
		couponService.release(o.getId());
		for (Payment p : o.getPayments()) {
			if ("SUCCESS".equals(p.getStatus())) {
				p.setStatus("REFUNDED");
			} else if ("PENDING".equals(p.getStatus())) {
				p.setStatus("FAILED");
			}
		}
		return o;
	}

	/**
	 * Kiểm lý do (hủy / trả hàng): bắt buộc, tối đa 500 ký tự.
	 * @author Nguyen Si Minh Nhat
	 * @param reason lý do khách / nhân viên nhập
	 * @return lý do đã cắt khoảng trắng
	 */
	private static String reason(String reason) {
		String why = TextUtil.trimToNull(reason);

		if (why == null || why.length() > MAX_REASON) {
			throw BusinessException.field("reason", why == null
					? "error.order.reasonRequired"
					: "error.order.reasonTooLong");
		}
		return why;
	}

	/**
	 * Đơn của khách, không phải thì báo không tìm thấy.
	 * @author Nguyen Si Minh Nhat
	 * @param id mã đơn
	 * @param userId mã khách hàng
	 * @return đơn
	 */
	private Order requireMine(Long id, Long userId) {
		Order o = findMine(id, userId);

		if (o == null) {
			throw new BusinessException("error.order.notFound");
		}
		return o;
	}

	/**
	 * Tổng tiền hàng theo giá hiện tại.
	 * @author Nguyen Si Minh Nhat
	 * @param cart các dòng giỏ
	 * @return tổng tiền
	 */
	private static BigDecimal subtotal(List<CartItem> cart) {
		return cart.stream().map(CartItem::getLineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	/**
	 * Dòng đơn chụp lại tên, mô tả, SKU, đơn giá lúc mua.
	 * @author Nguyen Si Minh Nhat
	 * @param o đơn
	 * @param v biến thể được mua
	 * @param qty số lượng
	 * @param unitPrice đơn giá chốt (giá bán hoặc giá báo B2B)
	 * @return dòng đơn
	 */
	private static OrderItem newItem(Order o, ProductVariant v, int qty,
			BigDecimal unitPrice) {
		OrderItem it = new OrderItem();

		it.setOrder(o);
		it.setVariant(v);
		it.setProductName(v.getProduct().getName());
		it.setVariantDesc(TextUtil.trimToNull(v.getLabel()));
		it.setSku(v.getSku());
		it.setUnitPrice(unitPrice);
		it.setQty(qty);
		it.setWarrantyMonths(v.getProduct().getWarrantyMonths()); // @vy
		return it;
	}

	/**
	 * Thêm 1 lần thanh toán VNPAY PENDING, mã giao dịch = mã đơn + số lần.
	 * @author Nguyen Si Minh Nhat
	 * @param o đơn
	 * @return lần thanh toán
	 */
	private Payment addVnpayPayment(Order o) {
		Payment p = new Payment();

		p.setOrder(o);
		p.setMethod("VNPAY");
		p.setAmount(o.getTotal());
		p.setStatus("PENDING");
		p.setTxnRef(o.getCode() + "-" + (o.getPayments().size() + 1));
		o.getPayments().add(p);
		em.persist(p);
		return p;
	}
}
