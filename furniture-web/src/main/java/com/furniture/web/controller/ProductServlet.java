//---------------------------- MAIN ----------------------------//
//  Filename		:	ProductServlet.java
//  Purpose			:	Trang san pham cua khach: danh sach co loc va
//						trang chi tiet (F2, UC04)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	08/12/2026
//  Content			:	Trang chi tiet gui kem cac mon cho thue cua san pham
//						(rentals) de khach thue theo thang
//  ChangedSign		:	@nhat
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	12/12/2026
//  Content			:	Trang chi tiet gui kem diem va danh sach danh gia
//						(starCounts, rating, reviews, reviewStars)
//  ChangedSign		:	@vy
//---------------------------- EDIT3 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	12/12/2026
//  Content			:	Gui dong don chua danh gia (pendingItem) de hien nut
//						Viet danh gia o trang chi tiet (F10)
//  ChangedSign		:	@vy
//---------------------------- EDIT4 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	14/12/2026
//  Content			:	Doi ReviewServiceLocal.toSummary thanh RatingSummary.of
//  ChangedSign		:	@vy

package com.furniture.web.controller;

import com.furniture.dto.ProductFilter;
import com.furniture.dto.RatingSummary;
import com.furniture.dto.SessionUser;
import com.furniture.entity.Product;
import com.furniture.service.CategoryServiceLocal;
import com.furniture.service.ProductServiceLocal;
import com.furniture.service.ReviewServiceLocal;
import com.furniture.service.RentalServiceLocal;
import com.furniture.util.TextUtil;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Trang sản phẩm cho khách, không cần đăng nhập. Chỉ hiện sản phẩm
 * đang bán (ProductService.browse / findPublic tự lọc).
 *
 *  GET /products          danh sách: q, categoryId, spaceId, style,
 *                         minPrice, maxPrice, sort, page
 *  GET /products/{slug}   chi tiết sản phẩm
 * @author Nguyen Van Dang
 */
@WebServlet(name = "ProductServlet", urlPatterns = {"/products",
	"/products/*"})
public class ProductServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String DIR = "/WEB-INF/views/product/";
	private static final int PAGE_SIZE = 12;
	private static final int RELATED = 4;
	private static final int REVIEW_PAGE = 5;

	@EJB
	private ProductServiceLocal productService;

	@EJB
	private CategoryServiceLocal categoryService;

	// @nhat: món cho thuê của sản phẩm (khối Thuê theo tháng)
	@EJB
	private RentalServiceLocal rentalService;

	// @vy: đánh giá của khách
	@EJB
	private ReviewServiceLocal reviewService;

	/**
	 * Danh sách hoặc chi tiết theo đường dẫn.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String path = req.getPathInfo();
		Product p;

		if (path == null || "/".equals(path)) {
			list(req, resp);
			return;
		}
		p = productService.findPublic(path.substring(1));
		if (p == null) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		req.setAttribute("product", p);
		req.setAttribute("related", productService.related(p, RELATED));
		req.setAttribute("rentals", rentalService.listRentable(p.getId()));
		// @vy: đếm theo sao đúng 1 lần, dùng cho điểm và nút lọc sao
		Integer stars = WebUtils.parseInt(req.getParameter("stars"), 0);
		long[] counts = reviewService.starCounts(p.getId());
		stars = stars >= 1 && stars <= 5 ? stars : null;
		req.setAttribute("starCounts", counts);
		req.setAttribute("rating", RatingSummary.of(counts));
		req.setAttribute("reviewStars", stars);
		SessionUser me = WebUtils.currentUser(req);
		req.setAttribute("pendingItem", reviewService.pendingItemForProduct(
				me == null ? null : me.getId(), p.getId()));
		req.setAttribute("reviews", reviewService.listForProduct(p.getId(),
				stars, WebUtils.parseInt(req.getParameter("rpage"), 1),
				REVIEW_PAGE));
		req.getRequestDispatcher(DIR + "detail.jsp").forward(req, resp);
	}

	/**
	 * Danh sách có lọc và phân trang.
	 * @author Nguyen Van Dang
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void list(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		ProductFilter f = new ProductFilter();

		f.setKeyword(TextUtil.trimToNull(req.getParameter("q")));
		f.setCategoryId(WebUtils.parseLong(req.getParameter("categoryId")));
		f.setSpaceId(WebUtils.parseLong(req.getParameter("spaceId")));
		f.setStyle(TextUtil.trimToNull(req.getParameter("style")));
		f.setMinPrice(TextUtil.trimToNull(req.getParameter("minPrice")));
		f.setMaxPrice(TextUtil.trimToNull(req.getParameter("maxPrice")));
		if (ProductFilter.SORT_NAME.equals(req.getParameter("sort"))) {
			f.setSort(ProductFilter.SORT_NAME);
		}
		req.setAttribute("filter", f);
		req.setAttribute("result", productService.browse(f,
				WebUtils.parseInt(req.getParameter("page"), 1), PAGE_SIZE));
		req.setAttribute("categories", categoryService.listRoots());
		req.setAttribute("spaces", categoryService.listSpaces());
		req.setAttribute("styles", productService.listStyles());
		req.getRequestDispatcher(DIR + "list.jsp").forward(req, resp);
	}
}
