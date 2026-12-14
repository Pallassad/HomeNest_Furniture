//---------------------------- MAIN ----------------------------//
//  Filename		:	TradeInServiceLocal.java
//  Purpose			:	Interface @Local cua TradeInService (Thu cu doi moi, F13)
//  Create date		:	14/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.dto.PageResult;
import com.furniture.dto.TradeInForm;
import com.furniture.dto.TradeInTypeForm;
import com.furniture.entity.TradeInRequest;
import com.furniture.entity.TradeInType;
import com.furniture.entity.UsedItem;

import jakarta.ejb.Local;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Interface @Local: Nghiệp vụ thu cũ đổi mới (Nhóm 1, F13).
 * @author Pham Nhut Gia Huy
 */
@Local
public interface TradeInServiceLocal {

	/** Bốn mức tình trạng, A tốt nhất. */
	Set<String> GRADES = Set.of("A", "B", "C", "D");
	/** Cách giao đồ. */
	Set<String> METHODS = Set.of("SHOWROOM", "PICKUP");
	/** Số ảnh tối đa mỗi yêu cầu. */
	int MAX_IMAGES = 5;
	/** Số yêu cầu đang mở tối đa mỗi khách (NEW đến OFFERED). */
	int MAX_OPEN = 3;
	/** Số yêu cầu mới tối đa mỗi khách mỗi ngày. */
	int MAX_PER_DAY = 3;
	/** Số lượt AI phân loại tối đa mỗi ngày, cả hệ thống. */
	int MAX_AI_DAY = 200;
	/** Hạn dùng mã thu cũ (ngày). */
	int COUPON_DAYS = 90;
	/** Tiền tố mã thu cũ; CouponService đổi sang nguồn TRADE_IN. */
	String COUPON_PREFIX = "THUCU";

	/**
	 * AI dùng được ngay (đã cấu hình và không tạm ngừng).
	 * @author Pham Nhut Gia Huy
	 * @return true nếu gọi được AI
	 */
	boolean isAiAvailable();

	/**
	 * Chế độ thử (không gọi AI thật).
	 * @author Pham Nhut Gia Huy
	 * @return true nếu bật mock
	 */
	boolean isAiMock();

	/**
	 * Khung giá.
	 * @author Pham Nhut Gia Huy
	 * @param activeOnly true = chỉ loại đang bật
	 * @return loại đồ theo thứ tự hiển thị
	 */
	List<TradeInType> listTypes(boolean activeOnly);

	/**
	 * Tìm loại đồ.
	 * @author Pham Nhut Gia Huy
	 * @param id mã loại
	 * @return loại đồ, hoặc null
	 */
	TradeInType findType(Long id);

	/**
	 * Thêm hoặc sửa loại đồ trong khung giá (ADMIN).
	 * @author Pham Nhut Gia Huy
	 * @param id mã loại, null khi thêm
	 * @param form dữ liệu form
	 * @return loại đã lưu
	 */
	TradeInType saveType(Long id, TradeInTypeForm form);

	/**
	 * Bật / tắt loại đồ (ADMIN).
	 * @author Pham Nhut Gia Huy
	 * @param id mã loại
	 * @return loại sau khi đổi
	 */
	TradeInType toggleType(Long id);

	/**
	 * Xóa loại đồ; đã có yêu cầu dùng thì chỉ tắt (ADMIN).
	 * @author Pham Nhut Gia Huy
	 * @param id mã loại
	 * @return true nếu xóa hẳn
	 */
	boolean deleteType(Long id);

	/**
	 * Gửi yêu cầu: lưu, nhờ AI phân loại (ngoài transaction) rồi lưu kết
	 * quả. AI lỗi thì yêu cầu vẫn được giữ, không ném lỗi.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã khách (từ session)
	 * @param form dữ liệu form
	 * @param urls link ảnh đã tải lên
	 * @param lang ngôn ngữ của nhận xét AI (vi hoặc en)
	 * @return mã yêu cầu vừa lưu
	 */
	Long submit(Long userId, TradeInForm form, List<String> urls,
			String lang);

	/**
	 * Lưu yêu cầu mới (NEW). Chỉ TradeInService gọi qua
	 * getBusinessObject, servlet không gọi.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã khách
	 * @param form dữ liệu form
	 * @param urls link ảnh đã tải lên
	 * @return yêu cầu vừa lưu
	 */
	TradeInRequest create(Long userId, TradeInForm form, List<String> urls);

	/**
	 * Ghi kết quả AI. Chỉ TradeInService gọi qua getBusinessObject,
	 * servlet không gọi.
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @param typeId loại AI chọn
	 * @param grade tình trạng AI chọn
	 * @param note nhận xét của AI
	 */
	void saveAi(Long id, Long typeId, String grade, String note);

