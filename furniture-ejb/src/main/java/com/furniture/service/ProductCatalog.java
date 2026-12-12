//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductCatalog.java
//  Purpose			:	Cua giao tiep san pham, bien the, ton kho cua Nhom 2
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Van Dang
//  Edit date		:	03/12/2026
//  Content			:	Viet nghiep vu that cho 4 method (thay ban khung)
//  ChangedSign		:	@nvdang
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	09/12/2026
//  Content			:	Them findVisible cho bai viet gan san pham (F10)
//  ChangedSign		:	@vy

package com.furniture.service;

import com.furniture.dto.AdviceProduct;
import com.furniture.dto.CartLine;
import com.furniture.entity.ComboItem;
import com.furniture.entity.Product;
import com.furniture.entity.ProductVariant;
import com.furniture.exception.BusinessException;
import com.furniture.util.TextUtil;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;


/**
 * Cửa giao tiếp sản phẩm, biến thể và tồn kho của Nhóm 2.
 * Nhóm khác đọc sản phẩm và đổi tồn kho CHỈ qua interface này.
 * Mỗi method public là 1 transaction (mặc định REQUIRED).
 * @author Nhom 6
 */
@Stateless
public class ProductCatalog implements ProductCatalogLocal {

	/** Số biến thể tối đa gửi cho AI mỗi lần (giới hạn độ dài prompt). */
	private static final int MAX_ADVICE = 100;

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Tìm biến thể: giá, tồn kho, trạng thái, tên sản phẩm.
	 * Nhóm 1, 3, 4 gọi.
	 * @author Nhom 6
	 * @param variantId mã biến thể
	 * @return biến thể tìm thấy, hoặc null
	 */
	@Override
	public ProductVariant findVariant(Long variantId) {
		return variantId == null ? null
				: em.find(ProductVariant.class, variantId);
	}

	/**
	 * Cửa DUY NHẤT để đổi tồn kho. Chạy trong transaction của
	 * người gọi (F4 duyệt phiếu nhập, F6 đặt / hủy / trả đơn).
	 * Tồn kho sau khi đổi < 0 thì ném BusinessException
	 * ("error.stock.notEnough").
	 * @author Nhom 6
	 * @param variantId mã biến thể
	 * @param delta số cộng thêm (dương) hoặc trừ đi (âm)
	 * @return tồn kho sau khi đổi
	 */
	@Override
	public int adjustStock(Long variantId, int delta) {
		// Khóa dòng (UPDLOCK) để 2 giao dịch cùng trừ kho không đọc
		// cùng một số tồn cũ rồi ghi đè nhau.
		ProductVariant v = variantId == null ? null
				: em.find(ProductVariant.class, variantId,
						LockModeType.PESSIMISTIC_WRITE);
		long stock;

		if (v == null) {
			throw new BusinessException("error.variant.notFound");
		}
		stock = (long) v.getStock() + delta;
		if (stock < 0) {
			throw new BusinessException("error.stock.notEnough");
		}
		if (stock > Integer.MAX_VALUE) {
			throw new BusinessException("error.validation");
		}
		v.setStock((int) stock);
		return v.getStock();
	}

	/**
	 * Lấy biến thể ACTIVE, còn hàng, để gửi kèm câu hỏi cho AI.
	 * Nhóm 1 (F8) gọi.
	 * @author Nhom 6
	 * @param spaceGroup HOME, OFFICE hoặc RESTAURANT
	 * @param style phong cách (null = mọi phong cách)
	 * @param maxPrice giá tối đa (null = không giới hạn)
	 * @param limit số dòng tối đa
	 * @return danh sách biến thể phù hợp
	 */
	@Override
	public List<AdviceProduct> searchForAdvice(String spaceGroup, String style,
			BigDecimal maxPrice, int limit) {
		String st = TextUtil.trimToNull(style);
		TypedQuery<ProductVariant> q = em.createQuery("SELECT DISTINCT v"
				+ " FROM ProductVariant v JOIN v.product p JOIN p.spaces s"
				+ " WHERE v.status = 'ACTIVE' AND p.status = 'ACTIVE'"
				+ " AND v.stock > 0 AND s.spaceGroup = :g"
				+ (st == null ? "" : " AND LOWER(p.style) = :style")
				+ (maxPrice == null ? "" : " AND v.price <= :max")
				+ " ORDER BY v.price", ProductVariant.class)
				.setParameter("g", spaceGroup)
				.setMaxResults(Math.min(Math.max(limit, 1), MAX_ADVICE));

		if (st != null) {
			q.setParameter("style", st.toLowerCase());
		}
		if (maxPrice != null) {
			q.setParameter("max", maxPrice);
		}
		return q.getResultList().stream().map(v -> new AdviceProduct(
				v.getProduct().getId(), v.getId(), v.getProduct().getName(),
				v.getLabel(), v.getProduct().getStyle(), v.getPrice(),
				v.getStock())).toList();
	}

	/**
	 * Tách combo thành từng dòng (biến thể, số lượng).
	 * Nhóm 3 (F6) gọi khi thêm combo vào giỏ.
	 * Chỉ trả về biến thể + số lượng; giá luôn đọc lại lúc thanh toán.
	 * @author Nhom 6
	 * @param comboId mã combo
	 * @return các dòng hàng của combo
	 */
	@Override
	public List<CartLine> comboLines(Long comboId) {
		List<ComboItem> items = em.createQuery("SELECT i FROM ComboItem i"
				+ " WHERE i.combo.id = :id AND i.combo.status = 'ACTIVE'",
				ComboItem.class).setParameter("id", comboId).getResultList();

		if (items.isEmpty()) {
			throw new BusinessException("error.combo.notFound");
		}
		return items.stream().map(i -> new CartLine(i.getVariant().getId(),
				i.getQty())).toList();
	}

	/**
	 * Sản phẩm khách đang xem được trong các mã cho trước, xếp theo
	 * tên. Nhóm 4 (F10) gọi.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param productIds các mã sản phẩm cần kiểm tra
	 * @return sản phẩm khách thấy được, rỗng nếu không có mã nào
	 */
	@Override
	public List<Product> findVisible(Collection<Long> productIds) {
		if (productIds == null || productIds.isEmpty()) {
			return List.of();
		}
		return em.createQuery("SELECT p FROM Product p"
				+ ProductService.PUBLIC + ") AND p.id IN :ids"
				+ " ORDER BY p.name", Product.class)
				.setParameter("ids", productIds).getResultList();
	}
}
