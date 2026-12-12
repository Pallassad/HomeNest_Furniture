//---------------------------- MAIN ----------------------------//
//  Filename		:	PostForm.java
//  Purpose			:	Du lieu tu form Them / Sua bai viet (F10)
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	09/12/2026
//  Content			:	Them khong gian va san pham gan vao bai (F10)
//  ChangedSign		:	@vy

package com.furniture.dto;

import com.furniture.entity.Post;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static com.furniture.util.TextUtil.trimToNull;


/**
 * Dữ liệu từ form Thêm / Sửa bài viết (khu quản trị, STAFF và ADMIN).
 * Slug để trống thì EJB tự tạo từ tiêu đề.
 * @author Nguyen Ngoc Tuong Vy
 */
public class PostForm implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private String title;
	private String slug;
	private String summary;
	private String content;
	private String thumbnail;
	private String status = Post.DRAFT;
	private Long spaceId;
	private List<Long> productIds = new ArrayList<>();

	/**
	 * Đổ dữ liệu bài viết có sẵn vào form sửa.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param p bài viết cần sửa
	 * @return form đã điền sẵn
	 */
	public static PostForm from(Post p) {
		PostForm f = new PostForm();
		f.id = p.getId();
		f.title = p.getTitle();
		f.slug = p.getSlug();
		f.summary = p.getSummary();
		f.content = p.getContent();
		f.thumbnail = p.getThumbnail();
		f.status = p.getStatus();
		f.spaceId = p.getSpace() == null ? null : p.getSpace().getId();
		return f;
	}

	/**
	 * Cắt khoảng trắng 2 đầu; ô trống thành null. Nội dung HTML giữ
	 * nguyên để EJB lọc.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	public void normalize() {
		title = trimToNull(title);
		slug = trimToNull(slug);
		summary = trimToNull(summary);
		thumbnail = trimToNull(thumbnail);
		status = trimToNull(status);
	}


	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public String getThumbnail() {
		return thumbnail;
	}

	public void setThumbnail(String thumbnail) {
		this.thumbnail = thumbnail;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Long getSpaceId() {
		return spaceId;
	}

	public void setSpaceId(Long spaceId) {
		this.spaceId = spaceId;
	}

	public List<Long> getProductIds() {
		return productIds;
	}

	public void setProductIds(List<Long> productIds) {
		this.productIds = productIds;
	}
}
