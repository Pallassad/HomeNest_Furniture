//---------------------------- MAIN ----------------------------//
//  Filename		:	UserServiceLocal.java
//  Purpose			:	Interface @Local cua nghiep vu tai khoan.
//						Servlet tiem (inject) interface nay:
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.PasswordResetTicket;
import com.furniture.dto.SessionUser;
import com.furniture.dto.UserForm;
import com.furniture.entity.Permission;
import com.furniture.entity.Role;
import com.furniture.entity.User;
import com.furniture.entity.UserStatus;

import jakarta.ejb.Local;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Interface @Local của nghiệp vụ tài khoản. Servlet tiêm (inject) interface
 * này:
 *     @EJB private UserServiceLocal userService;
 *
 * Phân biệt với com.furniture.session.UserFacadeLocal:
 *   - UserFacadeLocal : CRUD thô (create/edit/remove/find...) – không kiểm tra
 *   gì.
 *   - UserServiceLocal: nghiệp vụ có kiểm tra (băm mật khẩu, trùng email, không
 *   khóa admin cuối...).
 *   Giao diện quản lý người dùng PHẢI đi qua UserServiceLocal.
 * @author Pham Nhut Gia Huy
 */
@Local
public interface UserServiceLocal {

	/**
	 * Đăng nhập bằng username hoặc email. Sai -> BusinessException.
	 * @author Pham Nhut Gia Huy
	 * @param login username hoặc email người dùng nhập
	 * @param password mật khẩu người dùng nhập
	 * @return thông tin gọn để lưu vào session
	 */
	SessionUser authenticate(String login, String password);

	/**
	 * Khách tự đăng ký, luôn là CUSTOMER.
	 * @author Pham Nhut Gia Huy
	 * @param form dữ liệu form đăng ký
	 * @return thông tin phiên của tài khoản vừa tạo
	 */
	SessionUser register(UserForm form);

	/**
	 * Admin tạo tài khoản, được chọn vai trò. Vai trò STAFF thì lưu
	 * kèm form.getPermissions() trong cùng transaction.
	 * @author Pham Nhut Gia Huy
	 * @param form dữ liệu form thêm người dùng
	 * @return người dùng vừa tạo
	 */
	User create(UserForm form);

	/**
	 * Tìm người dùng theo id.
	 * @author Pham Nhut Gia Huy
	 * @param id mã người dùng (có thể null)
	 * @return người dùng tìm thấy, hoặc null
	 */
	User findById(Long id);

	/**
	 * Tìm kiếm, lọc và phân trang danh sách người dùng.
	 * @author Pham Nhut Gia Huy
	 * @param keyword từ khóa tìm trong username, email, họ tên, SĐT
	 * @param role lọc theo vai trò (null = tất cả)
	 * @param status lọc theo trạng thái (null = tất cả)
	 * @param page trang cần lấy (bắt đầu từ 1)
	 * @param size số dòng mỗi trang
	 * @return kết quả phân trang
	 */
	PageResult<User> search(String keyword, Role role, UserStatus status,
			int page, int size);

	/**
	 * Sửa thông tin người dùng (không đổi được username), kể cả quyền
	 * chức năng (form.getPermissions(), chỉ áp dụng cho STAFF).
	 * @author Pham Nhut Gia Huy
	 * @param id mã người dùng cần sửa
	 * @param form dữ liệu từ form sửa
	 * @param actingUserId id người đang thao tác (chặn tự hạ quyền)
	 * @return người dùng sau khi sửa
	 */
	User update(Long id, UserForm form, Long actingUserId);

	/**
	 * Khóa hoặc mở khóa tài khoản.
	 * @author Pham Nhut Gia Huy
	 * @param id mã người dùng
	 * @param actingUserId id người đang thao tác (chặn tự khóa)
	 * @return người dùng sau khi đổi trạng thái
	 */
	User toggleLock(Long id, Long actingUserId);

	/**
	 * Xóa hẳn tài khoản chưa có dữ liệu liên quan.
	 * @author Pham Nhut Gia Huy
	 * @param id mã người dùng cần xóa
	 * @param actingUserId id người đang thao tác (chặn tự xóa)
	 */
	void delete(Long id, Long actingUserId);

	/**
	 * Số tài khoản: total, ADMIN, STAFF, CUSTOMER, LOCKED.
	 * @author Pham Nhut Gia Huy
	 * @return map: total, ADMIN, STAFF, CUSTOMER, LOCKED
	 */
	Map<String, Long> stats();

	/**
	 * Lấy danh sách người dùng mới tạo gần nhất.
	 * @author Pham Nhut Gia Huy
	 * @param limit số người dùng tối đa
	 * @return danh sách mới nhất trước
	 */
	List<User> latest(int limit);

