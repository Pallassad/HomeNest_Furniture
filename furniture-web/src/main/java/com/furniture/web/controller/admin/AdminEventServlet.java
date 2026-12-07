//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminEventServlet.java
//  Purpose			:	Quan ly su kien vong quay may man (chi ADMIN)
//  Create date		:	07/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.EventForm;
import com.furniture.entity.Event;
import com.furniture.exception.BusinessException;
import com.furniture.service.EventServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * Quản lý sự kiện vòng quay (chỉ ADMIN, AuthFilter đã kiểm tra).
 *
 *  GET  /admin/events            danh sách
 *  GET  /admin/events/new        form thêm
 *  GET  /admin/events/edit?id=   form sửa
 *  POST /admin/events/create     lưu mới
 *  POST /admin/events/update     lưu sửa
 *  POST /admin/events/toggle     bật / tắt
 *  POST /admin/events/delete     xóa (chỉ khi chưa có ai quay)
 * @author Nguyen Van Dang
 */
@WebServlet(name = "AdminEventServlet", urlPatterns = "/admin/events/*")
public class AdminEventServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/events/list.jsp";
	private static final String FORM_VIEW =
			"/WEB-INF/views/admin/events/form.jsp";
	private static final String LIST = "/admin/events";

	@EJB
	private EventServiceLocal eventService;

	/**
	 * Điều hướng GET: danh sách, form thêm, form sửa.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "events");
		switch (action(req)) {
			case "/" -> {
				req.setAttribute("events", eventService.listAll());
				req.setAttribute("spinCounts", eventService.spinCounts());
				render(req, resp, LIST_VIEW);
			}
			case "/new" -> showForm(req, resp, new EventForm(), null);
			case "/edit" -> {
				Event e = eventService.findById(
						WebUtils.parseLong(req.getParameter("id")));
				if (e == null) {
					flashTo(req, resp, "warning", "error.event.notFound",
							LIST);
					return;
				}
				showForm(req, resp, EventForm.from(e), e);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST: thêm, sửa, bật/tắt, xóa.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		req.setAttribute("activeMenu", "events");
		switch (action(req)) {
			case "/create", "/update" -> save(req, resp, id);
			case "/toggle" -> runAction(req, resp, LIST, () -> {
				Event e = eventService.toggle(id);
				return I18n.t(req, e.getActive() ? "events.flash.on"
						: "events.flash.off", e.getTitle());
			});
			case "/delete" -> runAction(req, resp, LIST, () -> {
				eventService.delete(id);
				return I18n.t(req, "events.flash.deleted");
			});
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Thêm hoặc sửa sự kiện; lỗi thì hiện lại form.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param id mã sự kiện đang sửa, null nếu thêm mới
	 */
	private void save(HttpServletRequest req, HttpServletResponse resp,
			Long id) throws ServletException, IOException {
		boolean isNew = "/create".equals(action(req));
		Event original = isNew ? null : eventService.findById(id);
		EventForm form = readForm(req);

		if (!isNew && original == null) {
			flashTo(req, resp, "warning", "error.event.notFound", LIST);
			return;
		}
		try {
			Event e = isNew ? eventService.create(form)
					: eventService.update(id, form);
			flashTo(req, resp, "success", isNew ? "events.flash.created"
					: "events.flash.updated", LIST, e.getTitle());
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			showForm(req, resp, form, original);
		}
	}

	/**
	 * Hiện form thêm / sửa.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 * @param editing sự kiện đang sửa, null nếu thêm mới
	 */
	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			EventForm form, Event editing)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);
		req.setAttribute("coupons", eventService.listCoupons());
		render(req, resp, FORM_VIEW);
	}

	/**
	 * Đọc form sự kiện từ request (các dòng ô quà gửi lên theo thứ tự).
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @return dữ liệu form
	 */
	private static EventForm readForm(HttpServletRequest req) {
		EventForm f = new EventForm();
		String[] labels = req.getParameterValues("prizeLabel");
		String[] coupons = req.getParameterValues("prizeCoupon");
		String[] weights = req.getParameterValues("prizeWeight");
		List<EventForm.PrizeRow> rows = new ArrayList<>();
		int n = Math.min(EventForm.MAX_PRIZES, labels == null ? 0
				: labels.length);

		f.setTitle(req.getParameter("title"));
		f.setDescription(req.getParameter("description"));
		f.setStartAt(req.getParameter("startAt"));
		f.setEndAt(req.getParameter("endAt"));
		f.setActive(req.getParameter("active") != null);
		for (int i = 0; i < n; i++) {
			rows.add(new EventForm.PrizeRow(labels[i], at(coupons, i),
					at(weights, i)));
		}
		f.setPrizes(rows);
		return f;
	}

	/**
	 * Phần tử thứ i của mảng tham số, thiếu thì null.
	 * @author Nguyen Van Dang
	 * @param values mảng tham số (có thể null)
	 * @param i vị trí
	 * @return giá trị hoặc null
	 */
	private static String at(String[] values, int i) {
		return values != null && i < values.length ? values[i] : null;
	}
}
