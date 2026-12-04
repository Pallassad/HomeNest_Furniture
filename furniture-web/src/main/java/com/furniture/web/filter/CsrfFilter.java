//---------------------------- MAIN ----------------------------//
//  Filename		:	CsrfFilter.java
//  Purpose			:	Filter chong tan cong CSRF cho moi request
//						POST
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.filter;

import com.furniture.web.i18n.I18n;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;


/**
 * Chống CSRF: mỗi phiên có 1 token ngẫu nhiên, mọi form POST phải gửi kèm
 * <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">.
 * Thứ tự filter khai báo trong web.xml.
 * @author Nhom 6
 */
public class CsrfFilter implements Filter {

	public static final String TOKEN_ATTR = "csrfToken";
	public static final String PARAM = "_csrf";
	private static final SecureRandom RANDOM = new SecureRandom();

	/**
	 * Tạo token CSRF cho phiên; với POST thì so token gửi lên, sai thì
	 * trả 403.
	 * @author Nhom 6
	 * @param request request hiện tại
	 * @param response response
	 * @param chain chuỗi filter tiếp theo
	 */
	@Override
	public void doFilter(ServletRequest request, ServletResponse response,
			FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse resp = (HttpServletResponse) response;

		HttpSession session = req.getSession();
		String token = (String) session.getAttribute(TOKEN_ATTR);
		if (token == null) {
			token = newToken();
			session.setAttribute(TOKEN_ATTR, token);
		}

		if ("POST".equalsIgnoreCase(req.getMethod())) {
			String sent = req.getParameter(PARAM);
			if (sent == null || !MessageDigest.isEqual(
					sent.getBytes(StandardCharsets.UTF_8),
							token.getBytes(StandardCharsets.UTF_8))) {
				req.setAttribute("errorMessage", I18n.t(req, "error.403.csrf"));
				resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
				req.getRequestDispatcher("/WEB-INF/views/error/403.jsp")
						.forward(req, resp);
				return;
			}
		}
		chain.doFilter(request, response);
	}

	/**
	 * Tạo token mới (gọi lại sau khi đăng nhập vì session id đã đổi).
	 * @author Nhom 6
	 * @return token ngẫu nhiên mới
	 */
	public static String newToken() {
		byte[] bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}
}
