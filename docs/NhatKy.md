# Nhật ký HomeNest

> Chuyển từ `CLAUDE.md` ngày 13/12/2026. Mục mới nhất ghi ở **đầu** phần *Nhật ký thay đổi*.

## Nhật ký thay đổi

### 19/12/2026 (tối): làm lại trang Tổng quan, bỏ nút Combo, chân trang sát đáy

- Tổng quan `/admin` làm lại theo mẫu, dùng số liệu thật: 4 chỉ số có so kỳ trước, cột doanh thu theo ngày / tháng, vòng tròn đơn theo trạng thái, đơn gần đây (lọc theo trạng thái), việc cần xử lý (đơn chờ, mẫu sắp hết, báo giá mới, lịch hẹn chờ, bảo hành mới, đánh giá 7 ngày, tài khoản khóa), sắp hết hàng (tồn từ 5 trở xuống), thao tác nhanh.
- Mới: `DashboardService` / `DashboardServiceLocal` / `DashboardData` (EJB, chỉ đọc), `AdminDashboardExportServlet` (`/admin/dashboard/export?days=`, CSV UTF-8 có BOM, chặn công thức Excel).
- Menu admin bỏ *Combo theo không gian*; nút *Tạo nhanh* nối vào Mã giảm giá (ADMIN), Bài viết. Chân trang khách luôn sát đáy cửa sổ (`theme.css`).
- Khóa i18n: 2309 mỗi file. `theme.css?v=12`, `theme-admin.css?v=6`.

### 19/12/2026 (đợt bố cục): đưa bố cục bản thiết kế vào JSP (một phần)

- Header: menu 6 mục, nhóm *Dịch vụ* xổ xuống, tìm kiếm và giỏ là biểu tượng; tối đa 2 hàng ở 1001–1200px. Footer bỏ chữ logo lớn.
- Trang chủ viết lại (`home.jsp`, `page-home.css`), danh sách và chi tiết sản phẩm, giỏ / thanh toán (thanh 3 bước `shop/_steps.jspf`, thẻ tổng tiền xanh rêu), khu tài khoản (thanh trái thẻ giấy, tiêu đề chữ có chân), đăng nhập / đăng ký / quên mật khẩu (`auth/_art.jspf`, nút chuyển Đăng nhập | Đăng ký).
- Việc lặt vặt: Ctrl+K tìm không dấu (`admin.js`); liên kết Quill đổi màu nhấn; màu tranh SVG sửa thẳng trong JSP, đã xóa các luật ghi đè tạm ở `theme.css`.
- Không đổi Java. Khóa i18n mới ở cả 2 file (2279 khóa mỗi file, khớp nhau). `theme.css?v=11`, `theme-admin.css?v=4`.
- Đã chạy Playwright: khách + User + Admin + Staff ở 1440 / 1100 / 390px, không tràn ngang, không lộ `???`; luồng thêm giỏ → thanh toán COD ra đơn đạt; form báo giá / đặt lịch / vòng quay / form mã giảm giá có đủ ô.
- Chưa làm: xem mục 0.1.2 CLAUDE.md (dòng "đợt bố cục").

### 19/12/2026 – Giao diện mới: rà khu quản trị và trang khách (Claude)
- **Phạm vi:** chỉ CSS + 2 dòng `?v=` ở `common/head.jspf`, `admin/_head.jspf` (nay `theme.css?v=3`, `theme-admin.css?v=3`) + mã màu trong `lucky-wheel.js`, `event.css`. Không đổi Java, id, name, URL, `data-*`; không có chuỗi mới nên i18n giữ nguyên.
- **Đã rà:** 52 trang admin (danh sách, form, xem, in phiếu) ở 1440 / 1100 / 390px bằng tài khoản Admin; 47 trang bằng Staff (403 đúng ở trang chỉ Admin); ~40 trang khách và tài khoản. Kiểm thêm Ctrl+K, nút tạo mới, thông báo, hộp xác nhận, sidebar thu gọn, ô lỗi.
- **`theme-admin.css`:** màu trạng thái (`--good`, `--warning`, `--critical`...) theo bảng màu mới; ảnh đại diện chữ cái bỏ xanh dương / tím / hồng; thẻ KPI đầu xanh rêu, thẻ cuối hồng đất như thiết kế; ô nhập lỗi (`:root .inp` từng đè mất viền đỏ); nút chọn tệp; liên kết trong bảng; thẻ có bảng rộng dùng `overflow-x: clip` (trang Kho & phiếu nhập hết tràn ngang ở 1100px, 390px).
- **`theme.css`:** đổi màu tranh SVG bằng luật `svg [fill=...]`, `use[style*=...]`; đăng nhập / đăng ký / 404; nút chọn tệp; khu tài khoản; form tư vấn AI (thiếu khoảng cách vì `review.css` không nạp); ô nhập lỗi bên khách; header trang lỗi ở 1001–1600px; số 403 / 404 đè tiêu đề.
- **Chưa rà được:** giỏ hàng và thanh toán có hàng (sản phẩm thử đều hết hàng), chi tiết đơn / báo giá / bảo hành phía khách, khung chat AI, trình soạn bài viết, form sửa của các mục chưa có dữ liệu thử (Staff không có id vì thiếu quyền xem).
- **Bổ sung cùng ngày (đợt 2):** đã rà thêm giỏ hàng, thanh toán, chi tiết đơn, bảo hành, thu cũ, thuê, báo giá, chat AI ở 1440px và ~14 trang khách ở 390px. Chỉ có 1 lỗi: header điện thoại khi đã đăng nhập (tên khách đè logo, chữ *Giỏ* xuống 2 dòng), đã sửa trong `theme.css`, nay `?v=4`. Còn chưa rà: chi tiết báo giá của khách (tài khoản `User` chưa có báo giá), trang đặt yêu cầu bảo hành (cần mở từ đơn đã giao).
- **Phát hiện ngoài giao diện (chưa sửa, ghi ở CLAUDE.md mục 0.1.2):** `/admin/products/create`, `/admin/posts/create` ra 404 (URL đúng là `/new`); Ctrl+K gõ `don` không ra *Đơn hàng* (tìm không bỏ dấu); trang chi tiết yêu cầu thu cũ hiện ảnh đồ cũ là ô đỏ trơn (dữ liệu thử, không phải ảnh thật); file `quill` có liên kết xanh `#06c` ở hộp chèn liên kết.

### 15/12/2026 – F6 Danh sách yêu thích + cập nhật CSDL máy Nhật (Claude, phần của Nhật)
- **Nhánh:** `nhat/f5-f7-hoan-thien`, tạo từ `main` mới nhất (`13e407c`, đã có F8, F9, F10, F12, F13). Mục 0.1.1 số 1 đã ✅.
- **CSDL:** không đổi cấu trúc (bảng `wishlists` khóa chính `user_id` + `product_id` có sẵn). Máy Nhật đang dùng CSDL bản 08/12 nên tạo lại theo `FurnitureShop.sql` + `SeedData.sql`; CSDL cũ được giữ dưới tên `FurnitureShop_cu_1512`. Gặp bẫy đổi tên CSDL (file vật lý trùng tên, script tạo bảng vào `master`): đã xóa 44 bảng tạo nhầm trong `master`, ghi cách làm đúng ở README mục 2.1 và CLAUDE.md mục 5.3.
- **Nghiệp vụ:** `WishlistService` (`productIds`, `list`, `toggle`, `remove`). Chỉ thích được sản phẩm khách xem được (cùng điều kiện trang `/products`); tối đa 100 sản phẩm / khách (`error.wishlist.full`); sản phẩm đã ngừng bán vẫn hiện trong danh sách để khách tự bỏ.
- **Giao diện:** nút trái tim `product/_fav.jspf` (thẻ sản phẩm bọc trong `div.pcard` vì form không được nằm trong thẻ `a`; trang chi tiết có nút *Yêu thích / Đã thích*); `/account/wishlist` dùng lại khung `.cart-line`, chọn phiên bản (phiên bản hết hàng bị khóa) rồi *Thêm vào giỏ* qua `POST /cart/add`; mục menu tài khoản + *Yêu thích (n)* ở menu đầu trang. 21 khóa i18n mới mỗi file (`wishlist.*`, `error.wishlist.*`), 2 file khớp nhau (2337 dòng).
- **Sửa thêm sau khi chạy lại toàn bộ F5–F7 + cho thuê:** trang thanh toán hiện mã giảm giá viết hoa (khách gõ `lucky10` trước đây hiện nguyên chữ thường; `OrderService.summarize`); README sửa quyền `/admin/rentals/items` thành *STAFF xem, ADMIN sửa* (đúng với code).
- **Kiểm thử:** xem mục *Kiểm tra đã chạy* cuối file.

### 14/12/2026 – F13 Thu cũ đổi mới (Huy)
- **Kế hoạch:** `docs/plans/trade-in.md` (mục 0.1.1 số 8, đã ✅). Đặc tả F13 nằm ở mục 5 `HomeNest_Spec.md`.
- **CSDL:** không đổi. Dùng `trade_in_types`, `trade_in_requests`, `used_items` và cột `coupons.source` đã có trong `FurnitureShop.sql`; khung giá mẫu 8 loại ở `SeedData.sql`. Không cần tạo lại CSDL.
- **Khách:** `/trade-in` (4 bước, bảng khung giá đang bật, nút *Gửi yêu cầu thu* đưa tới đăng nhập); `/account/trade-ins/new` (1–5 ảnh, mô tả, SĐT, mang tới showroom hoặc nhân viên tới nhận tại địa chỉ trong sổ); `/account/trade-ins` (danh sách, 10 / trang); `/account/trade-ins/view?id=` (chi tiết, sửa loại / tình trạng khi chưa phân loại, hủy khi NEW / SCHEDULED, đồng ý hoặc từ chối giá, mã giảm giá có nút *Chép mã*).
- **AI phân loại:** AI chỉ chọn loại đồ trong khung và tình trạng A–D, không đặt giá; giá dự kiến lấy từ khung. Khi AI chưa sẵn sàng (chưa có key, hoặc tạm ngừng 60 giây) form hiện 2 ô để khách tự chọn. Khi AI lỗi giữa chừng, yêu cầu vẫn được lưu ở trạng thái *chưa phân loại*. Không trường hợp nào ra 500.
- **Staff:** `/admin/trade-ins` (tab trạng thái có số đếm, tìm theo mã / username / email / SĐT); trong chi tiết có hẹn ngày giờ + nhân viên (kiểm trùng bằng `StaffSchedule`), nhận đồ, kiểm tra và chốt giá, từ chối (bắt buộc lý do). Giá chốt luôn = giá khung của (loại, tình trạng) lúc chốt; không có ô nhập giá tay.
- **Admin:** `/admin/trade-ins/prices` (STAFF chỉ xem; ADMIN thêm / sửa / bật tắt / xóa, loại đã có yêu cầu thì chỉ tắt). `/admin/trade-ins/stock`: kho đồ cũ, *Đã thu* → *Tái chế* hoặc *Thanh lý* (ghi giá thanh lý). Kho cũ không đi qua `ProductCatalog.adjustStock`.
- **Đồng ý giá:** cùng 1 transaction, phát mã `THUCU-XXXXXXXX` (1 lần, hạn 90 ngày, giảm đúng giá chốt, `source = TRADE_IN`) và chuyển kho cũ sang *Đã thu*. Giá 0 đ thì hoàn tất, không phát mã. Từ chối giá: kho cũ sang *Trả khách*.
- **EJB:** `TradeInService` (@Stateless) và `TradeInServiceLocal`. Gọi AI **ngoài transaction** theo mẫu 3 bước của F8 (lưu yêu cầu → gọi AI → lưu kết quả; lỗi AI chỉ ghi log). Mã yêu cầu `TC…` qua `ShopUtil.nextCode`.
- **Email:** `util/TradeInMail` báo khách khi được hẹn ngày nhận, có giá chốt, bị từ chối.
- **File tạo mới:**
  - EJB: `entity/TradeInRequest`, `entity/TradeInType`, `entity/UsedItem`; `dto/TradeInForm`, `dto/TradeInTypeForm`; `service/TradeInService`, `service/TradeInServiceLocal`.
  - Web: `controller/TradeInServlet`, `controller/AccountTradeInServlet`, `controller/admin/AdminTradeInServlet`, `util/TradeInMail`; JSP `tradein/` (`intro`, `_grades`, `_status`), `account/tradein-list|tradein-new|tradein-view`, `admin/trade-ins/` (`list`, `view`, `prices`, `price-form`, `stock`); `assets/css/tradein.css`, `assets/js/tradein.js`.
- **File của Nhật đã sửa (EDIT2 @huy):**
  - `entity/Coupon`: thêm cột `source` (`MANUAL` / `TRADE_IN` / `EVENT`, mặc định `MANUAL`) và hằng cho 3 giá trị đó.
  - `service/CouponService`, `service/CouponServiceLocal`: thêm `issuePersonal(userId, prefix, amount, validDays, description)` (tiền tố `THUCU` → `TRADE_IN`, `LUCKY` → `EVENT`; mã dạng `PREFIX-8 ký tự`, không trùng). Mã do hệ thống phát: Admin không sửa được (`error.coupon.autoLocked`), xóa thì chỉ tắt. `apply` kiểm mã `TRADE_IN` không dùng chung với mã khác trên 1 đơn (kiểm theo `source`, không theo tiền tố).
- **File khác đã sửa:** `persistence.xml` (thêm 3 entity); `site-header.jspf`, `account/_nav.jspf`, `admin/_sidebar.jspf` (ghi chú `@huy` trong comment đầu file, chưa có khối EDIT; 3 mục menu quản trị ở nhóm *Dịch vụ*); 2 file i18n.
- **i18n:** thêm 181 khóa mỗi file (`tradein.*` 148, `error.tradein.*` 27, `error.coupon.*` 3, `nav.*` 3); 2 file khớp, tổng 2200 khóa mỗi file.
- **Kiểm thử:** xem mục *Kiểm tra đã chạy* cuối file.
- **Giới hạn và việc cần kiểm lại:**
  - Dữ liệu thử trên localhost (`ti_user2`..`ti_user8`, `TC20261214-0001`..`0019`, `OD20261214-0001`..`0005`) không đưa lên repo; tạo lại CSDL trước khi demo.
  - Ảnh đồ cũ của yêu cầu bị hủy / từ chối vẫn nằm trong thư mục ảnh tải lên.
  - Hẹn giờ kiểm tra trùng bằng `StaffSchedule` (thu đồ chiếm ±90 phút).
- **Việc phụ ghi lại cho 0.1.2:** tự hết hạn giá chốt; gợi ý mã thu cũ ở trang thanh toán; khối trên trang chủ; thống kê kho cũ ở Dashboard; dọn ảnh đồ cũ bị hủy / từ chối (đã ghi ở `CLAUDE.md` mục 0.1.2).

