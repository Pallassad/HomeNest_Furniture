//---------------------------- MAIN ----------------------------//
//  Filename		:	ReceiptForm.java
//  Purpose			:	Du lieu form lap / sua phieu nhap kho (F4)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.StockReceipt;
import com.furniture.entity.StockReceiptItem;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu form phiếu nhập: nhà cung cấp, ghi chú và các dòng hàng.
 * Số lượng và đơn giá giữ dạng chuỗi để EJB báo lỗi đúng dòng.
 * @author Nguyen Van Dang
 */
public class ReceiptForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long supplierId;
	private String note;
	private List<Line> lines = new ArrayList<>();

	/**
	 * Đổ phiếu nháp có sẵn vào form sửa.
	 * @author Nguyen Van Dang
	 * @param r phiếu nhập
	 * @return form đã điền sẵn
	 */
	public static ReceiptForm from(StockReceipt r) {
		ReceiptForm f = new ReceiptForm();

		f.supplierId = r.getSupplier().getId();
		f.note = r.getNote();
		for (StockReceiptItem it : r.getItems()) {
			f.lines.add(new Line(it.getVariant().getId(),
					String.valueOf(it.getQty()),
					it.getUnitCost().toPlainString()));
		}
		return f;
	}

	/**
	 * Cắt khoảng trắng; bỏ các dòng chưa chọn biến thể và chưa nhập
	 * đơn giá (dòng mới thêm có sẵn số lượng 1 nên không xét ô đó).
	 * @author Nguyen Van Dang
	 */
	public void normalize() {
		note = trimToNull(note);
		lines.removeIf(l -> l.variantId == null
				&& trimToNull(l.unitCost) == null);
	}


	// ---- Getter / Setter ----
	public Long getSupplierId() {
		return supplierId;
	}

	public void setSupplierId(Long supplierId) {
		this.supplierId = supplierId;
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
	 * Một dòng hàng trên form: biến thể, số lượng, đơn giá nhập.
	 * @author Nguyen Van Dang
	 */
	public static class Line implements Serializable {

		private static final long serialVersionUID = 1L;

		private final Long variantId;
		private final String qty;
		private final String unitCost;

		/**
		 * Tạo 1 dòng hàng.
		 * @author Nguyen Van Dang
		 * @param variantId mã biến thể
		 * @param qty số lượng (chuỗi người dùng nhập)
		 * @param unitCost đơn giá nhập (chuỗi người dùng nhập)
		 */
		public Line(Long variantId, String qty, String unitCost) {
			this.variantId = variantId;
			this.qty = qty;
			this.unitCost = unitCost;
		}

		public Long getVariantId() {
			return variantId;
		}

		public String getQty() {
			return qty;
		}

		public String getUnitCost() {
			return unitCost;
		}
	}
}
