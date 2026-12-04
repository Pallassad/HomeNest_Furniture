//---------------------------- MAIN ----------------------------//
//  Filename		:	UserService.java
//  Purpose			:	Nghiep vu tai khoan: dang nhap, dang ky, CRUD
//						nguoi dung
//  Create date		:	09/11/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.PasswordResetTicket;
import com.furniture.dto.SessionUser;
import com.furniture.dto.UserForm;
import com.furniture.entity.PasswordResetToken;
import com.furniture.entity.Role;
import com.furniture.entity.User;
import com.furniture.entity.UserStatus;
import com.furniture.exception.BusinessException;
import com.furniture.util.PasswordUtil;
import com.furniture.util.PhoneUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static com.furniture.util.TextUtil.isBlank;


/**
 * Nghiệp vụ tài khoản: đăng nhập, đăng ký, CRUD người dùng.
 * Mỗi phương thức public là 1 transaction (mặc định REQUIRED):
 * ném BusinessException -> rollback toàn bộ.
 * @author Pham Nhut Gia Huy
 */
@Stateless
public class UserService implements UserServiceLocal {

	private static final Pattern USERNAME =
			Pattern.compile("^[A-Za-z0-9_.]{3,50}$");
	private static final long NO_ID = -1L;
	private static final List<Role> STAFF_ROLES =
			List.of(Role.STAFF, Role.ADMIN);
	private static final SecureRandom RANDOM = new SecureRandom();
	/** Token quên mật khẩu: 32 byte ngẫu nhiên, hết hạn sau 30 phút. */
	private static final int RESET_TOKEN_BYTES = 32;
	private static final int RESET_MINUTES = 30;
	/** Mỗi tài khoản chỉ nhận 1 email đặt lại mật khẩu mỗi phút. */
	private static final int RESET_COOLDOWN_SECONDS = 60;
	private static final int MAX_TOKEN_LENGTH = 100;

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	// ===================== ĐĂNG NHẬP =====================

	/**
	 * Đăng nhập bằng username HOẶC email.
	 * Thông báo lỗi chung chung để người khác không dò được username nào tồn
	 * tại.
	 * @author Pham Nhut Gia Huy
	 * @param login username hoặc email người dùng nhập
	 * @param password mật khẩu người dùng nhập
	 * @return thông tin gọn để lưu vào session
	 */
	@Override
	public SessionUser authenticate(String login, String password) {
		if (isBlank(login) || isBlank(password)) {
			throw new BusinessException("error.login.required");
		}
		List<User> found = em.createNamedQuery("User.findByLogin", User.class)
				.setParameter("login", login.trim().toLowerCase())
				.getResultList();

		if (found.isEmpty()) {
			PasswordUtil.burnTime(password);
			throw new BusinessException("error.login.invalid");
		}
		User user = found.get(0);
		if (!PasswordUtil.matches(password, user.getPasswordHash())) {
			throw new BusinessException("error.login.invalid");
		}
		if (user.isLocked()) {
			throw new BusinessException("error.login.locked");
		}
		user.setLastLoginAt(LocalDateTime.now());
		return new SessionUser(user);
	}

	// ===================== ĐĂNG KÝ (khách tự đăng ký) =====================

	/**
	 * Khách tự đăng ký: luôn là CUSTOMER + ACTIVE, bỏ qua role/status
	 * gửi từ form.
	 * @author Pham Nhut Gia Huy
	 * @param form dữ liệu form đăng ký
	 * @return thông tin phiên của tài khoản vừa tạo
	 */
	@Override
	public SessionUser register(UserForm form) {
		form.setRole(Role.CUSTOMER);
		form.setStatus(UserStatus.ACTIVE);
		User user = insert(form);
		return new SessionUser(user);
	}

	// ===================== CRUD (khu admin) =====================

	/**
	 * Admin tạo tài khoản, được chọn vai trò.
	 * @author Pham Nhut Gia Huy
	 * @param form dữ liệu form thêm người dùng
	 * @return người dùng vừa tạo
	 */
	@Override
	public User create(UserForm form) {
		if (form.getRole() == null) {
			form.setRole(Role.CUSTOMER);
		}
		if (form.getStatus() == null) {
			form.setStatus(UserStatus.ACTIVE);
		}
		return insert(form);
	}