### 14/12/2026 – F8 Tư vấn nội thất bằng AI (Huy)
- **Kế hoạch:** `docs/plans/f8-ai-consultant.md` (mục 0.1.1 số 7, đã ✅). Quyết định chốt ở mục 9 và cuối kế hoạch (SSL chốt 14/12).
- **CSDL:** không đổi. Dùng `ai_sessions`, `ai_messages` có sẵn; không cần tạo lại CSDL.
- **Khách** (đăng nhập): `/account/advisor/new` mở phiên (nhóm không gian bắt buộc, diện tích, ngân sách, phong cách, số người, câu hỏi); `/account/advisor/view?id=` chat bằng fetch, không tải lại trang; `/account/advisor` lịch sử của mình, 10 phiên / trang, không có nút xóa; *Thêm tất cả vào giỏ* cho từng câu trả lời.
- **Dự phòng:** `/account/advisor/quick` và khối dự phòng trong chat. Khi chưa đặt key, AI lỗi, quá giờ hoặc hết lượt thì hiện dòng "Trợ lý AI tạm ngừng, đây là gợi ý theo bộ lọc", form chọn nhanh và thẻ sản phẩm lấy từ `ProductCatalog.searchForAdvice`. Không báo lỗi 500. Gợi ý dự phòng không ghi vào `ai_messages`.
- **Staff / Admin:** `/admin/ai-sessions` (chỉ xem): tìm theo tiêu đề / username / email, lọc nhóm, xem hội thoại.
- **Lối vào:** link *Tư vấn AI* trên header (máy tính và điện thoại). Khối *Trợ lý chọn đồ* ở trang chủ thành form thật.
- **EJB:** `AiService` (@Stateless) và `AiServiceLocal`. Gọi AI **ngoài transaction** (lưu câu hỏi → gọi AI → lưu câu trả lời; lỗi thì xóa câu hỏi, không trừ lượt). `util/AiClient` là lớp gọi Chat Completions dùng chung, Thu cũ đổi mới dùng lại (gửi được ảnh). AI chỉ chọn `variantId` có trong danh sách server gửi; tên, giá, ảnh đọc từ CSDL.
- **Cấu hình:** JVM option `homenest.ai.baseUrl`, `homenest.ai.model`, `homenest.ai.mock`. Key đọc từ biến môi trường `HOMENEST_AI_KEY`, không đặt bằng JVM option (GlassFish ghi giá trị JVM option vào `server.log`). Mặc định: Google Gemini gói miễn phí, model `gemini-3.1-flash-lite`. Hướng dẫn ở `README.md` mục 2.4.
- **Giới hạn:** 5 phiên / ngày / khách, 20 câu / phiên, 500 ký tự / câu, 300 câu trả lời AI / ngày toàn hệ thống, chờ tối đa 30 giây, khoảng 1500 token trả lời. Sau một lỗi AI, 60 giây sau không gọi AI nữa.
- **File tạo mới:**
  - EJB: `util/AiClient`, `dto/AiForm`, `dto/AiSuggestion`, `dto/AiTurn`, `dto/AiPicks`, `service/AiService`, `service/AiServiceLocal`.
  - Web: `controller/AdvisorServlet`, `controller/admin/AdminAiSessionServlet`; JSP `advisor/` (`new`, `chat`, `list`, `quick`, `_turn`, `_message.jspf`, `_cards.jspf`, `_fallback.jsp`, `_fallback.jspf`), `admin/ai-sessions/` (`list`, `view`); `assets/css/advisor.css`, `assets/js/advisor.js`.
- **File sửa của F8 (Huy):** `entity/AiSession`, `entity/AiMessage` (khối EDIT1 @huy); `service/AppointmentService` (F11, khối EDIT2 @huy: bỏ ghi chú TODO cũ trong `requestQuote`).
- **File người khác đã sửa** (báo người phụ trách):
  - `dto/RatingSummary` (EDIT1 @vy) và `service/ReviewServiceLocal` (EDIT2 @vy): hàm tính điểm chuyển từ `ReviewServiceLocal.toSummary` sang `RatingSummary.of`, vì interface `@Local` không có hàm `static`. `service/ReviewService` (F10, Vy) chỉ đổi 1 dòng gọi `RatingSummary.of`, **chưa có khối EDIT mới**. `controller/ProductServlet` (Đăng, F10 của Vy): khối EDIT4 @vy.
  - `site-header.jspf`, `account/_nav.jspf`, `admin/_sidebar.jspf`, `home.jsp`, `assets/js/home.js`: ghi chú `@huy` trong comment đầu file, chưa có khối EDIT (cùng cách F9 / F12 đã làm). Báo Đăng nếu có đụng `_sidebar.jspf`.
- **i18n:** thêm 65 khóa mỗi file (`ai.*`, `error.ai.*`); tổng 2021 khóa mỗi file, 2 file khớp.
- **Kiểm thử:** xem mục *Kiểm tra đã chạy* cuối file.
- **Giới hạn và việc cần kiểm lại:**
  - Gói miễn phí của Google dùng nội dung chat để cải tiến sản phẩm: **chỉ dùng dữ liệu demo**.
  - AI có thể chọn tổng vượt ngân sách. Hệ thống chỉ cảnh báo, không chặn.
  - Gợi ý dự phòng không lưu vào lịch sử: khi AI lỗi, câu hỏi không còn trong `ai_messages`.
  - Không xóa được phiên tư vấn (theo đặc tả).
  - Tên sản phẩm "Bàn ăn gỗ óc chó 6 ghế" dễ khiến AI gợi ý thêm 6 ghế: báo Đăng đổi tên.
  - `docs/plans/trade-in.md` kịch bản 25 còn dùng option `homenest.ai.timeout` đã bỏ: đổi sang `[mock:timeout]` khi làm Thu cũ đổi mới.
  - `docs/HomeNest_Prompts_Agents.md` (khoảng dòng 228) còn ghi đặt key bằng JVM option `homenest.ai.apiKey`: cần sửa cho khớp.
  - Chưa thử trên điện thoại thật.
  - Chữ trả lời AI chưa xuống dòng đúng như mong muốn. `advisor.css` đã có `white-space: pre-line` cho `.ai-txt`, cần kiểm lại trên trình duyệt.
  - System prompt đã rút gọn, khoảng 115 từ (đếm `wc -w`, gồm cả mẫu JSON).
- **Việc phụ ghi lại cho 0.1.2:** trang Admin hiện trạng AI; lưu gợi ý dự phòng; khách xóa / đổi tên phiên; nút *Hỏi lại*; chat xuống dòng; `searchForAdvice` xếp theo giá tăng dần (Đăng).

### 13/12/2026 – F9 Báo giá B2B (Huy, đứng tên Vy)
- **Kế hoạch:** `docs/plans/f9-quotes.md` (mục 0.1.1 số 6, đã ✅). Quyết định đã chốt 12/12 ở mục 9 của kế hoạch.
- **CSDL:** không đổi trong đợt này. Cấu trúc F9 (`appointment_id`, `access_token`, `reject_reason`, 4 cột giao hàng, `email` NULL + `ck_qr_email`, `ck_qr_delivery`, `ux_qr_appt`) đã nằm ở PR `huy/db-f12-f9-f13`. Repo có `.gitattributes` ép LF.
- **Khách:** `/quotes/new` cho cả khách vãng lai lẫn người đã đăng nhập (đăng nhập thì điền sẵn họ tên, email, SĐT). Gửi xong có mã `QR…` và email xác nhận (không có link). Có ô ẩn `website` chống bot (điền thì báo thành công giả, không lưu) và 1 yêu cầu / 60 giây / phiên. Xem báo giá bằng link `/quotes/view?code=&t=` (token 32 byte, CSDL chỉ lưu SHA-256, trang có `no-referrer`); Đồng ý / Từ chối (lý do không bắt buộc). Đã đăng nhập: `/account/quotes` và `/account/quotes/view?id=` (chỉ báo giá của mình).
- **Staff / Admin:** `/admin/quotes` (STAFF + ADMIN): tab trạng thái có số đếm, tìm theo mã / công ty / liên hệ / email / SĐT; tạo tay `/admin/quotes/new`. Khi `NEW`: sửa thông tin, soạn dòng báo giá (biến thể đang bán, SL 1–9999, giá báo từ 1 đến giá lẻ, tối đa 30 dòng, không trùng), gửi (hạn mặc định +14 ngày, tối đa 90), từ chối (lý do bắt buộc). Báo giá lại từ `QUOTED` / `EXPIRED` / `REJECTED`. Khi `ACCEPTED`: chuyển thành đơn (nhập người nhận, SĐT, tỉnh, địa chỉ chi tiết).
- **Giảm sâu:** tổng báo thấp hơn giá lẻ quá 20 % thì chỉ ADMIN gửi được (chặn ở EJB). Thông báo hiện % thật, làm tròn lên 1 số lẻ (`CEILING`), nên không hiện 20,0 % khi thực tế trên 20 %.
- **Hết hạn:** `@Schedule(minute = "5", hour = "*", persistent = false)` đổi `QUOTED` quá hạn thành `EXPIRED`, rồi xóa cache EclipseLink. Vẫn kiểm khi đọc và khi khách đồng ý.
- **EJB:** `QuoteService` và `QuoteServiceLocal` (bỏ bản khung): submit, update, saveLines, send, reopen, decline, respondMine / respondByToken, convert, expireOverdue. `createFromAppointment(appointmentId)` tạo yêu cầu `NEW` điền sẵn từ lịch khảo sát `HOME_VISIT` đã hoàn tất (giữ chữ ký; nút ở `/admin/appointments/view`; mỗi lịch tối đa 1 báo giá).
- **Chuyển thành đơn:** `QuoteService.convert` + `OrderService.createFromQuote(Long)` (giữ chữ ký) chạy cùng 1 transaction: đơn `PENDING` COD, giá theo báo giá, phí giao 0, trừ kho qua `adjustStock`. Khách vãng lai được gắn tài khoản qua `UserService.findOrCreateCustomer`. Thiếu kho thì rollback, báo giá vẫn `ACCEPTED`.
- **Hàm dùng chung đã chuyển:** `TextUtil.randomToken` / `sha256` (từ `UserService`), `WebUtils.baseUrl` (từ `ForgotPasswordServlet`).
- **Email:** `web/util/QuoteMail`: báo đã nhận, gửi báo giá, từ chối, đã thành đơn, khách trả lời (gửi cho Staff phụ trách).
- **File mới:** `dto/QuoteForm`, `dto/QuoteLine`, `dto/QuoteDelivery`; `controller/QuoteServlet`, `controller/AccountQuoteServlet`, `controller/admin/AdminQuoteServlet`; `web/util/QuoteMail`; JSP `quote/` (`new`, `view`, `_detail`, `_fields`), `account/quotes`, `account/quote-view`, `admin/quotes/` (`list`, `view`, `form`); `assets/css/quote.css`, `assets/js/quote-form.js`.
- **File sửa:** `entity/QuoteRequest`, `entity/QuoteItem` (khối EDIT1 @vy); `service/QuoteService`, `QuoteServiceLocal`; `service/OrderService` (Nhật, khối EDIT @vy: viết `createFromQuote`, tách `newItem` nhận đơn giá, vẫn chụp `warrantyMonths`); `service/UserService` và `controller/ForgotPasswordServlet` (Huy F1, khối EDIT @vy, chỉ chuyển hàm dùng chung); `controller/admin/AdminAppointmentServlet` và `admin/appointments/view.jsp` (Huy F11, khối EDIT @vy: flash dùng mã báo giá, nút xem báo giá đã tạo); `util/TextUtil`, `web/util/WebUtils`; `account/_nav.jspf`, `common/site-header.jspf`, `admin/_sidebar.jspf` (menu thật, có ghi chú @vy ở đầu file); 2 file i18n.
- **Người khác cần biết:** báo Nhật (`OrderService`: `createFromQuote` và `newItem`). Báo Đăng nếu có đụng `_sidebar.jspf`.
- **i18n:** thêm 134 khóa mỗi file (`quotes.*`, `error.quote.*`, `mail.quote.*`); đổi 1 khóa `appt.flash.quoted` thành "Đã tạo yêu cầu báo giá {0}.". 2 file khớp nhau.
- **Kiểm thử (theo báo cáo coder, Playwright + SQL trên GlassFish `http://localhost:8080/furniture`, 13/12):** 34 kịch bản mục 8 của kế hoạch đạt, gồm hết hạn (sửa `valid_until` rồi chạy timer) và sửa thông báo giảm sâu thành 20,3 %. Huy thử tay 5 bước đạt ngày 13/12.
- **Giới hạn và việc cần kiểm lại:**
  - (a) Giới hạn 1 yêu cầu / 60 giây tính theo phiên, không theo IP; chưa có CAPTCHA.
  - (b) Báo giá tạo từ lịch của khách vãng lai thiếu email (bảng `appointments` không lưu email). Staff phải bổ sung email ở form sửa trước khi gửi.
  - (c) Khách vãng lai nhập email của người khác thì đơn sẽ vào tài khoản của email đó. Staff **phải gọi xác nhận** trước khi chuyển đơn.
  - (d) Ô ẩn chống bot trả thành công giả, nên bot không biết mình bị chặn.
  - (e) Ngoài lỗi từng ô còn có banner chung "Dữ liệu chưa hợp lệ" (chưa gọn).
  - (f) Còn comment TODO cũ trong `AppointmentService.requestQuote` nói `QuoteService` là bản khung, nay đã làm. Cần xóa comment đó.
  - (g) Cache EclipseLink: sửa SQL phải redeploy.
  - (h) Kịch bản 31 (hết hạn) trong kế hoạch ghi "cần người dùng thử bằng SSMS". Báo cáo coder ghi đạt, nên người nhóm chạy lại một lần.
- **Việc phụ ghi lại cho 0.1.2:** xuất PDF báo giá; email nhắc sắp hết hạn; nhãn *Đơn từ báo giá* ở `/admin/orders/view`; CAPTCHA; tab *Cần Admin duyệt*; khách tự chọn địa chỉ giao.

