//---------------------------- MAIN ----------------------------//
//  Filename		:	DashboardService.java
//  Purpose			:	Tinh so lieu trang tong quan quan tri
//  Create date		:	19/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.DashboardData;
import com.furniture.entity.Role;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


/**
 * Tính số liệu trang Tổng quan; chỉ đọc, không ghi CSDL.
 * @author Pham Nhut Gia Huy
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.SUPPORTS)
public class DashboardService implements DashboardServiceLocal {

	private static final int LOW_STOCK = 5;

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	/**
	 * Số liệu của n ngày gần nhất và kỳ liền trước.
	 * @author Pham Nhut Gia Huy
	 * @param days 7, 30 hoặc 365
	 * @return số liệu đã tính
	 */
	@Override
	public DashboardData summary(int days) {
		int n = days == 7 || days == 365 ? days : 30;
		LocalDateTime end = LocalDate.now().plusDays(1).atStartOfDay();
		LocalDateTime start = end.minusDays(n);
		LocalDateTime prev = start.minusDays(n);
		DashboardData d = new DashboardData();

		d.setDays(n);
		d.setRevenue(sum(start, end));
		d.setRevenuePrev(sum(prev, start));
		d.setOrders(count("SELECT COUNT(o) FROM Orders o WHERE o.status <> "
				+ "'CANCELLED' AND o.createdAt >= :a AND o.createdAt < :b",
				start, end));
		d.setOrdersPrev(count("SELECT COUNT(o) FROM Orders o WHERE "
				+ "o.status <> 'CANCELLED' AND o.createdAt >= :a "
				+ "AND o.createdAt < :b", prev, start));
		d.setNewCustomers(customers(start, end));
		d.setNewCustomersPrev(customers(prev, start));
		d.setAiSessions(count("SELECT COUNT(s) FROM AiSession s WHERE "
				+ "s.createdAt >= :a AND s.createdAt < :b", start, end));
		d.setAiSessionsPrev(count("SELECT COUNT(s) FROM AiSession s WHERE "
				+ "s.createdAt >= :a AND s.createdAt < :b", prev, start));
		d.setNewReviews(count("SELECT COUNT(r) FROM Review r WHERE "
				+ "r.createdAt >= :a AND r.createdAt < :b",
				end.minusDays(7), end));
		fillChart(d, start, end, n);
		d.setLowStockCount(em.createQuery("SELECT COUNT(v) FROM ProductVariant"
				+ " v WHERE v.status = 'ACTIVE' AND v.stock <= :n",
				Long.class).setParameter("n", LOW_STOCK)
				.getSingleResult());
		d.setLowStock(em.createQuery("SELECT v FROM ProductVariant v JOIN "
				+ "FETCH v.product WHERE v.status = 'ACTIVE' AND v.stock <= :n"
				+ " ORDER BY v.stock, v.id",
				com.furniture.entity.ProductVariant.class)
				.setParameter("n", LOW_STOCK).setMaxResults(5)
				.getResultList());
		return d;
	}

	// ===================== HÀM NỘI BỘ =====================

	private BigDecimal sum(LocalDateTime a, LocalDateTime b) {
		return em.createQuery("SELECT COALESCE(SUM(o.total), 0) FROM Orders o"
				+ " WHERE o.status = 'DELIVERED' AND o.createdAt >= :a "
				+ "AND o.createdAt < :b", BigDecimal.class)
				.setParameter("a", a).setParameter("b", b)
				.getSingleResult();
	}

	private long count(String jpql, LocalDateTime a, LocalDateTime b) {
		return em.createQuery(jpql, Long.class).setParameter("a", a)
				.setParameter("b", b).getSingleResult();
	}

	private long customers(LocalDateTime a, LocalDateTime b) {
		return em.createQuery("SELECT COUNT(u) FROM User u WHERE u.role = :r "
				+ "AND u.createdAt >= :a AND u.createdAt < :b", Long.class)
				.setParameter("r", Role.CUSTOMER).setParameter("a", a)
				.setParameter("b", b).getSingleResult();
	}

	private void fillChart(DashboardData d, LocalDateTime start,
			LocalDateTime end, int n) {
		boolean monthly = n > 31;
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern(
				monthly ? "MM/yy" : "dd/MM");
		List<String> labels = new ArrayList<>();
		List<BigDecimal> values = new ArrayList<>();
		List<Object[]> rows = em.createQuery("SELECT o.createdAt, o.total FROM"
				+ " Orders o WHERE o.status = 'DELIVERED' AND o.createdAt >= "
				+ ":a AND o.createdAt < :b", Object[].class)
				.setParameter("a", start).setParameter("b", end)
				.getResultList();
		int slots = monthly ? 12 : n;

		for (int i = 0; i < slots; i++) {
			values.add(BigDecimal.ZERO);
			labels.add(monthly
					? YearMonth.from(end.minusDays(1)).minusMonths(slots - 1 - i)
							.atDay(1).format(fmt)
					: start.plusDays(i).format(fmt));
		}

		for (Object[] r : rows) {
			LocalDateTime t = (LocalDateTime) r[0];
			int idx = monthly
					? (int) (slots - 1 - java.time.temporal.ChronoUnit.MONTHS
							.between(YearMonth.from(t),
									YearMonth.from(end.minusDays(1))))
					: (int) java.time.temporal.ChronoUnit.DAYS
							.between(start.toLocalDate(), t.toLocalDate());

			if (idx >= 0 && idx < slots) {
				values.set(idx, values.get(idx).add((BigDecimal) r[1]));
			}
		}
		d.setLabels(labels);
		d.setValues(values);
	}
}
