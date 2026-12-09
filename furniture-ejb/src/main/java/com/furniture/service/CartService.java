//---------------------------- MAIN ----------------------------//
//  Filename		:	CartService.java
//  Purpose			:	Nghiep vu gio hang (Nhom 3)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Viet nghiep vu that: xem, them, sua, xoa, dem mon,
//						addItems cho F8 (F6)
//  ChangedSign		:	@nhat

package com.furniture.service;

import com.furniture.dto.CartLine;
import com.furniture.entity.CartItem;
import com.furniture.entity.ProductVariant;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;


/**
 * Nghiệp vụ giỏ hàng (Nhóm 3, F6).
 *
 * Quy tắc (HomeNest_Spec.md F6):
 *  - Mỗi biến thể 1 dòng (uq_cart_line), số lượng 1–99.
 *  - Không lưu giá: luôn đọc giá mới nhất của biến thể.
 *  - Chỉ thêm được biến thể và sản phẩm đang bán, không quá tồn kho.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class CartService implements CartServiceLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Thêm nhiều món một lần (F8); món nào lỗi thì báo lỗi món đó.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param lines các dòng cần thêm
	 */
	@Override
	public void addItems(Long userId, List<CartLine> lines) {
		for (CartLine l : lines) {
			add(userId, l.getVariantId(), l.getQty());
		}
	}

	/**
	 * Các món trong giỏ kèm biến thể và sản phẩm.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @return các dòng giỏ, mới thêm trước
	 */
	@Override
	public List<CartItem> list(Long userId) {
		List<CartItem> list = em.createQuery("SELECT c FROM CartItem c"
				+ " JOIN FETCH c.variant v JOIN FETCH v.product WHERE"
				+ " c.user.id = :u ORDER BY c.createdAt DESC, c.id DESC",
				CartItem.class).setParameter("u", userId).getResultList();

		// Nạp sẵn ảnh để JSP hiện ảnh đại diện ngoài transaction
		list.forEach(c -> c.getVariant().getProduct().getImages().size());
		return list;
	}

	/**
	 * Thêm 1 món; đã có thì cộng dồn.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param variantId mã biến thể
	 * @param qty số lượng thêm
	 * @return tổng số món trong giỏ
	 */
	@Override
	public int add(Long userId, Long variantId, int qty) {
		CartItem c = find(userId, variantId);

		if (qty < 1) {
			throw new BusinessException("error.cart.qty");
		}
		if (c == null) {
			c = new CartItem();
			c.setUser(em.getReference(User.class, userId));
			c.setVariant(sellable(variantId));
			c.setQty(0);
			em.persist(c);
		}
		setQty(c, Math.min(MAX_QTY, c.getQty() + qty));
		em.flush();
		return count(userId);
	}

	/**
	 * Đổi số lượng 1 món; 0 là xóa.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param variantId mã biến thể
	 * @param qty số lượng mới
	 * @return tổng số món trong giỏ
	 */
	@Override
	public int update(Long userId, Long variantId, int qty) {
		CartItem c = find(userId, variantId);

		if (qty < 0 || qty > MAX_QTY) {
			throw new BusinessException("error.cart.qty");
		}
		if (c != null) {
			if (qty == 0) {
				em.remove(c);
			} else {
				setQty(c, qty);
			}
			em.flush();
		}
		return count(userId);
	}

	/**
	 * Tổng số lượng trong giỏ.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @return tổng số lượng
	 */
	@Override
	public int count(Long userId) {
		Long n = em.createQuery("SELECT SUM(c.qty) FROM CartItem c WHERE"
				+ " c.user.id = :u", Long.class)
				.setParameter("u", userId).getSingleResult();

		return n == null ? 0 : n.intValue();
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Dòng giỏ của khách cho biến thể này.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param variantId mã biến thể
	 * @return dòng giỏ, hoặc null
	 */
	private CartItem find(Long userId, Long variantId) {
		List<CartItem> list = variantId == null ? List.of()
				: em.createQuery("SELECT c FROM CartItem c WHERE"
						+ " c.user.id = :u AND c.variant.id = :v",
						CartItem.class)
						.setParameter("u", userId)
						.setParameter("v", variantId).getResultList();

		return list.isEmpty() ? null : list.get(0);
	}

	/**
	 * Biến thể đang bán (cả sản phẩm cũng đang bán).
	 * @author Nguyen Si Minh Nhat
	 * @param variantId mã biến thể
	 * @return biến thể
	 */
	private ProductVariant sellable(Long variantId) {
		ProductVariant v = variantId == null ? null
				: em.find(ProductVariant.class, variantId);

		if (v == null || !v.isActive() || !v.getProduct().isActive()) {
			throw new BusinessException("error.cart.unavailable");
		}
		return v;
	}

	/**
	 * Gán số lượng, không vượt tồn kho.
	 * @author Nguyen Si Minh Nhat
	 * @param c dòng giỏ
	 * @param qty số lượng mới (1–99)
	 */
	private static void setQty(CartItem c, int qty) {
		int stock = c.getVariant().getStock();

		if (stock < 1) {
			throw new BusinessException("error.cart.outOfStock",
					c.getVariant().getSku());
		}
		if (qty > stock) {
			throw new BusinessException("error.cart.notEnough",
					c.getVariant().getSku(), stock);
		}
		c.setQty(qty);
	}
}
