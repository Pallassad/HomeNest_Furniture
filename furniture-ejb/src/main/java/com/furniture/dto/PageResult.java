//---------------------------- MAIN ----------------------------//
//  Filename		:	PageResult.java
//  Purpose			:	Ket qua phan trang: danh sach cua trang hien
//						tai + tong so ban ghi
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import jakarta.persistence.TypedQuery;

import java.io.Serializable;
import java.util.List;
import java.util.Map;


/**
 * Kết quả phân trang: danh sách của trang hiện tại + tổng số bản ghi.
 * @author Nhom 6
 */
public class PageResult<T> implements Serializable {

	private static final long serialVersionUID = 1L;

	private final List<T> items;
	private final int page;      // bắt đầu từ 1
	private final int size;
	private final long total;

	/**
	 * Tạo kết quả phân trang.
	 * @author Nhom 6
	 * @param items danh sách bản ghi của trang hiện tại
	 * @param page số trang hiện tại (bắt đầu từ 1)
	 * @param size số bản ghi mỗi trang
	 * @param total tổng số bản ghi thỏa điều kiện
	 */
	public PageResult(List<T> items, int page, int size, long total) {
		this.items = items;
		this.page = page;
		this.size = size;
		this.total = total;
	}

	/**
	 * Chạy cặp truy vấn đếm + lấy danh sách với cùng tham số, kẹp số
	 * trang vào [1, tổng số trang] rồi lấy đúng 1 trang. Dùng chung cho
	 * mọi màn hình tìm kiếm có phân trang.
	 * @author Pham Nhut Gia Huy
	 * @param count truy vấn SELECT COUNT(...) cùng điều kiện WHERE
	 * @param list truy vấn lấy danh sách (đã có ORDER BY)
	 * @param params tham số dùng chung cho 2 truy vấn
	 * @param page trang cần lấy (bắt đầu từ 1)
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	public static <T> PageResult<T> fetch(TypedQuery<Long> count,
			TypedQuery<T> list, Map<String, Object> params, int page,
			int size) {
		params.forEach((k, v) -> {
			count.setParameter(k, v);
			list.setParameter(k, v);
		});
		long total = count.getSingleResult();
		int pages = total == 0 ? 1 : (int) ((total + size - 1) / size);
		int safePage = Math.min(Math.max(page, 1), pages);
		List<T> items = list.setFirstResult((safePage - 1) * size)
				.setMaxResults(size).getResultList();
		return new PageResult<>(items, safePage, size, total);
	}

	public List<T> getItems() {
		return items;
	}

	public int getPage() {
		return page;
	}

	public int getSize() {
		return size;
	}

	public long getTotal() {
		return total;
	}

	public int getTotalPages() {
		return total == 0 ? 1 : (int) ((total + size - 1) / size);
	}

	public boolean isHasPrev() {
		return page > 1;
	}

	public boolean isHasNext() {
		return page < getTotalPages();
	}

	/**
	 * Số thứ tự của dòng đầu tiên trên trang (để hiển thị cột STT).
	 * @author Nhom 6
	 * @return số dòng đứng trước trang này
	 */
	public long getOffset() {
		return (long) (page - 1) * size;
	}
}
