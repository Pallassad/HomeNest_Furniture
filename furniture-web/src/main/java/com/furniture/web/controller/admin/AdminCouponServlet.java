//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminCouponServlet.java
//  Purpose			:	Quan ly ma giam gia trong khu quan tri (F5)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.CouponForm;
import com.furniture.entity.Coupon;
import com.furniture.exception.BusinessException;
import com.furniture.service.CouponServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Quản lý mã giảm giá. STAFF chỉ xem danh sách; thêm, sửa, bật/tắt,
 * xóa chỉ ADMIN (HomeNest_Spec.md mục 4).
 *
 *  GET  /admin/coupons              danh sách (tìm, lọc, phân trang)
 *  GET  /admin/coupons/new          form thêm (ADMIN)
 *  GET  /admin/coupons/edit?id=     form sửa (ADMIN)
 *  POST /admin/coupons/create       lưu mới (ADMIN)
 *  POST /admin/coupons/update       lưu sửa (ADMIN)
 *  POST /admin/coupons/toggle       bật / tắt (ADMIN)
 *  POST /admin/coupons/delete       xóa, đã dùng thì tắt (ADMIN)
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "AdminCouponServlet", urlPatterns = "/admin/coupons/*")
public class AdminCouponServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/coupons/list.jsp";
	private static final String FORM_VIEW =
			"/WEB-INF/views/admin/coupons/form.jsp";
	private static final String LIST = "/admin/coupons";
	private static final int PAGE_SIZE = 10;

	@EJB
	private CouponServiceLocal couponService;

	/**
	 * Điều hướng GET: danh sách, form thêm, form sửa.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String path = action(req);

		req.setAttribute("activeMenu", "coupons");
		if ("/".equals(path)) {
			String q = req.getParameter("q");
			String state = req.getParameter("state");
			req.setAttribute("result", couponService.search(q, state,
					page(req), PAGE_SIZE));
			req.setAttribute("counts", couponService.countByState());
			req.setAttribute("q", q);
			req.setAttribute("stateFilter", state);
			render(req, resp, LIST_VIEW);
			return;
		}
		if (denyUnlessAdmin(req, resp)) {
			return;
		}
		switch (path) {
			case "/new" -> showForm(req, resp, new CouponForm(), null);
			case "/edit" -> {
				Coupon c = couponService.findById(
						WebUtils.parseLong(req.getParameter("id")));
				if (c == null) {
					flashTo(req, resp, "warning", "error.coupon.notFound",
							LIST);
					return;
				}
				showForm(req, resp, CouponForm.from(c), c);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST: thêm, sửa, bật/tắt, xóa (đều chỉ ADMIN).
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));

		req.setAttribute("activeMenu", "coupons");
		if (denyUnlessAdmin(req, resp)) {
			return;
		}
		switch (action(req)) {
			case "/create" -> save(req, resp, null);
			case "/update" -> save(req, resp, id);
			case "/toggle" -> runAction(req, resp, LIST, () -> {
				Coupon c = couponService.toggleActive(id);
				return I18n.t(req, Boolean.TRUE.equals(c.getActive())
						? "coupon.flash.on" : "coupon.flash.off", c.getCode());
			});
			case "/delete" -> runAction(req, resp, LIST, () -> I18n.t(req,
					couponService.delete(id) ? "coupon.flash.deleted"
							: "coupon.flash.offInstead"));
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Lưu mã giảm giá; lỗi thì hiện lại form.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 * @param id mã số coupon (null khi thêm)
	 */
	private void save(HttpServletRequest req, HttpServletResponse resp,
			Long id) throws ServletException, IOException {
		CouponForm form = new CouponForm();
		Coupon editing = id == null ? null : couponService.findById(id);

		if (id != null && editing == null) {
			flashTo(req, resp, "warning", "error.coupon.notFound", LIST);
			return;
		}
		form.setCode(req.getParameter("code"));
		form.setDescription(req.getParameter("description"));
		form.setType(req.getParameter("type"));
		form.setValue(req.getParameter("value"));
		form.setMaxDiscount(req.getParameter("maxDiscount"));
		form.setMinOrder(req.getParameter("minOrder"));
		form.setStartAt(req.getParameter("startAt"));
		form.setEndAt(req.getParameter("endAt"));
		form.setUsageLimit(req.getParameter("usageLimit"));
		form.setActive(req.getParameter("active") != null);
		form.setOwner(req.getParameter("owner"));
		try {
			Coupon c = couponService.save(id, form);
			flashTo(req, resp, "success", id == null ? "coupon.flash.created"
					: "coupon.flash.updated", LIST, c.getCode());
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			showForm(req, resp, form, editing);
		}
	}

	/**
	 * Hiện form thêm / sửa.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 * @param editing mã đang sửa, null khi thêm
	 */
	private static void showForm(HttpServletRequest req,
			HttpServletResponse resp, CouponForm form, Coupon editing)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);
		render(req, resp, FORM_VIEW);
	}
}
