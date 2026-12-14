//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminTradeInServlet.java
//  Purpose			:	Quan tri thu cu doi moi: yeu cau, khung gia, kho do cu (F13)
//  Create date		:	14/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.TradeInTypeForm;
import com.furniture.entity.TradeInRequest;
import com.furniture.entity.TradeInType;
import com.furniture.entity.UsedItem;
import com.furniture.exception.BusinessException;
import com.furniture.service.MailServiceLocal;
import com.furniture.service.TradeInServiceLocal;
import com.furniture.service.UserServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.TradeInMail;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;


/**
 * Quản trị thu cũ đổi mới (STAFF và ADMIN; AuthFilter chặn khách).
 * Khung giá: STAFF chỉ xem, ADMIN mới sửa.
 *
 *  GET  /admin/trade-ins                 danh sách, tab trạng thái, tìm
 *  GET  /admin/trade-ins/view?id=        chi tiết + nút xử lý
 *  POST /admin/trade-ins/schedule        hẹn ngày giờ + nhân viên
 *  POST /admin/trade-ins/receive         đã nhận đồ
 *  POST /admin/trade-ins/offer           kiểm tra, chốt giá theo khung
 *  POST /admin/trade-ins/reject          từ chối kèm lý do
 *  GET  /admin/trade-ins/prices          khung giá
 *  GET  /admin/trade-ins/price-form      form thêm / sửa loại (ADMIN)
 *  POST /admin/trade-ins/prices/save     lưu loại (ADMIN)
 *  POST /admin/trade-ins/prices/toggle   bật / tắt (ADMIN)
 *  POST /admin/trade-ins/prices/delete   xóa, đã dùng thì tắt (ADMIN)
 *  GET  /admin/trade-ins/stock           kho đồ cũ
 *  POST /admin/trade-ins/stock/dispose   tái chế / thanh lý
 * Chốt giá không đọc tham số giá nào: giá luôn lấy từ khung.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AdminTradeInServlet",
		urlPatterns = {"/admin/trade-ins", "/admin/trade-ins/*"})
public class AdminTradeInServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final int PAGE_SIZE = 20;
	private static final String VIEW = "/WEB-INF/views/admin/trade-ins/";
	private static final String LIST = "/admin/trade-ins";
	private static final String PRICES = LIST + "/prices";
	private static final String STOCK = LIST + "/stock";

	@EJB
	private TradeInServiceLocal tradeInService;

	@EJB
	private UserServiceLocal userService;

	@EJB
	private MailServiceLocal mailService;

	/**
	 * Danh sách, chi tiết, khung giá, form loại đồ hoặc kho.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String status = req.getParameter("status");

		req.setAttribute("activeMenu", "tradeIns");
		req.setAttribute("status", status);
		req.setAttribute("q", req.getParameter("q"));
		switch (action(req)) {
			case "/" -> {
				req.setAttribute("result", tradeInService.search(status,
						req.getParameter("q"), page(req), PAGE_SIZE));
				req.setAttribute("counts", tradeInService.countByStatus());
				req.setAttribute("statuses", TradeInRequest.STATUSES);
				render(req, resp, VIEW + "list.jsp");
			}
			case "/view" -> view(req, resp);
			case "/prices" -> {
				req.setAttribute("activeMenu", "tradeInPrices");
				req.setAttribute("types", tradeInService.listTypes(false));
				render(req, resp, VIEW + "prices.jsp");
			}
			case "/price-form" -> priceForm(req, resp);
			case "/stock" -> {
				req.setAttribute("activeMenu", "usedStock");
				req.setAttribute("result", tradeInService.searchStock(status,
						req.getParameter("q"), page(req), PAGE_SIZE));
				req.setAttribute("counts", tradeInService.countStock());
				req.setAttribute("statuses", UsedItem.STATUSES);
				render(req, resp, VIEW + "stock.jsp");
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Các nút xử lý yêu cầu, khung giá và kho.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String action = action(req);
		Long id = WebUtils.parseLong(req.getParameter("id"));
		String back = id == null ? LIST : LIST + "/view?id=" + id;
		Long me = WebUtils.currentUser(req).getId();

		req.setAttribute("activeMenu", "tradeIns");
		if (action.startsWith("/prices/") && denyUnlessAdmin(req, resp)) {
			return;
		}
		switch (action) {
			case "/schedule" -> runAction(req, resp, back, () -> {
				TradeInRequest r = tradeInService.schedule(id,
						parseWhen(req.getParameter("scheduledDate"),
						req.getParameter("scheduledTime")),
						WebUtils.parseLong(req.getParameter("staffId")));

				TradeInMail.send(req, mailService, r, TradeInMail.SCHEDULED);
				return I18n.t(req, "tradein.flash.scheduled");
			});
			case "/receive" -> runAction(req, resp, back, () -> {
				tradeInService.receive(id);
				return I18n.t(req, "tradein.flash.received");
			});
			case "/offer" -> runAction(req, resp, back, () -> {
				TradeInRequest r = tradeInService.offer(id,
						WebUtils.parseLong(req.getParameter("typeId")),
						req.getParameter("grade"), req.getParameter("note"),
						me);

				TradeInMail.send(req, mailService, r, TradeInMail.OFFERED);
				return I18n.t(req, "tradein.flash.offered");
			});
			case "/reject" -> runAction(req, resp, back, () -> {
				TradeInRequest r = tradeInService.reject(id,
						req.getParameter("reason"));

				TradeInMail.send(req, mailService, r, TradeInMail.REJECTED);
				return I18n.t(req, "tradein.flash.rejected");
			});
			case "/prices/save" -> saveType(req, resp, id);
			case "/prices/toggle" -> runAction(req, resp, PRICES, () -> {
				tradeInService.toggleType(id);
				return I18n.t(req, "tradein.flash.typeToggled");
			});
			case "/prices/delete" -> runAction(req, resp, PRICES,
					() -> I18n.t(req, tradeInService.deleteType(id)
					? "tradein.flash.typeDeleted"
					: "tradein.flash.typeDisabled"));
			case "/stock/dispose" -> runAction(req, resp, STOCK
					+ (req.getParameter("status") == null ? ""
					: "?status=" + req.getParameter("status")), () -> {
				tradeInService.dispose(id, req.getParameter("kind"),
						req.getParameter("price"), req.getParameter("note"));
				return I18n.t(req, "tradein.flash.disposed");
			});
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	private void view(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		TradeInRequest r = tradeInService.findDetail(id);

		if (r == null) {
			flashTo(req, resp, "warning", "error.tradein.notFound", LIST);
			return;
		}
		req.setAttribute("tr", r);
		req.setAttribute("item", tradeInService.findItem(id));
		req.setAttribute("types", tradeInService.listTypes(true));
		req.setAttribute("staffList", userService.listStaff());
		req.setAttribute("todayIso", LocalDate.now().toString());
		render(req, resp, VIEW + "view.jsp");
	}

	private void priceForm(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		TradeInType t = tradeInService.findType(
				WebUtils.parseLong(req.getParameter("id")));

		req.setAttribute("activeMenu", "tradeInPrices");
		if (denyUnlessAdmin(req, resp)) {
			return;
		}
		req.setAttribute("editing", t);
		req.setAttribute("form", t == null ? new TradeInTypeForm()
				: TradeInTypeForm.from(t));
		render(req, resp, VIEW + "price-form.jsp");
	}

	private void saveType(HttpServletRequest req, HttpServletResponse resp,
			Long id) throws ServletException, IOException {
		TradeInTypeForm form = new TradeInTypeForm();

		form.setCode(req.getParameter("code"));
		form.setName(req.getParameter("name"));
		form.setPriceA(req.getParameter("priceA"));
		form.setPriceB(req.getParameter("priceB"));
		form.setPriceC(req.getParameter("priceC"));
		form.setPriceD(req.getParameter("priceD"));
		form.setSortOrder(req.getParameter("sortOrder"));
		form.setActive(req.getParameter("active") != null);
		try {
			tradeInService.saveType(id, form);
			flashTo(req, resp, "success", "tradein.flash.typeSaved", PRICES);
		} catch (BusinessException e) {
			req.setAttribute("activeMenu", "tradeInPrices");
			I18n.showErrors(req, e);
			req.setAttribute("editing", tradeInService.findType(id));
			req.setAttribute("form", form);
			render(req, resp, VIEW + "price-form.jsp");
		}
	}

	/** Ghép ô ngày và giờ; sai dạng thì null (service báo lỗi). */
	private static LocalDateTime parseWhen(String date, String time) {
		try {
			return LocalDateTime.of(LocalDate.parse(date.trim()),
					LocalTime.parse(time.trim()));
		} catch (DateTimeParseException | NullPointerException e) {
			return null;
		}
	}
}