	/**
	 * Tìm người dùng theo id.
	 * @author Pham Nhut Gia Huy
	 * @param id mã người dùng (có thể null)
	 * @return người dùng tìm thấy, hoặc null
	 */
	@Override
	public User findById(Long id) {
		return id == null ? null : em.find(User.class, id);
	}

	/**
	 * Tìm kiếm + lọc + phân trang.
	 * @param keyword tìm trong username, email, họ tên, số điện thoại
	 * @author Pham Nhut Gia Huy
	 * @param role lọc theo vai trò (null = tất cả)
	 * @param status lọc theo trạng thái (null = tất cả)
	 * @param page trang cần lấy (bắt đầu từ 1)
	 * @param size số dòng mỗi trang
	 * @return kết quả phân trang
	 */
	@Override
	public PageResult<User> search(String keyword, Role role, UserStatus status,
			int page, int size) {
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		Map<String, Object> params = new HashMap<>();

		if (!isBlank(keyword)) {
			where.append(" AND (LOWER(u.username) LIKE :kw ESCAPE '\\' OR "
					+ "u.email LIKE :kw ESCAPE '\\'"
					+ " OR LOWER(u.fullName) LIKE :kw ESCAPE '\\' OR u.phone "
							+ "LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(keyword.trim()));
		}
		if (role != null) {
			where.append(" AND u.role = :role");
			params.put("role", role);
		}
		if (status != null) {
			where.append(" AND u.status = :status");
			params.put("status", status);
		}

		return PageResult.fetch(
				em.createQuery("SELECT COUNT(u) FROM User u" + where,
						Long.class),
				em.createQuery("SELECT u FROM User u" + where
						+ " ORDER BY u.createdAt DESC, u.id DESC", User.class),
				params, page, size);
	}

	/**
	 * Sửa thông tin. Username không đổi được.
	 * Mật khẩu để trống = giữ nguyên.
	 * @author Pham Nhut Gia Huy
	 * @param id mã người dùng cần sửa
	 * @param form dữ liệu từ form sửa
	 * @param actingUserId id người đang thao tác (chặn tự hạ quyền)
	 * @return người dùng sau khi sửa
	 */
	@Override
	public User update(Long id, UserForm form, Long actingUserId) {
		User user = requireUser(id);
		form.normalize();

		Map<String, String> errors = new LinkedHashMap<>();
		validateProfile(form, errors);
		boolean changePassword = !isBlank(form.getPassword());
		if (changePassword) {
			validatePassword(form.getPassword(), form.getConfirmPassword(),
					errors);
		}
		if (form.getRole() == null) {
			errors.put("role", "error.role.required");
		}
		if (form.getStatus() == null) {
			errors.put("status", "error.status.required");
		}
		if (!errors.containsKey("email") && emailTaken(form.getEmail(), id)) {
			errors.put("email", "error.email.usedByOther");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		boolean isSelf = id.equals(actingUserId);
		if (isSelf && form.getRole() != user.getRole()) {
			throw new BusinessException("error.self.changeRole");
		}
		if (isSelf && form.getStatus() == UserStatus.LOCKED) {
			throw new BusinessException("error.self.lock");
		}
		boolean losesAdmin = isActiveAdmin(user)
				&& (form.getRole() != Role.ADMIN
						|| form.getStatus() != UserStatus.ACTIVE);
		if (losesAdmin) {
			ensureNotLastAdmin();
		}

		user.setEmail(form.getEmail());
		user.setFullName(form.getFullName());
		user.setPhone(form.getPhone());
		user.setRole(form.getRole());
		user.setStatus(form.getStatus());
		if (changePassword) {
			user.setPasswordHash(PasswordUtil.hash(form.getPassword()));
		}
		flushOrExplain();
		return user;
	}

	/**
	 * Khóa / mở khóa nhanh từ trang danh sách.
	 * @author Pham Nhut Gia Huy
	 * @param id mã người dùng
	 * @param actingUserId id người đang thao tác (chặn tự khóa)
	 * @return người dùng sau khi đổi trạng thái
	 */
	@Override
	public User toggleLock(Long id, Long actingUserId) {
		User user = requireUser(id);
		if (id.equals(actingUserId)) {
			throw new BusinessException("error.self.lock");
		}
		if (user.isLocked()) {
			user.setStatus(UserStatus.ACTIVE);
		} else {
			if (isActiveAdmin(user)) {
				ensureNotLastAdmin();
			}
			user.setStatus(UserStatus.LOCKED);
		}
		return user;
	}

	/**
	 * Xóa hẳn tài khoản. Nếu tài khoản đã có dữ liệu liên quan (đơn hàng, đánh
	 * giá...)
	 * thì CSDL chặn bằng khóa ngoại -> báo người dùng khóa tài khoản thay vì
	 * xóa.
	 * @author Pham Nhut Gia Huy
	 * @param id mã người dùng cần xóa
	 * @param actingUserId id người đang thao tác (chặn tự xóa)
	 */
	@Override
	public void delete(Long id, Long actingUserId) {
		User user = requireUser(id);
		if (id.equals(actingUserId)) {
			throw new BusinessException("error.self.delete");
		}
		if (isActiveAdmin(user)) {
			ensureNotLastAdmin();
		}
		em.remove(user);
		try {
			em.flush();
		} catch (PersistenceException e) {
			throw new BusinessException("error.delete.hasData");
		}
	}

	// ===================== THỐNG KÊ CHO DASHBOARD =====================

	/**
	 * Đếm người dùng theo vai trò và số tài khoản bị khóa (cho dashboard
	 * và các tab lọc).
	 * @author Pham Nhut Gia Huy
	 * @return map: total, ADMIN, STAFF, CUSTOMER, LOCKED
	 */
	@Override
	public Map<String, Long> stats() {
		Map<String, Long> s = new LinkedHashMap<>();
		s.put("total", em.createQuery("SELECT COUNT(u) FROM User u", Long.class)
				.getSingleResult());
		for (Role r : Role.values()) {
			s.put(r.name(), em.createNamedQuery("User.countByRole", Long.class)
					.setParameter("role", r).getSingleResult());
		}
		s.put("LOCKED", em.createNamedQuery("User.countByStatus", Long.class)
				.setParameter("status", UserStatus.LOCKED).getSingleResult());
		return s;
	}

	/**
	 * Lấy danh sách người dùng mới tạo gần nhất.
	 * @author Pham Nhut Gia Huy
	 * @param limit số người dùng tối đa
	 * @return danh sách mới nhất trước
	 */
	@Override
	public List<User> latest(int limit) {
		return em.createQuery("SELECT u FROM User u ORDER BY u.createdAt "
				+ "DESC, u.id DESC", User.class)
				.setMaxResults(limit)
				.getResultList();
	}

	// ============ HỢP ĐỒNG EJB CHO NHÓM KHÁC (Spec mục 6) ============

	/**
	 * Danh sách nhân viên đang hoạt động: STAFF và ADMIN (Admin kế
	 * thừa quyền Staff), status ACTIVE, xếp theo họ tên.
	 * @author Pham Nhut Gia Huy
	 * @return danh sách nhân viên, rỗng nếu không có
	 */
	@Override
	public List<User> listStaff() {
		return em.createNamedQuery("User.findActiveStaff", User.class)
				.setParameter("roles", STAFF_ROLES)
				.setParameter("status", UserStatus.ACTIVE)
				.getResultList();
	}

	/**
	 * Tìm khách theo email; chưa có thì tạo CUSTOMER mới với username
	 * sinh từ email và mật khẩu ngẫu nhiên (không ai biết).
	 * Email đã có tài khoản thì trả về đúng tài khoản đó, kể cả khi
	 * đang bị khóa, để đơn hàng gắn đúng người.
	 * Khách muốn đăng nhập thì dùng "Quên mật khẩu?" (/forgot-password)
	 * để tự đặt mật khẩu cho tài khoản này.
	 * @author Pham Nhut Gia Huy
	 * @param email email liên hệ (bắt buộc, đúng định dạng)
	 * @param fullName họ tên liên hệ (trống thì lấy phần trước @)
	 * @param phone số điện thoại (sai định dạng thì bỏ qua)
	 * @return tài khoản tìm thấy hoặc vừa tạo
	 */
	@Override
	public User findOrCreateCustomer(String email, String fullName,
			String phone) {
		String mail = normalizeEmail(email);
		String error = emailError(mail);
		if (error != null) {
			throw new BusinessException(error);
		}
		User existing = findByEmail(mail);
		if (existing != null) {
			return existing;
		}

		String localPart = mail.substring(0, mail.indexOf('@'));
		String name = fullName == null ? ""
				: fullName.trim().replaceAll("\\s+", " ");
		if (name.isEmpty()) {
			name = localPart;
		}
		if (name.length() > 100) {
			name = name.substring(0, 100);
		}
		String cleanPhone = PhoneUtil.normalize(phone);

		User user = new User();
		user.setUsername(newUsername(localPart));
		user.setEmail(mail);
		user.setPasswordHash(PasswordUtil.hash(randomToken(18)));
		user.setFullName(name);
		user.setPhone(PhoneUtil.isValid(cleanPhone) ? cleanPhone : null);
		user.setRole(Role.CUSTOMER);
		user.setStatus(UserStatus.ACTIVE);
		em.persist(user);
		flushOrExplain();
		return user;
	}

	// ============ TRANG CÁ NHÂN (/account) ============

	/**
	 * Khách tự sửa họ tên, email, số điện thoại. Tên đăng nhập và vai
	 * trò không đổi ở đây.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã người dùng (lấy từ session)
	 * @param form dữ liệu form (chỉ đọc email, fullName, phone)
	 * @return thông tin phiên mới để tầng web thay vào session
	 */
	@Override
	public SessionUser updateProfile(Long userId, UserForm form) {
		User user = requireUser(userId);
		form.normalize();
		Map<String, String> errors = new LinkedHashMap<>();
		validateProfile(form, errors);
		if (!errors.containsKey("email")
				&& emailTaken(form.getEmail(), userId)) {
			errors.put("email", "error.email.usedByOther");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		user.setEmail(form.getEmail());
		user.setFullName(form.getFullName());
		user.setPhone(form.getPhone());
		flushOrExplain();
		return new SessionUser(user);
	}

	/**
	 * Đổi mật khẩu: phải đúng mật khẩu hiện tại, mật khẩu mới khác mật
	 * khẩu cũ. Đổi xong thì hủy mọi link quên mật khẩu còn hạn.
	 * Tầng web tự đổi session id và token CSRF sau khi gọi.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã người dùng (lấy từ session)
	 * @param current mật khẩu hiện tại
	 * @param password mật khẩu mới
	 * @param confirm nhập lại mật khẩu mới
	 */
	@Override
	public void changePassword(Long userId, String current, String password,
			String confirm) {
		User user = requireUser(userId);
		Map<String, String> errors = new LinkedHashMap<>();
		if (isBlank(current)) {
			errors.put("currentPassword", "error.password.currentRequired");
		} else if (!PasswordUtil.matches(current, user.getPasswordHash())) {
			errors.put("currentPassword", "error.password.currentWrong");
		}
		validatePassword(password, confirm, errors);
		if (!errors.containsKey("password") && !errors.containsKey(
				"currentPassword") && password.equals(current)) {
			errors.put("password", "error.password.sameAsOld");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		user.setPasswordHash(PasswordUtil.hash(password));
		invalidateResetTokens(userId);
	}

	// ============ QUÊN MẬT KHẨU (/forgot-password) ============

	/**
	 * Tạo token đặt lại mật khẩu cho email. Token gốc 32 byte ngẫu
	 * nhiên (SecureRandom), CSDL CHỈ lưu SHA-256 của token, hết hạn
	 * sau 30 phút; các token cũ chưa dùng bị hủy.
	 *
	 * Email không tồn tại, tài khoản bị khóa, hoặc vừa gửi trong vòng
	 * 1 phút thì trả về null, KHÔNG ném lỗi: tầng web luôn hiện cùng 1
	 * câu "nếu email tồn tại..." để không ai dò được email nào có tài
	 * khoản.
	 * @author Pham Nhut Gia Huy
	 * @param email email người dùng nhập
	 * @return thông tin để gửi email, hoặc null nếu không gửi
	 */
	@Override
	public PasswordResetTicket issueResetToken(String email) {
		String mail = normalizeEmail(email);
		String error = emailError(mail);
		if (error != null) {
			throw BusinessException.field("email", error);
		}
		User user = findByEmail(mail);
		if (user == null || user.isLocked()) {
			return null;
		}
		LocalDateTime now = LocalDateTime.now();
		long recent = em.createNamedQuery("PasswordResetToken.countRecent",
				Long.class)
				.setParameter("userId", user.getId())
				.setParameter("since", now.minusSeconds(
						RESET_COOLDOWN_SECONDS))
				.getSingleResult();
		if (recent > 0) {
			return null;
		}
		invalidateResetTokens(user.getId());

		String token = randomToken(RESET_TOKEN_BYTES);
		PasswordResetToken t = new PasswordResetToken();
		t.setUser(user);
		t.setTokenHash(sha256(token));
		t.setCreatedAt(now);
		t.setExpiresAt(now.plusMinutes(RESET_MINUTES));
		t.setUsed(false);
		em.persist(t);
		em.flush();
		return new PasswordResetTicket(user.getEmail(), user.getFullName(),
				token, RESET_MINUTES);
	}

	/**
	 * Kiểm tra link đặt lại mật khẩu còn dùng được không (để trang
	 * /reset-password báo lỗi ngay khi link hết hạn hoặc đã dùng).
	 * @author Pham Nhut Gia Huy
	 * @param token token gốc trên URL
	 * @return true nếu còn hạn, chưa dùng, tài khoản không bị khóa
	 */
	@Override
	public boolean isResetTokenValid(String token) {
		return findUsableToken(token) != null;
	}

	/**
	 * Đặt mật khẩu mới bằng token. Xong thì đánh dấu used = 1 và hủy
	 * các token khác của tài khoản.
	 * @author Pham Nhut Gia Huy
	 * @param token token gốc trên URL
	 * @param password mật khẩu mới
	 * @param confirm nhập lại mật khẩu mới
	 */
	@Override
	public void resetPassword(String token, String password,
			String confirm) {
		PasswordResetToken t = findUsableToken(token);
		if (t == null) {
			throw new BusinessException("error.reset.invalid");
		}
		Map<String, String> errors = new LinkedHashMap<>();
		validatePassword(password, confirm, errors);
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		User user = t.getUser();
		user.setPasswordHash(PasswordUtil.hash(password));
		invalidateResetTokens(user.getId());
		t.setUsed(true);
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Kiểm tra dữ liệu, băm mật khẩu rồi thêm người dùng mới.
	 * @author Pham Nhut Gia Huy
	 * @param form dữ liệu từ form (role/status đã được gán)
	 * @return người dùng vừa thêm (đã có id)
	 */
	private User insert(UserForm form) {
		form.normalize();
		Map<String, String> errors = new LinkedHashMap<>();

		if (isBlank(form.getUsername())) {
			errors.put("username", "error.username.required");
		} else if (!USERNAME.matcher(form.getUsername()).matches()) {
			errors.put("username", "error.username.format");
		} else if (usernameTaken(form.getUsername())) {
			errors.put("username", "error.username.taken");
		}
		validateProfile(form, errors);
		validatePassword(form.getPassword(), form.getConfirmPassword(),
				errors);
		if (!errors.containsKey("email") && emailTaken(form.getEmail(),
				NO_ID)) {
			errors.put("email", "error.email.taken");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}

		User user = new User();
		user.setUsername(form.getUsername());
		user.setEmail(form.getEmail());
		user.setPasswordHash(PasswordUtil.hash(form.getPassword()));
		user.setFullName(form.getFullName());
		user.setPhone(form.getPhone());
		user.setRole(form.getRole());
		user.setStatus(form.getStatus());
		em.persist(user);
		// lấy id ngay + bắt lỗi trùng do 2 người đăng ký cùng lúc
		flushOrExplain();
		return user;
	}

	/**
	 * Kiểm tra email, họ tên, số điện thoại; lỗi ghi vào errors.
	 * @author Pham Nhut Gia Huy
	 * @param f dữ liệu form
	 * @param errors nơi chứa lỗi theo ô nhập
	 */
	private void validateProfile(UserForm f, Map<String, String> errors) {
		String emailError = emailError(f.getEmail());
		if (emailError != null) {
			errors.put("email", emailError);
		}
		if (isBlank(f.getFullName())) {
			errors.put("fullName", "error.fullName.required");
		} else if (f.getFullName().length() > 100) {
			errors.put("fullName", "error.fullName.tooLong");
		}
		if (f.getPhone() != null && !PhoneUtil.isValid(f.getPhone())) {
			errors.put("phone", "error.phone.format");
		}
	}

	/**
	 * Kiểm tra mật khẩu (6-72 ký tự, có chữ và số) và ô nhập lại.
	 * @author Pham Nhut Gia Huy
	 * @param p mật khẩu
	 * @param confirm mật khẩu nhập lại
	 * @param errors nơi chứa lỗi theo ô nhập
	 */
	private static void validatePassword(String p, String confirm,
			Map<String, String> errors) {
		if (isBlank(p)) {
			errors.put("password", "error.password.required");
		} else if (p.length() < 6 || p.length() > 72) {
			// BCrypt chỉ dùng 72 byte đầu, dài hơn sẽ bị cắt ngầm
			// Mật khẩu từ 6 đến 72 ký tự.
			errors.put("password", "error.password.length");
		} else if (!p.matches(".*[A-Za-z].*") || !p.matches(".*\\d.*")) {
			errors.put("password", "error.password.letterDigit");
		}
		if (!errors.containsKey("password")
				&& !p.equals(confirm)) {
			errors.put("confirmPassword", "error.confirmPassword.mismatch");
		}
	}

	/**
	 * Kiểm tra username đã có người dùng chưa (không phân biệt hoa
	 * thường).
	 * @author Pham Nhut Gia Huy
	 * @param username tên đăng nhập cần kiểm tra
	 * @return true nếu đã tồn tại
	 */
	private boolean usernameTaken(String username) {
		return em.createNamedQuery("User.countByUsername", Long.class)
				.setParameter("username", username.toLowerCase())
				.setParameter("excludeId", NO_ID)
				.getSingleResult() > 0;
	}

	/**
	 * Kiểm tra email đã thuộc tài khoản khác chưa.
	 * @author Pham Nhut Gia Huy
	 * @param email email cần kiểm tra
	 * @param excludeId id được bỏ qua (chính người đang sửa)
	 * @return true nếu đã có tài khoản khác dùng
	 */
	private boolean emailTaken(String email, Long excludeId) {
		return em.createNamedQuery("User.countByEmail", Long.class)
				.setParameter("email", email)
				.setParameter("excludeId", excludeId == null ? NO_ID
						: excludeId)
				.getSingleResult() > 0;
	}

	/**
	 * Tài khoản là ADMIN đang hoạt động.
	 * @author Pham Nhut Gia Huy
	 * @param u người dùng
	 * @return true nếu là ADMIN và ACTIVE
	 */
	private static boolean isActiveAdmin(User u) {
		return u.getRole() == Role.ADMIN && u.getStatus() == UserStatus.ACTIVE;
	}

	/**
	 * Luôn phải còn ít nhất 1 ADMIN đang hoạt động, nếu không sẽ không
	 * ai vào được trang quản trị.
	 * @author Pham Nhut Gia Huy
	 */
	private void ensureNotLastAdmin() {
		long admins = em.createNamedQuery("User.countActiveAdmins", Long.class)
				.getSingleResult();
		if (admins <= 1) {
			throw new BusinessException("error.lastAdmin");
		}
	}

	/**
	 * Lấy người dùng theo id, không có thì ném lỗi nghiệp vụ.
	 * @author Pham Nhut Gia Huy
	 * @param id mã người dùng
	 * @return người dùng tìm thấy
	 */
	private User requireUser(Long id) {
		User user = findById(id);
		if (user == null) {
			throw new BusinessException("error.user.notFound");
		}
		return user;
	}

	/**
	 * Sinh username duy nhất từ phần trước @ của email: chỉ giữ chữ
	 * không dấu, số, dấu _ và dấu chấm; trùng thì thêm số phía sau.
	 * @author Pham Nhut Gia Huy
	 * @param localPart phần trước @ của email
	 * @return username chưa ai dùng
	 */
	private String newUsername(String localPart) {
		String base = localPart.replaceAll("[^A-Za-z0-9_.]", "");
		if (base.length() < 3) {
			base = "khach" + base;
		}
		if (base.length() > 40) {
			base = base.substring(0, 40);
		}
		String candidate = base;
		while (usernameTaken(candidate)) {
			candidate = base + (1000 + RANDOM.nextInt(9000));
		}
		return candidate;
	}

	/**
	 * Chuỗi ngẫu nhiên an toàn (SecureRandom), mã hóa Base64 dùng được
	 * trên URL. Dùng cho token quên mật khẩu và mật khẩu tạo hộ khách.
	 * @author Pham Nhut Gia Huy
	 * @param bytes số byte ngẫu nhiên
	 * @return chuỗi ngẫu nhiên
	 */
	private static String randomToken(int bytes) {
		byte[] b = new byte[bytes];
		RANDOM.nextBytes(b);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
	}

	/**
	 * Cắt khoảng trắng, đổi chữ thường; null thành chuỗi rỗng.
	 * @author Pham Nhut Gia Huy
	 * @param email email người dùng nhập
	 * @return email đã chuẩn hóa
	 */
	private static String normalizeEmail(String email) {
		return email == null ? "" : email.trim().toLowerCase();
	}

	/**
	 * Khóa lỗi của ô email, hoặc null nếu hợp lệ.
	 * @author Pham Nhut Gia Huy
	 * @param email email đã chuẩn hóa
	 * @return "error.email.required", "error.email.format" hoặc null
	 */
	private static String emailError(String email) {
		if (isBlank(email)) {
			return "error.email.required";
		}
		return TextUtil.isEmail(email) ? null : "error.email.format";
	}

	/**
	 * Tìm tài khoản theo email.
	 * @author Pham Nhut Gia Huy
	 * @param email email đã chuẩn hóa
	 * @return tài khoản, hoặc null
	 */
	private User findByEmail(String email) {
		List<User> found = em.createNamedQuery("User.findByEmail", User.class)
				.setParameter("email", email).getResultList();
		return found.isEmpty() ? null : found.get(0);
	}

	/**
	 * Tìm token còn dùng được theo token gốc (so bằng SHA-256).
	 * @author Pham Nhut Gia Huy
	 * @param token token gốc trên URL
	 * @return token còn hạn của tài khoản không bị khóa, hoặc null
	 */
	private PasswordResetToken findUsableToken(String token) {
		if (isBlank(token) || token.length() > MAX_TOKEN_LENGTH) {
			return null;
		}
		List<PasswordResetToken> found = em.createNamedQuery(
				"PasswordResetToken.findByHash", PasswordResetToken.class)
				.setParameter("hash", sha256(token.trim()))
				.getResultList();
		if (found.isEmpty()) {
			return null;
		}
		PasswordResetToken t = found.get(0);
		if (!t.isUsable(LocalDateTime.now()) || t.getUser().isLocked()) {
			return null;
		}
		return t;
	}

	/**
	 * Hủy (used = 1) mọi token chưa dùng của tài khoản.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã người dùng
	 */
	private void invalidateResetTokens(Long userId) {
		List<PasswordResetToken> open = em.createNamedQuery(
				"PasswordResetToken.findUnusedByUser",
				PasswordResetToken.class)
				.setParameter("userId", userId)
				.getResultList();
		for (PasswordResetToken t : open) {
			t.setUsed(true);
		}
	}

	/**
	 * Băm SHA-256, trả 64 ký tự hex thường (cột token_hash CHAR(64)).
	 * @author Pham Nhut Gia Huy
	 * @param s chuỗi cần băm
	 * @return chuỗi hex 64 ký tự
	 */
	private static String sha256(String s) {
		try {
			return HexFormat.of().formatHex(MessageDigest
					.getInstance("SHA-256")
					.digest(s.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			// JDK nào cũng có SHA-256, không thể xảy ra.
			throw new IllegalStateException(e);
		}
	}

	/**
	 * Ép ghi xuống CSDL để bắt lỗi UNIQUE/CHECK ngay tại đây thay vì lúc
	 * commit.
	 * @author Pham Nhut Gia Huy
	 */
	private void flushOrExplain() {
		try {
			em.flush();
		} catch (PersistenceException e) {
			throw new BusinessException("error.save.conflict");
		}
	}
}
