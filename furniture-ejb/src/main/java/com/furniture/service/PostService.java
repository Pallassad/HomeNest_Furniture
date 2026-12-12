//---------------------------- MAIN ----------------------------//
//  Filename		:	PostService.java
//  Purpose			:	Nghiep vu bai viet cam hung (F10)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	09/12/2026
//  Content			:	Luu / doc khong gian va san pham gan vao bai (F10)
//  ChangedSign		:	@vy

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.PostForm;
import com.furniture.entity.Post;
import com.furniture.entity.Product;
import com.furniture.entity.Space;
import com.furniture.entity.User;
import com.furniture.exception.BusinessException;
import com.furniture.util.HtmlUtil;
import com.furniture.util.TextUtil;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;


/**
 * Nghiệp vụ bài viết cảm hứng (Nhóm 4, F10).
 *
 * Quy tắc:
 *  - Slug duy nhất (UNIQUE uq_posts_slug), chỉ gồm a–z, 0–9 và "-";
 *    để trống thì tạo từ tiêu đề.
 *  - Nội dung HTML được lọc bằng HtmlUtil.clean trước khi lưu (chống
 *    XSS), vì trang khách in thẳng HTML ra.
 *  - Lần đầu chuyển PUBLISHED thì ghi published_at (CHECK
 *    ck_posts_publish); ẩn rồi đăng lại vẫn giữ ngày đăng đầu tiên.
 * @author Nguyen Ngoc Tuong Vy
 */
@Stateless
public class PostService implements PostServiceLocal {

	private static final int MAX_TITLE = 200;
	private static final int MAX_SLUG = 220;
	private static final int MAX_SUMMARY = 500;
	/** Giới hạn độ dài nội dung, chặn dán nhầm dữ liệu quá lớn. */
	private static final int MAX_CONTENT = 100_000;
	private static final Pattern SLUG =
			Pattern.compile("^[a-z0-9]+(-[a-z0-9]+)*$");
	private static final Set<String> STATUSES =
			Set.of(Post.DRAFT, Post.PUBLISHED, Post.HIDDEN);

	@PersistenceContext(unitName = "FurniturePU")
	private EntityManager em;

	@EJB
	private ProductCatalogLocal productCatalog;

	@EJB
	private CategoryServiceLocal categoryService;

	// ===================== ĐỌC =====================

	/**
	 * Tìm bài viết cho trang quản trị.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param keyword từ khóa, có thể null
	 * @param status trạng thái lọc, null = tất cả
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Post> search(String keyword, String status, int page,
			int size) {
		StringBuilder where = new StringBuilder(" WHERE 1 = 1");
		Map<String, Object> params = new HashMap<>();
		String kw = TextUtil.trimToNull(keyword);
		if (kw != null) {
			where.append(" AND (LOWER(p.title) LIKE :kw ESCAPE '\\'")
					.append(" OR p.slug LIKE :kw ESCAPE '\\')");
			params.put("kw", TextUtil.likePattern(kw));
		}
		if (status != null && STATUSES.contains(status)) {
			where.append(" AND p.status = :status");
			params.put("status", status);
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(p) FROM Post p" + where,
						Long.class),
				em.createQuery("SELECT p FROM Post p JOIN FETCH p.author"
						+ where + " ORDER BY p.updatedAt DESC, p.id DESC",
						Post.class),
				params, page, size);
	}

	/**
	 * Bài đã đăng, mới đăng trước.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param spaceId chỉ lấy bài của không gian này, null = tất cả
	 * @param page trang cần lấy
	 * @param size số bài mỗi trang
	 * @return 1 trang kết quả
	 */
	@Override
	public PageResult<Post> listPublished(Long spaceId, int page,
			int size) {
		String where = " WHERE p.status = 'PUBLISHED'"
				+ (spaceId == null ? "" : " AND p.space.id = :space");
		Map<String, Object> params = new HashMap<>();
		if (spaceId != null) {
			params.put("space", spaceId);
		}
		return PageResult.fetch(
				em.createQuery("SELECT COUNT(p) FROM Post p" + where,
						Long.class),
				em.createQuery("SELECT p FROM Post p JOIN FETCH p.author"
						+ where + " ORDER BY p.publishedAt DESC, p.id DESC",
						Post.class),
				params, page, size);
	}

