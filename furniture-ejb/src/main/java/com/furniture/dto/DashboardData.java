//---------------------------- MAIN ----------------------------//
//  Filename		:	DashboardData.java
//  Purpose			:	Du lieu trang tong quan quan tri (so lieu theo khoang ngay)
//  Create date		:	19/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.entity.ProductVariant;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;


/**
 * Số liệu trang Tổng quan: kỳ này, kỳ trước (cùng độ dài), biểu đồ
 * doanh thu và các phiên bản sắp hết hàng.
 * @author Pham Nhut Gia Huy
 */
public class DashboardData implements Serializable {

	private static final long serialVersionUID = 1L;

	private int days;
	private BigDecimal revenue = BigDecimal.ZERO;
	private BigDecimal revenuePrev = BigDecimal.ZERO;
	private long orders;
	private long ordersPrev;
	private long newCustomers;
	private long newCustomersPrev;
	private long aiSessions;
	private long aiSessionsPrev;
	private long newReviews;
	private long lowStockCount;
	private List<String> labels;
	private List<BigDecimal> values;
	private List<ProductVariant> lowStock;

	/**
	 * Phần trăm tăng giảm so với kỳ trước (làm tròn 1 số lẻ).
	 * @author Pham Nhut Gia Huy
	 * @param now giá trị kỳ này
	 * @param before giá trị kỳ trước
	 * @return phần trăm, hoặc null khi kỳ trước bằng 0
	 */
	public static Double delta(double now, double before) {
		if (before == 0) {
			return null;
		}
		return Math.round((now - before) / before * 1000) / 10.0;
	}

	public Double getRevenueDelta() {
		return delta(revenue.doubleValue(), revenuePrev.doubleValue());
	}

	public Double getOrdersDelta() {
		return delta(orders, ordersPrev);
	}

	public Double getNewCustomersDelta() {
		return delta(newCustomers, newCustomersPrev);
	}

	public Double getAiSessionsDelta() {
		return delta(aiSessions, aiSessionsPrev);
	}

	public int getDays() { return days; }
	public void setDays(int days) { this.days = days; }
	public BigDecimal getRevenue() { return revenue; }
	public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
	public BigDecimal getRevenuePrev() { return revenuePrev; }
	public void setRevenuePrev(BigDecimal v) { this.revenuePrev = v; }
	public long getOrders() { return orders; }
	public void setOrders(long orders) { this.orders = orders; }
	public long getOrdersPrev() { return ordersPrev; }
	public void setOrdersPrev(long v) { this.ordersPrev = v; }
	public long getNewCustomers() { return newCustomers; }
	public void setNewCustomers(long v) { this.newCustomers = v; }
	public long getNewCustomersPrev() { return newCustomersPrev; }
	public void setNewCustomersPrev(long v) { this.newCustomersPrev = v; }
	public long getAiSessions() { return aiSessions; }
	public void setAiSessions(long v) { this.aiSessions = v; }
	public long getAiSessionsPrev() { return aiSessionsPrev; }
	public void setAiSessionsPrev(long v) { this.aiSessionsPrev = v; }
	public long getNewReviews() { return newReviews; }
	public void setNewReviews(long v) { this.newReviews = v; }
	public long getLowStockCount() { return lowStockCount; }
	public void setLowStockCount(long v) { this.lowStockCount = v; }
	public List<String> getLabels() { return labels; }
	public void setLabels(List<String> labels) { this.labels = labels; }
	public List<BigDecimal> getValues() { return values; }
	public void setValues(List<BigDecimal> values) { this.values = values; }
	public List<ProductVariant> getLowStock() { return lowStock; }
	public void setLowStock(List<ProductVariant> v) { this.lowStock = v; }
}
