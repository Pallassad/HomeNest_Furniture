//---------------------------- MAIN ----------------------------//
//  Filename		:	RentalForm.java
//  Purpose			:	Du lieu form lap hop dong thue (nhan vien lap tai
//						cua hang / qua dien thoai)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form lập hợp đồng thuê: khách, địa chỉ giao, ngày bắt đầu,
 * số tháng và các dòng SKU + số lượng.
 * @author Nguyen Si Minh Nhat
 */
public class RentalForm implements Serializable {

	public static final int LINES = 5;

	private static final long serialVersionUID = 1L;

	private String customer;
	private String receiverName;
	private String receiverPhone;
	private String province;
	private String address;
	private String startDate = LocalDate.now().plusDays(1).toString();
	private String months = "3";
	private String note;
	private List<Line> lines = new ArrayList<>();

	/**
	 * Form trống có sẵn LINES dòng hàng.
	 * @author Nguyen Si Minh Nhat
	 */
	public RentalForm() {
		for (int i = 0; i < LINES; i++) {
			lines.add(new Line(null, null));
		}
	}

	/**
	 * Cắt khoảng trắng, ô trống thành null.
	 * @author Nguyen Si Minh Nhat
	 */
	public void normalize() {
		customer = trimToNull(customer);
		receiverName = trimToNull(receiverName);
		receiverPhone = trimToNull(receiverPhone);
		province = trimToNull(province);
		address = trimToNull(address);
		startDate = trimToNull(startDate);
		months = trimToNull(months);
		note = trimToNull(note);
		for (Line l : lines) {
			l.sku = trimToNull(l.sku);
			if (l.sku != null) {
				l.sku = l.sku.toUpperCase(Locale.ROOT);
			}
			l.qty = trimToNull(l.qty);
		}
	}


	// ---- Getter / Setter ----
	public String getCustomer() {
		return customer;
	}

	public void setCustomer(String customer) {
		this.customer = customer;
	}

	public String getReceiverName() {
		return receiverName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public String getReceiverPhone() {
		return receiverPhone;
	}

	public void setReceiverPhone(String receiverPhone) {
		this.receiverPhone = receiverPhone;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	public String getMonths() {
		return months;
	}

	public void setMonths(String months) {
		this.months = months;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public List<Line> getLines() {
		return lines;
	}

	public void setLines(List<Line> lines) {
		this.lines = lines;
	}


	/**
	 * 1 dòng hàng thuê: SKU và số lượng (dạng chữ người dùng gõ).
	 * @author Nguyen Si Minh Nhat
	 */
	public static class Line implements Serializable {

		private static final long serialVersionUID = 1L;

		private String sku;
		private String qty;

		/**
		 * Tạo dòng hàng.
		 * @author Nguyen Si Minh Nhat
		 * @param sku mã SKU
		 * @param qty số lượng
		 */
		public Line(String sku, String qty) {
			this.sku = sku;
			this.qty = qty;
		}

		public String getSku() {
			return sku;
		}

		public String getQty() {
			return qty;
		}
	}
}