### 13/12/2026 – F12 Bảo hành & lắp đặt (Huy, đứng tên Vy)
- **Kế hoạch:** `docs/plans/f12-warranty.md` (mục 0.1.1 số 5, đã ✅). Quyết định đã chốt 12/12 ở mục 9 của kế hoạch. CSDL làm ở PR `huy/db-f12-f9-f13` (đợt này không đổi cấu trúc).
- **Khách:** ở `/account/orders/view?id=` có link *Yêu cầu bảo hành* cạnh từng món đã giao (đơn `DELIVERED`, `RETURN_REQUESTED`). Form `/account/warranty/new?item=`: loại Sửa chữa / Bảo trì / Lắp đặt, mô tả tối đa 2000 ký tự, tối đa 5 ảnh, địa chỉ làm việc trong sổ địa chỉ, ngày mong muốn (không bắt buộc). Hạn bảo hành = ngày giao + `order_items.warranty_months` (chụp lúc mua); quá hạn hoặc sản phẩm 0 tháng thì *có tính phí*. Món đang có yêu cầu chưa xong thì không gửi thêm.
- **Trang của khách:** `/account/warranty` (danh sách, phân trang) và `/account/warranty/view?id=` (thanh tiến độ, kỹ thuật viên, giờ hẹn, phí, kết quả). Khách hủy khi còn `NEW` → `CANCELLED`, giữ ảnh.
- **Quản trị `/admin/warranty`** (STAFF, ADMIN): 7 tab có số đếm, tìm, lọc loại / kỹ thuật viên. Phân công, đổi giờ, bắt đầu, hoàn tất (nhập phí nếu có tính phí), từ chối (lý do bắt buộc). Bật menu *Bảo hành & lắp đặt*.
- **Vòng đời:** `NEW` → `ASSIGNED` → `IN_PROGRESS` → `DONE`; `REJECTED` (từ NEW / ASSIGNED / IN_PROGRESS); `CANCELLED` (khách, khi còn NEW).
- **Quy tắc mới:** *Bắt đầu xử lý* và *Hoàn tất* chỉ làm được khi đã tới giờ hẹn (`scheduled_at`, so tới phút, `WarrantyClaim.isStarted()`). Nút bị khóa kèm dòng giải thích; POST thẳng cũng bị chặn (*Chưa tới giờ hẹn.*). Giống F11 `Appointment.isStarted()`.
- **Chống trùng giờ nhân viên:** `util/StaffSchedule.isBusy` dùng chung cho F11, F12, F13. Khoảng chặn lấy khoảng lớn hơn: lịch hẹn ±60 phút, bảo hành ±120 phút, thu đồ cũ ±90 phút. `AppointmentService` (F11) gọi hàm này, bỏ `STAFF_GAP_MINUTES` và `staffBusy`.
- **EJB:** `WarrantyService` / `WarrantyServiceLocal` (mới, 12 hàm theo đặc tả mục 5.1). `WarrantyClaim`: 2 named query, `isOpen`, `isStarted`, hàm đọc cho JSP. `OrderItem`: `getWarrantyUntil`, `isUnderWarranty`, `getWarrantyUntilText`. `util/JsonUtil` (mới, dùng chung với F10 `ReviewService` và `Review`). `dto/WarrantyForm` (mới).
- **Email:** `web/util/WarrantyMail` gửi khi phân công, đổi lịch, hoàn tất, từ chối. Bỏ qua nếu khách không có email.
- **File mới:** `controller/AccountWarrantyServlet`, `controller/admin/AdminWarrantyServlet`; JSP `account/warranty`, `account/warranty-form`, `account/warranty-view`, `admin/warranty/list`, `admin/warranty/view`; `assets/css/warranty.css`; `dto/WarrantyForm`, `service/WarrantyService(Local)`, `util/JsonUtil`, `util/StaffSchedule`, `web/util/WarrantyMail`.
- **File sửa:** `entity/WarrantyClaim` (khối EDIT1 @vy); `service/AppointmentService` (F11, khối EDIT1 @vy, dùng `StaffSchedule`); `service/ReviewService`, `entity/Review` (F10, khối EDIT @vy, dùng `JsonUtil`); `entity/OrderItem` (Nhật, khối EDIT1, EDIT2 @vy, thêm 3 hàm hạn bảo hành); `account/order-view.jsp` (Nhật, link *Yêu cầu bảo hành*, ghi chú @vy ở đầu file); `account/_nav.jspf`, `common/site-header.jspf`, `admin/_sidebar.jspf` (file chung, thêm link); `database/SeedData.sql` (đợt này thêm địa chỉ mặc định ở Cần Thơ cho `User`); 2 file i18n.
- **Người khác cần biết:** báo Nhật (`OrderItem`, `order-view.jsp`). Báo Đăng nếu có đụng `_sidebar.jspf`.
- **i18n:** 1820 khóa mỗi file, 2 file khớp nhau. Nhóm `warranty.*`, `error.warranty.*`, `mail.warranty.*` có 110 khóa mỗi file. Sửa câu 2 khóa có sẵn `error.appt.staffBusy`, `error.appt.staffBusyNewTime` (giờ có thể bận vì việc bảo hành hoặc thu đồ cũ).
- **CSDL:** không đổi trong đợt này. Muốn có địa chỉ mẫu của `User` thì cả nhóm tạo lại CSDL bằng `FurnitureShop.sql` rồi `SeedData.sql`.
- **Kiểm thử (theo báo cáo coder, Playwright + SQL trên GlassFish `http://localhost:8080/furniture`, 13/12):** 36 kịch bản mục 8 của kế hoạch đạt. Kiểm lại F10 (đánh giá có ảnh sau `JsonUtil`) và F11 (xác nhận, đổi giờ, hủy, chặn trùng giờ sau `StaffSchedule`). Coder đã sửa lỗi cho phép hoàn tất trước giờ hẹn rồi chạy lại luồng đủ. Huy thử tay ngày 13/12 đạt.
- **Giới hạn và việc cần kiểm lại:**
  - Chưa thử: ảnh > 5 MB, file `.jpg` giả, gửi email SMTP thật (chỉ ghi `server.log`), đường đếm lịch thu cũ trong `StaffSchedule` (chưa có entity và dữ liệu thu cũ).
  - Nhánh *Hoàn tất có phí* chưa chạy lại sau khi sửa kiểm giờ hẹn.
  - Kịch bản 31 và 36 của kế hoạch cần chạy SQL Server thủ công; báo cáo coder ghi đạt, nên người chạy lại kiểm.
  - Cache EclipseLink: sửa SQL phải redeploy.
  - Còn vài dòng > 80 ký tự trong `WarrantyService`, `StaffSchedule`, `AdminWarrantyServlet`, `AccountWarrantyServlet` (chuẩn CUSC, cần rà).
  - `_nav.jspf`, `site-header.jspf`, `_sidebar.jspf` chưa có khối EDIT, chỉ có dòng thêm; cần thêm khối EDIT @vy theo chuẩn.
- **Việc phụ ghi lại cho 0.1.2:** yêu cầu bảo hành ở `/admin/orders/view`; trang *Việc của tôi* cho kỹ thuật viên và lịch tuần; email theo ngôn ngữ của khách; số yêu cầu mới / quá hạn trên dashboard.

### 13/12/2026 – PR CSDL F12 + F9 + F13 (Huy)
- **CSDL:** `database/FurnitureShop.sql` 44 bảng (41 + 3 bảng thu cũ), sửa thẳng, không có `Patch_*.sql`.
  - `order_items.warranty_months` NOT NULL (không DEFAULT), `ck_oi_warranty` 0–120.
  - `warranty_claims`: thêm trạng thái `CANCELLED` (`ck_wc_status`, `ck_wc_assign`); unique `ux_wc_open` (mỗi món chỉ 1 yêu cầu đang mở).
  - `quote_requests`: `email` nới thành NULL; thêm 7 cột (`appointment_id`, `access_token`, `reject_reason`, `receiver_name`, `receiver_phone`, `province`, `shipping_address`); `ck_qr_email`, `ck_qr_delivery`, FK `fk_qr_appt`, unique `ux_qr_appt`, `ix_qr_status`, `ix_qr_user`.
  - Bảng mới `trade_in_types` (khung giá A/B/C/D), `trade_in_requests`, `used_items` (kho cũ), có `ix_tir_staff` để đếm lịch thu đồ.
  - `coupons.source` (`MANUAL` / `TRADE_IN` / `EVENT`, mặc định `MANUAL`, `ck_coupons_source`).
  - `database/SeedData.sql`: khối F10 thêm `warranty_months` cho `order_items`; 4 yêu cầu bảo hành mẫu `BH20261125-0001` (DONE), `BH20261201-0001` (CANCELLED), `BH20261205-0001` (ASSIGNED), `BH20261210-0001` (NEW); tài khoản `User` đổi tên thành *Nguyễn Văn An*; khối mới 8 loại thu cũ (SOFA … CHAIR).
- **EJB:** sửa 3 file của người khác, đều có khối EDIT:
  - `entity/OrderItem` (EDIT1, `@vy`): thêm `warrantyMonths` + getter / setter. Người phụ trách: Nhật.
  - `service/OrderService.newItem` (EDIT2, `@vy`): chụp `warranty_months` của sản phẩm lúc mua. Người phụ trách: Nhật.
  - `service/EventService` (EDIT1, `@huy`): `listCoupons()` chỉ lấy mã dùng chung (`user IS NULL`); lưu ô quà chặn mã cá nhân bằng `error.event.prizeCoupon`. Người phụ trách: Đăng.
  - Chưa có entity / service cho F12, F9, F13 (đúng kế hoạch: các nhóm đó chỉ viết Java / JSP).
- **Web:** không đổi JSP / servlet.
- **i18n:** không đổi (0 khóa).
- **Ghi thêm:**
  - Mọi thay đổi CSDL của F12, F9, F13 đi qua PR này. Coder F12, F9, F13 chỉ viết Java / JSP.
  - Bỏ `docs/HomeNest_Prompts_Agents.xml` (bản trùng). Reporter so sánh với `origin/main`.
  - Tách nhật ký ra `docs/NhatKy.md`; rút gọn `CLAUDE.md` từ 95.834 byte xuống khoảng 40.000 byte.
- **Kiểm thử:** coder chạy Playwright + SQL trên GlassFish ngày 13/12. Chi tiết ở mục *Kiểm tra đã chạy* cuối file.
- **Việc bắt buộc sau khi merge:** cả nhóm xóa CSDL `FurnitureShop` trong SSMS, chạy `database/FurnitureShop.sql` rồi `database/SeedData.sql`. Mất dữ liệu thử cũ. Mọi nhánh đang mở phải merge `main` trước khi đặt hàng. Báo Nhật (`OrderItem`, `OrderService`) và Đăng (`EventService`).
- **Dữ liệu thử còn trong CSDL máy Huy (không commit):** đơn `OD20261213-0002` (đã hủy) và `OD20261213-0001`; mã `TESTM1`, `TEST10`, `PRUSER`; 1 địa chỉ và 1 lượt quay của `User`; sản phẩm 47 (Đèn bàn gốm Hội An) đang 36 tháng (gốc 12).

### 13/12/2026 – F10 Đánh giá sản phẩm (Huy, đứng tên Vy)
- **Kế hoạch:** `docs/plans/f10-reviews.md` (mục 0.1.1 số 3, đã ✅). Quyết định đã chốt 12/12 ở mục 9 của kế hoạch. Không đổi cấu trúc CSDL (bảng `reviews` đã có sẵn).
- **Khách:** ở `/account/orders/view?id=` có nút *Viết đánh giá* cạnh từng món đã giao (đơn `DELIVERED`, `RETURN_REQUESTED`, `RETURNED`). Món đã đánh giá hiện *Đã đánh giá ★n* (+ *Đang bị ẩn* nếu Admin ẩn). Dải đầu đơn nhắc số món còn lại; `/account/orders` có nhãn *Chờ đánh giá (n)*. Form `/account/reviews/new?item=`: 1–5 sao, nhận xét tối đa 2000 ký tự, tối đa 5 ảnh, mỗi ảnh ≤ 5 MB, lưu `/uploads/reviews/`. Không sửa, không xóa đánh giá.
- **Trang sản phẩm `/products/{slug}`:** điểm trung bình (làm tròn xuống, 1 số lẻ) + số lượt, thanh đếm 5→1 sao (lọc `?stars=`), 5 đánh giá / trang (`rpage`), nút *Viết đánh giá* nếu khách có món đã giao chưa đánh giá. Tên người đánh giá che bằng `TextUtil.maskName`. Không có họ tên thì hiện *Khách hàng*.
- **Admin `/admin/reviews`:** STAFF xem, tìm, lọc sao / trạng thái (20 dòng / trang). ADMIN ẩn / hiện; STAFF gửi POST thẳng bị 403. Bật menu *Đánh giá*.
- **Điểm trung bình:** `ReviewService.summary` chạy 1 query `GROUP BY rating` (chỉ `VISIBLE`), Java tính trung bình. Trang sản phẩm dùng lại mảng đếm đó cho nút lọc sao, không gọi `summary` thêm. `AVG` trong JPQL không dùng (trả số nguyên với cột `TINYINT`).
- **EJB:** `ReviewService` và `ReviewServiceLocal` (hết bản khung): `starCounts`, `toSummary`, `listForProduct`, `prepare`, `create`, `mapByOrder`, `pendingByOrders`, `pendingItemForProduct`, `search`, `setHidden`. `Review`: 3 named query, `getImageList`, `getCreatedAtText`, `getReviewerName`, `isHidden`. `TextUtil.maskName` (mới). `Uploads.saveAll` (mới, lưu nhiều ảnh, lỗi thì xóa ảnh vừa lưu).
- **File mới:** `controller/AccountReviewServlet`, `controller/admin/AdminReviewServlet`; JSP `account/review-form`, `product/_reviews.jspf`, `admin/reviews/list`, `common/_stars.jspf`; `assets/css/review.css`.
- **File sửa:** `entity/Review`, `service/ReviewService(Local)`, `util/TextUtil`, `web/util/Uploads`, `admin/_sidebar.jspf` (menu Đánh giá), `database/SeedData.sql`, 2 file i18n.
- **File người khác đã sửa (đã có khối EDIT @vy hoặc ghi chú @vy; báo người phụ trách):**
  - Nhật: `AccountOrderServlet` (EDIT1, EDIT2), `account/order-view.jsp`, `account/orders.jsp` (ghi chú @vy).
  - Đăng: `ProductServlet` (EDIT2, EDIT3), `product/detail.jsp` (ghi chú @vy, không có khối EDIT). Đăng rà lại khi sửa tiếp trang này.
