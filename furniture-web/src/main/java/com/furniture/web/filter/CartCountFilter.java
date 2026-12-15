//---------------------------- MAIN ----------------------------//
//  Filename		:	CartCountFilter.java
//  Purpose			:	Nap so mon trong gio vao session 1 lan sau khi dang
//						nhap, cho nut Gio hang tren dau trang (F6)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Si Minh Nhat
//  Edit date		:	15/12/2026
//  Content			:	Nap them tap ma san pham yeu thich (wishIds) va
//						ghi duong dan trang hien tai (here) cho nut tim
//  ChangedSign		:	@nhat

package com.furniture.web.filter;

import com.furniture.dto.SessionUser;
import com.furniture.service.CartServiceLocal;
import com.furniture.service.WishlistServiceLocal;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;


/**
 * Session chưa có "cartCount" mà đã đăng nhập thì đếm số món trong giỏ
 * 1 lần. Sau đó CartServlet / CheckoutServlet tự cập nhật. Bỏ qua ảnh,
 * CSS, JS.
 * @nhat 15/12: làm tương tự với "wishIds" (mã sản phẩm yêu thích,
 * AccountWishlistServlet tự cập nhật); ghi "here" (đường dẫn trang đang
 * xem, kèm query) vào request để nút tim quay lại đúng trang.
 * @author Nguyen Si Minh Nhat
 */
@WebFilter(filterName = "CartCountFilter", urlPatterns = "/*")
public class CartCountFilter implements Filter {

	public static final String ATTR = "cartCount";
	public static final String WISH_ATTR = "wishIds";
	public static final String HERE_ATTR = "here";

	@EJB
	private CartServiceLocal cartService;

	@EJB
	private WishlistServiceLocal wishlistService;

	/**
	 * Đếm giỏ nếu cần rồi chạy tiếp.
	 * @author Nguyen Si Minh Nhat
	 * @param request request hiện tại
	 * @param response response
	 * @param chain chuỗi filter tiếp theo
	 */
	@Override
	public void doFilter(ServletRequest request, ServletResponse response,
			FilterChain chain) throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		HttpSession session = req.getSession(false);
		SessionUser me = WebUtils.currentUser(req);
		String path = req.getServletPath();

		boolean page = !path.startsWith("/assets/")
				&& !path.startsWith("/uploads/");

		if (me != null && session != null && page) {
			if (session.getAttribute(ATTR) == null) {
				session.setAttribute(ATTR, cartService.count(me.getId()));
			}
			if (session.getAttribute(WISH_ATTR) == null) {
				session.setAttribute(WISH_ATTR,
						wishlistService.productIds(me.getId()));
			}
		}
		if (page) {
			String uri = req.getRequestURI().substring(
					req.getContextPath().length());
			String q = req.getQueryString();
			req.setAttribute(HERE_ATTR, q == null ? uri : uri + "?" + q);
		}
		chain.doFilter(request, response);
	}
}
