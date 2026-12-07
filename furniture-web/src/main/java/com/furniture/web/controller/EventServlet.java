//---------------------------- MAIN ----------------------------//
//  Filename		:	EventServlet.java
//  Purpose			:	Trang vong quay may man cho khach da dang nhap
//  Create date		:	07/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.entity.EventSpin;
import com.furniture.exception.BusinessException;
import com.furniture.service.EventServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.json.Json;
import jakarta.json.JsonObjectBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Vòng quay may mắn. AuthFilter đã bắt đăng nhập; mã khách LUÔN lấy
 * từ session.
 *
 *  GET  /events        sự kiện đang chạy + phần thưởng của tôi
 *  POST /events/spin   quay (eventId), trả JSON:
 *                      {ok, prizeId, label, code, description, end}
 *                      hoặc {ok: false, message}
 * @author Nguyen Van Dang
 */
@WebServlet(name = "EventServlet", urlPatterns = {"/events", "/events/*"})
public class EventServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String VIEW = "/WEB-INF/views/event/wheel.jsp";

	@EJB
	private EventServiceLocal eventService;

	/**
	 * Hiện các vòng quay đang chạy và lượt quay của tôi.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		List<EventSpin> spins;
		Map<Long, EventSpin> spunByEvent = new HashMap<>();

		if (!"/".equals(WebUtils.action(req))) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		spins = eventService.listMySpins(WebUtils.currentUser(req).getId());
		for (EventSpin s : spins) {
			spunByEvent.put(s.getEvent().getId(), s);
		}
		req.setAttribute("events", eventService.listLive());
		req.setAttribute("spins", spins);
		req.setAttribute("spunByEvent", spunByEvent);
		req.setAttribute("unlimited", EventServiceLocal.UNLIMITED_SPINS);
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}

	/**
	 * Quay 1 lần, trả kết quả dạng JSON cho lucky-wheel.js.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		JsonObjectBuilder out = Json.createObjectBuilder();

		if (!"/spin".equals(WebUtils.action(req))) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		try {
			EventSpin s = eventService.spin(
					WebUtils.parseLong(req.getParameter("eventId")),
					WebUtils.currentUser(req).getId());
			out.add("ok", true)
					.add("prizeId", s.getPrizeId())
					.add("label", s.getPrizeLabel());
			if (s.getCoupon() == null) {
				out.addNull("code");
			} else {
				out.add("code", s.getCoupon().getCode())
						.add("description", s.getCoupon().getDescription()
								== null ? "" : s.getCoupon().getDescription())
						.add("end", s.getCouponEndText());
			}
		} catch (BusinessException e) {
			out.add("ok", false).add("message", I18n.message(req, e));
		}
		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");
		resp.setHeader("X-Content-Type-Options", "nosniff");
		resp.getWriter().write(out.build().toString());
	}
}
