//---------------------------- MAIN ----------------------------//
//  Filename		:	AccountAppointmentServlet.java
//  Purpose			:	Lich hen cua toi trong trang ca nhan: xem, huy
//						(F11)
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.SessionUser;
import com.furniture.entity.Appointment;
import com.furniture.exception.BusinessException;
import com.furniture.service.AppointmentServiceLocal;
import com.furniture.service.MailServiceLocal;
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
import java.util.Map;


/**
 * Lịch hẹn của người đang đăng nhập.
 *
 *   GET  /account/appointments          danh sách lịch hẹn
 *   POST /account/appointments/cancel      hủy lịch (id, reason)
 *   POST /account/appointments/reschedule  đổi giờ lịch còn chờ xác
 *                                          nhận (id, date, time)
 *
 * Mẫu URL dài hơn /account/* nên servlet này được chọn trước
 * AccountServlet. AuthFilter đã chặn người chưa đăng nhập. Mã khách
 * LUÔN lấy từ session; EJB lọc id + user_id nên đổi id trên form
 * thành lịch của người khác chỉ nhận lỗi "Không tìm thấy lịch hẹn".
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AccountAppointmentServlet",
		urlPatterns = "/account/appointments/*")
public class AccountAppointmentServlet extends HttpServlet {

	private static final String VIEW =
			"/WEB-INF/views/account/appointments.jsp";
	private static final String LIST = "/account/appointments";

	@EJB
	private AppointmentServiceLocal appointmentService;

	@EJB
	private MailServiceLocal mailService;

	/**
	 * Hiện danh sách lịch hẹn của tôi.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String p = req.getPathInfo();
		if (p != null && !p.isEmpty() && !"/".equals(p)) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		SessionUser me = WebUtils.currentUser(req);
		req.setAttribute("appointments",
				appointmentService.listMine(me.getId()));
		req.setAttribute("accountTab", "appointments");
		LocalDate today = LocalDate.now();
		req.setAttribute("todayIso", today.toString());
		req.setAttribute("maxDateIso", today.plusDays(
				AppointmentServiceLocal.MAX_DAYS_AHEAD).toString());
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}

	/**
	 * Hủy hoặc đổi giờ 1 lịch hẹn của tôi.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String action = req.getPathInfo();
		if (!"/cancel".equals(action) && !"/reschedule".equals(action)) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		SessionUser me = WebUtils.currentUser(req);
		Long id = WebUtils.parseLong(req.getParameter("id"));
		try {
			if ("/cancel".equals(action)) {
				String code = appointmentService.cancel(id,
						req.getParameter("reason"), me).getCode();
				WebUtils.flash(req, "success",
						I18n.t(req, "appt.flash.cancelled", code));
			} else {
				Appointment before = appointmentService.findById(id);
				String oldTime = before == null ? null
						: before.getScheduledAtText();
				appointmentService.reschedule(id, req.getParameter("date"),
						req.getParameter("time"), me);
				// Nạp lại kèm user + showroom để ghép email
				Appointment a = appointmentService.findById(id);
				WebUtils.flash(req, "success", I18n.t(req,
						"appt.flash.rescheduled", a.getCode(),
						a.getScheduledAtText()));
				AppointmentMail.send(req, mailService, a,
						AppointmentMail.RESCHEDULED, oldTime);
			}
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger", firstError(req, e));
		}
		resp.sendRedirect(req.getContextPath() + LIST);
	}

	/**
	 * Chữ lỗi để hiện trong thông báo: lỗi theo ô (VD thiếu lý do)
	 * nếu có, không thì lỗi chung.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param e lỗi nghiệp vụ
	 * @return chữ đã dịch
	 */
	static String firstError(HttpServletRequest req, BusinessException e) {
		Map<String, String> errors = I18n.fieldErrors(req, e);
		return errors.isEmpty() ? I18n.message(req, e)
				: errors.values().iterator().next();
	}
}
