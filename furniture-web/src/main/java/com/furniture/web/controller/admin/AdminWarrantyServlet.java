//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminWarrantyServlet.java
//  Purpose			:	Xu ly yeu cau bao hanh / lap dat trong khu quan tri
//						(F12, STAFF va ADMIN)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.entity.WarrantyClaim;
import com.furniture.exception.BusinessException;
import com.furniture.service.MailServiceLocal;
import com.furniture.service.UserServiceLocal;
import com.furniture.service.WarrantyServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WarrantyMail;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;


/**
 * Xử lý yêu cầu bảo hành (STAFF và ADMIN, AuthFilter chặn khách).
 *
 *  GET  /admin/warranty             danh sách + lọc + phân trang
 *  GET  /admin/warranty/view?id=    chi tiết + nút xử lý
 *  POST /admin/warranty/assign      phân công / đổi lịch
 *  POST /admin/warranty/start       bắt đầu xử lý
 *  POST /admin/warranty/complete    hoàn tất
 *  POST /admin/warranty/reject      từ chối kèm lý do
 * POST xong luôn về trang chi tiết (PRG). Phân công, hoàn tất, từ chối
 * thì gửi email báo khách (xem WarrantyMail).
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "AdminWarrantyServlet",
		urlPatterns = {"/admin/warranty", "/admin/warranty/*"})
public class AdminWarrantyServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final int PAGE_SIZE = 15;
	private static final String VIEW = "/WEB-INF/views/admin/warranty/";
	private static final String LIST = "/admin/warranty";

	@EJB
	private WarrantyServiceLocal warrantyService;

	@EJB
	private UserServiceLocal userService;

	@EJB
	private MailServiceLocal mailService;

	/**
	 * Danh sách hoặc trang chi tiết.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "warranty");
		switch (action(req)) {
			case "/" -> {
				String status = req.getParameter("status");
				req.setAttribute("q", req.getParameter("q"));
				req.setAttribute("status", status);
				req.setAttribute("type", req.getParameter("type"));
				req.setAttribute("techId", WebUtils.parseLong(
						req.getParameter("techId")));
				req.setAttribute("result", warrantyService.search(
						req.getParameter("q"), status,
						req.getParameter("type"), WebUtils.parseLong(
						req.getParameter("techId")), page(req), PAGE_SIZE));
				req.setAttribute("counts", warrantyService.countByStatus());
				req.setAttribute("statuses", WarrantyClaim.STATUSES);
				req.setAttribute("staffList", userService.listStaff());
				render(req, resp, VIEW + "list.jsp");
			}
			case "/view" -> {
				WarrantyClaim c = warrantyService.findById(WebUtils.parseLong(
						req.getParameter("id")));
				if (c == null) {
					flashTo(req, resp, "warning", "error.warranty.notFound",
							LIST);
					return;
				}
				LocalDate today = LocalDate.now();
				req.setAttribute("claim", c);
				req.setAttribute("staffList", userService.listStaff());
				req.setAttribute("todayIso", today.toString());
				req.setAttribute("maxDateIso", today.plusDays(
						WarrantyServiceLocal.MAX_DAYS_AHEAD).toString());
				render(req, resp, VIEW + "view.jsp");
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Các nút xử lý trên trang chi tiết.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		String action = action(req);
		try {
			switch (action) {
				case "/assign" -> {
					WarrantyClaim before = warrantyService.findById(id);
					boolean again = before != null && WarrantyClaim.ASSIGNED
							.equals(before.getStatus());
					WarrantyClaim c = warrantyService.assign(id,
							WebUtils.parseLong(req.getParameter(
							"technicianId")), req.getParameter("date"),
							req.getParameter("time"), req.getParameter("fee"));
					done(req, c, "assigned", again ? WarrantyMail.RESCHEDULED
							: WarrantyMail.ASSIGNED);
				}
				case "/start" -> done(req, warrantyService.start(id),
						"started", null);
				case "/complete" -> done(req, warrantyService.complete(id,
						req.getParameter("resultNote"),
						req.getParameter("fee")), "completed",
						WarrantyMail.DONE);
				case "/reject" -> done(req, warrantyService.reject(id,
						req.getParameter("resultNote")), "rejected",
						WarrantyMail.REJECTED);
				default -> {
					resp.sendError(HttpServletResponse.SC_NOT_FOUND);
					return;
				}
			}
		} catch (BusinessException e) {
			WebUtils.flash(req, "danger", e.hasFieldErrors()
					? I18n.t(req, e.getFieldErrors().values().iterator()
							.next())
					: I18n.message(req, e));
		}
		redirect(req, resp, id == null ? LIST : LIST + "/view?id=" + id);
	}

	private void done(HttpServletRequest req, WarrantyClaim c, String flash,
			String mailKind) {
		WebUtils.flash(req, "success",
				I18n.t(req, "warranty.flash." + flash, c.getCode()));
		if (mailKind != null) {
			WarrantyMail.send(req, mailService, c, mailKind);
		}
	}
}
