//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminStockReceiptServlet.java
//  Purpose			:	Lap, sua, duyet, huy va in phieu nhap kho (F4)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.ReceiptForm;
import com.furniture.dto.SessionUser;
import com.furniture.entity.StockReceipt;
import com.furniture.exception.BusinessException;
import com.furniture.service.ProductServiceLocal;
import com.furniture.service.StockReceiptServiceLocal;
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
 * Phiếu nhập kho. STAFF lập / sửa / hủy phiếu nháp của mình; ADMIN
 * duyệt phiếu (UC25) và hủy mọi phiếu nháp. Ai vào được khu quản trị
 * cũng xem và in được phiếu.
 *
 *  GET  /admin/stock-receipts               danh sách
 *  GET  /admin/stock-receipts/new           form lập phiếu
 *  GET  /admin/stock-receipts/edit?id=      form sửa phiếu nháp
 *  GET  /admin/stock-receipts/view?id=      chi tiết phiếu
 *  GET  /admin/stock-receipts/print?id=     bản in phiếu nhập
 *  POST /admin/stock-receipts/create|update lưu phiếu nháp
 *  POST /admin/stock-receipts/confirm       duyệt, cộng tồn kho (ADMIN)
 *  POST /admin/stock-receipts/cancel        hủy phiếu nháp
 * @author Nguyen Van Dang
 */
@WebServlet(name = "AdminStockReceiptServlet",
		urlPatterns = "/admin/stock-receipts/*")
public class AdminStockReceiptServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final String DIR = "/WEB-INF/views/admin/receipts/";
	private static final String LIST = "/admin/stock-receipts";
	private static final String VIEW = LIST + "/view?id=";
	private static final int PAGE_SIZE = 10;

	@EJB
	private StockReceiptServiceLocal receiptService;

	@EJB
	private SupplierServiceLocal supplierService;

	@EJB
	private ProductServiceLocal productService;

	/**
	 * Điều hướng GET.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String act = action(req);
		StockReceipt r;

		req.setAttribute("activeMenu", "receipts");
		if ("/".equals(act)) {
			list(req, resp);
			return;
		}
		if ("/new".equals(act)) {
			ReceiptForm f = new ReceiptForm();
			f.setSupplierId(WebUtils.parseLong(req.getParameter(
					"supplierId")));
			showForm(req, resp, f, null);
			return;
		}
		r = receiptService.findById(WebUtils.parseLong(req.getParameter(
				"id")));
		if (r == null) {
			flashTo(req, resp, "warning", "error.receipt.notFound", LIST);
			return;
		}
		switch (act) {
			case "/view", "/print" -> {
				req.setAttribute("receipt", r);
				req.setAttribute("canEdit", canEdit(req, r));
				render(req, resp, DIR + act.substring(1) + ".jsp");
			}
			case "/edit" -> {
				if (!canEdit(req, r)) {
					flashTo(req, resp, "warning", r.isDraft()
							? "error.receipt.notOwner"
							: "error.receipt.notDraft", VIEW + r.getId());
					return;
				}
				showForm(req, resp, ReceiptForm.from(r), r);
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Điều hướng POST.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		SessionUser me = WebUtils.currentUser(req);

		req.setAttribute("activeMenu", "receipts");
		switch (action(req)) {
			case "/create", "/update" -> save(req, resp, id, me);
			case "/confirm" -> {
				if (!denyUnlessAdmin(req, resp)) {
					runAction(req, resp, VIEW + id, () -> I18n.t(req,
							"receipt.flash.confirmed",
							receiptService.confirm(id).getCode()));
				}
			}
			case "/cancel" -> runAction(req, resp, VIEW + id, () -> I18n.t(
					req, "receipt.flash.cancelled", receiptService.cancel(id,
							me.getId(), me.isAdmin()).getCode()));
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Danh sách có tìm kiếm, lọc, phân trang.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void list(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String q = req.getParameter("q");
		String status = req.getParameter("status");
		Long supplierId = WebUtils.parseLong(req.getParameter("supplierId"));

		req.setAttribute("result", receiptService.search(q, status,
				supplierId, page(req), PAGE_SIZE));
		req.setAttribute("counts", receiptService.countByStatus());
		req.setAttribute("suppliers", supplierService.listActive());
		req.setAttribute("q", q);
		req.setAttribute("statusFilter", status);
		req.setAttribute("supplierFilter", supplierId);
		render(req, resp, DIR + "list.jsp");
	}

	/**
	 * Lập (id null) hoặc sửa phiếu nháp; lỗi thì hiện lại form.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param id mã phiếu đang sửa
	 * @param me người đang đăng nhập
	 */
	private void save(HttpServletRequest req, HttpServletResponse resp,
			Long id, SessionUser me) throws ServletException, IOException {
		ReceiptForm form = readForm(req);
		boolean isNew = "/create".equals(action(req));
		StockReceipt r;

		try {
			r = isNew ? receiptService.create(form, me.getId())
					: receiptService.update(id, form, me.getId(),
							me.isAdmin());
			flashTo(req, resp, "success", isNew ? "receipt.flash.created"
					: "receipt.flash.updated", VIEW + r.getId(), r.getCode());
		} catch (BusinessException e) {
			r = isNew ? null : receiptService.findById(id);
			if (!e.hasFieldErrors() && !isNew) {
				WebUtils.flash(req, "danger", I18n.message(req, e));
				redirect(req, resp, r == null ? LIST : VIEW + id);
				return;
			}
			I18n.showErrors(req, e);
			showForm(req, resp, form, r);
		}
	}

	/**
	 * Hiện form lập / sửa phiếu.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 * @param form dữ liệu điền sẵn
	 * @param editing phiếu đang sửa, null khi lập mới
	 */
	private void showForm(HttpServletRequest req, HttpServletResponse resp,
			ReceiptForm form, StockReceipt editing)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("editing", editing);
		req.setAttribute("suppliers", supplierService.listActive());
		req.setAttribute("variants", productService.listActiveVariants());
		render(req, resp, DIR + "form.jsp");
	}

	/**
	 * Đọc form phiếu: các dòng gửi lên dạng mảng cùng thứ tự
	 * variantId[], qty[], unitCost[].
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @return dữ liệu form
	 */
	private static ReceiptForm readForm(HttpServletRequest req) {
		ReceiptForm f = new ReceiptForm();
		String[] variants = req.getParameterValues("variantId");
		String[] qtys = req.getParameterValues("qty");
		String[] costs = req.getParameterValues("unitCost");
		int n = variants == null ? 0 : variants.length;

		f.setSupplierId(WebUtils.parseLong(req.getParameter("supplierId")));
		f.setNote(req.getParameter("note"));
		for (int i = 0; i < n; i++) {
			f.getLines().add(new ReceiptForm.Line(
					WebUtils.parseLong(variants[i]),
					qtys != null && i < qtys.length ? qtys[i] : null,
					costs != null && i < costs.length ? costs[i] : null));
		}
		return f;
	}

	/**
	 * Phiếu còn nháp và người xem là người lập hoặc ADMIN.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param r phiếu nhập
	 * @return true nếu được sửa / hủy
	 */
	private static boolean canEdit(HttpServletRequest req, StockReceipt r) {
		SessionUser me = WebUtils.currentUser(req);

		return r.isDraft() && me != null && (me.isAdmin()
				|| r.getCreatedBy().getId().equals(me.getId()));
	}
}
