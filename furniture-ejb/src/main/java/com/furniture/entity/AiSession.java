//---------------------------- MAIN ----------------------------//
//  Filename		:	AiSession.java
//  Purpose			:	Entity anh xa bang dbo.ai_sessions
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	13/12/2026
//  Content			:	Them MAX_QUESTIONS, countToday, messageCount,
//						getQuestionCount, isFull, isPending (F8)
//  ChangedSign		:	@huy

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * Bảng dbo.ai_sessions: Phiên tư vấn AI (TV5).
 * @author Nhom 6
 */
@Entity
@Table(name = "ai_sessions")
@NamedQueries({
	@NamedQuery(name = "AiSession.findAll",
			query = "SELECT x FROM AiSession x"),
	@NamedQuery(name = "AiSession.countToday", query = "SELECT COUNT(s) FROM "
			+ "AiSession s WHERE s.user.id = :u AND s.createdAt >= :since")
})
public class AiSession implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Số câu hỏi tối đa của một phiên. */
	public static final int MAX_QUESTIONS = 20;

	private static final DateTimeFormatter TIME =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Column(name = "title", nullable = false, length = 200)
	private String title = "Phiên tư vấn mới";

	@Column(name = "space_group", nullable = false, length = 12)
	private String spaceGroup;

	@Column(name = "area_m2", precision = 6, scale = 1)
	private BigDecimal areaM2;

	@Column(name = "budget", precision = 18, scale = 0)
	private BigDecimal budget;

	@Column(name = "style", length = 50)
	private String style;

	@Column(name = "people_count")
	private Integer peopleCount;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval =
			true)
	@OrderBy("createdAt ASC")
	private List<AiMessage> messages = new ArrayList<>();

	/** Số tin của phiên, service điền cho trang danh sách. */
	@Transient
	private long messageCount;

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
	 * Số câu hỏi đã được trả lời (tin USER cuối chưa có trả lời không
	 * tính).
	 * @author Pham Nhut Gia Huy
	 * @return số câu hỏi đã dùng
	 */
	public int getQuestionCount() {
		long asked = messages.stream().filter(m -> !m.isAssistant())
				.count();
		return (int) asked - (isPending() ? 1 : 0);
	}

	/**
	 * Phiên đã đủ số câu hỏi.
	 * @author Pham Nhut Gia Huy
	 * @return true nếu hết lượt hỏi
	 */
	public boolean isFull() {
		return getQuestionCount() >= MAX_QUESTIONS;
	}

	/**
	 * Tin cuối là câu hỏi của khách, chưa có trả lời.
	 * @author Pham Nhut Gia Huy
	 * @return true nếu còn câu chưa trả lời
	 */
	public boolean isPending() {
		return !messages.isEmpty()
				&& !messages.get(messages.size() - 1).isAssistant();
	}

	/**
	 * Ngày tạo dạng dd/MM/yyyy HH:mm.
	 * @author Pham Nhut Gia Huy
	 * @return chữ ngày giờ
	 */
	public String getCreatedAtText() {
		return createdAt == null ? "" : createdAt.format(TIME);
	}

	/**
	 * Lần cập nhật cuối dạng dd/MM/yyyy HH:mm.
	 * @author Pham Nhut Gia Huy
	 * @return chữ ngày giờ
	 */
	public String getUpdatedAtText() {
		return updatedAt == null ? "" : updatedAt.format(TIME);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof AiSession)) {
			return false;
		}
		return id != null && id.equals(((AiSession) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "AiSession[id=" + id + "]";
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

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getSpaceGroup() {
		return spaceGroup;
	}

	public void setSpaceGroup(String spaceGroup) {
		this.spaceGroup = spaceGroup;
	}

	public BigDecimal getAreaM2() {
		return areaM2;
	}

	public void setAreaM2(BigDecimal areaM2) {
		this.areaM2 = areaM2;
	}

	public BigDecimal getBudget() {
		return budget;
	}

	public void setBudget(BigDecimal budget) {
		this.budget = budget;
	}

	public String getStyle() {
		return style;
	}

	public void setStyle(String style) {
		this.style = style;
	}

	public Integer getPeopleCount() {
		return peopleCount;
	}

	public void setPeopleCount(Integer peopleCount) {
		this.peopleCount = peopleCount;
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

	public List<AiMessage> getMessages() {
		return messages;
	}

	public void setMessages(List<AiMessage> messages) {
		this.messages = messages;
	}

	public long getMessageCount() {
		return messageCount;
	}

	public void setMessageCount(long messageCount) {
		this.messageCount = messageCount;
	}
}
