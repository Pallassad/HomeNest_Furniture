//---------------------------- MAIN ----------------------------//
//  Filename		:	AddressService.java
//  Purpose			:	Nghiep vu so dia chi giao hang cua khach (F1)
//  Create date		:	02/12/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.AddressForm;
import com.furniture.entity.Address;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.util.PhoneUtil;
import com.furniture.util.VnAdmin;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Nghiệp vụ sổ địa chỉ giao hàng của khách (Nhóm 1, F1).
 *
 * Chống IDOR: mọi truy vấn đều lọc theo userId do tầng web lấy từ
 * SESSION (AND a.user.id = :userId), không bao giờ lấy userId từ form.
 * Đổi id trên URL thành địa chỉ người khác chỉ nhận được lỗi "Không
 * tìm thấy địa chỉ".
 *
 * Mặc định: index ux_addresses_default (user_id WHERE is_default = 1)
 * chỉ cho mỗi khách 1 dòng mặc định. Đổi mặc định phải TẮT cái cũ,
 * em.flush(), rồi mới BẬT cái mới; làm ngược thì SQL Server báo trùng.
 *
 * Mỗi method public là 1 transaction (mặc định REQUIRED); ném
 * BusinessException thì rollback toàn bộ.
 * @author Nhom 6
 */
@Stateless
public class AddressService implements AddressServiceLocal {

	private static final int MAX_RECEIVER = 100;
	private static final int MAX_DETAIL = 255;

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	// ===================== ĐỌC =====================

	/**
	 * Lấy địa chỉ mặc định của khách để giao hàng và tính phí.
	 * @author Nhom 6
	 * @param userId mã khách hàng (lấy từ session)
	 * @return địa chỉ mặc định, hoặc null nếu khách chưa có
	 */
	@Override
	public Address getDefault(Long userId) {
		if (userId == null) {
			return null;
		}
		List<Address> found = em.createNamedQuery("Address.findDefault",
				Address.class)
				.setParameter("userId", userId)
				.setMaxResults(1)
				.getResultList();
		return found.isEmpty() ? null : found.get(0);
	}

	/**
	 * Lấy toàn bộ sổ địa chỉ của khách, mặc định đứng đầu, sau đó là
	 * địa chỉ mới thêm.
	 * @author Nhom 6
	 * @param userId mã khách hàng (lấy từ session)
	 * @return danh sách địa chỉ, rỗng nếu chưa có
	 */
	@Override
	public List<Address> listByUser(Long userId) {
		if (userId == null) {
			return Collections.emptyList();
		}
		return em.createNamedQuery("Address.findByUser", Address.class)
				.setParameter("userId", userId)
				.getResultList();
	}

	/**
	 * Lấy một địa chỉ nếu nó thuộc về khách này. Lọc ngay trong câu
	 * truy vấn (id + user_id) thay vì find(id) rồi mới so sánh.
	 * @author Nhom 6
	 * @param id mã địa chỉ
	 * @param userId mã khách hàng (lấy từ session)
	 * @return địa chỉ tìm thấy, hoặc null
	 */
	@Override
	public Address findOwned(Long id, Long userId) {
		if (id == null || userId == null) {
			return null;
		}
		List<Address> found = em.createNamedQuery("Address.findOwned",
				Address.class)
				.setParameter("id", id)
				.setParameter("userId", userId)
				.getResultList();
		return found.isEmpty() ? null : found.get(0);
	}

	// ===================== GHI =====================

	/**
	 * Thêm địa chỉ mới (tối đa MAX_ADDRESSES).
	 * @author Nhom 6
	 * @param userId mã khách hàng (lấy từ session)
	 * @param form dữ liệu form
	 * @return địa chỉ vừa thêm
	 */
	@Override
	public Address create(Long userId, AddressForm form) {
		requireUserId(userId);
		long count = em.createNamedQuery("Address.countByUser", Long.class)
				.setParameter("userId", userId)
				.getSingleResult();
		if (count >= MAX_ADDRESSES) {
			// Bạn chỉ lưu được tối đa {0} địa chỉ...
			throw new BusinessException("error.address.limit",
					MAX_ADDRESSES);
		}
		validate(form);

		boolean makeDefault = count == 0 || form.isDefaultAddress();
		if (makeDefault) {
			clearDefault(userId);
		}
		Address a = new Address();
		a.setUser(em.getReference(User.class, userId));
		copy(form, a);
		a.setDefaultAddress(makeDefault);
		em.persist(a);
		flushOrExplain();
		return a;
	}

	/**
	 * Sửa địa chỉ của chính khách này.
	 * @author Nhom 6
	 * @param userId mã khách hàng (lấy từ session)
	 * @param form dữ liệu form, có id địa chỉ
	 * @return địa chỉ sau khi sửa
	 */
	@Override
	public Address update(Long userId, AddressForm form) {
		requireUserId(userId);
		Address a = requireOwned(form.getId(), userId);
		validate(form);

		copy(form, a);
		// Không bỏ được cờ mặc định: luôn phải còn 1 địa chỉ mặc định.
		if (form.isDefaultAddress() && !Boolean.TRUE.equals(
				a.getDefaultAddress())) {
			clearDefault(userId);
			a.setDefaultAddress(true);
		}
		flushOrExplain();
		return a;
	}

