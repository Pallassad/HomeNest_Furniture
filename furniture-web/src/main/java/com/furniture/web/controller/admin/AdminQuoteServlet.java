//---------------------------- MAIN ----------------------------//
//  Filename		:	AdminQuoteServlet.java
//  Purpose			:	Quan tri bao gia doanh nghiep B2B: soan dong, gui
//						bao gia, tu choi, chuyen thanh don (F9, STAFF + ADMIN)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller.admin;

import com.furniture.dto.QuoteDelivery;
import com.furniture.dto.QuoteForm;
import com.furniture.dto.QuoteLine;
import com.furniture.entity.QuoteItem;
import com.furniture.entity.QuoteRequest;
import com.furniture.exception.BusinessException;
import com.furniture.service.MailServiceLocal;
import com.furniture.service.ProductServiceLocal;
import com.furniture.service.QuoteServiceLocal;
import com.furniture.util.VnAdmin;
import com.furniture.web.i18n.I18n;
import com.furniture.web.util.QuoteMail;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


/**
 * Quản trị báo giá doanh nghiệp (STAFF và ADMIN, AuthFilter chặn khách).
 *
 *  GET  /admin/quotes             danh sách + tab đếm + tìm
 *  GET  /admin/quotes/view?id=    chi tiết, soạn dòng, các nút theo trạng thái
 *  GET  /admin/quotes/new         tạo yêu cầu thủ công (khách gọi điện)
 *  POST /admin/quotes/create      lưu yêu cầu thủ công
 *  POST /admin/quotes/update      sửa thông tin yêu cầu (NEW)
 *  POST /admin/quotes/lines       lưu dòng báo giá (NEW)
 *  POST /admin/quotes/send        gửi báo giá (giảm sâu: chỉ ADMIN)
 *  POST /admin/quotes/reopen      báo giá lại
 *  POST /admin/quotes/decline     từ chối yêu cầu, bắt buộc lý do
 *  POST /admin/quotes/convert     chuyển báo giá ACCEPTED thành đơn
 * Quyền giảm sâu kiểm ở EJB, JSP chỉ ẩn / ghi chú.
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "AdminQuoteServlet",
		urlPatterns = {"/admin/quotes", "/admin/quotes/*"})
public class AdminQuoteServlet extends AbstractAdminServlet {

	private static final long serialVersionUID = 1L;
	private static final int PAGE_SIZE = 15;
	private static final String VIEW = "/WEB-INF/views/admin/quotes/";
	private static final String LIST = "/admin/quotes";

	@EJB
	private QuoteServiceLocal quoteService;

	@EJB
	private ProductServiceLocal productService;

	@EJB
	private MailServiceLocal mailService;

	/**
	 * Danh sách, chi tiết hoặc form tạo thủ công.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		req.setAttribute("activeMenu", "quotes");
		switch (action(req)) {
			case "/" -> {
				String status = req.getParameter("status");
				req.setAttribute("q", req.getParameter("q"));
				req.setAttribute("status", status);
				req.setAttribute("result", quoteService.search(
						req.getParameter("q"), status, page(req),
						PAGE_SIZE));
				req.setAttribute("counts", quoteService.countByStatus());
				req.setAttribute("statuses", QuoteRequest.STATUSES);
				render(req, resp, VIEW + "list.jsp");
			}
			case "/view" -> {
				Long id = WebUtils.parseLong(req.getParameter("id"));
				if (!showView(req, resp, id, null, null, null)) {
					flashTo(req, resp, "warning", "error.quote.notFound",
							LIST);
				}
			}
			case "/new" -> {
				req.setAttribute("form", new QuoteForm());
				render(req, resp, VIEW + "form.jsp");
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/**
	 * Các nút xử lý.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Long id = WebUtils.parseLong(req.getParameter("id"));
		String back = id == null ? LIST : LIST + "/view?id=" + id;
		req.setAttribute("activeMenu", "quotes");
		switch (action(req)) {
			case "/create" -> create(req, resp);
			case "/update" -> {
				QuoteForm form = readForm(req);
				try {
					quoteService.update(id, form);
					flashTo(req, resp, "success", "quotes.flash.updated",
							back);
				} catch (BusinessException e) {
					redisplay(req, resp, id, e, form, null, null);
				}
			}
			case "/lines" -> {
				List<QuoteLine> lines = readLines(req);
				try {
					quoteService.saveLines(id, lines);
					flashTo(req, resp, "success", "quotes.flash.linesSaved",
							back);
				} catch (BusinessException e) {
					redisplay(req, resp, id, e, null, null, lines);
				}
			}
			case "/send" -> runAction(req, resp, back, () -> {
				String token = quoteService.send(id,
						req.getParameter("validUntil"),
						WebUtils.currentUser(req));
				QuoteRequest q = quoteService.findDetail(id);
				QuoteMail.quoted(req, mailService, q, WebUtils.baseUrl(req)
						+ "/quotes/view?code=" + q.getCode() + "&t="
						+ token);
				return I18n.t(req, "quotes.flash.sent", q.getCode());
			});
			case "/reopen" -> runAction(req, resp, back, () -> I18n.t(req,
					"quotes.flash.reopened",
					quoteService.reopen(id).getCode()));
			case "/decline" -> runAction(req, resp, back, () -> {
				QuoteRequest q = quoteService.decline(id,
						req.getParameter("reason"));
				QuoteMail.declined(req, mailService, q);
				return I18n.t(req, "quotes.flash.declined", q.getCode());
			});
			case "/convert" -> {
				QuoteDelivery d = readDelivery(req);
				try {
					QuoteRequest q = quoteService.convert(id, d);
					QuoteMail.converted(req, mailService, q);
					flashTo(req, resp, "success", "quotes.flash.converted",
							back, q.getOrder().getCode());
				} catch (BusinessException e) {
					redisplay(req, resp, id, e, null, d, null);
				}
			}
			default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Tạo yêu cầu thủ công rồi mở trang chi tiết.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void create(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		QuoteForm form = readForm(req);
		try {
			QuoteRequest q = quoteService.submit(form, null);
			QuoteMail.received(req, mailService, q);
			flashTo(req, resp, "success", "quotes.flash.created",
					LIST + "/view?id=" + q.getId(), q.getCode());
		} catch (BusinessException e) {
			I18n.showErrors(req, e);
			req.setAttribute("form", form);
			render(req, resp, VIEW + "form.jsp");
		}
	}

	/** Hiện lại trang chi tiết kèm lỗi và dữ liệu vừa nhập. */
	private void redisplay(HttpServletRequest req, HttpServletResponse resp,
			Long id, BusinessException e, QuoteForm form,
			QuoteDelivery delivery, List<QuoteLine> lines)
			throws ServletException, IOException {
		I18n.showErrors(req, e);
		if (!showView(req, resp, id, form, delivery, lines)) {
			flashTo(req, resp, "warning", "error.quote.notFound", LIST);
		}
	}

	/**
	 * Nạp dữ liệu rồi mở view.jsp. Tham số null thì điền từ báo giá.
	 * @return false nếu không có báo giá (chưa mở trang)
	 */
	private boolean showView(HttpServletRequest req,
			HttpServletResponse resp, Long id, QuoteForm form,
			QuoteDelivery delivery, List<QuoteLine> lines)
			throws ServletException, IOException {
		QuoteRequest q = quoteService.findDetail(id);
		LocalDate today = LocalDate.now();
		List<QuoteLine> current = new ArrayList<>();

		if (q == null) {
			return false;
		}
		for (QuoteItem i : q.getItems()) {
			current.add(new QuoteLine(i.getVariant().getId(),
					String.valueOf(i.getQty()),
					i.getUnitPrice().toPlainString()));
		}
		req.setAttribute("activeMenu", "quotes");
		req.setAttribute("quote", q);
		req.setAttribute("form", form == null ? QuoteForm.from(q) : form);
		req.setAttribute("delivery", delivery == null
				? QuoteDelivery.from(q) : delivery);
		req.setAttribute("lines", lines == null ? current : lines);
		req.setAttribute("variants", productService.listActiveVariants());
		req.setAttribute("provinces", VnAdmin.provinces());
		req.setAttribute("canDeep", isAdmin(req));
		req.setAttribute("deepPercent",
				QuoteServiceLocal.DEEP_DISCOUNT_PERCENT);
		req.setAttribute("defaultValidUntil", today.plusDays(
				QuoteServiceLocal.DEFAULT_VALID_DAYS).toString());
		req.setAttribute("minDate", today.plusDays(1).toString());
		req.setAttribute("maxDate", today.plusDays(
				QuoteServiceLocal.MAX_VALID_DAYS).toString());
		render(req, resp, VIEW + "view.jsp");
		return true;
	}

	/**
	 * Đọc form thông tin yêu cầu.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @return dữ liệu form
	 */
	private static QuoteForm readForm(HttpServletRequest req) {
		QuoteForm f = new QuoteForm();

		f.setCompanyName(req.getParameter("companyName"));
		f.setContactName(req.getParameter("contactName"));
		f.setPhone(req.getParameter("phone"));
		f.setEmail(req.getParameter("email"));
		f.setSpaceGroup(req.getParameter("spaceGroup"));
		f.setArea(req.getParameter("area"));
		f.setBudget(req.getParameter("budget"));
		f.setRequirement(req.getParameter("requirement"));
		return f;
	}

	/**
	 * Đọc form địa chỉ giao hàng.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @return dữ liệu địa chỉ
	 */
	private static QuoteDelivery readDelivery(HttpServletRequest req) {
		QuoteDelivery d = new QuoteDelivery();

		d.setReceiverName(req.getParameter("receiverName"));
		d.setReceiverPhone(req.getParameter("receiverPhone"));
		d.setProvince(req.getParameter("province"));
		d.setShippingAddress(req.getParameter("shippingAddress"));
		return d;
	}

	/** Các dòng gửi lên dạng mảng cùng thứ tự: variantId, qty, unitPrice. */
	private static List<QuoteLine> readLines(HttpServletRequest req) {
		String[] variants = req.getParameterValues("variantId");
		String[] qtys = req.getParameterValues("qty");
		String[] prices = req.getParameterValues("unitPrice");
		int n = variants == null ? 0 : variants.length;
		List<QuoteLine> out = new ArrayList<>();

		for (int i = 0; i < n; i++) {
			out.add(new QuoteLine(WebUtils.parseLong(variants[i]),
					qtys != null && i < qtys.length ? qtys[i] : null,
					prices != null && i < prices.length ? prices[i] : null));
		}
		return out;
	}
}
