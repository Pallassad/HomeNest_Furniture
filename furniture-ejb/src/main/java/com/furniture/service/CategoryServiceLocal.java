//---------------------------- MAIN ----------------------------//
//  Filename		:	CategoryServiceLocal.java
//  Purpose			:	Interface @Local quan ly danh muc, thuong hieu,
//						khong gian (F2)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	10/12/2026
//  Content			:	Them listShopSpaces cho menu Khong gian
//  ChangedSign		:	@huy

package com.furniture.service;

import com.furniture.entity.Brand;
import com.furniture.entity.Category;
import com.furniture.entity.Space;

import jakarta.ejb.Local;

import java.util.List;


/**
 * Interface @Local: 3 bảng phụ của sản phẩm (danh mục 2 cấp, thương
 * hiệu, không gian). STAFF thêm / sửa; xóa chỉ ADMIN (servlet kiểm).
 * @author Nguyen Van Dang
 */
@Local
public interface CategoryServiceLocal {

	/**
	 * Danh mục gốc (cấp 1), mỗi danh mục kèm danh sách con.
	 * @author Nguyen Van Dang
	 * @return danh mục cấp 1 theo thứ tự hiển thị
	 */
	List<Category> listRoots();

	/**
	 * Mọi danh mục đang hiện, cha đứng trước con (cho ô chọn).
	 * @author Nguyen Van Dang
	 * @return danh sách danh mục ACTIVE
	 */
	List<Category> listActiveCategories();

	/**
	 * Mọi thương hiệu, xếp theo tên.
	 * @author Nguyen Van Dang
	 * @return danh sách thương hiệu
	 */
	List<Brand> listBrands();

	/**
	 * Mọi không gian, xếp theo nhóm rồi tên.
	 * @author Nguyen Van Dang
	 * @return danh sách không gian
	 */
	List<Space> listSpaces();

	/**
	 * Không gian có ít nhất 1 sản phẩm khách thấy được (cho menu).
	 * @author Pham Nhut Gia Huy
	 * @return danh sách không gian xếp theo nhóm rồi tên
	 */
	List<Space> listShopSpaces();

	/**
	 * Tìm 1 danh mục / thương hiệu / không gian theo mã.
	 * @author Nguyen Van Dang
	 * @param type Category.class, Brand.class hoặc Space.class
	 * @param id mã bản ghi
	 * @return bản ghi, hoặc null (cả khi type không thuộc 3 lớp trên)
	 */
	<T> T find(Class<T> type, Long id);

	/**
	 * Thêm (id null) hoặc sửa danh mục.
	 * @author Nguyen Van Dang
	 * @param id mã danh mục, null khi thêm
	 * @param name tên danh mục
	 * @param parentId mã danh mục cha (null = cấp 1)
	 * @param sortOrder thứ tự hiển thị (chuỗi người dùng nhập)
	 * @param status ACTIVE | HIDDEN
	 * @return danh mục đã lưu
	 */
	Category saveCategory(Long id, String name, Long parentId,
			String sortOrder, String status);

	/**
	 * Thêm (id null) hoặc sửa thương hiệu.
	 * @author Nguyen Van Dang
	 * @param id mã thương hiệu, null khi thêm
	 * @param name tên (duy nhất)
	 * @param logoUrl link logo (không bắt buộc)
	 * @param description mô tả (không bắt buộc)
	 * @return thương hiệu đã lưu
	 */
	Brand saveBrand(Long id, String name, String logoUrl,
			String description);

	/**
	 * Thêm (id null) hoặc sửa không gian.
	 * @author Nguyen Van Dang
	 * @param id mã không gian, null khi thêm
	 * @param name tên không gian
	 * @param spaceGroup HOME | OFFICE | RESTAURANT
	 * @param imageUrl link ảnh (không bắt buộc)
	 * @return không gian đã lưu
	 */
	Space saveSpace(Long id, String name, String spaceGroup,
			String imageUrl);

	/**
	 * Xóa danh mục. Còn danh mục con thì báo lỗi; đã có sản phẩm thì
	 * chỉ chuyển HIDDEN.
	 * @author Nguyen Van Dang
	 * @param id mã danh mục
	 * @return true nếu xóa hẳn, false nếu chỉ ẩn
	 */
	boolean deleteCategory(Long id);

	/**
	 * Xóa thương hiệu chưa gắn với sản phẩm nào.
	 * @author Nguyen Van Dang
	 * @param id mã thương hiệu
	 */
	void deleteBrand(Long id);

	/**
	 * Xóa không gian chưa gắn với sản phẩm / combo nào.
	 * @author Nguyen Van Dang
	 * @param id mã không gian
	 */
	void deleteSpace(Long id);
}
