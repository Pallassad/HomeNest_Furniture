//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminAppointmentServlet.java
//  Purpose			:	Xu ly lich hen trong khu quan tri (F11, UC21,
//						STAFF va ADMIN)
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	03/12/2026
//  Content			:	Dung WebUtils.action thay ham action rieng
//  ChangedSign		:	@vy
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	13/12/2026
//  Content			:	Flash dung ma bao gia, view hien link bao gia da
//						tao tu lich hen (F9)
//  ChangedSign		:	@vy

package com.furniture.web.controller.admin;

import com.furniture.dto.AppointmentFilter;
import com.furniture.dto.PageResult;
import com.furniture.dto.SessionUser;
import com.furniture.entity.Appointment;
import com.furniture.entity.QuoteRequest;
import com.furniture.exception.BusinessException;
import com.furniture.service.AppointmentServiceLocal;
import com.furniture.service.MailServiceLocal;
import com.furniture.service.QuoteServiceLocal;
import com.furniture.service.ShowroomServiceLocal;
import com.furniture.service.UserServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.AppointmentMail;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Xử lý lịch hẹn (STAFF và ADMIN).
 *
 *  GET  /admin/appointments            danh sách + lọc + phân trang
 *  GET  /admin/appointments/view?id=   chi tiết + các nút xử lý
 *  POST /admin/appointments/confirm    xác nhận + gán nhân viên
 *  POST /admin/appointments/complete   hoàn tất
 *  POST /admin/appointments/cancel     hủy (bắt buộc lý do)
 *  POST /admin/appointments/reschedule đổi giờ (date, time)
 *  POST /admin/appointments/quote      tạo yêu cầu báo giá (F9)
 * POST xong luôn quay lại trang chi tiết (PRG) kèm thông báo. Xác
 * nhận / đổi giờ / hoàn tất / hủy thành công thì gửi email báo khách
 * (chỉ khách có tài khoản, xem AppointmentMail).
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AdminAppointmentServlet",
		urlPatterns = "/admin/appointments/*")
public class AdminAppointmentServlet extends HttpServlet {

	private static final int PAGE_SIZE = 15;
	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/appointments/list.jsp";
	private static final String DETAIL_VIEW =
			"/WEB-INF/views/admin/appointments/view.jsp";
	private static final String LIST = "/admin/appointments";
	private static final List<String> STATUSES = List.of(
			Appointment.PENDING, Appointment.CONFIRMED,
			Appointment.COMPLETED, Appointment.CANCELLED);

	@EJB
	private AppointmentServiceLocal appointmentService;

	@EJB
	private ShowroomServiceLocal showroomService;

	@EJB
	private UserServiceLocal userService;

	@EJB
	private MailServiceLocal mailService;

	@EJB
	private QuoteServiceLocal quoteService;

