//---------------------------- MAIN ----------------------------//
//  Filename		:	BusinessException.java
//  Purpose			:	Loi nghiep vu (sai mat khau, trung email...)
//						de hien thi cho nguoi dung
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.exception;

import jakarta.ejb.ApplicationException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;


/**
 * Lỗi nghiệp vụ (sai mật khẩu, trùng email...) để hiển thị cho người dùng.
 * rollback = true: transaction của EJB tự hủy khi ném lỗi này.
 * Không bị container bọc thành EJBException như RuntimeException thường.
 * @author Nhom 6
 */
@ApplicationException(rollback = true)
public class BusinessException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/** Lỗi theo từng ô nhập: tên ô -> thông báo. */
	private final Map<String, String> fieldErrors;
	/** Tham số chèn vào {0}, {1}... của câu thông báo (thường không có). */
	private final Object[] args;

	/**
	 * Lỗi chung. Tầng web dịch khóa ra chữ bằng I18n.message(req, e);
	 * truyền thẳng một câu chữ cũng được (không có khóa thì hiện nguyên).
	 * @author Nhom 6
	 * @param messageKey khóa trong messages_xx.properties
	 * @param args tham số chèn vào {0}, {1}...
	 */
	public BusinessException(String messageKey, Object... args) {
		super(messageKey);
		this.fieldErrors = Collections.emptyMap();
		this.args = args;
	}

	/**
	 * Lỗi theo từng ô nhập.
	 * @author Nhom 6
	 * @param fieldErrors tên ô -> khóa thông báo (VD "email" ->
	 *        "error.email.format")
	 */
	public BusinessException(Map<String, String> fieldErrors) {
		super("error.validation");
		this.fieldErrors =
				Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
		this.args = new Object[0];
	}

	/**
	 * Lỗi của đúng 1 ô nhập, viết gọn thay cho tạo Map rồi ném.
	 * @author Pham Nhut Gia Huy
	 * @param field tên ô nhập
	 * @param messageKey khóa thông báo
	 * @return lỗi để ném ngay
	 */
	public static BusinessException field(String field, String messageKey) {
		return new BusinessException(Map.of(field, messageKey));
	}

	public Object[] getArgs() {
		return args;
	}

	public Map<String, String> getFieldErrors() {
		return fieldErrors;
	}

	/**
	 * Cho biết lỗi có gắn với từng ô nhập hay không.
	 * @author Nhom 6
	 * @return true nếu có lỗi theo ô nhập
	 */
	public boolean hasFieldErrors() {
		return !fieldErrors.isEmpty();
	}
}
