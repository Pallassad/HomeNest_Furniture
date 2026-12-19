//---------------------------- MAIN ----------------------------//
//  Filename		:	WishlistService.java
//  Purpose			:	Nghiep vu danh sach yeu thich: thich / bo thich,
//						xem danh sach (F6)
//  Create date		:	15/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.entity.Product;
import com.furniture.entity.User;
import com.furniture.entity.Wishlist;
import com.furniture.entity.WishlistPK;
import com.furniture.exception.BusinessException;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


/**
 * Danh sách yêu thích (bảng wishlists, khóa chính user_id + product_id).
 *
 * Quy tắc:
 *  - Mỗi sản phẩm 1 dòng cho mỗi khách (khóa chính kép).
 *  - Chỉ thích được sản phẩm khách đang xem được (đang bán, danh mục
 *    đang hiện, có biến thể đang bán).
 *  - Tối đa MAX_ITEMS sản phẩm mỗi khách.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nguyen Si Minh Nhat
 */
@Stateless
public class WishlistService implements WishlistServiceLocal {

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Mã các sản phẩm khách đã thích.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @return tập mã sản phẩm
	 */
	@Override
	public Set<Long> productIds(Long userId) {
		return new HashSet<>(em.createQuery("SELECT w.product.id FROM"
				+ " Wishlist w WHERE w.user.id = :u", Long.class)
				.setParameter("u", userId).getResultList());
	}

	/**
	 * Các sản phẩm đã thích, mới thích trước.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @return danh sách sản phẩm
	 */
	@Override
	public List<Product> list(Long userId) {
		List<Product> list = em.createQuery("SELECT p FROM Wishlist w"
				+ " JOIN w.product p JOIN FETCH p.category WHERE"
				+ " w.user.id = :u ORDER BY w.createdAt DESC, p.id DESC",
				Product.class).setParameter("u", userId).getResultList();

		// Nạp sẵn biến thể, ảnh để JSP dùng ngoài transaction
		for (Product p : list) {
			p.getVariants().size();
			p.getImages().size();
		}
		return list;
	}

	/**
	 * Thích nếu chưa thích, bỏ thích nếu đã thích.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param productId mã sản phẩm
	 * @return true nếu sản phẩm đang nằm trong danh sách
	 */
	@Override
	public boolean toggle(Long userId, Long productId) {
		Wishlist w = find(userId, productId);

		if (w != null) {
			em.remove(w);
			return false;
		}
		if (!visible(productId)) {
			throw new BusinessException("error.wishlist.unavailable");
		}
		if (count(userId) >= MAX_ITEMS) {
			throw new BusinessException("error.wishlist.full", MAX_ITEMS);
		}
		w = new Wishlist();
		w.setId(new WishlistPK(userId, productId));
		w.setUser(em.getReference(User.class, userId));
		w.setProduct(em.getReference(Product.class, productId));
		em.persist(w);
		em.flush();
		return true;
	}

	/**
	 * Bỏ 1 sản phẩm khỏi danh sách.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param productId mã sản phẩm
	 */
	@Override
	public void remove(Long userId, Long productId) {
		Wishlist w = find(userId, productId);

		if (w != null) {
			em.remove(w);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Dòng yêu thích theo khóa chính.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @param productId mã sản phẩm
	 * @return dòng yêu thích, hoặc null
	 */
	private Wishlist find(Long userId, Long productId) {
		return userId == null || productId == null ? null
				: em.find(Wishlist.class, new WishlistPK(userId, productId));
	}

	/**
	 * Số sản phẩm trong danh sách của khách.
	 * @author Nguyen Si Minh Nhat
	 * @param userId mã khách hàng
	 * @return số sản phẩm
	 */
	private long count(Long userId) {
		return em.createQuery("SELECT COUNT(w) FROM Wishlist w WHERE"
				+ " w.user.id = :u", Long.class)
				.setParameter("u", userId).getSingleResult();
	}

	/**
	 * Sản phẩm khách xem được (cùng điều kiện với trang /products).
	 * @author Nguyen Si Minh Nhat
	 * @param productId mã sản phẩm
	 * @return true nếu xem được
	 */
	private boolean visible(Long productId) {
		return productId != null && em.createQuery("SELECT COUNT(p) FROM"
				+ " Product p" + ProductService.PUBLIC + ") AND p.id = :id",
				Long.class).setParameter("id", productId)
				.getSingleResult() > 0;
	}
}
