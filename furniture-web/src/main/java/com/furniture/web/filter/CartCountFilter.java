//---------------------------- MAIN ----------------------------//
//  Filename		:	CartCountFilter.java
//  Purpose			:	Nap so mon trong gio vao session 1 lan sau khi dang
//						nhap, cho nut Gio hang tren dau trang (F6)
//  Create date		:	08/12/2026
//  Author			:	Nguyen Si Minh Nhat
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.filter;

import com.furniture.dto.SessionUser;
import com.furniture.service.CartServiceLocal;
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
 * @author Nguyen Si Minh Nhat
 */
@WebFilter(filterName = "CartCountFilter", urlPatterns = "/*")
public class CartCountFilter implements Filter {

	public static final String ATTR = "cartCount";

	@EJB
	private CartServiceLocal cartService;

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

		if (me != null && session != null && session.getAttribute(ATTR) == null
				&& !path.startsWith("/assets/")
				&& !path.startsWith("/uploads/")) {
			session.setAttribute(ATTR, cartService.count(me.getId()));
		}
		chain.doFilter(request, response);
	}
}
