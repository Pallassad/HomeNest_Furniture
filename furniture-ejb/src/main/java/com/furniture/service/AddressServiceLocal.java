//---------------------------- MAIN ----------------------------//
//  Filename		:	AddressServiceLocal.java
//  Purpose			:	Interface @Local cua nghiep vu so dia chi (F1)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.AddressForm;
import com.furniture.entity.Address;

import jakarta.ejb.Local;

import java.util.List;


/**
 * Interface @Local của nghiệp vụ sổ địa chỉ giao hàng (Nhóm 1, F1).
 * getDefault là hợp đồng EJB với Nhóm 3 (HomeNest_Spec.md mục 6),
 * muốn đổi chữ ký phải báo cả nhóm.
 * Quy tắc: tối đa MAX_ADDRESSES địa chỉ, luôn có đúng 1 địa chỉ mặc
 * định (địa chỉ đầu tiên tự thành mặc định).
 * @author Nhom 6
 */
@Local
public interface AddressServiceLocal {

	/** Số địa chỉ tối đa của mỗi khách. */
	int MAX_ADDRESSES = 10;

	/**
	 * Lấy địa chỉ mặc định của khách để giao hàng và tính phí.
	 * Nhóm 3 (F6) gọi khi đặt hàng.
	 * @author Nhom 6
	 * @param userId mã khách hàng (lấy từ session)
	 * @return địa chỉ mặc định, hoặc null nếu khách chưa có
	 */
	Address getDefault(Long userId);

	/**
	 * Lấy toàn bộ sổ địa chỉ của một khách, địa chỉ mặc định đứng
	 * đầu, sau đó tới địa chỉ mới thêm.
	 * @author Nhom 6
	 * @param userId mã khách hàng (lấy từ session)
	 * @return danh sách địa chỉ, rỗng nếu chưa có
	 */
	List<Address> listByUser(Long userId);

	/**
	 * Lấy một địa chỉ, CHỈ khi địa chỉ đó thuộc về khách đang đăng
	 * nhập (chống IDOR: đổi id trên URL để xem địa chỉ người khác).
	 * @author Nhom 6
	 * @param id mã địa chỉ
	 * @param userId mã khách hàng (lấy từ session, không lấy từ form)
	 * @return địa chỉ tìm thấy, hoặc null nếu không có hay không
	 *   thuộc khách này
	 */
	Address findOwned(Long id, Long userId);

	/**
	 * Thêm địa chỉ mới. Địa chỉ đầu tiên, hoặc khi khách tích "mặc
	 * định", sẽ thành địa chỉ mặc định.
	 * @author Nhom 6
	 * @param userId mã khách hàng (lấy từ session)
	 * @param form dữ liệu form
	 * @return địa chỉ vừa thêm (đã có id)
	 */
	Address create(Long userId, AddressForm form);

	/**
	 * Sửa địa chỉ (form.getId()) của chính khách này. Không bỏ được
	 * cờ mặc định của địa chỉ đang mặc định.
	 * @author Nhom 6
	 * @param userId mã khách hàng (lấy từ session)
	 * @param form dữ liệu form, có id địa chỉ cần sửa
	 * @return địa chỉ sau khi sửa
	 */
	Address update(Long userId, AddressForm form);

	/**
	 * Xóa địa chỉ. Xóa địa chỉ mặc định thì địa chỉ mới nhất còn lại
	 * thành mặc định.
	 * @author Nhom 6
	 * @param id mã địa chỉ
	 * @param userId mã khách hàng (lấy từ session)
	 */
	void delete(Long id, Long userId);

	/**
	 * Đặt một địa chỉ làm mặc định (tắt địa chỉ mặc định cũ).
	 * @author Nhom 6
	 * @param id mã địa chỉ
	 * @param userId mã khách hàng (lấy từ session)
	 */
	void setDefault(Long id, Long userId);
}
