//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminDashboardExportServlet.java
//  Purpose			:	Xuat bao cao tong quan quan tri ra file CSV
//  Create date		:	19/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.DashboardData;
import com.furniture.entity.ProductVariant;
import com.furniture.service.DashboardServiceLocal;
import com.furniture.service.OrderServiceLocal;
import com.furniture.web.i18n.I18n;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;


/**
 * Tải báo cáo tổng quan dạng CSV (mở được bằng Excel). Chữ tiêu đề theo
 * ngôn ngữ đang chọn; số liệu giống trang Tổng quan.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AdminDashboardExportServlet",
		urlPatterns = {"/admin/dashboard/export"})
public class AdminDashboardExportServlet extends HttpServlet {

	@EJB
	private DashboardServiceLocal dashboardService;

	@EJB
	private OrderServiceLocal orderService;

	/**
	 * Gửi file CSV (UTF-8 có BOM để Excel đọc đúng tiếng Việt).
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại, tham số days = 7 / 30 / 365
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		int days = 30;
		try {
			days = Integer.parseInt(req.getParameter("days"));
		} catch (NumberFormatException e) {
			days = 30;
		}
		DashboardData d = dashboardService.summary(days);
		Map<String, Long> oc = orderService.countByStatus();

		resp.setContentType("text/csv; charset=UTF-8");
		resp.setHeader("Content-Disposition", "attachment; filename="
				+ "homenest-overview-" + LocalDate.now() + ".csv");
		resp.getOutputStream().write(new byte[] {(byte) 0xEF, (byte) 0xBB,
			(byte) 0xBF});
		PrintWriter out = new PrintWriter(new java.io.OutputStreamWriter(
				resp.getOutputStream(), StandardCharsets.UTF_8));

		row(out, I18n.t(req, "dash.csv.title"), LocalDate.now().toString(),
				I18n.t(req, "dash.csv.range", d.getDays()));
		row(out, I18n.t(req, "dash.csv.revenue"), d.getRevenue(),
				d.getRevenuePrev());
		row(out, I18n.t(req, "dash.csv.orders"), d.getOrders(),
				d.getOrdersPrev());
		row(out, I18n.t(req, "dash.csv.customers"), d.getNewCustomers(),
				d.getNewCustomersPrev());
		row(out, I18n.t(req, "dash.csv.ai"), d.getAiSessions(),
				d.getAiSessionsPrev());
		row(out, "");
		row(out, I18n.t(req, "dash.csv.byStatus"));

		for (Map.Entry<String, Long> e : oc.entrySet()) {
			row(out, "ALL".equals(e.getKey()) ? I18n.t(req, "dash.csv.all")
					: I18n.t(req, "order.status." + e.getKey()), e.getValue());
		}
		row(out, "");
		row(out, I18n.t(req, "dash.csv.chart"));

		for (int i = 0; i < d.getLabels().size(); i++) {
			row(out, d.getLabels().get(i), d.getValues().get(i));
		}
		row(out, "");
		row(out, I18n.t(req, "dash.csv.lowStock"));

		for (ProductVariant v : d.getLowStock()) {
			row(out, v.getProduct().getName() + " - " + v.getSku(),
					v.getStock());
		}
		out.flush();
	}

	private static void row(PrintWriter out, Object... cells) {
		StringBuilder sb = new StringBuilder();

		for (int i = 0; i < cells.length; i++) {
			String c = String.valueOf(cells[i]);

			if (c.matches("^[=+\\-@].*") && !c.matches("^-?[0-9.]+$")) {
				c = "'" + c;
			}
			sb.append(i > 0 ? "," : "").append('"')
					.append(c.replace("\"", "\"\"")).append('"');
		}
		out.print(sb.append("\r\n"));
	}
}
