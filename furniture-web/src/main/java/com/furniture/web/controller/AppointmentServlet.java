//---------------------------- MAIN ----------------------------//
//  Filename		:	AppointmentServlet.java
//  Purpose			:	Dat lich hen xem showroom / khao sat tai nha
//						(F11, UC11), khach vang lai cung dat duoc
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.AppointmentForm;
import com.furniture.dto.SessionUser;
import com.furniture.entity.Appointment;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.service.AddressServiceLocal;
import com.furniture.service.AppointmentServiceLocal;
import com.furniture.service.MailServiceLocal;
import com.furniture.service.ShowroomServiceLocal;
import com.furniture.service.UserServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.MailHtml;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


/**
 * GET/POST /appointments/new: đặt lịch hẹn (UC11).
 *
 *  - Không cần đăng nhập. Đã đăng nhập thì điền sẵn họ tên, số điện
 *    thoại và gắn lịch vào tài khoản (mã người dùng lấy từ SESSION).
 *  - ?showroomId=..: chọn sẵn showroom (nút "Đặt lịch" ở /showrooms).
 *  - ?type=HOME_VISIT: chọn sẵn khảo sát tại nhà.
 *  - Đặt xong: gửi email xác nhận (nếu có email), redirect (PRG):
 *    khách đã đăng nhập về /account/appointments, khách vãng lai về
 *    lại trang này kèm thông báo có mã lịch.
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "AppointmentServlet", urlPatterns = "/appointments/new")
public class AppointmentServlet extends HttpServlet {

	private static final String VIEW = "/WEB-INF/views/appointment/new.jsp";
	/** Giờ đầu / cuối trong ô chọn giờ, bước 30 phút. */
	private static final LocalTime FIRST_SLOT = LocalTime.of(7, 0);
	private static final LocalTime LAST_SLOT = LocalTime.of(21, 30);
	private static final int STEP_MINUTES = 30;

	@EJB
	private AppointmentServiceLocal appointmentService;

	@EJB
	private ShowroomServiceLocal showroomService;

	@EJB
	private UserServiceLocal userService;

	@EJB
	private AddressServiceLocal addressService;

	@EJB
	private MailServiceLocal mailService;

	/**
	 * Hiện form đặt lịch, điền sẵn thông tin nếu đã đăng nhập.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		AppointmentForm form = new AppointmentForm();
		form.setShowroomId(WebUtils.parseLong(req.getParameter("showroomId")));
		form.setType(Appointment.TYPE_HOME_VISIT.equals(
				req.getParameter("type")) ? Appointment.TYPE_HOME_VISIT
				: Appointment.TYPE_SHOWROOM);
		SessionUser me = WebUtils.currentUser(req);
		if (me != null) {
			User u = userService.findById(me.getId());
			if (u != null) {
				form.setContactName(u.getFullName());
				form.setPhone(u.getPhone());
			}
		}
		show(req, resp, form);
	}

	/**
	 * Lưu lịch hẹn, gửi email xác nhận rồi redirect.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		AppointmentForm form = readForm(req);
		Long userId = me == null ? null : me.getId();
		try {
			Appointment a = appointmentService.book(form, userId);
			sendConfirmation(req, a, me == null ? form.getEmail()
					: accountEmail(me));
			WebUtils.flash(req, "success",
					I18n.t(req, "appt.flash.booked", a.getCode()));
			resp.sendRedirect(req.getContextPath() + (me == null
					? "/appointments/new" : "/account/appointments"));
		} catch (BusinessException e) {
			req.setAttribute("errors", I18n.fieldErrors(req, e));
			if (!e.hasFieldErrors()) {
				req.setAttribute("error", I18n.message(req, e));
			}
			show(req, resp, form);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Nạp dữ liệu cho form rồi hiện new.jsp.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 */
	private void show(HttpServletRequest req, HttpServletResponse resp,
			AppointmentForm form) throws ServletException, IOException {
		SessionUser me = WebUtils.currentUser(req);
		LocalDate today = LocalDate.now();
		req.setAttribute("form", form);
		req.setAttribute("showrooms", showroomService.listActive());
		req.setAttribute("timeSlots", timeSlots());
		req.setAttribute("minDate", today.toString());
		req.setAttribute("maxDate", today.plusDays(
				AppointmentServiceLocal.MAX_DAYS_AHEAD).toString());
		req.setAttribute("maxPerSlot", AppointmentServiceLocal.MAX_PER_SLOT);
		if (me != null) {
			req.setAttribute("savedAddresses",
					addressService.listByUser(me.getId()));
			req.setAttribute("accountEmail", accountEmail(me));
		}
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}

	/**
	 * Đọc form từ request. Không đọc userId từ form (chống IDOR).
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @return dữ liệu form
	 */
	private static AppointmentForm readForm(HttpServletRequest req) {
		AppointmentForm f = new AppointmentForm();
		f.setType(req.getParameter("type"));
		f.setShowroomId(WebUtils.parseLong(req.getParameter("showroomId")));
		f.setVisitAddress(req.getParameter("visitAddress"));
		f.setContactName(req.getParameter("contactName"));
		f.setPhone(req.getParameter("phone"));
		f.setEmail(req.getParameter("email"));
		f.setSpaceGroup(req.getParameter("spaceGroup"));
		f.setDate(req.getParameter("date"));
		f.setTime(req.getParameter("time"));
		f.setNote(req.getParameter("note"));
		return f;
	}

	/**
	 * Các mốc giờ cho ô chọn giờ: 07:00, 07:30 ... 21:30. Trình duyệt
	 * ẩn bớt giờ ngoài giờ mở cửa của showroom đang chọn; server vẫn
	 * kiểm tra lại.
	 * @author Pham Nhut Gia Huy
	 * @return danh sách "HH:mm"
	 */
	private static List<String> timeSlots() {
		List<String> out = new ArrayList<>();
		LocalTime t = FIRST_SLOT;
		while (!t.isAfter(LAST_SLOT)) {
			out.add(t.toString());
			t = t.plusMinutes(STEP_MINUTES);
		}
		return out;
	}

	/**
	 * Email của tài khoản đang đăng nhập.
	 * @author Pham Nhut Gia Huy
	 * @param me người dùng trong session
	 * @return email, hoặc null
	 */
	private String accountEmail(SessionUser me) {
		User u = userService.findById(me.getId());
		return u == null ? null : u.getEmail();
	}

	/**
	 * Gửi email xác nhận đã nhận lịch (MailService chạy nền, gửi lỗi
	 * chỉ ghi log, không làm hỏng việc đặt lịch).
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại (để lấy ngôn ngữ)
	 * @param a lịch vừa đặt
	 * @param to địa chỉ nhận, null thì bỏ qua
	 */
	private void sendConfirmation(HttpServletRequest req, Appointment a,
			String to) {
		if (to == null || to.isBlank()) {
			return;
		}
		String place = a.isHomeVisit() ? a.getVisitAddress()
				: a.getShowroom().getName() + " - "
						+ a.getShowroom().getAddress() + ", "
						+ a.getShowroom().getProvince();
		String body = MailHtml.p(I18n.t(req, "mail.appt.greeting",
				a.getContactName()))
				+ MailHtml.p(I18n.t(req, "mail.appt.intro"))
				+ "<table style=\"border-collapse:collapse\">"
				+ MailHtml.row(I18n.t(req, "appt.code"), a.getCode())
				+ MailHtml.row(I18n.t(req, "appt.type"),
						I18n.t(req, "appt.type." + a.getType()))
				+ MailHtml.row(I18n.t(req, "appt.place"), place)
				+ MailHtml.row(I18n.t(req, "appt.when"),
						a.getScheduledAtText())
				+ MailHtml.row(I18n.t(req, "appt.contact"),
						a.getContactName() + " - " + a.getPhone())
				+ "</table>"
				+ MailHtml.p(I18n.t(req, "mail.appt.next"))
				+ MailHtml.p(I18n.t(req, "mail.signature"));
		mailService.send(to, I18n.t(req, "mail.appt.subject", a.getCode()),
				MailHtml.wrap(body));
	}
}