	/**
	 * Mã các sản phẩm đã gắn vào bài.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param postId mã bài
	 * @return danh sách mã sản phẩm
	 */
	@Override
	public List<Long> productIds(Long postId) {
		return postId == null ? List.of()
				: em.createNamedQuery("Post.productIds", Long.class)
				.setParameter("id", postId).getResultList();
	}

	/**
	 * Sản phẩm đã gắn mà khách đang xem được.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param postId mã bài
	 * @return danh sách sản phẩm
	 */
	@Override
	public List<Product> visibleProducts(Long postId) {
		return productCatalog.findVisible(productIds(postId));
	}

	/**
	 * Các không gian đang có bài đã đăng.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return danh sách không gian
	 */
	@Override
	public List<Space> listPublishedSpaces() {
		List<Long> ids = em.createNamedQuery("Post.publishedSpaceIds",
				Long.class).getResultList();
		return categoryService.listSpaces().stream()
				.filter(s -> ids.contains(s.getId())).toList();
	}

	/**
	 * Vài bài mới đăng nhất.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param limit số bài tối đa
	 * @return danh sách bài
	 */
	@Override
	public List<Post> latestPublished(int limit) {
		return em.createNamedQuery("Post.findPublished", Post.class)
				.setMaxResults(limit).getResultList();
	}

	/**
	 * Tìm bài theo mã.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 * @return bài viết, hoặc null
	 */
	@Override
	public Post findById(Long id) {
		return id == null ? null : em.find(Post.class, id);
	}

	/**
	 * Tìm bài đã đăng theo slug.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param slug slug trên URL
	 * @return bài viết, hoặc null
	 */
	@Override
	public Post findPublished(String slug) {
		if (slug == null || !SLUG.matcher(slug).matches()) {
			return null;
		}
		return em.createNamedQuery("Post.findPublishedBySlug", Post.class)
				.setParameter("slug", slug)
				.getResultStream().findFirst().orElse(null);
	}

	// ===================== GHI =====================

	/**
	 * Thêm bài viết.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param form dữ liệu form
	 * @param authorId mã người viết
	 * @return bài vừa thêm
	 */
	@Override
	public Post create(PostForm form, Long authorId) {
		if (authorId == null) {
			throw new BusinessException("error.validation");
		}
		Post p = new Post();
		p.setAuthor(em.getReference(User.class, authorId));
		apply(p, form, 0L);
		em.persist(p);
		em.flush();
		return p;
	}

	/**
	 * Sửa bài viết.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 * @param form dữ liệu form
	 * @return bài sau khi sửa
	 */
	@Override
	public Post update(Long id, PostForm form) {
		Post p = require(id);
		apply(p, form, id);
		em.flush();
		return p;
	}

	/**
	 * Đổi trạng thái bài viết.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 * @param status trạng thái mới
	 * @return bài sau khi đổi
	 */
	@Override
	public Post changeStatus(Long id, String status) {
		Post p = require(id);
		if (status == null || !STATUSES.contains(status)) {
			throw new BusinessException("error.validation");
		}
		setStatus(p, status);
		return p;
	}

	/**
	 * Xóa bài nháp / đã ẩn; bài đang đăng thì chỉ ẩn.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 * @return true nếu xóa hẳn
	 */
	@Override
	public boolean delete(Long id) {
		Post p = require(id);
		if (p.isPublished()) {
			p.setStatus(Post.HIDDEN);
			return false;
		}
		em.remove(p);
		return true;
	}