- **i18n:** thêm 52 khóa (`reviews.*` 46, `error.review.*` 6) mỗi file; 1712 khóa mỗi file, 2 file khớp.
- **CSDL:** không đổi cấu trúc. `database/SeedData.sql` thêm khối `-- F10 Danh gia mau`: 3 đơn `DELIVERED` (COD) của `User` (`OD20261120-0001`, `OD20261124-0001`, `OD20261129-0001`) và 7 đánh giá (6 `VISIBLE`, 1 `HIDDEN`, không có ảnh). **Cần tạo lại CSDL ở lần chung sau PR CSDL `huy/db-f12-f9-f13`.**
- **Kiểm thử (theo báo cáo coder, Playwright trên GlassFish `http://localhost:8080/furniture`):** 31/31 kịch bản mục 8 của kế hoạch đạt, 6 mục sửa thêm đạt, sao làm tròn xuống đạt. Huy thử tay luồng chính ngày 13/12.
- **Giới hạn và việc cần kiểm lại:**
  - Chưa thử: ảnh > 5 MB, file `.jpg` giả, 2 khách khác nhau cùng đánh giá. Tên rỗng hiện *Khách hàng* chỉ kiểm bằng javac. Seed không có ảnh mẫu.
  - Che tên: Huy đổi quy tắc ngày 13/12 thành 5 ký tự đầu + `..` + ký tự cuối (tên 2–6 ký tự: ký tự đầu + `..` + cuối; VD `Nguyen Van A` → `Nguye..A`, `Minh` → `M..h`), thay cho `Nguyễn V. A.` ban đầu; kế hoạch mục 5.4 và kịch bản 28, 31 đã sửa theo.
  - Sao làm tròn xuống dùng `fn:substringBefore(rating.average += '.', '.')`: `+=` là toán tử nối chuỗi của EL 3.0 (Jakarta EL), đã chạy trên GlassFish.
  - `AccountReviewServlet` mượn `AccountAppointmentServlet.firstError`; nên gom ra `WebUtils` khi rảnh.
- **Ghi thêm:**
  - Quy trình dây chuyền 12/12 (coder tự test GlassFish): `docs/HomeNest_Prompts_Agents.md` mục 1.
  - Đã chép đặc tả F13 *Thu cũ đổi mới* vào `HomeNest_Spec.md` (mục 4, 5, 6, 7).
  - Đã có kế hoạch chốt cho #5 F12, #6 F9, #7 F8, #8 Thu cũ đổi mới (`docs/plans/f12-warranty.md`, `f9-quotes.md`, `f8-ai-consultant.md`, `trade-in.md`) và PR CSDL (`docs/plans/db-f12-f9-f13.md`).

### 10/12/2026 – F10 gắn không gian + sản phẩm vào bài, sửa /admin/spaces, trình soạn bài (Huy, đứng tên Vy)
- **Làm từ 09/12, chạy thật 10/12.** Kế hoạch: `docs/plans/f10-post-links.md` (mục 0.1.1 số 2, đã ✅) và `docs/plans/fix-spaces-post-editor.md`. Không đổi CSDL (dùng `posts.space_id`, `post_products` có sẵn).
- **Kiểm thử (Playwright, chạy ngày 10/12 trên GlassFish `http://localhost:8080/furniture`; không phải trưởng nhóm tự bấm):** đạt 18/18 kịch bản mục 8 của `f10-post-links` và 29/29 kịch bản mục 8 của `fix-spaces-post-editor`. Thử XSS qua `fmt:param` (tên sản phẩm, vùng giao, banner, thương hiệu có `&`, không gian, tiêu đề bài, họ tên khách / nhân viên dạng `XSS a"><b>x`): hộp xác nhận và trang hiện nguyên chữ, không sinh thẻ HTML.
- **Giới hạn lần kiểm thử:** dán từ Word chỉ mô phỏng sự kiện paste (chưa dán Word thật); dán ảnh chụp màn hình mô phỏng bằng file PNG; HEIC là file header giả; mã giảm giá và username không thử được XSS vì validation chặn ký tự; sự kiện và showroom chưa thử riêng. Ảnh test: JPG / PNG / BMP / AVIF thật (Pillow), SVG có script, HEIC giả, `.jpg` giả.
- **Gắn không gian + sản phẩm:** form `/admin/posts` có ô không gian (nhóm 3 nhóm, được để trống) và tối đa 8 sản phẩm (gõ tìm, bấm thành thẻ, nút × để bỏ). Sản phẩm đã gắn nhưng nay ẩn có nhãn *Đang ẩn với khách*, vẫn giữ liên kết và không báo lỗi khi lưu. `PostService.apply` kiểm không gian, số lượng và sản phẩm còn bán (`ProductCatalog.findVisible`, mới).
- **Trang khách:** `/posts/{slug}` có nhãn không gian và khối *Sản phẩm trong bài* (thẻ sản phẩm dùng chung, xếp A–Z). `/posts?spaceId=` lọc bài; nút lọc chỉ hiện không gian có bài đã đăng.
- **Sửa `/admin/spaces`:** lưu xong quay về đúng dòng vừa lưu (tô sáng, cuộn tới); sửa nhãn ô ảnh (trước dùng nhầm khóa của showroom); thêm ô tải ảnh từ máy, giữ ô dán link; xóa không gian thì xóa file ảnh đã tải; không gian đang có bài dùng thì bị chặn (`CategoryService.deleteSpace`, dùng `error.catalog.inUse`).
- **`UploadService`:** nhận thêm AVIF và BMP (kiểm theo byte đầu file); từ chối SVG (`error.upload.svg`) và HEIC / HEIF (`error.upload.heic`).
- **Trình soạn bài:** ô *Nội dung* thành Quill 2.0.3 tự host (`assets/vendor/quill/`), nút tải ảnh qua `POST /admin/posts/upload-image`, gửi HTML đã lọc.
- **Menu Không gian (trang khách):** nút *Không gian* trên header máy tính và điện thoại thành menu xổ 3 nhóm, link `/products?spaceId=`, chỉ hiện không gian có sản phẩm khách thấy. `ShopNavFilter` nạp menu và cache 60 giây. Ô *Không gian văn phòng* ở trang chủ thành link thật.
- **Lọc HTML ở cả 2 đầu:** `HtmlUtil.clean` lúc lưu (`PostService.apply`) và lúc hiển thị (`PostServlet`; `AdminPostServlet` khi mở form sửa).
- **Escape `fmt:param`:** 19 JSP (18 file + `admin/posts/list.jsp` làm trước), 34 chỗ bọc `fn:escapeXml` cho tham số là chữ người dùng nhập. Số, ngày, enum giữ nguyên.
- **File mới:** `web/filter/ShopNavFilter.java`; `assets/js/post-form.js`, `assets/js/post-editor.js`, `assets/css/post-editor.css`, `assets/vendor/quill/` (Quill 2.0.3 gồm `quill.js`, `quill.snow.css`, LICENSE).
- **File sửa (EJB):** `ProductCatalog`, `ProductCatalogLocal` (thêm `findVisible`, EDIT @vy); `ProductService` (hằng `PUBLIC` đổi thành package-private, EDIT3 @vy); `CategoryService`, `CategoryServiceLocal` (`listShopSpaces` EDIT @huy; chặn xóa không gian đang dùng EDIT2 @vy); `PostService`, `PostServiceLocal`, `Post` (named query), `PostForm`; `UploadService`, `HtmlUtil` (không có khối EDIT, xem hạn chế).
- **File sửa (Web):** `PostServlet`, `AdminPostServlet` (EDIT @vy); `AdminCategoryServlet` (EDIT @huy, chặn xóa không gian); `admin/posts/form.jsp`, `admin/posts/list.jsp`, `admin/banners/list.jsp`; `admin/spaces/list.jsp`, `home.jsp`, `common/site-header.jspf`; `post/list.jsp`, `post/view.jsp`; `assets/css/admin.css`, `home.css`.
- **File người khác đã sửa để escape `fmt:param` (báo người phụ trách):**
  - Nhật: `account/order-view.jsp`, `account/rental-view.jsp`, `admin/coupons/list.jsp`, `admin/rentals/items.jsp`, `admin/shipping/list.jsp`.
  - Đăng: `admin/categories/_rowActions.jspf`, `admin/events/list.jsp`, `admin/products/list.jsp`, `admin/receipts/view.jsp`, `event/wheel.jsp`. `admin/products/form.jsp` có ghi chú 10/12 (@huy), Đăng nên rà lại.
  - Vy (giữ header): `admin/banners/list.jsp`, `admin/posts/form.jsp`, `admin/posts/list.jsp`.
  - Huy: `account/appointments.jsp`, `admin/appointments/view.jsp`, `admin/dashboard.jsp`, `admin/showrooms/list.jsp`, `admin/users/list.jsp`, `appointment/new.jsp`.
- **i18n:** còn 1660 khóa mỗi file, 2 file khớp nhau (kiểm 10/12). Không ghi riêng số khóa thêm trong đợt này.
- **CSDL:** từ 10/12 các file patch cũ đã gộp và không còn trong thư mục `database/`. Từ 12/12 tách thành 2 file: `FurnitureShop.sql` (chỉ cấu trúc 41 bảng, tự dừng nếu CSDL đã tồn tại, không tự xóa) rồi `SeedData.sql` (dữ liệu mẫu, 3 tài khoản Admin/Staff/User, không có dữ liệu cá nhân thật). Không commit bản SQL xuất có dữ liệu thật.
- **Dữ liệu TEST còn trong CSDL (nhóm tự xóa):** 5 sản phẩm `HIDDEN` id 63–67, tên bắt đầu `TEST-10/12` hoặc `XSS a"><b>x TEST-10/12` (biến thể SKU `TEST-1012-...`; sản phẩm 63 có 2 ảnh). Ảnh mồ côi còn trong `C:\Users\<tên>\homenest-uploads\posts` và `products` (xóa tay, chưa có chức năng dọn; xem mục 0.1.2).
- **Ghi chú header:** file đứng tên Vy (`HtmlUtil`, `UploadService`, bài viết...) sửa mà không thêm khối EDIT, theo quyết định của trưởng nhóm (người code thực tế là Huy). Chi tiết việc còn lại xem mục 5.3 và 0.1.2.

### 09/12/2026 – Chốt thứ tự ưu tiên (Huy)
- Thêm **mục 0.1**: làm hết chức năng F1–F12 + Thu cũ đổi mới trước (8 việc ở 0.1.1, xếp dễ → khó), việc phụ và chức năng ngoài đặc tả ghi ở 0.1.2, làm sau.

### 09/12/2026 – Ghép F5, F6, F7 + cho thuê của Nhật vào main (Huy)
- Bản của Nhật làm trên đúng `main` mới nhất (`39ea880`, đã có vòng quay của Đăng): không file nào của `main` bị mất hay sửa đè; 51 file mới, 25 file sửa chủ yếu là thêm dòng. Ghép nguyên phần của Nhật.
- 2 file i18n khớp nhau (1615 khóa mỗi file, không trùng); không ghi cứng khóa VNPAY.
- **Cả nhóm chạy `database/Patch_0812_MuaHang_ThueNoiThat.sql`** rồi Clean and Build (tổng 41 bảng). *(10/12: đã gộp vào `FurnitureShop.sql`.)*
- Còn chờ nhóm chốt: giữ chức năng cho thuê (ngoài 12 chức năng); khách chưa đăng nhập không đặt hàng được (sửa câu chữ trang đăng nhập).

### 08/12/2026 tối – Cho thuê nội thất phía khách (Claude, phần của Nhật)
- Không đổi CSDL. Khách tự thuê, nhân viên vẫn xử lý ở `/admin/rentals` như cũ.
- `/rentals` (không cần đăng nhập): các món đang cho thuê (giá / tháng, cọc, thuê tối thiểu, còn bao nhiêu món), 4 bước cách thuê; mục *Thuê nội thất* trên menu đầu trang. Trang chi tiết sản phẩm có khối *Thuê theo tháng* nếu sản phẩm có cho thuê.
- `/account/rentals/new?rv=`: chọn số lượng, ngày bắt đầu, số tháng, địa chỉ trong sổ địa chỉ, ghi chú; tính thử tiền thuê, cọc, phí giao (đổi gì cũng tự tính lại); gửi thì lập hợp đồng PENDING, trả tiền khi nhận đồ.
- `/account/rentals`: danh sách + chi tiết có thanh tiến độ; khách hủy khi PENDING, *Báo trả đồ* khi RENTING (→ RETURNING); báo quá hạn. Mục *Thuê nội thất của tôi* ở menu trái và menu tài khoản.
- `RentalService`: tách `create` thành `build` (dùng chung cho nhân viên và khách); thêm `listRentable`, `findRentable`, `preview` (SUPPORTS), `request`, `listMine`, `findMine`, `cancelMine`, `requestReturnMine`.
- File mới: `dto/RentalRequest`, `controller/RentalCatalogServlet`, `AccountRentalServlet`, JSP `shop/rentals`, `account/rentals|rental-new|rental-view`, `assets/js/rental.js`. File sửa: `RentalService(Local)`, `ProductServlet` (EDIT1 @nhat, gửi `rentals`), `product/detail.jsp`, `common/site-header.jspf`, `account/_nav.jspf`, `shop.css`, 2 file i18n (+50 khóa `rental.shop|pd|new|mine.*`, 2 file khớp).
- **Chạy thật 08/12 tối:** User mở `/rentals`, bấm Thuê → đăng nhập → quay về form; 2 tháng báo *phải thuê ít nhất 3 tháng*, 5 món báo *chỉ còn 3 món*; gửi RT20261208-0002 (2 sofa Oslo Be, 6 tháng: thuê 7.500.000, cọc 7.500.000, giao 300.000). Gửi RT20261208-0003 rồi tự hủy (kho không đổi). Admin xác nhận (kho 1/3) → giao; khách báo trả → admin nhận về, phí hư hỏng 500.000 → hoàn cọc 7.000.000, kho về 3/3. Khách hủy hợp đồng đang thuê bị từ chối; người khác mở hợp đồng không phải của mình thì báo *Không tìm thấy*.

