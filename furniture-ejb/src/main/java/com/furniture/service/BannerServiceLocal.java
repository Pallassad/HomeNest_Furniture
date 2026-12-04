//---------------------------- MAIN ----------------------------//
//  Filename		:	BannerServiceLocal.java
//  Purpose			:	Interface @Local cua BannerService (F10)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.BannerForm;
import com.furniture.entity.Banner;

import jakarta.ejb.Local;

import java.util.List;


/**
 * Interface @Local: banner trang chủ (Nhóm 4, F10).
 * Đọc banner đang chạy: trang chủ. Ghi: khu /admin/banners (ADMIN).
 * @author Nguyen Ngoc Tuong Vy
 */
@Local
public interface BannerServiceLocal {

	/**
	 * Banner khách đang thấy: đang bật và trong thời gian chạy, xếp
	 * theo thứ tự hiển thị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return danh sách banner
	 */
	List<Banner> listLive();

	/**
	 * Mọi banner (trang quản trị), xếp theo thứ tự hiển thị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return danh sách banner
	 */
	List<Banner> listAll();

	/**
	 * Tìm banner theo mã.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã banner
	 * @return banner, hoặc null
	 */
	Banner findById(Long id);

	/**
	 * Thêm banner.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param form dữ liệu form
	 * @return banner vừa thêm
	 */
	Banner create(BannerForm form);

	/**
	 * Sửa banner.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã banner
	 * @param form dữ liệu form
	 * @return banner sau khi sửa
	 */
	Banner update(Long id, BannerForm form);

	/**
	 * Bật / tắt banner.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã banner
	 * @return banner sau khi đổi
	 */
	Banner toggle(Long id);

	/**
	 * Xóa banner.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã banner
	 * @return link ảnh của banner vừa xóa (để xóa file ảnh)
	 */
	String delete(Long id);
}