	/**
	 * Khách tự chọn loại và tình trạng khi chưa phân loại.
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @param userId mã khách
	 * @param typeId loại đồ
	 * @param grade tình trạng
	 */
	void classify(Long id, Long userId, Long typeId, String grade);

	/**
	 * Khách hủy yêu cầu (NEW hoặc SCHEDULED).
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @param userId mã khách
	 * @param reason lý do, có thể trống
	 */
	void cancel(Long id, Long userId, String reason);

	/**
	 * Khách đồng ý giá: phát mã giảm giá, đồ vào kho (cùng 1 transaction).
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @param userId mã khách
	 * @param version phiên bản trang khách đang xem
	 */
	void accept(Long id, Long userId, int version);

	/**
	 * Khách từ chối giá: đồ chuyển sang trả khách.
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @param userId mã khách
	 * @param version phiên bản trang khách đang xem
	 * @param reason lý do, có thể trống
	 */
	void decline(Long id, Long userId, int version, String reason);

	/**
	 * Yêu cầu của khách.
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @param userId mã khách
	 * @return yêu cầu, hoặc null nếu không phải của khách
	 */
	TradeInRequest findMine(Long id, Long userId);

	/**
	 * Yêu cầu của khách, mới nhất trước.
	 * @author Pham Nhut Gia Huy
	 * @param userId mã khách
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<TradeInRequest> listMine(Long userId, int page, int size);

	/**
	 * Chi tiết cho quản trị.
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @return yêu cầu, hoặc null
	 */
	TradeInRequest findDetail(Long id);

	/**
	 * Dòng kho cũ của yêu cầu.
	 * @author Pham Nhut Gia Huy
	 * @param requestId mã yêu cầu
	 * @return dòng kho, hoặc null nếu chưa nhận đồ
	 */
	UsedItem findItem(Long requestId);

	/**
	 * Tìm cho trang quản trị.
	 * @author Pham Nhut Gia Huy
	 * @param status trạng thái, null = tất cả
	 * @param keyword mã, tên đăng nhập, email, SĐT; có thể null
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<TradeInRequest> search(String status, String keyword,
			int page, int size);

	/**
	 * Số yêu cầu theo trạng thái (khóa ALL là tổng).
	 * @author Pham Nhut Gia Huy
	 * @return trạng thái -> số lượng
	 */
	Map<String, Long> countByStatus();

	/**
	 * Hẹn ngày giờ nhận đồ và nhân viên phụ trách (NEW, SCHEDULED).
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @param at ngày giờ hẹn, null nếu nhập sai
	 * @param staffId nhân viên phụ trách
	 * @return yêu cầu đã hẹn
	 */
	TradeInRequest schedule(Long id, LocalDateTime at, Long staffId);

	/**
	 * Đã nhận đồ, vào kho cũ chờ kiểm tra (NEW, SCHEDULED).
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @return yêu cầu đã nhận đồ
	 */
	TradeInRequest receive(Long id);

	/**
	 * Kiểm tra thực tế và chốt giá theo khung giá (OFFERED).
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @param typeId loại đồ (đang bật)
	 * @param grade tình trạng
	 * @param note ghi chú kiểm tra, có thể trống
	 * @param actorId nhân viên đang thao tác
	 * @return yêu cầu đã chốt giá
	 */
	TradeInRequest offer(Long id, Long typeId, String grade, String note,
			Long actorId);

	/**
	 * Từ chối yêu cầu (NEW, SCHEDULED).
	 * @author Pham Nhut Gia Huy
	 * @param id mã yêu cầu
	 * @param reason lý do, bắt buộc
	 * @return yêu cầu đã từ chối
	 */
	TradeInRequest reject(Long id, String reason);

	/**
	 * Tìm trong kho đồ cũ.
	 * @author Pham Nhut Gia Huy
	 * @param status trạng thái, null = tất cả
	 * @param keyword mã yêu cầu; có thể null
	 * @param page trang cần lấy
	 * @param size số dòng mỗi trang
	 * @return 1 trang kết quả
	 */
	PageResult<UsedItem> searchStock(String status, String keyword,
			int page, int size);

	/**
	 * Số dòng kho theo trạng thái (khóa ALL là tổng).
	 * @author Pham Nhut Gia Huy
	 * @return trạng thái -> số lượng
	 */
	Map<String, Long> countStock();

	/**
	 * Tái chế hoặc thanh lý đồ đã thu.
	 * @author Pham Nhut Gia Huy
	 * @param itemId mã dòng kho
	 * @param kind RECYCLED hoặc LIQUIDATED
	 * @param price giá thanh lý (bắt buộc khi LIQUIDATED)
	 * @param note ghi chú, có thể trống
	 */
	void dispose(Long itemId, String kind, String price, String note);
}
