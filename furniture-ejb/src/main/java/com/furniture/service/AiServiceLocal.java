//---------------------------- MAIN ----------------------------//
//  Filename		:	AiServiceLocal.java
//  Purpose			:	Interface @Local cua AiService (F8 Tu van AI)
//  Create date		:	13/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.AiForm;
import com.furniture.dto.AiPicks;
import com.furniture.dto.AiTurn;
import com.furniture.dto.PageResult;
import com.furniture.entity.AiMessage;
import com.furniture.entity.AiSession;

import jakarta.ejb.Local;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;


/**
 * Interface @Local: Tư vấn nội thất bằng AI (F8). Mỗi lượt hỏi chạy 3
 * bước: lưu câu hỏi, gọi AI (ngoài transaction), lưu câu trả lời.
 * @author Pham Nhut Gia Huy
 */
@Local
public interface AiServiceLocal {

	Set<String> GROUPS = Set.of("HOME", "OFFICE", "RESTAURANT");
	/** Ký tự tối đa của một câu hỏi. */
	int MAX_INPUT = 500;
	int MAX_QUESTIONS = AiSession.MAX_QUESTIONS;
	/** Phiên mới tối đa mỗi khách mỗi ngày. */
	int MAX_SESSIONS_DAY = 5;
	/** Câu trả lời AI tối đa mỗi ngày, toàn hệ thống. */
	int MAX_CALLS_DAY = 300;
	/** Sản phẩm gửi cho AI mỗi lượt. */
	int ADVICE_LIMIT = 30;
	/** Số tin gần nhất gửi kèm. */
	int HISTORY = 10;
	/** Món gợi ý tối đa mỗi câu trả lời (cả dự phòng). */
	int MAX_ITEMS = 8;
	/** Số món hiện khi không ghép được bộ nào vừa ngân sách. */
	int FALLBACK_ITEMS = 1;
	int MAX_ITEM_QTY = 10;
	/** Token tối đa của câu trả lời (khoảng). */
	int MAX_TOKENS = 1500;
	/** Ký tự tối đa lưu của một câu trả lời. */
	int MAX_REPLY = 6000;
	/** Lỗi nào thuộc tập này thì servlet chuyển sang đường dự phòng. */
	Set<String> FALLBACK_ERRORS = Set.of("error.ai.disabled",
			"error.ai.timeout", "error.ai.busy", "error.ai.failed",
			"error.ai.badReply", "error.ai.sessionLimit",
			"error.ai.messageLimit", "error.ai.dailyLimit");

	/**
	 * AI dùng được ngay: đã cấu hình (hoặc chế độ thử) và không trong
	 * thời gian tạm ngừng sau lỗi.
	 * @author Pham Nhut Gia Huy
	 * @return true nếu sẵn sàng
	 */
	boolean isAvailable();

	/**
	 * Đang chạy chế độ thử (JVM option homenest.ai.mock).
	 * @author Pham Nhut Gia Huy
	 * @return true nếu chế độ thử
	 */
	boolean isMock();

	/**
	 * Mở phiên và nhận câu trả lời đầu. Lỗi AI thì phiên bị xóa.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã khách (từ session)
	 * @param form dữ liệu form
	 * @param lang ngôn ngữ giao diện (vi | en)
	 * @return mã phiên mới
	 */
	Long start(Long userId, AiForm form, String lang);

	/**
	 * Hỏi tiếp trong phiên. Lỗi AI thì câu hỏi bị xóa.
	 * @author Pham Nhut Gia Huy
	 * @param id mã phiên
	 * @param userId mã khách (từ session)
	 * @param text câu hỏi
	 * @param lang ngôn ngữ giao diện (vi | en)
	 * @return 2 tin vừa lưu: câu hỏi và câu trả lời
	 */
	List<AiMessage> send(Long id, Long userId, String text, String lang);

	/**
	 * Bước 1 của start. Chỉ AiService gọi qua getBusinessObject,
	 * servlet không gọi.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã khách
	 * @param form dữ liệu form
	 * @param lang ngôn ngữ giao diện
	 * @return thông tin lượt hỏi
	 */
	AiTurn beginStart(Long userId, AiForm form, String lang);

	/**
	 * Bước 1 của send. Chỉ AiService gọi qua getBusinessObject,
	 * servlet không gọi.
	 * @author Pham Nhut Gia Huy
	 * @param id mã phiên
	 * @param userId mã khách
	 * @param text câu hỏi
	 * @param lang ngôn ngữ giao diện
	 * @return thông tin lượt hỏi
	 */
	AiTurn beginSend(Long id, Long userId, String text, String lang);

	/**
	 * Bước 3: lưu câu trả lời. Chỉ AiService gọi qua
	 * getBusinessObject, servlet không gọi.
	 * @author Pham Nhut Gia Huy
	 * @param turn lượt hỏi
	 * @param content chữ trả lời
	 * @param json gợi ý dạng JSON (null nếu không có)
	 */
	void finishTurn(AiTurn turn, String content, String json);

	/**
	 * Hủy lượt khi AI lỗi: xóa phiên mới hoặc câu hỏi. Chỉ AiService
	 * gọi qua getBusinessObject, servlet không gọi.
	 * @author Pham Nhut Gia Huy
	 * @param turn lượt hỏi
	 */
	void cancelTurn(AiTurn turn);

	/**
	 * Gợi ý dự phòng theo bộ lọc, không gọi AI, không ném lỗi.
	 * @author Pham Nhut Gia Huy
	 * @param group nhóm không gian (sai thì HOME)
	 * @param style phong cách (không hợp lệ thì bỏ)
	 * @param budget giá tối đa 1 món (không dương thì bỏ)
	 * @return bộ lọc đã chuẩn hóa và các món
	 */
	AiPicks quickPicks(String group, String style, BigDecimal budget);

	/**
	 * Thêm gợi ý dự phòng vào giỏ.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã khách
	 * @param group nhóm không gian
	 * @param style phong cách
	 * @param budget giá tối đa 1 món
	 * @return số món đã thêm
	 */
	int addQuickPicks(Long userId, String group, String style,
			BigDecimal budget);

	/**
	 * Phiên của khách kèm toàn bộ tin, đã điền dữ liệu món từ CSDL.
	 * @author Pham Nhut Gia Huy
	 * @param id mã phiên
	 * @param userId mã khách (từ session)
	 * @return phiên, hoặc null nếu không có / của người khác
	 */
	AiSession findMine(Long id, Long userId);

	/**
	 * Phiên bất kỳ kèm khách và tin, cho trang quản trị.
	 * @author Pham Nhut Gia Huy
	 * @param id mã phiên
	 * @return phiên, hoặc null
	 */
	AiSession findDetail(Long id);

	/**
	 * Lịch sử tư vấn của khách, mới nhất trước.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã khách
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang phiên
	 */
	PageResult<AiSession> listMine(Long userId, int page, int size);

	/**
	 * Tìm phiên cho quản trị.
	 * @author Pham Nhut Gia Huy
	 * @param keyword tiêu đề, tên đăng nhập hoặc email (có thể trống)
	 * @param group nhóm không gian (trống = tất cả)
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang phiên
	 */
	PageResult<AiSession> search(String keyword, String group, int page,
			int size);

	/**
	 * Thêm các món còn bán của một câu trả lời vào giỏ.
	 * @author Pham Nhut Gia Huy
	 * @param messageId mã tin trợ lý
	 * @param userId mã khách (từ session)
	 * @return số món đã thêm
	 */
	int addToCart(Long messageId, Long userId);
}