### 08/12/2026 tối – F6 phía khách: giỏ hàng, thanh toán, VNPAY, đơn của tôi (Claude, phần của Nhật)
- Không đổi CSDL (dùng các bảng `cart_items`, `orders`, `order_items`, `payments` có sẵn).
- **Giỏ hàng** `/cart`: nút *Thêm vào giỏ* ở trang chi tiết sản phẩm chạy thật (chọn phiên bản + số lượng), sửa số lượng, xóa; báo hết hàng / không đủ hàng; tối đa 99 / dòng. Nút *Giỏ (n)* trên đầu trang đếm số món (`CartCountFilter`, lưu trong session). `/cart`, `/checkout` bắt đăng nhập (`AuthFilter`, `web.xml`).
- **Thanh toán** `/checkout`: chọn địa chỉ trong sổ địa chỉ (đổi địa chỉ tự tính lại phí giao), nhập mã giảm giá (nút *Áp dụng* tính lại, báo lỗi ngay dưới ô), COD hoặc VNPAY, ghi chú. `OrderService.placeOrder` làm trong 1 transaction đúng đặc tả: kiểm giá / tồn, tính phí giao, áp mã (`CouponService.apply`), lưu đơn PENDING mã `OD20261208-0001`, trừ kho, xóa giỏ.
- **VNPAY** (sandbox, bản 2.1.0, ký HMAC-SHA512): `/checkout/vnpay-return` (khách quay về), `/payment/vnpay-ipn` (VNPAY gọi, trả JSON `RspCode`). Mỗi đơn tối đa 1 dòng `payments` SUCCESS; trả lỗi thì bấm *Thanh toán lại*. **Muốn bật:** GlassFish → Configurations → server-config → JVM Settings → JVM Options thêm `-Dhomenest.vnpay.tmnCode=...`, `-Dhomenest.vnpay.hashSecret=...` (tài khoản test ở sandbox.vnpayment.vn), khởi động lại GlassFish. Chưa cấu hình thì ô VNPAY bị khóa. IPN chỉ chạy khi web có địa chỉ công khai (localhost thì dựa vào trang quay về).
- **Đơn của tôi** `/account/orders`: danh sách, chi tiết có thanh tiến độ; hủy khi PENDING (cộng kho, hoàn mã, thanh toán VNPAY → REFUNDED); yêu cầu trả hàng trong 7 ngày sau khi giao.
- **Quản trị** `/admin/payments`: tab trạng thái, tìm theo mã đơn / mã giao dịch, báo VNPAY chưa cấu hình. Menu *Thanh toán* thành link thật.
- File mới: `dto/CheckoutForm`, `CheckoutSummary`; `controller/CartServlet`, `CheckoutServlet`, `VnpayIpnServlet`, `AccountOrderServlet`, `admin/AdminPaymentServlet`; `filter/CartCountFilter`; `util/Vnpay`; JSP `shop/cart|checkout`, `account/orders|order-view`, `admin/payments/list`; `assets/css/shop.css`, `assets/js/checkout.js`.
- File sửa: `entity/CartItem`, `Order`, `Payment`; `CartService(Local)` (hết bản khung), `OrderService(Local)`; `AuthFilter`, `web.xml`; `product/detail.jsp`, `common/site-header.jspf`, `account/_nav.jspf`, `admin/_sidebar.jspf`; 2 file i18n (thêm khóa `cart.*`, `checkout.*`, `account.orders.*`, `payment.admin.*`, `error.cart|checkout|vnpay.*`, 2 file khớp).
- **Chạy thật 08/12 tối (máy Nhật):** User thêm 2 phiên bản Ergo Pro, sửa số lượng, xóa dòng; trang thanh toán khóa nút *Đặt hàng* khi chưa có địa chỉ; thêm địa chỉ HCM → miễn phí giao; mã sai báo *Mã giảm giá không tồn tại*; TEST10 giảm 200.000; đặt OD20261208-0001 (kho Đen 12 → 10, giỏ về 0). Đặt OD20261208-0002 rồi hủy (kho Bàn trà về lại 6). Admin xác nhận → giao (mã vận đơn) → đã giao → `/admin/payments` có 1 dòng COD đã thanh toán; khách yêu cầu trả → admin nhận hàng trả → kho về 12, thanh toán *Đã hoàn tiền*. IPN chữ ký sai trả `97`. **VNPAY sandbox chạy thật:** đơn OD20261208-0003 (3.750.000) trả bằng thẻ test NCB → quay về trang đơn báo *Đã thanh toán*, `/admin/payments` có dòng VNPAY / NCB / `OD20261208-0003-1` đã thanh toán. Chữ ký VNPAY đối chiếu đúng với mẫu Python.
- **Sửa sau khi chạy thật:** nhập mã giảm giá sai ở trang thanh toán ra lỗi 500 (lỗi `BusinessException` của `CouponService` làm hỏng transaction của `summarize`) → `summarize` chạy `SUPPORTS`; nút *Áp dụng* không gửi token CSRF lên URL; chi tiết đơn hiện ghi chú và chữ *Miễn phí*.

### 08/12/2026 – F5, F6, F7 khu quản trị + cho thuê nội thất (Claude, phần của Nhật)
- **Bắt buộc chạy CSDL:** CSDL đang có chạy `database/Patch_0812_MuaHang_ThueNoiThat.sql` (chạy lại nhiều lần được). Tạo mới: `FurnitureShop.sql` → `SeedData_F2_F4.sql` → `SanPhamMau_2.sql` → patch này (để có giá thuê mẫu). Tổng 41 bảng. *(10/12: đã gộp vào `FurnitureShop.sql`.)*
- CSDL: `coupons.user_id` (mã cá nhân, `NULL` = dùng chung); `orders.return_reason`, `shipped_at`, `tracking_code` (+ CHECK); 4 vùng giao mẫu phủ 34 tỉnh (kho ở Cần Thơ); 3 bảng mới `rental_variants`, `rentals`, `rental_items`.
- **F5** `/admin/coupons`: tab Đang dùng được / Sắp diễn ra / Hết hạn / Đã tắt, tìm, thêm, sửa, bật/tắt, xóa (mã đã dùng hoặc gắn vào vòng quay thì chỉ tắt). STAFF chỉ xem. `preview` / `apply` (khóa dòng coupon) / `release` chạy thật; mỗi khách 1 mã 1 lần; mã có chủ chỉ chủ dùng được. Chưa có `issuePersonal` cho vòng quay (chỉ cần tạo mã với ô *Chỉ dành cho khách*).
- **F6** `/admin/orders`: danh sách theo trạng thái, chi tiết đơn, đổi trạng thái đúng vòng đời của đặc tả. Hủy cộng lại kho qua `ProductCatalog.adjustStock` và `CouponService.release`; giao xong đơn COD ghi 1 dòng `payments` SUCCESS; nhận hàng trả cộng kho + `REFUNDED`. Danh sách đang trống vì **chưa có giỏ hàng / đặt hàng phía khách**.
- **F7** `/admin/shipping`: bảng phí theo vùng, cảnh báo tỉnh chưa có vùng; form tick 34 tỉnh (tick tỉnh của vùng khác thì chuyển sang). `ShippingService.quote` chạy thật.
- **Cho thuê** `/admin/rentals`: nhân viên lập hợp đồng cho khách có tài khoản (tối đa 5 SKU, gộp SKU trùng, tự tính tiền thuê × tháng, cọc, phí giao theo vùng); vòng đời PENDING → CONFIRMED (giữ đồ, trừ `available_qty`) → RENTING (đã giao + thu tiền) → RETURNING → RETURNED (nhập phí hư hỏng, hoàn cọc, đồ về kho); hủy khi PENDING / CONFIRMED. Tab *Quá hạn* = đang thuê đã qua `end_date`. `/admin/rentals/items`: giá thuê / cọc / thuê tối thiểu / số món cho từng SKU (ADMIN sửa).
- Menu Bán hàng: Mã giảm giá, Đơn hàng, Vận chuyển thành link thật; thêm *Cho thuê*. Thanh toán vẫn là nút mẫu.
- File mới: `entity/Rental`, `RentalItem`, `RentalVariant`; `dto/CouponForm`, `ZoneForm`, `RentalForm`, `RentalVariantForm`; `service/RentalService(Local)`; `util/ShopUtil` (tìm khách theo tên đăng nhập / email, sinh mã `RT20261208-0001`, đếm theo trạng thái); `controller/admin/AdminCouponServlet`, `AdminShippingServlet`, `AdminOrderServlet`, `AdminRentalServlet`; JSP `admin/coupons/list|form`, `admin/shipping/list|form`, `admin/orders/list|view|_statusClass.jspf`, `admin/rentals/list|view|form|items|item-form`; `database/Patch_0812_MuaHang_ThueNoiThat.sql`. *(10/12: đã gộp vào `FurnitureShop.sql`.)*
- File sửa: `entity/Coupon` (`user`, `getState()`), `entity/Order` (3 cột mới), `CouponService(Local)`, `ShippingService(Local)`, `OrderService(Local)` (hết bản khung, trừ `createFromQuote`), `persistence.xml` (+3 entity), `admin/_sidebar.jspf`, `FurnitureShop.sql`, 2 file i18n (+250 khóa `coupon.*`, `shipping.*`, `order.*`, `payment.*`, `rental.*`, `error.coupon|shipping|order|rental.*`, `nav.rentals`; 1492 khóa mỗi file, 2 file khớp).
- Kiểm tra: biên dịch toàn bộ `furniture-ejb` + `furniture-web` bằng javac với Jakarta EE API; đối chiếu mọi khóa i18n dùng trong JSP / Java mới có trong cả 2 file.
- **Chạy thật 08/12 chiều (NetBeans 32 + GlassFish 7.1.1 + SQL Server 2025, máy Nhật):** Clean and Build thành công; chạy patch (34 tỉnh, 41 bảng) + `SeedData_F2_F4.sql`. Mã giảm giá: thêm TEST10 (tự chữ HOA, chủ @User, đúng tab), nhập sai báo đúng 4 ô (mã trùng, khách không có, % > 100, kết thúc trước bắt đầu). Vận chuyển: chuyển Cà Mau qua lại 2 vùng. Cho thuê: lập RT20261208-0001 (2 Oslo + 1 Milano, 3 tháng: thuê 7.485.000, cọc 14.970.000, miễn phí giao), xác nhận → kho 1/3 và 2/3, giao, khách trả, nhận về với phí hư hỏng 1.000.000 → hoàn cọc 13.970.000, kho về 3/3; thuê 1 tháng báo lỗi thuê tối thiểu. Đơn hàng: trang mở đúng, chưa có đơn để thử đổi trạng thái. *(10/12: đã gộp vào `FurnitureShop.sql`.)*
- **Sửa sau khi chạy thật:** `ShippingService.moveProvinces` – lệnh DELETE hàng loạt không cập nhật cache của EclipseLink nên vùng cũ vẫn hiện tỉnh vừa chuyển đi; thêm `getCache().evict(ShippingZone.class)`. `rentals/form.jsp`: nhãn ô số lượng thiếu khoảng trắng (`Số lượng1`).

### 07/12/2026 – Ghép vòng quay may mắn vào main (Huy)
- Bản của Đăng làm trên đúng `main` (`c5973e9`), không có file nào bị sửa đè; ghép nguyên phần của Đăng. Biên dịch toàn bộ `furniture-ejb` + `furniture-web` bằng javac với bản giả API Jakarta EE: không lỗi.
- Giữ `UNLIMITED_SPINS = true` để test; **nhớ đổi về `false` trước khi nộp** (xem ghi chú đầu file và mục 5).
- Còn chờ F5: phần thưởng đang là mã dùng chung (`LUCKY5`...), người không quay vẫn gõ được mã. Khi F5 có `CouponService.issuePersonal` thì đổi sang phát mã cá nhân cho người trúng.

### 07/12/2026 – Sự kiện vòng quay may mắn (Nguyễn Văn Đăng)
- **CSDL** (3 bảng mới, tổng 38): `events` (tên, mô tả, thời gian, bật/tắt), `event_prizes` (2–8 ô quà / sự kiện; `coupon_id` trỏ mã giảm giá có sẵn, `NULL` = ô "Chúc may mắn"; `weight` 1–1000 = tỉ lệ trúng tương đối; xóa theo sự kiện), `event_spins` (lượt quay; `UNIQUE (event_id, user_id)` = mỗi khách 1 lượt / sự kiện; chép `prize_label` để sửa ô quà không làm sai lịch sử). CSDL cũ: chạy **`database/Patch_0712_SuKien.sql`** (chạy lại nhiều lần không sao) – tạo 3 bảng + 5 mã mẫu `LUCKY5`, `LUCKY10`, `LUCKY200K`, `LUCKY500K`, `LUCKY1TR` (hạn 90 ngày từ lúc chạy) + 1 sự kiện mẫu đang chạy tới 31/01/2027 (6 ô, tổng tỉ lệ 100). Muốn thử quay lại: `DELETE FROM event_spins;`. *(10/12: đã gộp vào `FurnitureShop.sql`.)*
- **Quản trị `/admin/events`** (chỉ ADMIN, AuthFilter chặn STAFF; menu Bán hàng → Sự kiện vòng quay): danh sách (ô quà kèm mã và % trúng, số lượt quay, trạng thái dùng chung `banners.state.*`), thêm / sửa (8 dòng ô quà cố định, dòng trống bỏ qua; chữ trên ô để trống thì lấy mã), bật / tắt, xóa (chỉ khi chưa ai quay – `error.event.hasSpins`).
- **Khách `/events`** (phải đăng nhập: thêm `/events`, `/events/*` vào `AuthFilter` như vùng `/account`; link *Vòng quay may mắn* trên header máy tính + điện thoại, *Phần thưởng của tôi* trong menu tài khoản): mỗi sự kiện đang chạy là 1 thẻ có vòng quay SVG; bấm Quay gửi `POST /events/spin` (JSON). **Server chọn ô trúng** (`SecureRandom` theo `weight`, bỏ ô có mã đã tắt / hết hạn / hết lượt), JS chỉ quay hình tới đúng ô rồi hiện mã + nút Chép mã. Bảng *Phần thưởng của tôi* liệt kê mọi lượt quay. Bấm 2 lần cùng lúc: lượt sau vướng `uq_es_event_user` → "Bạn đã quay sự kiện này rồi".
- **Hiệu ứng** (bổ sung 07/12): đèn viền nháy (quay thì nháy nhanh, trúng thì sáng vàng), kim nảy + tiếng "tách" mỗi lần 1 ô qua đỉnh (đọc góc quay bằng `requestAnimationFrame`), ô trúng nhấp nháy, pháo giấy (canvas) + chuông khi trúng mã, nút Quay "thở", kết quả bật lên. Âm thanh tạo bằng Web Audio (không có file). Chỉ nhóm ô quà xoay, viền + đèn đứng yên; góc quay cộng dồn nên quay nhiều lần vẫn đúng chiều.
- **Sửa 07/12:** vòng quay không còn bỏ qua animation khi máy bật *giảm chuyển động* (Windows tắt "Animation effects" là Chrome báo `prefers-reduced-motion`, vòng quay xong ngay chưa tới 1 giây). Kết thúc lượt quay bằng `transitionend` của đúng `transform`, có hẹn giờ dự phòng; `wheel.jsp` nạp `event.css?v=3`, `lucky-wheel.js?v=3` để trình duyệt không dùng bản cũ trong cache.
- **ĐANG TEST – quay không giới hạn:** `EventServiceLocal.UNLIMITED_SPINS = true`. Lượt mới xóa rồi thay lượt cũ của khách trong sự kiện đó (vẫn giữ `uq_es_event_user`), trang hiện dải "Chế độ thử" và nút *Quay lại*. **Nộp bài / chạy thật: đổi thành `false`.** (+2 khóa i18n `event.again`, `event.testMode`.)
- Mã trúng chỉ là mã giảm giá thường trong bảng `coupons`; áp mã khi đặt hàng là việc của F5 (`CouponService` vẫn là bản khung).
- `TextUtil.parseDateTime` (mới, gom `parseTime` của `BannerService`).
- File mới: `entity/Event`, `EventPrize`, `EventSpin`; `dto/EventForm`; `service/EventService(Local)`; `web/controller/EventServlet`, `admin/AdminEventServlet`; `views/event/wheel.jsp`, `views/admin/events/list.jsp`, `form.jsp`; `assets/js/lucky-wheel.js`, `assets/css/event.css`; `database/Patch_0712_SuKien.sql`. File sửa: `FurnitureShop.sql`, `persistence.xml`, `TextUtil`, `BannerService`, `AuthFilter`, `web.xml`, `admin/_sidebar.jspf`, `admin/_icons.jspf` (icon `i-gift`), `common/site-header.jspf`, 2 file i18n (+79 khóa `event.*`, `events.*`, `error.event.*`, `nav.events`; 1250 khóa mỗi file, 2 file khớp). *(10/12: đã gộp vào `FurnitureShop.sql`.)*