	// ============ HỢP ĐỒNG EJB CHO NHÓM KHÁC (Spec mục 6) ============

	/**
	 * Danh sách nhân viên đang hoạt động (role STAFF hoặc ADMIN, vì
	 * Admin kế thừa quyền Staff), xếp theo họ tên.
	 * Nhóm 1 (F11) dùng để gán nhân viên cho lịch hẹn, Nhóm 4 (F12)
	 * dùng để gán kỹ thuật viên.
	 * @author Pham Nhut Gia Huy
	 * @return danh sách nhân viên ACTIVE, rỗng nếu không có
	 */
	List<User> listStaff();

	/**
	 * Tìm khách theo email; chưa có thì tạo tài khoản CUSTOMER mới
	 * (username sinh từ email, mật khẩu ngẫu nhiên). Nhóm 4 (F9) gọi
	 * khi chuyển báo giá của khách vãng lai thành đơn hàng.
	 * Email đã có tài khoản thì trả về tài khoản đó, không sửa gì.
	 * @author Pham Nhut Gia Huy
	 * @param email email liên hệ (bắt buộc, đúng định dạng)
	 * @param fullName họ tên liên hệ (trống thì lấy phần trước @)
	 * @param phone số điện thoại (sai định dạng thì bỏ qua)
	 * @return tài khoản tìm thấy hoặc vừa tạo
	 */
	User findOrCreateCustomer(String email, String fullName, String phone);

	/**
	 * Khách tự sửa họ tên, email, số điện thoại (trang /account).
	 * @author Pham Nhut Gia Huy
	 * @param userId mã người dùng (lấy từ session)
	 * @param form dữ liệu form (chỉ đọc email, fullName, phone)
	 * @return thông tin phiên mới để thay vào session
	 */
	SessionUser updateProfile(Long userId, UserForm form);

	/**
	 * Đổi mật khẩu: bắt buộc đúng mật khẩu hiện tại, mật khẩu mới phải
	 * khác mật khẩu cũ. Lỗi theo ô: currentPassword, password,
	 * confirmPassword.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã người dùng (lấy từ session)
	 * @param current mật khẩu hiện tại
	 * @param password mật khẩu mới
	 * @param confirm nhập lại mật khẩu mới
	 */
	void changePassword(Long userId, String current, String password,
			String confirm);

	/**
	 * Tạo token quên mật khẩu (chỉ lưu SHA-256, hết hạn 30 phút).
	 * @author Pham Nhut Gia Huy
	 * @param email email người dùng nhập
	 * @return thông tin để gửi email, hoặc null nếu email không có tài
	 *   khoản, tài khoản bị khóa, hoặc vừa gửi trong 1 phút
	 */
	PasswordResetTicket issueResetToken(String email);

	/**
	 * Kiểm tra token đặt lại mật khẩu còn dùng được không.
	 * @author Pham Nhut Gia Huy
	 * @param token token gốc trên URL
	 * @return true nếu còn hạn và chưa dùng
	 */
	boolean isResetTokenValid(String token);

	/**
	 * Đặt mật khẩu mới bằng token, xong thì đánh dấu token đã dùng.
	 * @author Pham Nhut Gia Huy
	 * @param token token gốc trên URL
	 * @param password mật khẩu mới
	 * @param confirm nhập lại mật khẩu mới
	 */
	void resetPassword(String token, String password, String confirm);

	// ============ PHÂN QUYỀN CHỨC NĂNG (khu quản trị) ============

	/**
	 * Chức năng quản trị của 1 tài khoản: ADMIN có tất cả, CUSTOMER
	 * không có, STAFF theo bảng user_permissions.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã người dùng
	 * @return tập chức năng (rỗng nếu không có người dùng)
	 */
	Set<Permission> listPermissions(Long userId);

	/**
	 * Tài khoản có được dùng chức năng này không.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã người dùng
	 * @param permission chức năng cần kiểm tra
	 * @return true nếu được dùng
	 */
	boolean hasPermission(Long userId, Permission permission);

	/**
	 * Đếm số chức năng đã cấp của nhiều tài khoản.
	 * @author Pham Nhut Gia Huy
	 * @param userIds các mã người dùng
	 * @return map id -> số chức năng
	 */
	Map<Long, Long> countPermissions(Collection<Long> userIds);

	/**
	 * Nạp lại thông tin phiên (vai trò, quyền) của người đang đăng
	 * nhập sau khi tài khoản bị Admin sửa.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã người dùng
	 * @return thông tin phiên mới, hoặc null nếu đã bị xóa hoặc khóa
	 */
	SessionUser refreshSession(Long userId);
}
