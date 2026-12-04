//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminSupplierServlet.java
//  Purpose			:	Quan ly nha cung cap trong khu quan tri (F3)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.SupplierForm;
import com.furniture.entity.Supplier;
import com.furniture.exception.BusinessException;
import com.furniture.service.SupplierServiceLocal;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Quản lý nhà cung cấp. STAFF: xem, thêm, sửa; ẩn / xóa chỉ ADMIN.
 *
 *  GET  /admin/suppliers              danh sách (tìm, lọc, phân trang)
 *  GET  /admin/suppliers/new          form thêm
 *  GET  /admin/suppliers/edit?id=     form sửa
 *  POST /admin/suppliers/create       lưu mới
 *  POST /admin/suppliers/update       lưu sửa
 *  POST /admin/suppliers/toggle       ẩn / hiện (ADMIN)
 *  POST /admin/suppliers/delete       xóa, có phiếu nhập thì ẩn (ADMIN)
 * @author Nguyen Van Dang
 */
@WebServlet(name = "AdminSupplierServlet",
		urlPatterns = "/admin/suppliers/*")
public class AdminSupplierServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String LIST_VIEW =
			"/WEB-INF/views/admin/suppliers/list.jsp";
	private static final String FORM_VIEW =
			"/WEB-INF/views/admin/suppliers/form.jsp";
	private static final String LIST = "/admin/suppliers";
	private static final int PAGE_SIZE = 10;

	@EJB
	private SupplierServiceLocal supplierService;

	/**
	 * Điều hướng GET: danh sách, form thêm, form sửa.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String q = req.getParameter("q");
		String status = req.getParameter("status");

		req.setAttribute("activeMenu", "suppliers");
		switch (action(req)) {
			case "/" -> {
				req.setAttribute("result", supplierService.search(q, status,
						page(req), PAGE_SIZE));
				req.setAttribute("q", q);
				req.setAttribute("statusFilter", status);
				render(req, resp, LIST_VIEW);
			}
			case "/new" -> showForm(req, resp, new SupplierForm(), null);
			case "/edit" -> {
				Supplier s = supplierService.findById(
						WebUtils.parseLong(req.getParameter("id")));
				if (s == null) {
					flashTo(req, resp, "warning", "error.supplier.notFound",
							LIST);
					return;
				}
				showForm(req, resp, SupplierForm.from(s), s);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST: thêm, sửa, ẩn/hiện, xóa.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));

		req.setAttribute("activeMenu", "suppliers");
		switch (action(req)) {
			case "/create", "/update" -> save(req, resp,
					"/create".equals(action(req)) ? null : id);
			case "/toggle" -> {
				if (!denyUnlessAdmin(req, resp)) {
					runAction(req, resp, LIST, () -> {
						Supplier s = supplierService.toggleStatus(id);
						return I18n.t(req, "ACTIVE".equals(s.getStatus())
								? "supplier.flash.shown"
								: "supplier.flash.hidden", s.getName());
					});
				}
			}
			case "/delete" -> {
				if (!denyUnlessAdmin(req, resp)) {
					runAction(req, resp, LIST, () -> I18n.t(req,
							supplierService.delete(id)
									? "supplier.flash.deleted"
									: "supplier.flash.hiddenInstead"));
				}
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Lưu nhà cung cấp; lỗi thì hiện lại form.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param id mã nhà cung cấp (null khi thêm)
	 */
	private void save(HttpServletRequest req, HttpServletResponse resp,
			Long id) throws ServletException, IOException {
		SupplierForm form = new SupplierForm();
		Supplier editing = id == null ? null : supplierService.findById(id);

		form.setName(req.getParameter("name"));
		form.setContactName(req.getParameter("contactName"));
		form.setPhone(req.getParameter("phone"));
		form.setEmail(req.getParameter("email"));
		form.setAddress(req.getParameter("address"));
		form.setStatus(req.getParameter("status"));
		if (id != null && editing == null) {
			flashTo(req, resp, "warning", "error.supplier.notFound", LIST);
			return;
		}
		// STAFF không được ẩn nhà cung cấp qua ô trạng thái của form.
		if (!isAdmin(req)) {
			form.setStatus(editing == null ? "ACTIVE" : editing.getStatus());
		}
		try {
			Supplier s = supplierService.save(id, form);
			flashTo(req, resp, "success", id == null
					? "supplier.flash.created" : "supplier.flash.updated",
					LIST, s.getName());
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			showForm(req, resp, form, editing);
		}
	}

	/**
	 * Hiện form thêm / sửa.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 * @param editing nhà cung cấp đang sửa, null khi thêm
	 */
	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			SupplierForm form, Supplier editing)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);
		if (editing != null) {
			req.setAttribute("receiptCount",
					supplierService.countReceipts(editing.getId()));
		}
		render(req, resp, FORM_VIEW);
	}
}