### 04/12/2026 – Thiết kế phòng 3D cho khách (Claude)
- **Trang mới `/room-planner`** (không cần đăng nhập, mục *Thiết kế phòng 3D* trên header máy tính + điện thoại):
  - Tạo phòng chữ nhật theo Dài × Ngang × Cao (cm), sau đó kéo góc / kéo cả cạnh trên mặt bằng 2D để đổi hình; tường chéo tùy ý. Bấm đôi lên cạnh để thêm góc, lên góc để xóa (tối thiểu 3 góc). Bắt lưới 5 cm (giữ Shift để bỏ), tự nắn thẳng hàng với góc kề.
  - Tìm sản phẩm đang bán, chọn biến thể, bấm Thêm: mỗi món là khối hộp đúng `length_cm × width_cm × height_cm`, dán ảnh đại diện lên các mặt (không dùng model 3D). Biến thể thiếu kích thước thì dùng cỡ ước lượng 60 × 60 × 75 và ghi "≈". Kéo để di chuyển, thanh trượt / R / nút Xoay 90° để xoay, Delete để bỏ; báo khi đồ nằm ngoài phòng.
  - Khung 3D: kéo để xoay; **Shift + kéo, chuột phải hoặc chuột giữa để dời khung nhìn; cuộn để phóng to / thu nhỏ quanh con trỏ** (phóng tới 8 lần, xem rõ 1 góc phòng bất kỳ, trên hay dưới); điện thoại: 1 ngón xoay, 2 ngón dời + phóng. Nút Góc nhìn mặc định (về giữa) / Nhìn từ trên. Tường phía trước tự ẩn (chỉ còn viền mờ) để luôn nhìn được vào trong.
  - **Thêm / xóa góc tường bằng nút** (bổ sung 04/12 chiều): khung Căn phòng hiện "Phòng có N góc" + nút *+ Thêm góc*, *Xóa góc*. Bấm 1 bức tường trên mặt bằng để chọn (tô đỏ) rồi Thêm góc: tường chia đôi bằng góc mới ở giữa, góc mới được chọn sẵn để kéo ra (tạo tường chéo, phòng chữ L, phòng lõm...). Đang chọn góc thì góc mới thêm vào tường ngay sau góc đó; chưa chọn gì thì thêm vào tường dài nhất. Bấm 1 góc rồi Xóa góc để bỏ (tối thiểu 3 góc, nút mờ khi chưa chọn góc). Bấm đôi lên cạnh / góc vẫn dùng được như trước. Biến `pick` trong `room-planner.js` giữ tường / góc đang chọn.
  - **Ô Dài / Ngang / Cao** (sửa 04/12 chiều): áp dụng ngay khi gõ (chờ 0,5 giây), không cần Enter; Enter cũng không còn biến phòng thành hình chữ nhật. Dài, ngang là kích thước bao ngoài: đổi số thì mọi góc và vị trí đồ co giãn theo tỉ lệ, **giữ nguyên hình dáng** (tường chéo vẫn chéo), rồi đồ được dồn lại nếu vướng nhau / vướng tường. Muốn về hình chữ nhật thì bấm nút riêng *Đặt lại thành hình chữ nhật*.
  - **Đồ không ra khỏi phòng được** (bổ sung 04/12 chiều): 4 góc đáy của khối phải nằm trong đa giác sàn và không cạnh nào cắt tường (`fits()`), đúng cả với phòng lõm, tường chéo, đồ đang xoay. Kéo vướng tường thì đồ áp sát rồi trượt dọc tường vào góc (`moveTo()`); xoay không đủ chỗ thì tìm chỗ gần nhất xoay được, không có thì giữ nguyên và báo. Thêm đồ, đổi hình / kích thước phòng, mở lại dữ liệu cũ: đồ bị đẩy tới chỗ trống gần nhất trên lưới 5 cm (`place()`, `settle()`); đồ lớn hơn phòng thì không thêm được.
  - **Nâng đồ khỏi mặt sàn** (bổ sung 04/12 chiều): mỗi món có `z` (cm, cách sàn), chỉnh bằng thanh trượt + ô số trong khung Đồ đang chọn hoặc PageUp / PageDown (5 cm, giữ Shift 1 cm); tối đa `chiều cao phòng − chiều cao đồ`, đổi chiều cao phòng thì tự hạ. Mặt bằng ghi `↑60` trên đồ đang nâng và vẽ đồ cao hơn đè lên trên; 3D có bóng mờ dưới sàn.
  - **Đồ không xuyên qua nhau** (bổ sung 04/12 chiều): 2 món va chạm khi đáy (hình chữ nhật xoay, kiểm bằng định lý trục tách SAT – `overlap()`) chồng nhau **và** khoảng chiều cao `[z, z + cao]` chồng nhau (`hitItem()`). Kéo / xoay / nâng hạ / thêm đồ / đổi phòng đều kiểm tra cả tường lẫn đồ khác: kéo vào đồ khác thì áp sát rồi trượt dọc; hạ đồ xuống thì dừng khít trên mặt đồ bên dưới (VD bàn nâng lên rồi kéo lên trên sofa, hạ xuống dừng ở 82 cm = chiều cao sofa). Muốn đặt đồ lên trên món khác phải nâng cao hơn mặt trên món đó rồi mới kéo vào. Đồ mới được xếp vào chỗ trống gần góc trên-trái nhất (giữ giữa phòng trống); phòng kín chỗ thì báo không đủ chỗ. Dữ liệu cũ đang lấn nhau được tách ra khi mở trang.
  - **Chỉ lưu trên trình duyệt** (`localStorage`, khóa `homenest.roomPlanner.v1`); server không lưu gì, không có bảng mới.
- Kỹ thuật: 3D dựng bằng **CSS 3D transform** (không thêm thư viện): mỗi tường / mặt hộp là 1 `div`, `backface-visibility: hidden`, 1px = 1cm rồi co giãn bằng `scale3d`. Mặt bằng là SVG.
- File mới: `web/controller/RoomPlannerServlet.java` (`GET /room-planner` mở trang; `GET /room-planner/products?q=&page=` trả JSON sản phẩm + biến thể + kích thước, dùng lại `ProductService.browse` nên chỉ có hàng khách được thấy, JSON dựng bằng `jakarta.json`), `views/planner/room.jsp`, `assets/js/room-planner.js`, `assets/css/room-planner.css`.
- File sửa: `common/site-header.jspf` (thêm 2 link). i18n: thêm 49 khóa `planner.*` (cuối 2 file; buổi chiều thêm `planner.elevation|elevationHint|raised|noFit|tooTall|overlap|corners|addCorner|delCorner|cornerHint|pickCorner`, sửa `planner.planHint|roomHint|viewHint|apply`), còn 1171 khóa mỗi file, 2 file khớp.

#### Ghi chú gộp code cho 2 mục ngày 04/12 của Claude
- **Bắt buộc chạy CSDL:** CSDL đang có chạy `database/Patch_0412_KichThuoc.sql` (chạy lại nhiều lần được). Tạo mới thì chạy `FurnitureShop.sql` → `SeedData_F2_F4.sql` → `SanPhamMau_2.sql` như cũ. Chưa chạy patch thì JPA báo lỗi `Invalid column name 'length_cm'`. *(10/12: đã gộp vào `FurnitureShop.sql`.)*
- Ai đang sửa `ProductVariant`, `VariantForm`, `ProductService.saveVariant`, form biến thể (`admin/products/form.jsp`) hoặc `AdminCategoryServlet` / `admin/categories/list.jsp` cần gộp tay: cột `dimensions` không còn (getter `getDimensions()` vẫn có, chỉ đọc); link quản trị `?type=...&id=` đổi thành `/admin/brands?id=`, `/admin/spaces?id=`.
- Quy ước kích thước: số 1 = dài (cạnh trước, trái-phải), số 2 = ngang (chiều sâu), số 3 = cao. Đồ tròn nhập đường kính vào cả dài và ngang.
- Cần bổ sung chiều cao cho biến thể mẫu còn trống (giường Luna, bàn Flex, đèn Bell, ghế Ergo) thì khối 3D mới đúng.
- File đã đổi (cả 2 mục): `database/FurnitureShop.sql`, `SeedData_F2_F4.sql`, `SanPhamMau_2.sql`, `Patch_0412_KichThuoc.sql` (mới); `ProductVariant`, `VariantForm`, `ProductService`; `AdminCategoryServlet`, `AdminProductServlet`, `RoomPlannerServlet` (mới); JSP `admin/_sidebar.jspf`, `admin/_icons.jspf`, `admin/categories/list.jsp`, `admin/categories/_rowActions.jspf`, `admin/brands/list.jsp` (mới), `admin/spaces/list.jsp` (mới), `admin/products/form.jsp`, `admin/products/list.jsp`, `product/detail.jsp`, `common/site-header.jspf`, `planner/room.jsp` (mới); `room-planner.js`, `room-planner.css` (mới); 2 file i18n; `CLAUDE.md`. *(10/12: đã gộp vào `FurnitureShop.sql`.)*

### 04/12/2026 – Tách trang danh mục + kích thước 3 cột (Claude)
- Trang quản trị "Danh mục & không gian" tách thành 3 trang: `/admin/categories` (danh mục 2 cấp), `/admin/brands`, `/admin/spaces`. Vẫn 1 servlet `AdminCategoryServlet` (3 `urlPatterns`, loại bản ghi suy ra từ đường dẫn, bỏ tham số `type`); JSP `admin/categories|brands|spaces/list.jsp`, dùng chung `categories/_rowActions.jspf` (servlet đặt `basePath`). Menu trái có 3 mục; thêm icon `i-tag`, `i-sofa`.
- CSDL: `product_variants.dimensions` (chữ) tách thành `length_cm`, `width_cm`, `height_cm` (INT, cm, có thể NULL, ràng buộc 1–10000) cho không gian 3D. CSDL cũ chạy `database/Patch_0412_KichThuoc.sql` (tự đọc chuỗi cũ: `Ø80 x 45` -> 80/80/45, `Cao 190` -> chỉ cao). `FurnitureShop.sql`, `SeedData_F2_F4.sql`, `SanPhamMau_2.sql` đã đổi theo. *(10/12: đã gộp vào `FurnitureShop.sql`.)*
- Code: `ProductVariant` có 3 trường mới, `getDimensions()` ghép lại chuỗi "200 x 90 x 85 cm" nên JSP cũ vẫn chạy; `VariantForm` + form biến thể có 3 ô số; `ProductService.sizeCm` kiểm tra từng ô (lỗi `error.variant.size`). Trang chi tiết có thêm `data-length|width|height` trên mỗi biến thể để làm 3D.
- i18n: bỏ `nav.categoriesSpaces`, `catalog.admin.intro`; thêm `catalog.brands.title`, `catalog.spaces.title`, `product.variant.length|width|height`, `error.variant.size`. Còn 1122 khóa mỗi file, 2 file khớp.

### 04/12/2026 – Ghép F2–F4 của Đăng vào main (Huy)
- Bản của Đăng tách từ commit `8a08baa` (trước F10a), đã merge với main; giữ cả banner / bài viết (F10) và Hàng mới về (F2) trên trang chủ, menu và header.
- **Bỏ code trùng:** xóa `web/util/UploadUtil` và `UploadServlet` của Đăng, dùng `UploadService` + `UploadServlet` chung. `AdminProductServlet` lưu từng ảnh qua `uploadService.save`, lỗi gắn ảnh thì xóa file vừa lưu; `@MultipartConfig` bỏ giới hạn dung lượng (theo ghi chú mục 5). `ProductService.changeImage` xóa luôn file ảnh đã tải lên khi xóa ảnh.
- `CatalogUtil`: bỏ `slugify`, `isImageUrl`, `MAX_URL` (trùng `TextUtil.slugify`, `TextUtil.isSafeUrl`). `CategoryService`, `ProductService` gọi `TextUtil.isSafeUrl(url, true)`.
- i18n: thêm 271 khóa của Đăng, bỏ 3 khóa `error.upload.type|tooLarge|failed` bị trùng (giữ câu của main), giữ `error.upload.empty`. Còn 1118 khóa mỗi file (đã bỏ 4 khóa thẻ mẫu trang chủ), 2 file khớp.
- CSDL: `Patch_0212.sql` nâng CSDL tạo trước 02/12 (cột `warranty_months`, bảng F11, F12); sửa ngày giờ thiếu giây trong `SeedData_F2_F4.sql` (lỗi 241); thêm `SanPhamMau_2.sql` (2 sản phẩm thử nhanh, không trùng seed). *(10/12: đã gộp vào `FurnitureShop.sql`.)*
- Trang chủ: thẻ sản phẩm và ô danh mục mẫu trỏ về `/products` thay vì báo "đang phát triển".
- Không đưa vào: tài khoản CSDL thật trong `glassfish-resources.example.xml`, thư mục `target/`, `Claude outputs/`.

### 03/12/2026 – Tải ảnh từ máy + Hàng mới về (Nguyễn Văn Đăng)
- Thêm ảnh sản phẩm bằng cách tải nhiều file từ máy (lưu ngoài WAR, phục vụ qua `/uploads/*`).
- `HomeServlet` + `home.jsp` (@nvdang): khối Hàng mới về lấy 4 sản phẩm mới nhất từ `ProductService.browse`; CSDL trống thì giữ thẻ mẫu. Link Tất cả sản phẩm / Xem tất cả trỏ về `/products`.
- Dữ liệu mẫu F2–F4: `database/SeedData_F2_F4.sql` (chạy sau `FurnitureShop.sql`). *(10/12: đã gộp vào `FurnitureShop.sql`.)*

### 03/12/2026 – F2 trang khách + sửa lỗi 500 (Nguyễn Văn Đăng)
- **Lỗi 500 ở `/admin/products`:** lại là `Set.of(...).contains(null)` khi URL không có `?status=`. Thêm `CatalogUtil.isOneOf(set, value)` (kiểm null trước) và thay ở cả 4 service của Đăng.
- Trang khách: `ProductServlet` (`/products`, `/products/{slug}`), `ProductService.browse / findPublic / related / listStyles`, DTO `ProductFilter`; JSP `views/product/`, `catalog.css`, `product.js`. Khách chỉ thấy sản phẩm ACTIVE, danh mục ACTIVE, có biến thể đang bán.
- `site-header.jspf`: mục Sản phẩm và Tìm kiếm (máy tính + điện thoại) trỏ về `/products`.

