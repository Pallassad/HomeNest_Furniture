//---------------------------- MAIN ----------------------------//
//  Filename		:	Post.java
//  Purpose			:	Entity anh xa bang dbo.posts
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	03/12/2026
//  Content			:	Them truy van, hang trang thai, ham hien thi (F10)
//  ChangedSign		:	@vy
//---------------------------- EDIT2 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	09/12/2026
//  Content			:	Them truy van san pham gan va khong gian co bai (F10)
//  ChangedSign		:	@vy

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;


/**
 * Bảng dbo.posts: bài viết cảm hứng (Nhóm 4, F10).
 * Vòng đời DRAFT -> PUBLISHED (ghi published_at) / HIDDEN.
 * @author Nhom 6
 */
@Entity
@Table(name = "posts")
@NamedQueries({
	@NamedQuery(name = "Post.findAll", query = "SELECT x FROM Post x"),
	@NamedQuery(name = "Post.findPublished",
		query = "SELECT p FROM Post p JOIN FETCH p.author"
				+ " WHERE p.status = 'PUBLISHED'"
				+ " ORDER BY p.publishedAt DESC, p.id DESC"),
	@NamedQuery(name = "Post.productIds",
		query = "SELECT pr.id FROM Post p JOIN p.products pr"
				+ " WHERE p.id = :id"),
	@NamedQuery(name = "Post.publishedSpaceIds",
		query = "SELECT DISTINCT p.space.id FROM Post p"
				+ " WHERE p.status = 'PUBLISHED' AND p.space IS NOT NULL"),
	@NamedQuery(name = "Post.findPublishedBySlug",
		query = "SELECT p FROM Post p JOIN FETCH p.author"
				+ " WHERE p.slug = :slug AND p.status = 'PUBLISHED'"),
	@NamedQuery(name = "Post.countSlug",
		query = "SELECT COUNT(p) FROM Post p WHERE p.slug = :slug"
				+ " AND p.id <> :excludeId"),
	// UPDATE thẳng trong CSDL: 2 người cùng đọc bài không ghi đè số đếm
	@NamedQuery(name = "Post.addView",
		query = "UPDATE Post p SET p.viewCount = p.viewCount + 1"
				+ " WHERE p.id = :id")
})
public class Post implements Serializable {

	/** Bản nháp, khách chưa thấy. */
	public static final String DRAFT = "DRAFT";
	/** Đã đăng, khách đọc được. */
	public static final String PUBLISHED = "PUBLISHED";
	/** Đã ẩn sau khi đăng. */
	public static final String HIDDEN = "HIDDEN";

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DATE =
			DateTimeFormatter.ofPattern("dd/MM/yyyy");
	/** Tốc độ đọc trung bình (từ / phút) để ước thời gian đọc. */
	private static final int WORDS_PER_MINUTE = 200;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "author_id", nullable = false)
	private User author;

	@Column(name = "title", nullable = false, length = 200)
	private String title;

	@Column(name = "slug", nullable = false, length = 220)
	private String slug;

	@Column(name = "thumbnail", length = 500)
	private String thumbnail;

	@Column(name = "summary", length = 500)
	private String summary;

	@Column(name = "content", nullable = false)
	private String content;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "space_id", nullable = true)
	private Space space;

	@Column(name = "status", nullable = false, length = 10)
	private String status = "DRAFT";

	@Column(name = "published_at")
	private LocalDateTime publishedAt;

	@Column(name = "view_count", nullable = false)
	private Integer viewCount = 0;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@ManyToMany
	@JoinTable(name = "post_products",
			   joinColumns = @JoinColumn(name = "post_id"),
			   inverseJoinColumns = @JoinColumn(name = "product_id"))
	private Set<Product> products = new HashSet<>();

	/**
	 * Gán thời điểm tạo trước khi lưu lần đầu (@PrePersist).
	 * @author Nhom 6
	 */
	@PrePersist
	protected void onCreate() {
		LocalDateTime now = LocalDateTime.now();
		if (createdAt == null) {
			createdAt = now;
		}
		if (updatedAt == null) {
			updatedAt = now;
		}
	}

	/**
	 * Cập nhật updated_at trước khi lưu thay đổi (@PreUpdate).
	 * @author Nhom 6
	 */
	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	/**
	 * Bài đang hiện cho khách.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return true nếu PUBLISHED
	 */
	public boolean isPublished() {
		return PUBLISHED.equals(status);
	}

	/**
	 * Ngày đăng dạng dd/MM/yyyy (chưa đăng thì rỗng).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return ngày đăng
	 */
	public String getPublishedAtText() {
		return publishedAt == null ? "" : publishedAt.format(DATE);
	}

	/**
	 * Ngày sửa gần nhất dạng dd/MM/yyyy.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return ngày sửa
	 */
	public String getUpdatedAtText() {
		return updatedAt == null ? "" : updatedAt.format(DATE);
	}

	/**
	 * Số phút đọc ước tính (bỏ thẻ HTML rồi đếm từ), tối thiểu 1.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return số phút đọc
	 */
	public int getReadMinutes() {
		if (content == null) {
			return 1;
		}
		String text = content.replaceAll("<[^>]*>", " ").trim();
		int words = text.isEmpty() ? 0 : text.split("\\s+").length;
		return Math.max(1, (words + WORDS_PER_MINUTE - 1)
				/ WORDS_PER_MINUTE);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Post)) {
			return false;
		}
		return id != null && id.equals(((Post) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Post[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public User getAuthor() {
		return author;
	}

	public void setAuthor(User author) {
		this.author = author;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public String getThumbnail() {
		return thumbnail;
	}

	public void setThumbnail(String thumbnail) {
		this.thumbnail = thumbnail;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Space getSpace() {
		return space;
	}

	public void setSpace(Space space) {
		this.space = space;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getPublishedAt() {
		return publishedAt;
	}

	public void setPublishedAt(LocalDateTime publishedAt) {
		this.publishedAt = publishedAt;
	}

	public Integer getViewCount() {
		return viewCount;
	}

	public void setViewCount(Integer viewCount) {
		this.viewCount = viewCount;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public Set<Product> getProducts() {
		return products;
	}

	public void setProducts(Set<Product> products) {
		this.products = products;
	}
}
