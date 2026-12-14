//---------------------------- MAIN ----------------------------//
//  Filename		:	AiForm.java
//  Purpose			:	Du lieu form mo phien tu van AI (F8)
//  Create date		:	13/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.util.CatalogUtil;
import com.furniture.util.TextUtil;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * Dữ liệu form mở phiên tư vấn. Giữ chữ người dùng nhập để hiện lại
 * khi có lỗi; các hàm *Value đọc ra số (null nếu trống / sai).
 * @author Pham Nhut Gia Huy
 */
public class AiForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private String spaceGroup;
	private String area;
	private String budget;
	private String style;
	private String people;
	private String question;

	/**
	 * Cắt khoảng trắng, ô trống thành null.
	 * @author Pham Nhut Gia Huy
	 */
	public void normalize() {
		spaceGroup = TextUtil.trimToNull(spaceGroup);
		area = TextUtil.trimToNull(area);
		budget = TextUtil.trimToNull(budget);
		style = TextUtil.trimToNull(style);
		people = TextUtil.trimToNull(people);
		question = TextUtil.trimToNull(question);
	}

	/**
	 * Diện tích dạng số.
	 * @author Pham Nhut Gia Huy
	 * @return số m², hoặc null
	 */
	public Integer areaValue() {
		return CatalogUtil.parseInt(area);
	}

	/**
	 * Ngân sách dạng số.
	 * @author Pham Nhut Gia Huy
	 * @return số tiền VND, hoặc null
	 */
	public BigDecimal budgetValue() {
		return CatalogUtil.parseMoney(budget);
	}

	/**
	 * Số người dạng số.
	 * @author Pham Nhut Gia Huy
	 * @return số người, hoặc null
	 */
	public Integer peopleValue() {
		return CatalogUtil.parseInt(people);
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

	public String getStyle() {
		return style;
	}

	public void setStyle(String style) {
		this.style = style;
	}

	public String getPeople() {
		return people;
	}

	public void setPeople(String people) {
		this.people = people;
	}

	public String getQuestion() {
		return question;
	}

	public void setQuestion(String question) {
		this.question = question;
	}
}
