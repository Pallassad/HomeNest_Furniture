//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminShippingServlet.java
//  Purpose			:	Cau hinh vung giao hang va phi giao (F7, UC27)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.ZoneForm;
import com.furniture.entity.ShippingZone;
import com.furniture.exception.BusinessException;
import com.furniture.service.ShippingServiceLocal;
import com.furniture.util.VnAdmin;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Map;


/**
 * Vùng giao hàng. STAFF xem bảng phí; thêm, sửa, xóa vùng chỉ ADMIN.
 *
 *  GET  /admin/shipping              danh sách vùng + tỉnh chưa có vùng
 *  GET  /admin/shipping/new          form thêm (ADMIN)
 *  GET  /admin/shipping/edit?id=     form sửa (ADMIN)
 *  POST /admin/shipping/create       lưu mới (ADMIN)
 *  POST /admin/shipping/update       lưu sửa (ADMIN)
 *  POST /admin/shipping/delete       xóa vùng chưa dùng (ADMIN)
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "AdminShippingServlet",
		urlPatterns = "/admin/shipping/*")
public class AdminShippingServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/shipping/list.jsp";
	private static final String FORM_VIEW =
			"/WEB-INF/views/admin/shipping/form.jsp";
	private static final String LIST = "/admin/shipping";

	@EJB
	private ShippingServiceLocal shippingService;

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

		req.setAttribute("activeMenu", "shipping");
		if ("/".equals(path)) {
			Map<String, String> assigned = shippingService.provinceZones();
			req.setAttribute("zones", shippingService.listZones());
			req.setAttribute("unassigned", VnAdmin.provinces().stream()
					.filter(p -> !assigned.containsKey(p)).toList());
			render(req, resp, LIST_VIEW);
			return;
		}
		if (denyUnlessAdmin(req, resp)) {
			return;
		}
		switch (path) {
			case "/new" -> showForm(req, resp, new ZoneForm(), null);
			case "/edit" -> {
				ShippingZone z = shippingService.findZone(
						WebUtils.parseLong(req.getParameter("id")));
				if (z == null) {
					flashTo(req, resp, "warning",
							"error.shipping.zoneNotFound", LIST);
					return;
				}
				showForm(req, resp, ZoneForm.from(z), z);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST: thêm, sửa, xóa (đều chỉ ADMIN).
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));

		req.setAttribute("activeMenu", "shipping");
		if (denyUnlessAdmin(req, resp)) {
			return;
		}
		switch (action(req)) {
			case "/create" -> save(req, resp, null);
			case "/update" -> save(req, resp, id);
			case "/delete" -> runAction(req, resp, LIST, () -> I18n.t(req,
					"shipping.flash.deleted", shippingService.deleteZone(id)));
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Lưu vùng; lỗi thì hiện lại form.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 * @param id mã vùng (null khi thêm)
	 */
	private void save(HttpServletRequest req, HttpServletResponse resp,
			Long id) throws ServletException, IOException {
		ZoneForm form = new ZoneForm();
		ShippingZone editing = id == null ? null
				: shippingService.findZone(id);
		String[] picked = req.getParameterValues("province");

		if (id != null && editing == null) {
			flashTo(req, resp, "warning", "error.shipping.zoneNotFound",
					LIST);
			return;
		}
		form.setName(req.getParameter("name"));
		form.setFee(req.getParameter("fee"));
		form.setFreeShipMin(req.getParameter("freeShipMin"));
		if (picked != null) {
			form.setProvinces(new LinkedHashSet<>(Arrays.asList(picked)));
		}
		try {
			ShippingZone z = shippingService.saveZone(id, form);
			flashTo(req, resp, "success", id == null
					? "shipping.flash.created" : "shipping.flash.updated",
					LIST, z.getName());
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			showForm(req, resp, form, editing);
		}
	}

	/**
	 * Hiện form thêm / sửa kèm 34 tỉnh và vùng hiện tại của từng tỉnh.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 * @param editing vùng đang sửa, null khi thêm
	 */
	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			ZoneForm form, ShippingZone editing)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);
		req.setAttribute("allProvinces", VnAdmin.provinces());
		req.setAttribute("provinceZones", shippingService.provinceZones());
		render(req, resp, FORM_VIEW);
	}
}