### 03/12/2026 – F2, F3, F4 (Nguyễn Văn Đăng)
- EJB mới: `CategoryService` (danh mục 2 cấp, thương hiệu, không gian), `ProductService` (sản phẩm, biến thể, ảnh), `SupplierService`, `StockReceiptService` + interface `@Local`; DTO `ProductForm`, `VariantForm`, `SupplierForm`, `ReceiptForm`; `util/CatalogUtil`.
- `ProductCatalog`: viết thật 4 method. `adjustStock` khóa dòng (`PESSIMISTIC_WRITE`), tồn < 0 ném `error.stock.notEnough`.
- Entity nhóm 2 (đánh dấu `@nvdang`): thêm getter cho JSP (`Product.getTotalStock/getMinPrice/getPrimaryImageUrl`, `ProductVariant.getLabel`, `StockReceipt.getTotalCost/getCreatedAtText`, `StockReceiptItem.getLineTotal`...).
- Web: `AbstractAdminServlet` (lớp cha chung cho 4 servlet của Đăng), `AdminProductServlet`, `AdminCategoryServlet`, `AdminSupplierServlet`, `AdminStockReceiptServlet`; JSP trong `admin/products|categories|suppliers|receipts`, `admin/_pager.jspf`; `inventory.css`, `stock-receipt.js`.
- Phân quyền (servlet tự kiểm, không sửa `AuthFilter`): xóa sản phẩm / danh mục, ẩn-xóa nhà cung cấp, duyệt phiếu chỉ ADMIN; sửa / hủy phiếu nháp: người lập hoặc ADMIN.
- File chung: 4 mục menu nhóm Hàng hóa trong `_sidebar.jspf`, 2 nút Tạo nhanh (Sản phẩm, Phiếu nhập) trong `_scripts.jspf`, khóa `catalog.*`, `product.*`, `shop.*`, `supplier.*`, `receipt.*`, `error.catalog|category|brand|space|product|variant|image|combo|supplier|receipt|stock|upload.*`.

### 03/12/2026 – F10a: Bài viết + Banner trang chủ (ghi `Author: Nguyen Ngoc Tuong Vy`)
- **Thư viện mới: jsoup 1.17.2** (lọc HTML). Khai báo ở `pom.xml` cha, `furniture-ejb` (provided) và `furniture-ear` (vào `lib/` như jbcrypt). Lần đầu **Clean and Build** NetBeans sẽ tải về.
- EJB mới: `PostService`, `BannerService`, `UploadService` (+ `Local`), `PostForm`, `BannerForm`, `util/HtmlUtil`. Entity `Post`, `Banner` thêm named query, hằng trạng thái, `getPublishedAtText()`, `getReadMinutes()`, `Banner.getState()` (LIVE / SCHEDULED / EXPIRED / OFF).
- Web mới: `AdminPostServlet`, `AdminBannerServlet`, `PostServlet` (`/posts`, `/posts/{slug}`, mỗi phiên chỉ tính 1 lượt xem), `UploadServlet` (`/uploads/*`), `web/util/Uploads`. JSP: `admin/posts/*`, `admin/banners/*`, `post/list.jsp`, `post/view.jsp`, `post/_card.jspf` (thẻ bài dùng chung 3 nơi).
- Trang chủ: hero hiện banner đang chạy (tự chuyển 5 giây, `home.js`), mục Cảm hứng lấy 3 bài mới nhất; chưa có dữ liệu thì vẫn hiện bản mẫu. Header: mục Cảm hứng trỏ về `/posts`.
- `AuthFilter`: `/admin/banners` chỉ ADMIN. Menu: bật mục Bài viết, Banner; ghi chú người phụ trách F9, F10, F12 đổi thành Vy.
- Gom code trùng: `TextUtil.isSafeUrl` (thay `isUrl` riêng trong `ShowroomService`), `WebUtils.action` (thay 3 bản chép trong `AdminUser/Showroom/AppointmentServlet`).
- `web.xml`: thêm mime `webp`. i18n: +148 khóa mỗi file (851 khóa, 2 file khớp).

### 03/12/2026 – Rà chuẩn CUSC + rút gọn code
- Bổ sung `@param` / `@return` còn thiếu ở 14 hàm (`I18n`, `WebUtils`, `SessionUser`, `UserForm`, `Role`, `AbstractFacade`, `PasswordUtil`, `CsrfFilter`, `AdminUserServlet`...). Còn thiếu ở `OrderItem.getLineTotal` (phần Đăng/Nhật).
- Mới: `util/TextUtil` (gom `isBlank`, `trimToNull`, `isEmail`, `likePattern` trước đây chép ở 5 file); `PageResult.fetch(...)` (phân trang dùng chung); `BusinessException.field(...)`; `I18n.showErrors(...)`.
- `UserService` 906 → 850 dòng: `validatePassword(String, String, Map)`, `emailError()`, `findByEmail()`, `randomToken()`, `sha256` dùng `HexFormat`; bỏ các ghi chú chép lại câu báo lỗi.
- `AppointmentService` 657 → 613 dòng: `loadFor(id, actor)` (lấy lịch theo vai trò, chống IDOR), `staffBusy(...)`, `parse(...)`.
- `AccountServlet`: gộp xóa / đặt mặc định địa chỉ thành `changeAddress(..., delete)`.
- Thêm mục **0. Quy tắc viết code** ở đầu file này.

### 03/12/2026 – Phân công lại
- Huy nhận thêm F9, F10, F12 (trước đây của Vy). Đã đổi ghi chú người phụ trách trong `_sidebar.jspf`.

### 02/12/2026 – Menu quản trị
- `_sidebar.jspf` sắp lại theo thứ tự F1 → F12, mỗi nhóm có ghi chú người phụ trách.
- Bỏ: ô chọn chi nhánh "Showroom Hà Nội" (và popup `storePop` trong `_scripts.jspf`), Báo cáo, Nhật ký hoạt động, Cài đặt (không thuộc 12 chức năng). Xóa 8 khóa i18n đi kèm.
- Thêm nút giữ chỗ: **Nhà cung cấp** (F3), **Bảo hành & lắp đặt** (F12); nhóm mới *Tư vấn & doanh nghiệp*, *Dịch vụ*. Thêm icon `i-factory`, `i-shield-check`.
- Ctrl+K tự đọc menu nên tự cập nhật theo.

### 02/12/2026 – F11 bổ sung + sửa lỗi
- **Đổi giờ hẹn:** `AppointmentService.reschedule()`. Staff đổi lịch PENDING / CONFIRMED, khách chỉ đổi lịch PENDING của mình. Kiểm tra lại đủ quy tắc đặt lịch; đếm khung giờ bỏ qua chính lịch đang đổi (named query `countInSlot` thêm `a.id <> :excludeId`); lịch CONFIRMED kiểm tra nhân viên không bận ±60 phút.
- **Email báo thay đổi:** `web/util/AppointmentMail.java`.
- **Chỉ hoàn tất khi đã tới giờ hẹn:** `Appointment.isStarted()`, nút Hoàn tất bị khóa kèm giải thích.
- **Lỗi 500 ở `/admin/appointments`:** `List.of(...).contains(null)` ném `NullPointerException` khi URL không có `?status=`. Đã kiểm tra `null` trước. **Lưu ý cho cả nhóm:** `List.of` / `Set.of` không nhận `contains(null)`.
- Lọc theo showroom / nhân viên đổi sang so sánh entity (`a.showroom = :showroom`, `em.getReference`).
- `error/500.jsp` ghi exception thật vào `server.log` (dòng `HomeNest 500 tai ...`), vì `web.xml` bắt mọi `Throwable` nên GlassFish không tự ghi. Log ở `glassfish7/glassfish/domains/domain1/logs/server.log`.

### 02/12/2026 – Giai đoạn 1–3 (F1, F11, hợp đồng EJB)
- Entity `Showroom`, `Appointment`, `WarrantyClaim` + Facade; `UserService.listStaff()`, `findOrCreateCustomer()`; `PhoneUtil`; `MailService`.
- 16 interface `@Local` + stub cho các nhóm; sửa lỗi `QuoteRequest.status = "EW"` thành `"NEW"`.
- Làm lại trang cá nhân + sổ địa chỉ theo đặc tả 09/11 (code cũ bị mất, đặc tả lưu ở `docs/Claude_0911_TrangCaNhan.md`): `AccountServlet`, `AddressService`, `VnAdmin` + `vn-admin.txt`, `address-map.js`, Leaflet tự host.
- Quên mật khẩu: `ForgotPasswordServlet`, `ResetPasswordServlet`, link lấy gốc từ biến môi trường `HOMENEST_BASE_URL` (chống giả header `Host`).
- F11: `ShowroomService`, `AppointmentService`, 5 trang khách / quản trị.
- Dashboard: STAFF không còn thấy thống kê và danh sách tài khoản. Sửa dính chữ "ChàoVan" bằng `<fmt:param>`.
- Script `scripts/setup-glassfish.*` không còn ghi cứng mật khẩu CSDL.
- Chuyển tài liệu khỏi `src/main/java` sang `docs/`.

### 09/11/2026 – Sửa lỗi phông + thêm nút VI | EN

**a) Lỗi phông chữ (`TÃ¬m kiáº¿m`, `Tá»•ng quan`…)**

- Triệu chứng: chữ trong file `.jsp` hiện đúng, còn chữ trong các file `.jspf` bị vỡ dấu. Các file `.jspf` là sidebar, topbar, header, footer, flash.
- Nguyên nhân: `web.xml` chỉ khai báo `page-encoding UTF-8` cho `*.jsp`. GlassFish đọc file `.jspf` (được include tĩnh) theo mã mặc định ISO-8859-1.
- Cách sửa: thêm một `jsp-property-group` riêng cho `*.jspf` trong `web.xml`.
  - Nhóm này **tách riêng**, không gộp vào nhóm `*.jsp`. Nhóm `*.jsp` có `include-prelude`; nếu gộp chung thì prelude bị chèn cả vào chính các file `.jspf`.

```xml
<jsp-property-group>
    <url-pattern>*.jspf</url-pattern>
    <page-encoding>UTF-8</page-encoding>
</jsp-property-group>
```

**b) Đa ngôn ngữ.** Chi tiết ở mục 3. Tóm tắt các thay đổi:

- File mới:
  - `furniture-web/src/main/java/com/furniture/web/i18n/`:
    - `I18n.java`: lấy chữ theo khóa.
    - `LocaleFilter.java`: chọn ngôn ngữ cho mỗi request.
    - `LanguageServlet.java`: xử lý `/lang`.
  - `furniture-web/src/main/resources/i18n/messages_vi.properties` và `messages_en.properties`: 377 khóa.
  - `WEB-INF/views/common/lang-switch.jspf`: nút VI | EN.
- Toàn bộ JSP/JSPF: chữ viết cứng được thay bằng `<fmt:message key="..."/>`, và `<html lang="vi">` đổi thành `<html lang="${lang}">`.
- Servlet và Filter: flash message, thông báo lỗi và thông báo 403 đều lấy qua `I18n.t(...)`.
- EJB `UserService`: ném `BusinessException("error.xxx")` (khóa) thay vì câu tiếng Việt. (Ghi chú tiếng Việt kèm theo đã bỏ ngày 03/12; câu đầy đủ xem trong `messages_vi.properties`.)
- `BusinessException`: thêm tham số `args` cho câu có `{0}`. Constructor nhận lỗi theo từng ô có thông báo mặc định là khóa `error.validation`.
- `home.js` và `admin.js`: chữ lấy từ `<div id="i18n" data-...>` do JSP in ra. Trong `admin.js`, biến `t` của hàm click được đổi tên thành `el` để không trùng với hàm `t()`.
- CSS: thêm `.lang-sw` vào cả `home.css` và `admin.css`.
  - Trên điện thoại (≤ 1000px), nút VI | EN của trang khách nằm trong menu xổ xuống.
- `web.xml` có 3 thay đổi:
  - Thêm `context-param` `jakarta.servlet.jsp.jstl.fmt.localizationContext = i18n.messages`.
  - Thêm `fallbackLocale = vi`.
  - `LocaleFilter` chạy **trước** `CsrfFilter`.
- `README.md`: cập nhật mẫu "Tạo trang quản trị mới" và mục "Thêm chức năng mới" theo cách dùng khóa.

### Trước đó

- Lập kế hoạch 5 thành viên × 3 chức năng, ánh xạ bảng → chức năng, thêm `banners`, `posts` và `post_products`.
- Rà soát ràng buộc CSDL, viết script SQL đầy đủ.
- Dựng project EAR với phần User / Login / Register. Các chức năng khác là nút mẫu.
- Thiết kế 2 bộ giao diện: trang khách theo phong cách catalog, trang quản trị theo kiểu dashboard tối giản.
- Sinh Entity và Session Bean từ CSDL thật. JNDI là `jdbc/FurnitureShop`, pool `FurnitureShopPool`.
- Cấu hình Run cho EAR (`nb-configuration.xml`).

---

## Kiểm tra đã chạy

**15/12 – F6 Danh sách yêu thích (Claude, chạy thật trên máy Nhật: NetBeans Clean and Build + Run EAR, GlassFish 7.1.1, SQL Server, `http://localhost:8080/furniture`, tài khoản `User`):**
- Clean and Build cả 4 project: BUILD SUCCESS. CSDL mới: 44 bảng, 3 tài khoản, 17 sản phẩm, 5 mã giảm giá, 4 vùng giao.
- `/products`: bấm tim 2 sản phẩm → báo *Đã thêm vào danh sách yêu thích*, nút đổi thành *Bỏ khỏi yêu thích*, menu hiện *Yêu thích (1)*, *(2)*.
- `/account/wishlist`: hiện 2 sản phẩm, đèn hết hàng hiện *Tạm hết hàng ở mọi phiên bản* và không có nút mua; kệ sách chọn phiên bản → *Thêm vào giỏ* → *Đã thêm vào giỏ hàng*, đầu trang *Giỏ (1)*; *Bỏ thích* đèn → còn 1 sản phẩm.
- Trang chi tiết `/products/ke-sach-3-tang-khung-thep-160?ref=test`: nút *Đã thích* → bấm thành *Yêu thích*, quay lại đúng trang kèm `?ref=test`.
- Lỗi: `productId=999999` → *Sản phẩm không tồn tại hoặc đã ngừng bán*; `back=//evil.com` → về `/account/wishlist` (chặn open redirect); POST không có `_csrf` → 403; `GET /account/wishlist/abc` → chuyển về danh sách.
- Chưa đăng nhập: nút tim ở `/products?q=kệ` và trang chủ là link `/login?next=...` giữ nguyên trang đang xem.
- Chưa thử: chạm giới hạn 100 sản phẩm; giao diện tiếng Anh và màn hình điện thoại (chỉ đối chiếu khóa i18n).