	/**
	 * Xóa địa chỉ; nếu là mặc định thì địa chỉ mới nhất còn lại thành
	 * mặc định.
	 * @author Nhom 6
	 * @param id mã địa chỉ
	 * @param userId mã khách hàng (lấy từ session)
	 */
	@Override
	public void delete(Long id, Long userId) {
		requireUserId(userId);
		Address a = requireOwned(id, userId);
		boolean wasDefault = Boolean.TRUE.equals(a.getDefaultAddress());
		em.remove(a);
		flushOrExplain();

		if (wasDefault) {
			// Không còn dòng mặc định nên danh sách xếp theo mới nhất.
			List<Address> rest = listByUser(userId);
			if (!rest.isEmpty()) {
				rest.get(0).setDefaultAddress(true);
				flushOrExplain();
			}
		}
	}

	/**
	 * Đặt một địa chỉ làm mặc định.
	 * @author Nhom 6
	 * @param id mã địa chỉ
	 * @param userId mã khách hàng (lấy từ session)
	 */
	@Override
	public void setDefault(Long id, Long userId) {
		requireUserId(userId);
		Address a = requireOwned(id, userId);
		if (Boolean.TRUE.equals(a.getDefaultAddress())) {
			return;
		}
		clearDefault(userId);
		a.setDefaultAddress(true);
		flushOrExplain();
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Tắt địa chỉ mặc định hiện tại rồi em.flush() NGAY, để câu UPDATE
	 * tắt chạy trước câu UPDATE/INSERT bật (tránh trùng index
	 * ux_addresses_default).
	 * @author Nhom 6
	 * @param userId mã khách hàng
	 */
	private void clearDefault(Long userId) {
		Address current = getDefault(userId);
		if (current != null) {
			current.setDefaultAddress(false);
			em.flush();
		}
	}

	/**
	 * Kiểm tra dữ liệu form; lỗi ghi theo từng ô nhập.
	 * @author Nhom 6
	 * @param f dữ liệu form (được chuẩn hóa tại đây)
	 */
	private void validate(AddressForm f) {
		f.normalize();
		Map<String, String> errors = new LinkedHashMap<>();

		if (f.getReceiver() == null) {
			// Vui lòng nhập tên người nhận.
			errors.put("receiver", "error.receiver.required");
		} else if (f.getReceiver().length() > MAX_RECEIVER) {
			// Tên người nhận tối đa 100 ký tự.
			errors.put("receiver", "error.receiver.tooLong");
		}
		if (f.getPhone() == null) {
			// Vui lòng nhập số điện thoại.
			errors.put("phone", "error.phone.required");
		} else if (!PhoneUtil.isValid(f.getPhone())) {
			// Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.
			errors.put("phone", "error.phone.format");
		}
		if (f.getProvince() == null) {
			// Vui lòng chọn tỉnh/thành phố.
			errors.put("province", "error.province.required");
		} else if (!VnAdmin.isProvince(f.getProvince())) {
			// Tỉnh/thành phố không hợp lệ.
			errors.put("province", "error.province.invalid");
		}
		if (f.getWard() == null) {
			// Vui lòng chọn phường/xã.
			errors.put("ward", "error.ward.required");
		} else if (!errors.containsKey("province")
				&& !VnAdmin.isWard(f.getProvince(), f.getWard())) {
			// Phường/xã không thuộc tỉnh/thành phố đã chọn.
			errors.put("ward", "error.ward.invalid");
		}
		if (f.getDetail() == null) {
			// Vui lòng nhập số nhà, tên đường.
			errors.put("detail", "error.detail.required");
		} else if (f.getDetail().length() > MAX_DETAIL) {
			// Địa chỉ chi tiết tối đa 255 ký tự.
			errors.put("detail", "error.detail.tooLong");
		}
		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
	}

	/**
	 * Chép dữ liệu đã kiểm tra từ form sang entity (trừ cờ mặc định).
	 * @author Nhom 6
	 * @param f form đã kiểm tra
	 * @param a địa chỉ đích
	 */
	private static void copy(AddressForm f, Address a) {
		a.setReceiver(f.getReceiver());
		a.setPhone(f.getPhone());
		a.setProvince(f.getProvince());
		a.setWard(f.getWard());
		a.setDetail(f.getDetail());
	}

	/**
	 * Lấy địa chỉ thuộc khách này, không có thì báo lỗi.
	 * @author Nhom 6
	 * @param id mã địa chỉ
	 * @param userId mã khách hàng
	 * @return địa chỉ tìm thấy
	 */
	private Address requireOwned(Long id, Long userId) {
		Address a = findOwned(id, userId);
		if (a == null) {
			// Không tìm thấy địa chỉ.
			throw new BusinessException("error.address.notFound");
		}
		return a;
	}

	/**
	 * Chặn gọi khi chưa đăng nhập (userId null).
	 * @author Nhom 6
	 * @param userId mã khách hàng
	 */
	private static void requireUserId(Long userId) {
		if (userId == null) {
			// Không tìm thấy địa chỉ.
			throw new BusinessException("error.address.notFound");
		}
	}

	/**
	 * Ép ghi xuống CSDL để bắt lỗi index/khóa ngoại ngay tại đây.
	 * @author Nhom 6
	 */
	private void flushOrExplain() {
		try {
			em.flush();
		} catch (PersistenceException e) {
			// Không lưu được địa chỉ, vui lòng thử lại.
			throw new BusinessException("error.address.saveFailed");
		}
	}
}
