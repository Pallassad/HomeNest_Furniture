//---------------------------- MAIN ----------------------------//
//  Filename		:	AiTurn.java
//  Purpose			:	Thong tin mot luot hoi AI giua cac buoc (F8)
//  Create date		:	13/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.dto;

import com.furniture.util.AiClient;

import java.io.Serializable;
import java.util.List;


/**
 * Thông tin một lượt hỏi, do bước 1 (lưu câu hỏi) dựng và đưa cho
 * bước gọi AI, bước lưu câu trả lời.
 * @author Pham Nhut Gia Huy
 */
public class AiTurn implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long sessionId;
	private final Long questionId;
	private final boolean newSession;
	private final String system;
	private final List<AiClient.Turn> turns;
	private final List<AdviceProduct> advice;

	/**
	 * Tạo thông tin lượt hỏi.
	 * @author Pham Nhut Gia Huy
	 * @param sessionId mã phiên
	 * @param questionId mã tin USER vừa lưu
	 * @param newSession true nếu phiên vừa được tạo ở lượt này
	 * @param system chỉ dẫn hệ thống đã dựng
	 * @param turns lịch sử gần nhất, câu mới ở cuối
	 * @param advice sản phẩm gửi cho AI
	 */
	public AiTurn(Long sessionId, Long questionId, boolean newSession,
			String system, List<AiClient.Turn> turns,
			List<AdviceProduct> advice) {
		this.sessionId = sessionId;
		this.questionId = questionId;
		this.newSession = newSession;
		this.system = system;
		this.turns = turns;
		this.advice = advice;
	}

	/**
	 * Câu hỏi mới của khách.
	 * @author Pham Nhut Gia Huy
	 * @return chữ của lượt cuối
	 */
	public String question() {
		return turns.get(turns.size() - 1).getText();
	}

	public Long getSessionId() {
		return sessionId;
	}

	public Long getQuestionId() {
		return questionId;
	}

	public boolean isNewSession() {
		return newSession;
	}

	public String getSystem() {
		return system;
	}

	public List<AiClient.Turn> getTurns() {
		return turns;
	}

	public List<AdviceProduct> getAdvice() {
		return advice;
	}
}
