//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminRentalServlet.java
//  Purpose			:	Quan ly cho thue noi that: hop dong thue va gia
//						thue tung bien the
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.RentalForm;
import com.furniture.dto.RentalVariantForm;
import com.furniture.entity.Rental;
import com.furniture.entity.RentalVariant;
import com.furniture.exception.BusinessException;
import com.furniture.service.RentalServiceLocal;
import com.furniture.util.VnAdmin;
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
 * Cho thuê nội thất. STAFF lập và xử lý hợp đồng; giá thuê từng biến
 * thể chỉ ADMIN sửa.
 *
 *  GET  /admin/rentals                  danh sách hợp đồng
 *  GET  /admin/rentals/view?id=         chi tiết hợp đồng
 *  GET  /admin/rentals/new              form lập hợp đồng
 *  POST /admin/rentals/create           lưu hợp đồng PENDING
 *  POST /admin/rentals/confirm | deliver | start-return | return | cancel
 *  GET  /admin/rentals/items            sản phẩm cho thuê
 *  GET  /admin/rentals/items/new | items/edit?id=        (ADMIN)
 *  POST /admin/rentals/items/create | update | toggle    (ADMIN)
 * @author Nguyen Si Minh Nhat
 */
@WebServlet(name = "AdminRentalServlet", urlPatterns = "/admin/rentals/*")
public class AdminRentalServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String VIEWS = "/WEB-INF/views/admin/rentals/";
	private static final String LIST = "/admin/rentals";
	private static final String ITEMS = "/admin/rentals/items";
	private static final int PAGE_SIZE = 15;

	@EJB
	private RentalServiceLocal rentalService;

	/**
	 * Điều hướng GET.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String q = req.getParameter("q");
		Long id = WebUtils.parseLong(req.getParameter("id"));

		req.setAttribute("activeMenu", "rentals");
		req.setAttribute("q", q);
		switch (action(req)) {
			case "/" -> {
				String status = req.getParameter("status");
				req.setAttribute("result", rentalService.search(q, status,
						page(req), PAGE_SIZE));
				req.setAttribute("counts", rentalService.countByStatus());
				req.setAttribute("statusFilter", status);
				render(req, resp, VIEWS + "list.jsp");
			}
			case "/view" -> {
				Rental r = rentalService.findDetail(id);
				if (r == null) {
					flashTo(req, resp, "warning", "error.rental.notFound",
							LIST);
					return;
				}
				req.setAttribute("rental", r);
				render(req, resp, VIEWS + "view.jsp");
			}
			case "/new" -> showForm(req, resp, new RentalForm());
			case "/items" -> {
				req.setAttribute("result", rentalService.searchVariants(q,
						page(req), PAGE_SIZE));
				render(req, resp, VIEWS + "items.jsp");
			}
			case "/items/new" -> {
				if (!denyUnlessAdmin(req, resp)) {
					showItemForm(req, resp, new RentalVariantForm(), null);
				}
			}
			case "/items/edit" -> {
				RentalVariant rv = rentalService.findVariant(id);
				if (denyUnlessAdmin(req, resp)) {
					return;
				}
				if (rv == null) {
					flashTo(req, resp, "warning",
							"error.rental.variantNotFound", ITEMS);
					return;
				}
				showItemForm(req, resp, RentalVariantForm.from(rv), rv);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		String back = LIST + "/view?id=" + id;
		String path = action(req);

		req.setAttribute("activeMenu", "rentals");
		if (path.startsWith("/items/") && denyUnlessAdmin(req, resp)) {
			return;
		}
		switch (path) {
			case "/create" -> create(req, resp);
			case "/confirm" -> runAction(req, resp, back, () -> done(req,
					rentalService.confirm(id)));
			case "/deliver" -> runAction(req, resp, back, () -> done(req,
					rentalService.deliver(id)));
			case "/start-return" -> runAction(req, resp, back, () -> done(req,
					rentalService.startReturn(id)));
			case "/return" -> runAction(req, resp, back, () -> done(req,
					rentalService.completeReturn(id,
							req.getParameter("damageFee"))));
			case "/cancel" -> runAction(req, resp, back, () -> done(req,
					rentalService.cancel(id, req.getParameter("reason"))));
			case "/items/create" -> saveItem(req, resp, null);
			case "/items/update" -> saveItem(req, resp, id);
			case "/items/toggle" -> runAction(req, resp, ITEMS, () -> {
				RentalVariant rv = rentalService.toggleVariant(id);
				return I18n.t(req, rv.isActive() ? "rental.flash.itemOn"
						: "rental.flash.itemOff", rv.getVariant().getSku());
			});
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Lập hợp đồng; lỗi thì hiện lại form.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void create(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		RentalForm form = new RentalForm();
		String[] skus = req.getParameterValues("sku");
		String[] qtys = req.getParameterValues("qty");
		List<RentalForm.Line> lines = new ArrayList<>();

		form.setCustomer(req.getParameter("customer"));
		form.setReceiverName(req.getParameter("receiverName"));
		form.setReceiverPhone(req.getParameter("receiverPhone"));
		form.setProvince(req.getParameter("province"));
		form.setAddress(req.getParameter("address"));
		form.setStartDate(req.getParameter("startDate"));
		form.setMonths(req.getParameter("months"));
		form.setNote(req.getParameter("note"));
		for (int i = 0; i < RentalForm.LINES; i++) {
			lines.add(new RentalForm.Line(
					skus != null && i < skus.length ? skus[i] : null,
					qtys != null && i < qtys.length ? qtys[i] : null));
		}
		form.setLines(lines);
		try {
			Rental r = rentalService.create(form);
			flashTo(req, resp, "success", "rental.flash.created",
					LIST + "/view?id=" + r.getId(), r.getCode());
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			showForm(req, resp, form);
		}
	}

	/**
	 * Lưu giá thuê 1 biến thể; lỗi thì hiện lại form.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 * @param id mã rental_variants (null khi thêm)
	 */
	private void saveItem(HttpServletRequest req, HttpServletResponse resp,
			Long id) throws ServletException, IOException {
		RentalVariantForm form = new RentalVariantForm();
		RentalVariant editing = id == null ? null
				: rentalService.findVariant(id);

		if (id != null && editing == null) {
			flashTo(req, resp, "warning", "error.rental.variantNotFound",
					ITEMS);
			return;
		}
		form.setSku(req.getParameter("sku"));
		form.setMonthlyPrice(req.getParameter("monthlyPrice"));
		form.setDeposit(req.getParameter("deposit"));
		form.setMinMonths(req.getParameter("minMonths"));
		form.setTotalQty(req.getParameter("totalQty"));
		form.setActive(req.getParameter("active") != null);
		try {
			RentalVariant rv = rentalService.saveVariant(id, form);
			flashTo(req, resp, "success", "rental.flash.itemSaved", ITEMS,
					rv.getVariant().getSku());
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			showItemForm(req, resp, form, editing);
		}
	}

	/**
	 * Hiện form lập hợp đồng.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 */
	private static void showForm(HttpServletRequest req,
			HttpServletResponse resp, RentalForm form)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("provinces", VnAdmin.provinces());
		render(req, resp, VIEWS + "form.jsp");
	}

	/**
	 * Hiện form giá thuê 1 biến thể.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 * @param editing cấu hình đang sửa, null khi thêm
	 */
	private static void showItemForm(HttpServletRequest req,
			HttpServletResponse resp, RentalVariantForm form,
			RentalVariant editing) throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);
		render(req, resp, VIEWS + "item-form.jsp");
	}

	/**
	 * Câu báo sau khi đổi trạng thái hợp đồng.
	 * @author Nguyen Si Minh Nhat
	 * @param req request hiện tại
	 * @param r hợp đồng sau khi đổi
	 * @return câu thông báo đã dịch
	 */
	private static String done(HttpServletRequest req, Rental r) {
		return I18n.t(req, "order.flash.moved", r.getCode(),
				I18n.t(req, "rental.status." + r.getStatus()));
	}
}
