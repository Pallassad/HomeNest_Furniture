//---------------------------- MAIN ----------------------------//
//  Filename		:	ShopNavFilter.java
//  Purpose			:	Nap danh sach khong gian cho menu Khong gian
//						tren dau trang khach (F2)
//  Create date		:	10/12/2026
//  Author			:	Nguyen Van Dang
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.filter;

import com.furniture.entity.Space;
import com.furniture.service.CategoryServiceLocal;

import jakarta.ejb.EJB;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * Đặt "navSpaces" (nhóm không gian -> danh sách không gian có sản phẩm
 * khách thấy được) vào request cho header trang khách. Kết quả giữ
 * trong bộ nhớ 60 giây để mỗi trang không phải truy vấn lại. Chỉ chạy
 * với GET, bỏ qua khu quản trị, ảnh, CSS, JS.
 * @author Nguyen Van Dang
 */
@WebFilter(filterName = "ShopNavFilter", urlPatterns = "/*")
public class ShopNavFilter implements Filter {

	public static final String ATTR = "navSpaces";
	private static final long TTL_MS = 60_000L;

	@EJB
	private CategoryServiceLocal categoryService;

	private volatile Map<String, List<Space>> cache;
	private volatile long loadedAt;

	/**
	 * Gắn menu không gian vào request rồi chạy tiếp.
	 * @author Nguyen Van Dang
	 * @param request request hiện tại
	 * @param response response
	 * @param chain chuỗi filter tiếp theo
	 */
	@Override
	public void doFilter(ServletRequest request, ServletResponse response,
			FilterChain chain) throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		String path = req.getServletPath();

		if ("GET".equals(req.getMethod()) && !path.startsWith("/admin")
				&& !path.startsWith("/assets/")
				&& !path.startsWith("/uploads/")) {
			request.setAttribute(ATTR, spaces());
		}
		chain.doFilter(request, response);
	}

	/**
	 * Lấy menu từ bộ nhớ, hết hạn thì đọc lại từ CSDL. Hai luồng cùng
	 * nạp lại một lúc thì chỉ tốn thêm 1 truy vấn.
	 * @author Nguyen Van Dang
	 * @return nhóm không gian (HOME, OFFICE, RESTAURANT) -> danh sách
	 */
	private Map<String, List<Space>> spaces() {
		Map<String, List<Space>> current = cache;

		if (current == null
				|| System.currentTimeMillis() - loadedAt > TTL_MS) {
			current = categoryService.listShopSpaces().stream()
					.collect(Collectors.groupingBy(Space::getSpaceGroup,
							LinkedHashMap::new, Collectors.toList()));
			cache = current;
			loadedAt = System.currentTimeMillis();
		}
		return current;
	}
}
