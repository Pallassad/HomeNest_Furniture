//---------------------------- MAIN ----------------------------//
//  Filename		:	SupplierServiceLocal.java
//  Purpose			:	Interface @Local quan ly nha cung cap (F3)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.SupplierForm;
import com.furniture.entity.Supplier;

import jakarta.ejb.Local;

import java.util.List;


/**
 * Interface @Local: nhà cung cấp. STAFF xem, thêm, sửa; ẩn / xóa chỉ
 * ADMIN (servlet kiểm).
 * @author Nguyen Van Dang
 */
@Local
public interface SupplierServiceLocal {

	/**
	 * Tìm theo tên, người liên hệ, điện thoại, email; lọc trạng thái.
	 * @author Nguyen Van Dang
	 * @param keyword từ khóa (null = bỏ qua)
	 * @param status ACTIVE | HIDDEN (null = mọi trạng thái)
	 * @param page trang cần lấy (từ 1)
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<Supplier> search(String keyword, String status, int page,
			int size);

	/**
	 * Nhà cung cấp đang hoạt động (ô chọn khi lập phiếu nhập).
	 * @author Nguyen Van Dang
	 * @return danh sách ACTIVE xếp theo tên
	 */
	List<Supplier> listActive();

	/**
	 * Tìm nhà cung cấp theo mã.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp
	 * @return nhà cung cấp, hoặc null
	 */
	Supplier findById(Long id);

	/**
	 * Đếm phiếu nhập của nhà cung cấp.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp
	 * @return số phiếu nhập
	 */
	long countReceipts(Long id);

	/**
	 * Thêm (id null) hoặc sửa nhà cung cấp.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp, null khi thêm
	 * @param form dữ liệu form
	 * @return nhà cung cấp đã lưu
	 */
	Supplier save(Long id, SupplierForm form);

	/**
	 * Ẩn / hiện nhà cung cấp.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp
	 * @return nhà cung cấp sau khi đổi
	 */
	Supplier toggleStatus(Long id);

	/**
	 * Xóa nhà cung cấp; đã có phiếu nhập thì chỉ ẩn.
	 * @author Nguyen Van Dang
	 * @param id mã nhà cung cấp
	 * @return true nếu xóa hẳn, false nếu chỉ ẩn
	 */
	boolean delete(Long id);
}
