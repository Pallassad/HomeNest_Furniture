//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductCatalogLocal.java
//  Purpose			:	Interface @Local cua ProductCatalog (Nhom 2)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	09/12/2026
//  Content			:	Them findVisible cho bai viet gan san pham (F10)
//  ChangedSign		:	@vy

package com.furniture.service;

import com.furniture.dto.AdviceProduct;
import com.furniture.dto.CartLine;
import com.furniture.entity.Product;
import com.furniture.entity.ProductVariant;

import jakarta.ejb.Local;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;


/**
 * Interface @Local: Cửa giao tiếp sản phẩm, biến thể và tồn kho của Nhóm 2.
 * Nhóm khác đọc sản phẩm và đổi tồn kho CHỈ qua interface này.
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6). Muốn đổi
 * chữ ký method phải báo cả nhóm.
 * @author Nhom 6
 */
@Local
public interface ProductCatalogLocal {

	/**
	 * Tìm biến thể: giá, tồn kho, trạng thái, tên sản phẩm.
	 * Nhóm 1, 3, 4 gọi.
	 * @author Nhom 6
	 * @param variantId mã biến thể
	 * @return biến thể tìm thấy, hoặc null
	 */
	ProductVariant findVariant(Long variantId);

	/**
	 * Cửa DUY NHẤT để đổi tồn kho. Chạy trong transaction của
	 * người gọi (F4 duyệt phiếu nhập, F6 đặt / hủy / trả đơn).
	 * Tồn kho sau khi đổi < 0 thì ném BusinessException
	 * ("error.stock.notEnough").
	 * ĐOÁN: trả về tồn kho mới, spec không ghi kiểu trả về.
	 * @author Nhom 6
	 * @param variantId mã biến thể
	 * @param delta số cộng thêm (dương) hoặc trừ đi (âm)
	 * @return tồn kho sau khi đổi
	 */
	int adjustStock(Long variantId, int delta);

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
	List<AdviceProduct> searchForAdvice(String spaceGroup, String style,
			BigDecimal maxPrice, int limit);

	/**
	 * Tách combo thành từng dòng (biến thể, số lượng).
	 * Nhóm 3 (F6) gọi khi thêm combo vào giỏ.
	 * ĐOÁN: chưa trả về giá sau giảm của combo (giỏ không lưu
	 * giá). Xem câu hỏi mở số 4 trong ghi chú.
	 * @author Nhom 6
	 * @param comboId mã combo
	 * @return các dòng hàng của combo
	 */
	List<CartLine> comboLines(Long comboId);

	/**
	 * Sản phẩm khách đang xem được trong các mã cho trước (cùng điều
	 * kiện trang /products). Mã không có / đang ẩn bị bỏ qua; xếp theo
	 * tên. Nhóm 4 (F10) gọi.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param productIds các mã sản phẩm cần kiểm tra
	 * @return sản phẩm khách thấy được, rỗng nếu không có mã nào
	 */
	List<Product> findVisible(Collection<Long> productIds);
}
