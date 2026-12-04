//---------------------------- MAIN ----------------------------//
//  Filename		:	AiMessage.java
//  Purpose			:	Entity anh xa bang dbo.ai_messages
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;


/**
 * Bảng dbo.ai_messages: Tin nhắn trong một phiên tư vấn AI (TV5).
 * @author Nhom 6
 */
@Entity
@Table(name = "ai_messages")
@NamedQuery(name = "AiMessage.findAll", query = "SELECT x FROM AiMessage x")
public class AiMessage implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "session_id", nullable = false)
	private AiSession session;

	@Column(name = "role", nullable = false, length = 10)
	private String role;

	@Column(name = "content", nullable = false)
	private String content;

	@Column(name = "suggested_products")
	private String suggestedProducts;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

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
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof AiMessage)) {
			return false;
		}
		return id != null && id.equals(((AiMessage) o).id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	@Override
	public String toString() {
		return "AiMessage[id=" + id + "]";
	}

	// ---- Getter / Setter ----
	public Long getId() {
		return id;
	}

	public AiSession getSession() {
		return session;
	}

	public void setSession(AiSession session) {
		this.session = session;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getSuggestedProducts() {
		return suggestedProducts;
	}

	public void setSuggestedProducts(String suggestedProducts) {
		this.suggestedProducts = suggestedProducts;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
