//---------------------------- MAIN ----------------------------//
//  Filename		:	Review.java
//  Purpose			:	Entity anh xa bang dbo.reviews
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Nguyen Ngoc Tuong Vy
//  Edit date		:	12/12/2026
//  Content			:	Hang trang thai, named query, getImageList,
//						getReviewerName (F10 danh gia)
//  ChangedSign		:	@vy

package com.furniture.entity;

import com.furniture.util.TextUtil;

import jakarta.json.Json;
import jakarta.json.JsonString;
import jakarta.persistence.*;
import java.io.Serializable;
import java.io.StringReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;


/**
 * Bảng dbo.reviews: Đánh giá – sản phẩm suy ra từ order_item (TV3).
 * @author Nhom 6
 */
@Entity
@Table(name = "reviews")
@NamedQueries({
	@NamedQuery(name = "Review.findAll", query = "SELECT x FROM Review x"),
	@NamedQuery(name = "Review.findByItem",
			query = "SELECT r FROM Review r WHERE r.orderItem.id = :item"),
	@NamedQuery(name = "Review.findByOrder",
			query = "SELECT r FROM Review r WHERE r.orderItem.order.id = :o"
					+ " AND r.user.id = :u"),
	@NamedQuery(name = "Review.countByStars",
			query = "SELECT r.rating, COUNT(r) FROM Review r"
					+ " WHERE r.orderItem.variant.product.id = :p"
					+ " AND r.status = 'VISIBLE' GROUP BY r.rating")
})
public class Review implements Serializable {

	/** Đánh giá đang hiện cho khách. */
	public static final String STATUS_VISIBLE = "VISIBLE";
	/** Đánh giá bị Admin ẩn. */
	public static final String STATUS_HIDDEN = "HIDDEN";

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter TIME =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_item_id", nullable = false)
	private OrderItem orderItem;

	@Column(name = "rating", nullable = false)
	private Short rating;

	@Column(name = "content", length = 2000)
	private String content;

	@Column(name = "images")
	private String images;

	@Column(name = "status", nullable = false, length = 10)
	private String status = STATUS_VISIBLE;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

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

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Review)) {
			return false;
		}
		return id != null && id.equals(((Review) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "Review[id=" + id + "]";
	}

	/**
	 * Danh sách link ảnh đọc từ cột images (mảng JSON).
	 * @author Nguyen Ngoc Tuong Vy
	 * @return link ảnh; rỗng nếu không có hoặc JSON hỏng
	 */
	public List<String> getImageList() {
		if (images == null) {
			return List.of();
		}
		try (var reader = Json.createReader(new StringReader(images))) {
			return reader.readArray().getValuesAs(JsonString.class).stream()
					.map(JsonString::getString).toList();
		} catch (RuntimeException e) {
			return List.of();
		}
	}

	/**
	 * Thời điểm đánh giá dạng dd/MM/yyyy HH:mm.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return thời điểm tạo
	 */
	public String getCreatedAtText() {
		return createdAt == null ? "" : createdAt.format(TIME);
	}

	/**
	 * Đánh giá đang bị ẩn.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return true nếu HIDDEN
	 */
	public boolean isHidden() {
		return STATUS_HIDDEN.equals(status);
	}

	/**
	 * Tên người đánh giá đã che (Nguyễn V. A.) để in ra trang khách.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return tên đã che, hoặc null nếu không có họ tên
	 */
	public String getReviewerName() {
		return TextUtil.maskName(user == null ? null : user.getFullName());
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public OrderItem getOrderItem() {
		return orderItem;
	}

	public void setOrderItem(OrderItem orderItem) {
		this.orderItem = orderItem;
	}

	public Short getRating() {
		return rating;
	}

	public void setRating(Short rating) {
		this.rating = rating;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getImages() {
		return images;
	}

	public void setImages(String images) {
		this.images = images;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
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
}
