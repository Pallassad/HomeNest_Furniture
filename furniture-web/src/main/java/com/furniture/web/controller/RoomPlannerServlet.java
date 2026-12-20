//---------------------------- MAIN ----------------------------//
//  Filename		:	RoomPlannerServlet.java
//  Purpose			:	Trang thiet ke phong 3D cho khach va API tim san
//						pham kem kich thuoc de dat vao phong
//  Create date		:	04/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.web.controller;

import com.furniture.dto.PageResult;
import com.furniture.dto.ProductFilter;
import com.furniture.entity.Product;
import com.furniture.entity.ProductVariant;
import com.furniture.service.ProductServiceLocal;
import com.furniture.util.TextUtil;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


/**
 * Thiết kế phòng 3D, không cần đăng nhập. Phòng và đồ đã đặt chỉ lưu
 * trên trình duyệt (localStorage), server không lưu gì.
 *
 *  GET /room-planner                    trang thiết kế
 *  GET /room-planner/products?q=&page=  JSON sản phẩm đang bán kèm kích
 *                                       thước từng biến thể (cm)
 * @author Pham Nhut Gia Huy
 */
@WebServlet(name = "RoomPlannerServlet", urlPatterns = {"/room-planner",
	"/room-planner/products"})
public class RoomPlannerServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String VIEW = "/WEB-INF/views/planner/room.jsp";
	private static final String API = "/room-planner/products";
	private static final int PAGE_SIZE = 12;

	@EJB
	private ProductServiceLocal productService;

	/**
	 * Mở trang hoặc trả JSON sản phẩm theo đường dẫn.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		if (API.equals(req.getServletPath())) {
			products(req, resp);
			return;
		}
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}

	/**
	 * Tìm sản phẩm đang bán (dùng lại ProductService.browse nên chỉ có
	 * sản phẩm khách được thấy) và trả JSON.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại
	 * @param resp response
	 */
	private void products(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		ProductFilter f = new ProductFilter();
		PageResult<Product> r;
		JsonArrayBuilder items = Json.createArrayBuilder();

		f.setKeyword(TextUtil.trimToNull(req.getParameter("q")));
		r = productService.browse(f,
				WebUtils.parseInt(req.getParameter("page"), 1), PAGE_SIZE);
		for (Product p : r.getItems()) {
			items.add(toJson(req, p));
		}
		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");
		resp.setHeader("X-Content-Type-Options", "nosniff");
		resp.getWriter().write(Json.createObjectBuilder()
				.add("items", items)
				.add("hasNext", r.isHasNext())
				.build().toString());
	}

	/**
	 * 1 sản phẩm: tên, link, ảnh, các biến thể đang bán kèm kích thước.
	 * @author Pham Nhut Gia Huy
	 * @param req request hiện tại (lấy context path)
	 * @param p sản phẩm
	 * @return đối tượng JSON
	 */
	private static JsonObjectBuilder toJson(HttpServletRequest req,
			Product p) {
		JsonArrayBuilder variants = Json.createArrayBuilder();
		String img = p.getPrimaryImageUrl();
		JsonObjectBuilder o = Json.createObjectBuilder()
				.add("name", p.getName())
				.add("url", req.getContextPath() + "/products/"
						+ p.getSlug());

		for (ProductVariant v : p.getVariants()) {
			if (v.isActive()) {
				JsonObjectBuilder vo = Json.createObjectBuilder()
						.add("id", v.getId())
						.add("label", TextUtil.isBlank(v.getLabel())
								? v.getSku() : v.getLabel());
				size(vo, "length", v.getLengthCm());
				size(vo, "width", v.getWidthCm());
				size(vo, "height", v.getHeightCm());
				variants.add(vo);
			}
		}
		if (img == null) {
			o.addNull("img");
		} else {
			// ảnh "/uploads/..." là ảnh nội bộ nên phải thêm context path
			o.add("img", img.startsWith("/")
					? req.getContextPath() + img : img);
		}
		return o.add("variants", variants);
	}

	/**
	 * Ghi 1 cạnh kích thước; chưa nhập thì ghi null để JS dùng cỡ ước
	 * lượng.
	 * @author Pham Nhut Gia Huy
	 * @param o đối tượng JSON đang dựng
	 * @param key tên khóa
	 * @param cm kích thước (cm) hoặc null
	 */
	private static void size(JsonObjectBuilder o, String key, Integer cm) {
		if (cm == null) {
			o.addNull(key);
		} else {
			o.add(key, cm);
		}
	}
}
