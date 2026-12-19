//---------------------------- MAIN ----------------------------//
//  Filename		:	DashboardServiceLocal.java
//  Purpose			:	Interface @Local so lieu trang tong quan quan tri
//  Create date		:	19/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.DashboardData;

import jakarta.ejb.Local;


/**
 * Interface @Local: số liệu trang Tổng quan quản trị.
 * @author Pham Nhut Gia Huy
 */
@Local
public interface DashboardServiceLocal {

	/**
	 * Số liệu của n ngày gần nhất và n ngày liền trước đó.
	 * Doanh thu = tổng tiền các đơn đã giao, tính theo ngày đặt;
	 * đơn không tính đơn đã hủy.
	 * @author Pham Nhut Gia Huy
	 * @param days 7, 30 hoặc 365 (365 gom theo tháng); số khác về 30
	 * @return số liệu đã tính
	 */
	DashboardData summary(int days);
}
