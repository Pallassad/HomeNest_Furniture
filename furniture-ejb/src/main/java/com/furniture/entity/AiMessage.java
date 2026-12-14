//---------------------------- MAIN ----------------------------//
//  Filename		:	AiMessage.java
//  Purpose			:	Entity anh xa bang dbo.ai_messages
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	Pham Nhut Gia Huy
//  Edit date		:	13/12/2026
//  Content			:	Them USER, ASSISTANT, named query,
//						getSuggestions, tong tien, isOverBudget (F8)
//  ChangedSign		:	@huy

package com.furniture.entity;

import com.furniture.dto.AiSuggestion;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.persistence.*;
import java.io.Serializable;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * Bảng dbo.ai_messages: Tin nhắn trong một phiên tư vấn AI (TV5).
 * @author Nhom 6
 */
@Entity
@Table(name = "ai_messages")
@NamedQueries({
	@NamedQuery(name = "AiMessage.findAll",
			query = "SELECT x FROM AiMessage x"),
	@NamedQuery(name = "AiMessage.countAssistantSince", query = "SELECT "
			+ "COUNT(m) FROM AiMessage m WHERE m.role = 'ASSISTANT' "
			+ "AND m.createdAt >= :since"),
	@NamedQuery(name = "AiMessage.lastOfSession", query = "SELECT m FROM "
			+ "AiMessage m WHERE m.session.id = :s "
			+ "ORDER BY m.createdAt DESC, m.id DESC")
})
public class AiMessage implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String USER = "USER";
	public static final String ASSISTANT = "ASSISTANT";

	private static final DateTimeFormatter TIME =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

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

	@Transient
	private List<AiSuggestion> suggestions;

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

	/**
	 * Tin của trợ lý.
	 * @author Pham Nhut Gia Huy
	 * @return true nếu role là ASSISTANT
	 */
	public boolean isAssistant() {
		return ASSISTANT.equals(role);
	}

	/**
	 * Các món gợi ý đọc từ JSON (chưa có tên, giá: service điền từ
	 * CSDL). Giữ lại để lần gọi sau không đọc lại.
	 * @author Pham Nhut Gia Huy
	 * @return danh sách món; rỗng nếu không có hoặc JSON hỏng
	 */
	public List<AiSuggestion> getSuggestions() {
		if (suggestions == null) {
			suggestions = parse(suggestedProducts);
		}
		return suggestions;
	}

	/**
	 * Tổng tiền các món gợi ý còn bán được.
	 * @author Pham Nhut Gia Huy
	 * @return tổng tiền
	 */
	public BigDecimal getSuggestionTotal() {
		return AiSuggestion.total(getSuggestions());
	}

	/**
	 * Tổng gợi ý vượt ngân sách của phiên (chỉ để cảnh báo).
	 * @author Pham Nhut Gia Huy
	 * @return true nếu phiên có ngân sách và tổng lớn hơn
	 */
	public boolean isOverBudget() {
		BigDecimal budget = session.getBudget();
		return budget != null && getSuggestionTotal().compareTo(budget) > 0;
	}

	/**
	 * Giờ gửi dạng dd/MM/yyyy HH:mm.
	 * @author Pham Nhut Gia Huy
	 * @return chữ ngày giờ
	 */
	public String getCreatedAtText() {
		return createdAt == null ? "" : createdAt.format(TIME);
	}

	private static List<AiSuggestion> parse(String json) {
		List<AiSuggestion> list = new ArrayList<>();
		if (json == null) {
			return list;
		}
		try (var reader = Json.createReader(new StringReader(json))) {
			for (JsonValue v : reader.readArray()) {
				JsonObject o = v.asJsonObject();
				list.add(new AiSuggestion(o.getJsonNumber("productId")
						.longValue(), o.getJsonNumber("variantId")
						.longValue(), o.getInt("qty", 1),
						o.getString("reason", null)));
			}
		} catch (RuntimeException e) {
			list.clear();
		}
		return list;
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
