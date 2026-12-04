//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductServiceLocal.java
//  Purpose			:	Interface @Local quan ly san pham, bien the, anh
//						(F2, khu quan tri)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.ProductFilter;
import com.furniture.dto.ProductForm;
import com.furniture.dto.VariantForm;
import com.furniture.entity.Product;
import com.furniture.entity.ProductVariant;

import jakarta.ejb.Local;

import java.util.List;


/**
 * Interface @Local: quản lý sản phẩm trong khu quản trị. Nhóm khác đọc
 * sản phẩm / đổi tồn kho qua ProductCatalogLocal, không qua đây.
 * @author Nguyen Van Dang
 */
@Local
public interface ProductServiceLocal {

	/**
	 * Tìm sản phẩm theo tên / slug / SKU, danh mục (gồm cả danh mục
	 * con), trạng thái; có phân trang.
	 * @author Nguyen Van Dang
	 * @param keyword từ khóa (null = bỏ qua)
	 * @param categoryId mã danh mục (null = mọi danh mục)
	 * @param status ACTIVE | HIDDEN (null = mọi trạng thái)
	 * @param page trang cần lấy (từ 1)
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Product> search(String keyword, Long categoryId,
			String status, int page, int size);

	/**
	 * Trang Sản phẩm của khách (UC04): chỉ sản phẩm đang bán, thuộc
	 * danh mục đang hiện và có ít nhất 1 biến thể đang bán.
	 * @author Nguyen Van Dang
	 * @param filter bộ lọc (null = không lọc)
	 * @param page trang cần lấy (từ 1)
	 * @param size số sản phẩm mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Product> browse(ProductFilter filter, int page, int size);

	/**
	 * Sản phẩm khách xem được theo slug (trang chi tiết).
	 * @author Nguyen Van Dang
	 * @param slug đường dẫn của sản phẩm
	 * @return sản phẩm, hoặc null nếu không có / đang ẩn
	 */
	Product findPublic(String slug);

	/**
	 * Sản phẩm cùng danh mục để gợi ý ở trang chi tiết.
	 * @author Nguyen Van Dang
	 * @param product sản phẩm đang xem
	 * @param limit số sản phẩm tối đa
	 * @return danh sách sản phẩm khách xem được
	 */
	List<Product> related(Product product, int limit);

	/**
	 * Các phong cách đang có trên sản phẩm đang bán (ô lọc).
	 * @author Nguyen Van Dang
	 * @return danh sách phong cách, xếp A-Z
	 */
	List<String> listStyles();

	/**
	 * Tìm sản phẩm theo mã.
	 * @author Nguyen Van Dang
	 * @param id mã sản phẩm
	 * @return sản phẩm, hoặc null
	 */
	Product findById(Long id);

	/**
	 * Biến thể đang bán của mọi sản phẩm (ô chọn hàng khi lập phiếu
	 * nhập), xếp theo tên sản phẩm rồi SKU.
	 * @author Nguyen Van Dang
	 * @return danh sách biến thể ACTIVE
	 */
	List<ProductVariant> listActiveVariants();

	/**
	 * Thêm sản phẩm.
	 * @author Nguyen Van Dang
	 * @param form dữ liệu form
	 * @return sản phẩm vừa thêm
	 */
	Product create(ProductForm form);

	/**
	 * Sửa thông tin chung của sản phẩm.
	 * @author Nguyen Van Dang
	 * @param id mã sản phẩm
	 * @param form dữ liệu form
	 * @return sản phẩm sau khi sửa
	 */
	Product update(Long id, ProductForm form);

	/**
	 * Ẩn / hiện sản phẩm.
	 * @author Nguyen Van Dang
	 * @param id mã sản phẩm
	 * @return sản phẩm sau khi đổi
	 */
	Product toggleStatus(Long id);

	/**
	 * Xóa sản phẩm chưa có biến thể nào; đã có biến thể (có thể đã nhập
	 * kho / bán) thì chỉ ẩn để giữ lịch sử.
	 * @author Nguyen Van Dang
	 * @param id mã sản phẩm
	 * @return true nếu xóa hẳn, false nếu chỉ ẩn
	 */
	boolean delete(Long id);

	/**
	 * Thêm (form.id null) hoặc sửa biến thể của sản phẩm.
	 * @author Nguyen Van Dang
	 * @param productId mã sản phẩm
	 * @param form dữ liệu biến thể
	 * @return biến thể đã lưu
	 */
	ProductVariant saveVariant(Long productId, VariantForm form);

	/**
	 * Ẩn / hiện 1 biến thể (không xóa vì đơn hàng, phiếu nhập còn
	 * tham chiếu).
	 * @author Nguyen Van Dang
	 * @param variantId mã biến thể
	 * @return biến thể sau khi đổi
	 */
	ProductVariant toggleVariant(Long variantId);

	/**
	 * Thêm ảnh bằng link. Ảnh đầu tiên tự thành ảnh đại diện.
	 * @author Nguyen Van Dang
	 * @param productId mã sản phẩm
	 * @param url link ảnh (https://... hoặc /...)
	 */
	void addImage(Long productId, String url);

	/**
	 * Đặt ảnh làm ảnh đại diện, hoặc xóa ảnh (xóa ảnh đại diện thì ảnh
	 * kế tiếp lên thay).
	 * @author Nguyen Van Dang
	 * @param imageId mã ảnh
	 * @param remove true = xóa, false = đặt làm ảnh đại diện
	 * @return mã sản phẩm chứa ảnh
	 */
	Long changeImage(Long imageId, boolean remove);
}
