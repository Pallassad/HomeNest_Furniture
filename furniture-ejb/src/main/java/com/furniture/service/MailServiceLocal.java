//---------------------------- MAIN ----------------------------//
//  Filename		:	MailServiceLocal.java
//  Purpose			:	Interface @Local gui email dung chung cho moi
//						nhom (Nhom 1)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import jakarta.ejb.Local;


/**
 * Interface @Local: gửi email dùng chung cho mọi nhóm (Nhóm 1).
 * Hợp đồng EJB giữa các nhóm (HomeNest_Spec.md mục 6), muốn đổi
 * chữ ký phải báo cả nhóm.
 *
 * Cách dùng:
 *     @EJB private MailServiceLocal mailService;
 *     mailService.send(email, tieuDe, noiDungHtml);
 *
 * Tài khoản SMTP nằm trong JavaMail Session JNDI mail/HomeNest trên
 * GlassFish (xem README), không nằm trong code.
 * @author Nhom 6
 */
@Local
public interface MailServiceLocal {

	/**
	 * Gửi một email HTML (UTF-8). Gửi BẤT ĐỒNG BỘ: method trả về
	 * ngay, lỗi SMTP chỉ ghi log, không ném lỗi và không làm hủy
	 * transaction của người gọi (đặt lịch, quên mật khẩu...).
	 * Chưa cấu hình mail/HomeNest thì nội dung mail được ghi ra
	 * server.log thay vì gửi (để demo không lỗi).
	 * @author Nhom 6
	 * @param to địa chỉ người nhận
	 * @param subject tiêu đề email
	 * @param html nội dung HTML (người gọi tự escape dữ liệu của
	 *   khách trước khi ghép vào)
	 */
	void send(String to, String subject, String html);
}