	/**
	 * Tăng lượt xem.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 */
	@Override
	public void addView(Long id) {
		if (id != null) {
			em.createNamedQuery("Post.addView").setParameter("id", id)
					.executeUpdate();
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Kiểm tra form rồi chép vào entity. Lỗi ô nào báo ô đó.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param p bài viết cần ghi
	 * @param form dữ liệu form
	 * @param excludeId mã bài đang sửa (0 khi thêm mới), để không tự
	 *     báo trùng slug với chính nó
	 */
	private void apply(Post p, PostForm form, Long excludeId) {
		if (form == null) {
			throw new BusinessException("error.validation");
		}
		form.normalize();
		Map<String, String> errors = new LinkedHashMap<>();

		String title = form.getTitle();
		if (title == null) {
			errors.put("title", "error.post.titleRequired");
		} else if (title.length() > MAX_TITLE) {
			errors.put("title", "error.post.titleTooLong");
		}

		String slug = form.getSlug() != null ? form.getSlug().toLowerCase()
				: TextUtil.slugify(title, MAX_SLUG);
		form.setSlug(slug);
		if (slug.isEmpty()) {
			if (title != null) {
				errors.put("slug", "error.post.slugRequired");
			}
		} else if (slug.length() > MAX_SLUG
				|| !SLUG.matcher(slug).matches()) {
			errors.put("slug", "error.post.slugInvalid");
		} else if (slugTaken(slug, excludeId)) {
			errors.put("slug", "error.post.slugTaken");
		}

		if (form.getSummary() != null
				&& form.getSummary().length() > MAX_SUMMARY) {
			errors.put("summary", "error.post.summaryTooLong");
		}
		String content = HtmlUtil.clean(form.getContent());
		if (!HtmlUtil.hasContent(content)) {
			errors.put("content", "error.post.contentRequired");
		} else if (content.length() > MAX_CONTENT) {
			errors.put("content", "error.post.contentTooLong");
		}
		if (!TextUtil.isSafeUrl(form.getThumbnail(), true)) {
			errors.put("thumbnail", "error.post.thumbnail");
		}
		String status = form.getStatus() == null ? Post.DRAFT
				: form.getStatus();
		if (!STATUSES.contains(status)) {
			errors.put("status", "error.validation");
		}

		Set<Long> productIds = checkLinks(p, form, errors);

		if (!errors.isEmpty()) {
			throw new BusinessException(errors);
		}
		p.setSpace(form.getSpaceId() == null ? null
				: em.getReference(Space.class, form.getSpaceId()));
		p.getProducts().clear();
		for (Long id : productIds) {
			p.getProducts().add(em.getReference(Product.class, id));
		}
		p.setTitle(title);
		p.setSlug(slug);
		p.setSummary(form.getSummary());
		p.setContent(content);
		p.setThumbnail(form.getThumbnail());
		setStatus(p, status);
	}

	/**
	 * Kiểm tra không gian và danh sách sản phẩm gắn vào bài. Sản phẩm
	 * đã gắn từ trước được giữ nguyên dù nay đang ẩn; chỉ sản phẩm mới
	 * thêm phải là sản phẩm khách đang thấy.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param p bài viết (id null khi thêm mới)
	 * @param form dữ liệu form
	 * @param errors nơi ghi lỗi theo ô
	 * @return các mã sản phẩm đã bỏ trùng, bỏ null
	 */
	private Set<Long> checkLinks(Post p, PostForm form,
			Map<String, String> errors) {
		Set<Long> ids = new LinkedHashSet<>();

		if (form.getProductIds() != null) {
			form.getProductIds().stream().filter(Objects::nonNull)
					.forEach(ids::add);
		}
		if (form.getSpaceId() != null && categoryService.find(Space.class,
				form.getSpaceId()) == null) {
			errors.put("spaceId", "error.post.spaceInvalid");
		}
		if (ids.size() > MAX_PRODUCTS) {
			errors.put("productIds", "error.post.tooManyProducts");
			return ids;
		}
		List<Long> old = productIds(p.getId());
		Set<Long> fresh = new LinkedHashSet<>(ids);

		fresh.removeAll(old);
		if (productCatalog.findVisible(fresh).size() != fresh.size()) {
			errors.put("productIds", "error.post.productInvalid");
		}
		return ids;
	}

	/**
	 * Đặt trạng thái; lần đầu đăng thì ghi ngày đăng.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param p bài viết
	 * @param status trạng thái mới (đã kiểm tra hợp lệ)
	 */
	private static void setStatus(Post p, String status) {
		p.setStatus(status);
		if (Post.PUBLISHED.equals(status) && p.getPublishedAt() == null) {
			p.setPublishedAt(LocalDateTime.now());
		}
	}

	/**
	 * Slug đã có bài khác dùng chưa.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param slug slug cần kiểm tra
	 * @param excludeId mã bài đang sửa
	 * @return true nếu đã bị dùng
	 */
	private boolean slugTaken(String slug, Long excludeId) {
		return em.createNamedQuery("Post.countSlug", Long.class)
				.setParameter("slug", slug)
				.setParameter("excludeId", excludeId)
				.getSingleResult() > 0;
	}

	/**
	 * Lấy bài viết, không có thì báo lỗi.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param id mã bài
	 * @return bài viết
	 */
	private Post require(Long id) {
		Post p = findById(id);
		if (p == null) {
			throw new BusinessException("error.post.notFound");
		}
		return p;
	}
}