	/**
	 * Danh sách hoặc trang chi tiết.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "appointments");
		switch (WebUtils.action(req)) {
			case "/" -> showList(req, resp);
			case "/view" -> {
				Appointment a = appointmentService.findById(
						WebUtils.parseLong(req.getParameter("id")));
				if (a == null) {
					WebUtils.flash(req, "warning",
							I18n.t(req, "error.appt.notFound"));
					resp.sendRedirect(req.getContextPath() + LIST);
					return;
				}
				req.setAttribute("appt", a);
				req.setAttribute("quote",
						quoteService.findByAppointment(a.getId()));
				req.setAttribute("staffList", userService.listStaff());
				LocalDate today = LocalDate.now();
				req.setAttribute("todayIso", today.toString());
				req.setAttribute("maxDateIso", today.plusDays(
						AppointmentServiceLocal.MAX_DAYS_AHEAD).toString());
				req.getRequestDispatcher(DETAIL_VIEW).forward(req, resp);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Các nút xử lý trên trang chi tiết.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		SessionUser me = WebUtils.currentUser(req);
		String action = WebUtils.action(req);
		try {
			switch (action) {
				case "/confirm" -> {
					Appointment a = appointmentService.confirm(id,
							WebUtils.parseLong(req.getParameter("staffId")));
					WebUtils.flash(req, "success", I18n.t(req,
							"appt.flash.confirmed", a.getCode(),
							a.getStaff().getFullName()));
					AppointmentMail.send(req, mailService, a,
							AppointmentMail.CONFIRMED, null);
				}
				case "/complete" -> {
					Appointment a = appointmentService.complete(id);
					WebUtils.flash(req, "success", I18n.t(req,
							"appt.flash.completed", a.getCode()));
					AppointmentMail.send(req, mailService, a,
							AppointmentMail.COMPLETED, null);
				}
				case "/cancel" -> {
					Appointment a = appointmentService.cancel(id,
							req.getParameter("reason"), me);
					WebUtils.flash(req, "success", I18n.t(req,
							"appt.flash.cancelled", a.getCode()));
					AppointmentMail.send(req, mailService, a,
							AppointmentMail.CANCELLED, null);
				}
				case "/reschedule" -> {
					Appointment before = appointmentService.findById(id);
					String oldTime = before == null ? null
							: before.getScheduledAtText();
					Appointment a = appointmentService.reschedule(id,
							req.getParameter("date"),
							req.getParameter("time"), me);
					WebUtils.flash(req, "success", I18n.t(req,
							"appt.flash.rescheduled", a.getCode(),
							a.getScheduledAtText()));
					AppointmentMail.send(req, mailService, a,
							AppointmentMail.RESCHEDULED, oldTime);
				}
				case "/quote" -> {
					QuoteRequest q = appointmentService.requestQuote(id);
					WebUtils.flash(req, "success", I18n.t(req,
							"appt.flash.quoted", q.getCode()));
				}
				default -> {
					resp.sendError(HttpServletResponse.SC_NOT_FOUND);
					return;
				}
			}
		} catch (BusinessException e) {
			Map<String, String> errors = I18n.fieldErrors(req, e);
			WebUtils.flash(req, "danger", errors.isEmpty()
					? I18n.message(req, e)
					: errors.values().iterator().next());
		}
		String back = id == null ? LIST : LIST + "/view?id=" + id;
		resp.sendRedirect(req.getContextPath() + back);
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Danh sách theo bộ lọc, kèm số đếm trên các tab trạng thái.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void showList(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		AppointmentFilter f = new AppointmentFilter();
		f.setKeyword(req.getParameter("q"));
		String status = req.getParameter("status");
		// List.of(...).contains(null) ném NullPointerException, nên phải
		// kiểm tra null trước (vào trang không có ?status= là null)
		f.setStatus(status != null && STATUSES.contains(status)
				? status : null);
		String type = req.getParameter("type");
		f.setType(Appointment.TYPE_SHOWROOM.equals(type)
				|| Appointment.TYPE_HOME_VISIT.equals(type) ? type : null);
		f.setShowroomId(WebUtils.parseLong(req.getParameter("showroomId")));
		f.setStaffId(WebUtils.parseLong(req.getParameter("staffId")));
		f.setFrom(parseDate(req.getParameter("from")));
		f.setTo(parseDate(req.getParameter("to")));
		int page = WebUtils.parseInt(req.getParameter("page"), 1);

		PageResult<Appointment> result =
				appointmentService.search(f, page, PAGE_SIZE);
		Map<String, Long> counts = new LinkedHashMap<>();
		for (String s : STATUSES) {
			counts.put(s, appointmentService.countByStatus(s));
		}
		req.setAttribute("filter", f);
		req.setAttribute("result", result);
		req.setAttribute("counts", counts);
		req.setAttribute("statuses", STATUSES);
		req.setAttribute("showrooms", showroomService.listAll());
		req.setAttribute("staffList", userService.listStaff());
		req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
	}

	/**
	 * Đọc ngày "yyyy-MM-dd" (ô input type=date).
	 * @author Pham Nhut Gia Huy
	 * @param s chuỗi ngày
	 * @return ngày, hoặc null nếu trống / sai
	 */
	private static LocalDate parseDate(String s) {
		if (s == null || s.isBlank()) {
			return null;
		}
		try {
			return LocalDate.parse(s.trim());
		} catch (DateTimeParseException e) {
			return null;
		}
	}
}
