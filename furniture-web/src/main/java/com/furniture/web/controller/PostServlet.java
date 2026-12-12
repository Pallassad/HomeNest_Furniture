//---------------------------- MAIN ----------------------------//
//  Filename		:	PostServlet.java
//  Purpose			:	Trang bai viet cam hung cho khach (F10)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	09/12/2026
//  Content			:	Loc bai theo khong gian, hien san pham trong bai (F10)
//  ChangedSign		:	@vy

package com.furniture.web.controller;

import com.furniture.entity.Post;
import com.furniture.service.PostServiceLocal;
import com.furniture.util.HtmlUtil;
import com.furniture.web.util.WebUtils;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


/**
 * Trang bài viết cảm hứng cho khách (không cần đăng nhập).
 *
 *  GET /posts?spaceId=&amp;page=  danh sách bài đã đăng, lọc không gian
 *  GET /posts/{slug}    đọc bài; mỗi phiên chỉ tính 1 lượt xem / bài
 * @author Nguyen Ngoc Tuong Vy
 */
@WebServlet(name = "PostServlet", urlPatterns = {"/posts", "/posts/*"})
public class PostServlet extends HttpServlet {

	private static final String LIST_VIEW = "/WEB-INF/views/post/list.jsp";
	private static final String VIEW = "/WEB-INF/views/post/view.jsp";
	private static final String VIEWED = "viewedPosts";
	private static final int PAGE_SIZE = 9;
	private static final int RELATED = 3;

	@EJB
	private PostServiceLocal postService;

	/**
	 * Hiện danh sách bài hoặc một bài theo slug.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param req request hiện tại
	 * @param resp response trả về trình duyệt
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String path = WebUtils.action(req);
		if ("/".equals(path)) {
			Long spaceId = WebUtils.parseLong(req.getParameter("spaceId"));
			req.setAttribute("spaceId", spaceId);
			req.setAttribute("spaces", postService.listPublishedSpaces());
			req.setAttribute("result", postService.listPublished(spaceId,
					WebUtils.parseInt(req.getParameter("page"), 1),
					PAGE_SIZE));
			req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
			return;
		}
		Post post = postService.findPublished(path.substring(1));
		if (post == null) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		if (firstView(req.getSession(), post.getId())) {
			postService.addView(post.getId());
			post.setViewCount(post.getViewCount() + 1);
		}
		List<Post> related = new ArrayList<>(
				postService.latestPublished(RELATED + 1));
		related.remove(post);
		req.setAttribute("post", post);
		req.setAttribute("products",
				postService.visibleProducts(post.getId()));
		// Lọc lại lúc hiển thị: phòng bài chèn thẳng vào CSDL (Quill 2.0.3
		// vẫn thuộc GHSA-v3m3-f69x-jf25).
		req.setAttribute("body", withContext(
				HtmlUtil.clean(post.getContent()), req.getContextPath()));
		req.setAttribute("related", related.size() > RELATED
				? related.subList(0, RELATED) : related);
		req.getRequestDispatcher(VIEW).forward(req, resp);
	}

	/**
	 * Thêm context path (VD "/furniture") vào link và ảnh nội bộ trong
	 * bài, vì người soạn chỉ gõ "/posts/..." hoặc "/uploads/...".
	 * HtmlUtil.clean luôn in thuộc tính bằng nháy kép nên chỉ cần thay
	 * đúng 2 mẫu này.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param html nội dung bài đã lọc
	 * @param ctx context path của ứng dụng
	 * @return nội dung để in ra trang
	 */
	private static String withContext(String html, String ctx) {
		if (ctx.isEmpty()) {
			return html;
		}
		return html.replace("src=\"/", "src=\"" + ctx + "/")
				.replace("href=\"/", "href=\"" + ctx + "/")
				.replace("=\"" + ctx + "//", "=\"//");
	}

	/**
	 * Ghi nhận bài đã xem trong phiên; trả true nếu là lần đầu.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param session phiên của khách
	 * @param id mã bài
	 * @return true nếu phiên này chưa xem bài đó
	 */
	@SuppressWarnings("unchecked")
	private static boolean firstView(HttpSession session, Long id) {
		Set<Long> viewed = (Set<Long>) session.getAttribute(VIEWED);
		if (viewed == null) {
			viewed = new HashSet<>();
		}
		boolean first = viewed.add(id);
		session.setAttribute(VIEWED, viewed);
		return first;
	}
}