**15/12 – Chạy lại toàn bộ F5, F6, F7 + cho thuê trên `main` mới (sau khi gộp F8–F13 của Huy), cùng máy và CSDL ở trên:**
- **Khách (User):** mã sai → *Mã giảm giá không tồn tại*; `LUCKY500K` với đơn 3.250.000 → *chỉ áp dụng cho đơn từ 8.000.000*; `lucky10` → giảm 325.000 (10 %), phí giao Cần Thơ 150.000, tổng 3.075.000. Đặt COD → `OD20261215-0001`, giỏ trống. Đặt đơn khác với `LUCKY10` → *Bạn đã dùng mã này rồi*. Khách hủy đơn (có lý do) → kho cộng lại, mã hoàn lượt, đặt lại với `LUCKY10` được (`OD20261215-0002`). Đơn không mã `OD20261215-0003` = 3.400.000. SQL: `LUCKY10` `used_count` = 1, 1 dòng `coupon_usages`; tồn kho KS-3T-160 15 → 13.
- **Admin đơn hàng:** `OD…-0002` xác nhận → bắt đầu giao (mã vận đơn GHN123456) → đã giao: `/admin/payments` có dòng COD *Đã thanh toán*. Hủy `OD…-0003` không lý do → *Vui lòng nhập lý do hủy*; có lý do → *Đã hủy*; xác nhận lại đơn đã hủy → *đã được người khác xử lý*. Khách yêu cầu trả `OD…-0002` → admin *Đã nhận hàng trả* → thanh toán thành *Đã hoàn tiền*; tồn kho về 15.
- **Admin mã giảm giá:** mã `test 15` + 150 % → 2 lỗi trường; `test15` → lưu `TEST15`; trùng mã bị chặn; sửa, tắt được; xóa `TEST15` (chưa dùng) → xóa hẳn; xóa `LUCKY10` (đã dùng) → *chỉ tắt, không xóa*; bật lại được.
- **Admin vùng giao:** phí −5 bị chặn; sửa phí 160.000 → danh sách hiện 160.000, sửa về 150.000; xóa vùng đã có đơn → *không xóa được*.
- **STAFF:** xem `/admin/coupons`, `/admin/orders`, `/admin/payments`, `/admin/shipping`, `/admin/rentals`, `/admin/rentals/items` (200); `/admin/coupons/new`, bật tắt mã, `/admin/shipping/edit`, `/admin/rentals/items/new|edit` → 403.
- **Cho thuê:** khách thuê đèn gốm 1 tháng → *phải thuê ít nhất 3 tháng*; 2 món × 3 tháng → `RT20261215-0001`, tiền thuê 270.000, cọc 534.000. Admin giữ đồ → giao → chờ nhận lại → nhận về với phí hư hỏng 600.000 → hoàn cọc 0 (phí lớn hơn cọc thì hoàn 0, đúng code); kho cho thuê về 3/3. Admin lập hợp đồng cho khách (sofa Kyoto xám, 4 tháng, TP.HCM) → tiền thuê 1.500.000, cọc 2.247.000, phí giao Miền Nam 300.000; hủy được.
- **Sau khi sửa mã viết hoa:** Build + Run lại (Clean bị lỗi do GlassFish đang giữ thư mục deploy, Build thường thì được); gõ `lucky5` → ô mã và dòng giảm giá hiện `LUCKY5`, giảm 162.500.
- **Chưa thử:** VNPAY (thanh toán, hủy đơn VNPAY đã trả): cần nhập thẻ test trên trang VNPAY, Nhật tự thử.

**Kịch bản kiểm tra nhanh F5–F7 + cho thuê (chạy lại sau mỗi lần sửa phần này):**
1. `User`: thêm 2 phiên bản vào giỏ → sửa số lượng → xóa 1 dòng → *Giỏ (n)* đúng.
2. Thanh toán: nhập mã sai (báo lỗi dưới ô, không 500) → mã đúng (thấy dòng giảm giá) → đặt COD → giỏ về 0, kho giảm.
3. Đặt đơn thứ 2 rồi tự hủy → kho cộng lại.
4. `Admin`: đơn 1 xác nhận → giao → đã giao → `/admin/payments` có dòng COD *Đã thanh toán*.
5. `User` yêu cầu trả → `Admin` nhận hàng trả → kho về như cũ, thanh toán *Đã hoàn tiền*.
6. Cho thuê: `/rentals` → Thuê → thử 2 tháng (báo tối thiểu) → gửi → `Admin` xác nhận (kho cho thuê giảm) → giao → `User` báo trả → `Admin` nhận về với phí hư hỏng → hoàn cọc đúng, kho về đủ.
7. Có VNPAY: đặt đơn VNPAY → trả bằng thẻ test → đơn *Đã thanh toán*, `/admin/payments` có mã giao dịch.

**14/12 – F13 Thu cũ đổi mới (Huy thử tay, kịch bản kế hoạch `docs/plans/trade-in.md` mục 8, GlassFish):**
- Nhóm B (không AI, không key, không mock): 23 bước đạt.
- Nhóm A (chế độ thử `-Dhomenest.ai.mock=true`): 21/22 đạt. A3 (gửi 2 ảnh trong một lần) chưa chạy bằng Playwright; Huy đã thử tay gửi 2 ảnh với AI thật, đạt.
- Nhóm C (AI thật): Playwright 3 lần trả `UNKNOWN` do chưa dùng ảnh đồ thật, không phải lỗi code. Huy thử tay với ảnh đồ thật, AI nhận ra đúng loại, đạt.
- Huy thử tay đạt: đường tự chọn cho giá đúng; Staff đổi tình trạng thì giá đổi theo khung; mã `THUCU` giảm đúng, dùng lần 2 báo hết lượt; kho cũ, khung giá và khóa mã đúng.
- Lỗi sửa trong lúc làm: đồng ý giá 0 đ. Đã thêm flash `tradein.flash.acceptedFree` và hộp xác nhận `tradein.view.acceptConfirmFree`.
- Dữ liệu thử localhost (`ti_user2`..`ti_user8`, `TC20261214-0001`..`0019`, đơn `OD20261214-0001`..`0005`): tạo lại CSDL trước demo.

**14/12 – F8 Tư vấn AI (theo kế hoạch `docs/plans/f8-ai-consultant.md`, báo cáo coder và Huy thử tay):**
- Chế độ thử (`-Dhomenest.ai.mock=true`): A1–A30 đã chạy.
- Không key, không mock: B1–B8 đã chạy. B3–B5 và A21 chạy lại. B6 đổi hành vi: ngân sách quá thấp thì ra 1 món rẻ nhất kèm cảnh báo *Vượt ngân sách*, không còn báo trống.
- AI thật (key trên máy demo): 5 tin tới AI. 4 tin trả lời đúng tiếng Việt, thẻ là sản phẩm thật, giá đúng CSDL, `finish_reason` = `stop`. 1 tin dùng để chẩn đoán lỗi `SSLHandshakeException`, đã xử lý bằng `SSLContext` riêng trong `AiClient`.
- Điểm sao trang sản phẩm F10 sau khi đổi sang `RatingSummary.of`: đã kiểm.
- Chưa ghi nhận: D5 (dự phòng khi mất mạng thật).
- Chưa kiểm `finish_reason` và token cho chế độ thử (chế độ thử không gọi AI).

**13/12 – F9 Báo giá B2B (coder theo kế hoạch `docs/plans/f9-quotes.md`, Playwright + SQL trên GlassFish `http://localhost:8080/furniture`):**
- 34 kịch bản mục 8 của kế hoạch đạt (theo báo cáo coder), gồm hết hạn (sửa `valid_until` rồi chạy timer) và sửa thông báo giảm sâu thành 20,3 %.
- Huy thử tay 5 bước ngày 13/12 đạt.
- Email chưa gửi SMTP thật: `MailService` chỉ ghi nội dung vào `server.log`.

**PR CSDL F12 + F9 + F13 (13/12, coder, Playwright + SQL trên GlassFish):**
- Chạy `FurnitureShop.sql` rồi `SeedData.sql`: không lỗi, 44 bảng. `order_items.warranty_months` không NULL; 4 yêu cầu bảo hành mẫu; 8 loại thu cũ; `coupons.source` chỉ có `MANUAL`.
- Vi phạm ràng buộc: `source = 'X'` bị CHECK chặn; yêu cầu bảo hành thứ 2 đang mở cho cùng món bị unique `ux_wc_open` chặn.
- Đơn COD mới: `warranty_months` = 12 (theo sản phẩm lúc mua). Sửa sản phẩm lên 24 thì đơn mới ghi 24; sửa lên 36 thì đơn cũ vẫn 24.
- `/checkout` nhập `TEST10` giảm 200.000; hủy đơn thì kho cộng lại và mã được hoàn lượt.
- `/admin/coupons` tạo mã thì `source = MANUAL`. `/admin/events` không liệt kê mã cá nhân; POST gửi id mã cá nhân bị chặn, DB không đổi.
- Trang chủ, sản phẩm, đơn hàng, đánh giá mở không lỗi.
- **Giới hạn:** chưa kiểm nội dung câu lỗi `error.event.prizeCoupon`; chưa chạy qua UI kịch bản F11; hủy đơn có mã đã thử (theo báo cáo coder).

**04/12 (Claude, thiết kế phòng 3D + tách trang danh mục + kích thước 3 cột, chưa chạy trên GlassFish):** `room-planner.js` qua `node --check`; mở trang bằng Chrome không đầu với JSON sản phẩm giả: thêm 4 sản phẩm, kéo đồ, kéo góc thành tường chéo, bấm đôi thêm góc, xem 3D góc mặc định và từ trên: không lỗi JS, dữ liệu lưu vào `localStorage`. Buổi chiều: kéo giường ra ngoài theo đường chéo thì dừng đúng ở góc (79.5, 99.5) = sát 2 tường; nhập độ cao 999 cho kệ cao 160 trong phòng 270 thì bị giới hạn 110; PageUp ×8 nâng bàn 40 cm; kéo 1 góc vào trong làm phòng hẹp lại thì cả 4 món tự dồn vào trong, không món nào bị báo ngoài phòng. Nút góc: chưa chọn gì bấm Thêm góc thì tường trên (dài nhất, 500 cm) được chia đôi tại (250, 0); chọn tường phải rồi Thêm góc thì có góc (500, 200), kéo vào 130 cm thành phòng lõm 6 góc, 3D dựng đúng; chọn góc rồi Xóa góc còn 5 góc. Sửa lỗi buổi chiều: kéo 1 góc thành tường chéo rồi gõ dài 700 (không Enter) thì phòng giãn ra mà góc chéo vẫn giữ (405,330 → 567,330); gõ cao 300 + Enter không làm phòng thành chữ nhật; cuộn phóng to 6 nấc tại kệ sách ở góc thì kệ gần như đứng yên dưới con trỏ (lệch ~7 px); Shift + kéo dời được khung nhìn. Va chạm: thêm 4 món rồi kéo mỗi món đâm vào món khác: kiểm lại từng cặp bằng script Python (cùng công thức SAT) không cặp nào lấn nhau; bàn nâng 85 cm kéo lên trên sofa được, hạ về 0 thì dừng ở 82 cm. `ProductVariant` + `VariantForm` biên dịch và chạy thử bằng javac với bản giả JPA. SQL patch chưa chạy thử (không có SQL Server). Đối chiếu khóa: mọi khóa dùng trong JSP mới có trong cả 2 file.

**04/12 (ghép F2–F4, chưa chạy trên GlassFish):** biên dịch toàn bộ `furniture-ejb` + `furniture-web` bằng javac với bản giả API Jakarta EE: không lỗi. Đối chiếu khóa: mọi khóa dùng trong JSP, Servlet, EJB có trong cả 2 file, không trùng khóa.

**03/12 (F10a, chưa chạy trên GlassFish):** biên dịch các file Java mới / đã sửa bằng javac 21 với bản giả API Jakarta EE: không lỗi. Chạy thử `HtmlUtil.clean` với jsoup: bỏ `<script>`, `onclick`, `href="javascript:..."`, `<iframe>`, giữ link `/uploads/...`. Đối chiếu khóa: mọi khóa dùng trong JSP, Servlet, EJB đều có trong cả 2 file. `home.js` qua `node --check`. Dòng ≤ 80 ký tự, thụt lề Tab ở 24 file Java có tên Vy.

**02/12 (chạy thật trên GlassFish 7 + SQL Server):** đăng nhập 3 vai trò; trang cá nhân; đặt lịch, xác nhận, đổi giờ, hoàn tất, hủy; lọc lịch hẹn theo trạng thái, showroom, nhân viên; dashboard theo vai trò. Toàn bộ Java biên dịch không lỗi; 2 file i18n khớp khóa.

**09/11:**

- Biên dịch toàn bộ Java: không lỗi.
- Chạy thử `I18n.t()` với file properties thật:
  - Mặc định là `vi`.
  - Câu có tham số hiển thị đúng ở cả 2 ngôn ngữ: "Hiển thị 1–10 trên 1.234" và "Showing 1–10 of 1,234".
  - Khóa không tồn tại thì trả lại nguyên chuỗi.
- Đối chiếu khóa: mọi khóa dùng trong JSP, Servlet, EJB và JS đều có trong cả 2 file, không có khóa thừa.
- Render và chụp trang chủ, đăng nhập, đăng ký, 404, dashboard, danh sách user và form user ở cả VI và EN, trên máy tính và điện thoại:
  - Không lỗi JS, không tràn ngang.
  - Toast, hộp xác nhận, Ctrl+K, nút ẩn/hiện mật khẩu và tooltip biểu đồ đổi chữ đúng theo ngôn ngữ.

**Sau khi chép code mới:** chạy **Clean and Build** trên project cha rồi **Run** EAR. Nếu chỉ deploy lại phần web, GlassFish có thể vẫn chạy bản cũ.

**13/12 – F12 Bảo hành & lắp đặt (coder theo kế hoạch `docs/plans/f12-warranty.md`, Playwright + SQL trên GlassFish `http://localhost:8080/furniture`):**
- 36 kịch bản mục 8 của kế hoạch đạt (theo báo cáo coder). Kịch bản 31 và 36 cần chạy SQL Server thủ công; người chạy lại kiểm.
- Kiểm lại F10 (đánh giá có ảnh sau `JsonUtil`) và F11 (xác nhận, đổi giờ, hủy, chặn trùng giờ sau `StaffSchedule`). Huy thử tay ngày 13/12 đạt.
- Chưa thử: ảnh > 5 MB, file `.jpg` giả, SMTP thật, nhánh Hoàn tất có phí sau khi sửa kiểm giờ hẹn.
