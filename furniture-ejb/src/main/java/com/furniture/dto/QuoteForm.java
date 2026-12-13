//---------------------------- MAIN ----------------------------//
//  Filename		:	QuoteForm.java
//  Purpose			:	Du lieu form yeu cau bao gia B2B (F9)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.QuoteRequest;

import java.io.Serializable;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form yêu cầu báo giá: khách gửi và nhân viên sửa.
 * @author Nguyen Ngoc Tuong Vy
 */
public class QuoteForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private String companyName;
	private String contactName;
	private String phone;
	private String email;
	private String spaceGroup;
	private String area;
	private String budget;
	private String requirement;

	/**
	 * Cắt khoảng trắng đầu / cuối; ô trống thành null.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	public void normalize() {
		companyName = trimToNull(companyName);
		contactName = trimToNull(contactName);
		phone = trimToNull(phone);
		email = trimToNull(email);
		spaceGroup = trimToNull(spaceGroup);
		area = trimToNull(area);
		budget = trimToNull(budget);
		requirement = trimToNull(requirement);
	}

	/**
	 * Điền sẵn form sửa từ yêu cầu đã lưu.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param q yêu cầu báo giá
	 * @return form có dữ liệu của yêu cầu
	 */
	public static QuoteForm from(QuoteRequest q) {
		QuoteForm f = new QuoteForm();

		f.companyName = q.getCompanyName();
		f.contactName = q.getContactName();
		f.phone = q.getPhone();
		f.email = q.getEmail();
		f.spaceGroup = q.getSpaceGroup();
		f.area = q.getAreaM2() == null ? null
				: q.getAreaM2().toPlainString();
		f.budget = q.getBudget() == null ? null
				: q.getBudget().toPlainString();
		f.requirement = q.getRequirement();
		return f;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getContactName() {
		return contactName;
	}

	public void setContactName(String contactName) {
		this.contactName = contactName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getSpaceGroup() {
		return spaceGroup;
	}

	public void setSpaceGroup(String spaceGroup) {
		this.spaceGroup = spaceGroup;
	}

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getBudget() {
		return budget;
	}

	public void setBudget(String budget) {
		this.budget = budget;
	}

	public String getRequirement() {
		return requirement;
	}

	public void setRequirement(String requirement) {
		this.requirement = requirement;
	}
}
