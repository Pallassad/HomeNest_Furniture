# HomeNest – Prompt làm chức năng bằng 3 agent

> Dùng trong Claude Code, mở tại thư mục có Git `E:\Project 4\HomeNest_Furniture-git`.
> Agent nằm ở `.claude/agents/`: `homenest-planner` (Opus) · `homenest-coder` (Sonnet) · `homenest-reporter` (Haiku).
> Thứ tự chức năng theo `CLAUDE.md` mục 0.1.1. #1 (Nhật) và #4 (Đăng) do người phụ trách tự làm bằng cùng bộ prompt; dây chuyền của Huy là #3 → #5 → #6 → #7 → #8.

---

## 1. Cho 3 agent chạy cùng lúc: làm theo dây chuyền

Ba agent không làm chung 1 chức năng cùng lúc, vì coder cần kế hoạch xong trước và reporter cần code xong trước. Cách chạy song song là **lệch nhau 1 chức năng**, giống dây chuyền:

```
Thời gian ───────────────────────────────────────────────────────────────►
planner  (nền, Opus)    [KH #3][KH #5]        [KH #6]               [KH #7]
coder    (Sonnet)              [code #3 ......]       [code #5 ......]
BẠN (thử 5 bước, "ok")                [ok  ][chốt KH #5]     [ok  ][chốt KH #6]
reporter (nền, Haiku)                       [BC #3]→commit         [BC #5]→commit
```

| Quy tắc | Lý do |
| --- | --- |
| **planner luôn chạy nền, đi trước coder 1 chức năng** | Chỉ ghi vào `docs/plans/`, không đụng file code, nên chạy cùng coder không sao |
| **Mỗi lúc chỉ có 1 coder** | Máy chỉ có 1 GlassFish (cổng 8080), 1 CSDL `FurnitureShop` và 1 trình duyệt Playwright. Thêm nữa, 2 coder sẽ cùng sửa 2 file i18n, `_sidebar.jspf`, `AuthFilter`... |
| **coder tự test trên GlassFish** (đổi 12/12/2026): tự tạo lại CSDL `FurnitureShop` trên máy bằng `sqlcmd -E` (`FurnitureShop.sql` → `SeedData.sql`, thêm `-I`), build bằng `mvn` (không có thì nhắn bạn bấm Clean and Build + Run EAR rồi chờ), `asadmin start-domain` nếu GlassFish chưa chạy, deploy, chạy hết kịch bản mục 8 bằng Playwright, sửa tới khi đạt | Không phải chờ bạn test từng kịch bản. Chỉ xóa / tạo lại CSDL `FurnitureShop` trên máy đã cho phép |
| **Coder báo đạt → phiên chính gửi bạn 5 bước thử nhanh luồng chính** | Bạn tự bấm 5 bước, báo "ok" thì mới chạy reporter |
| **reporter chạy sau khi bạn báo "ok"**, cùng lúc với planner | reporter sửa `docs/NhatKy.md`, `CLAUDE.md` và đọc `git diff` của nhánh. Nếu coder chức năng sau đang đổi nhánh / sửa file thì báo cáo sẽ lẫn 2 chức năng |
| **Commit chức năng N rồi mới gọi coder chức năng N+1** | Mỗi chức năng 1 nhánh, 1 PR, dễ cho Đăng / Nhật duyệt |

**Vì sao không cho 2 coder chạy 2 worktree (`isolation: worktree`)?** Worktree tách được file, nhưng không tách được GlassFish, CSDL và trình duyệt. NetBeans cũng chỉ deploy từ 1 thư mục. Với đồ án này, cách đó dễ hỏng hơn là nhanh hơn.

**Đã cài sẵn trong `.claude/agents/`:** `homenest-planner` và `homenest-reporter` có `background: true` (luôn chạy nền). `homenest-coder` không được sửa `CLAUDE.md`, `docs/NhatKy.md`, `README.md`, `docs/plans/`, và phải kiểm nhánh Git trước khi sửa code. Mỗi agent có màu riêng (tím / xanh lá / xanh dương) để dễ nhìn.

---

> **Số PR trên GitHub khác số thứ tự chức năng ở mục 0.1.1** (VD F10 Đánh giá là PR #2 trên GitHub, còn trong mục 0.1.1 là số 3). Khi nói về PR, ghi cả số PR và tên chức năng.

## 2. Prompt cho từng bước của dây chuyền

> Mở Claude Code trong **bản có Git**: `E:\Project 4\HomeNest_Furniture-git`. Coder cần đổi nhánh, reporter cần `git diff`; bản `HomeNest_Furniture-main` không có Git.

| Chức năng | Nhánh | File kế hoạch |
| --- | --- | --- |
| #3 F10 Đánh giá | `huy/f10-reviews` | `f10-reviews.md` |
| #5 F12 Bảo hành | `huy/f12-warranty` | `f12-warranty.md` |
| #6 F9 Báo giá B2B | `huy/f9-quotes` | `f9-quotes.md` |
| #7 F8 Tư vấn AI | `huy/f8-ai` | `f8-ai-consultant.md` |
| #8 Thu cũ đổi mới | `huy/trade-in` | `trade-in.md` |

Nhánh mới tạo từ `main`. Nếu PR của chức năng trước chưa được merge thì tạo từ nhánh của chức năng trước.

**A. Đầu mỗi phiên (dán 1 lần)**
```
Đọc CLAUDE.md mục 0.1 và docs/HomeNest_Prompts_Agents.md mục 1.
Trong phiên này bạn điều phối 3 agent ở .claude/agents theo dây chuyền:
- homenest-planner chạy nền, luôn đi trước coder 1 chức năng.
- Mỗi lúc chỉ 1 homenest-coder. Không gọi coder khi tôi chưa trả lời "Câu hỏi cần chốt" của kế hoạch.
- homenest-reporter chỉ chạy khi tôi báo đã test xong trên GlassFish. Lúc reporter chạy thì không gọi coder.
- Bạn (phiên chính) không tự sửa code khi coder đang chạy.
Agent nào xong thì tóm tắt cho tôi trong 3–5 dòng và nói bước tiếp theo.
```

**B. Bắt đầu: lập 2 kế hoạch cùng lúc (chỉ lần đầu)**
```
Chạy song song 2 agent homenest-planner (nền):
1. Kế hoạch #3 F10 Đánh giá theo prompt #3 ở docs/HomeNest_Prompts_Agents.md mục 3.
2. Kế hoạch #5 F12 Bảo hành theo prompt #5 ở cùng file.
Xong cái nào thì liệt kê "Câu hỏi cần chốt" của cái đó cho tôi.
```

**C. Code chức năng N + lập kế hoạch chức năng N+2 (cùng lúc)**
```
Tôi trả lời mục 9 "Câu hỏi cần chốt" của docs/plans/<file N>:
1. ...
2. ...
Chạy cùng lúc:
- homenest-coder: làm theo docs/plans/<file N> trên nhánh <nhánh N>. Làm lần lượt mục 7, build sau mỗi nhóm việc,
  chạy hết kịch bản mục 8 bằng Playwright. Không commit.
- homenest-planner (nền): lập kế hoạch #<N+2> theo prompt #<N+2> ở docs/HomeNest_Prompts_Agents.md mục 3.
```

**D. Sửa lỗi sau khi bạn chạy thật trên NetBeans / GlassFish**
```
Dùng homenest-coder sửa lỗi cho docs/plans/<file N> (nhánh <nhánh N>).
Tôi đã Clean and Build + Run EAR, kết quả:
- Kịch bản 3: lỗi 500, server.log ghi: <dán đoạn lỗi>
- Kịch bản 5: <mô tả>
Tìm nguyên nhân gốc trước khi sửa (CLAUDE.md mục 5.3 bẫy kỹ thuật).
```

**E. Báo cáo + commit (rồi mới sang chức năng sau)**
```
Tôi đã test trên GlassFish: <Đạt hết / kịch bản X lỗi nhưng chấp nhận vì ...>.
1. Dùng homenest-reporter báo cáo docs/plans/<file N>, ghi nhật ký vào
   đầu docs/NhatKy.md, cập nhật CLAUDE.md (bảng tiến độ mục 1, đánh dấu ✅ ở mục 0.1.1).
2. Reporter xong thì commit nhánh <nhánh N> với tác giả Pham Nhut Gia Huy <huyct481@gmail.com>,
   không thêm Co-Authored-By, push và mở PR vào main (nếu PR chức năng trước chưa merge thì base là nhánh của chức năng trước, mô tả ghi "merge PR đó trước").
3. Báo tôi các "Câu hỏi cần chốt" của kế hoạch chức năng tiếp theo (đã có sẵn trong docs/plans/).
```

Sau bước E quay lại bước C với chức năng tiếp theo.

**Chức năng nhỏ, muốn chạy liền 3 bước** (không song song)
```
Làm chức năng <tên> theo quy trình:
1. homenest-planner lập kế hoạch. DỪNG cho tôi đọc và trả lời câu hỏi.
2. Sau khi tôi đồng ý: homenest-coder code theo kế hoạch trên nhánh <nhánh>.
3. Tôi test xong thì homenest-reporter báo cáo, ghi docs/NhatKy.md và cập nhật CLAUDE.md.
```

---

## 3. Prompt bước 1 (planner) cho từng chức năng

### #1 – F6 Danh sách yêu thích (Nhật)
```
Dùng agent homenest-planner lập kế hoạch cho chức năng F6 Danh sách yêu thích (bảng wishlists).
Ghi ra docs/plans/f6-wishlist.md. Author trong header: Nguyen Si Minh Nhat.

Yêu cầu:
- Khách đã đăng nhập bấm nút tim ở trang chi tiết sản phẩm và thẻ sản phẩm (/products, Hàng mới về trên trang chủ) để thêm / bỏ yêu thích. Chưa đăng nhập thì chuyển sang đăng nhập rồi quay lại.
- Trang /account/wishlist (AuthFilter tự chặn): danh sách, giá thấp nhất, còn hàng / hết hàng, nút Bỏ, nút Thêm vào giỏ (chọn biến thể).
- Mục "Yêu thích" trong menu tài khoản (_nav.jspf) và header.
- Entity Wishlist + WishlistPK + WishlistFacade đã có. Làm WishlistService theo mẫu CartService.
- Sản phẩm bị ẩn hoặc ngừng bán vẫn hiện trong danh sách nhưng ghi "Ngừng bán", không thêm vào giỏ được.
Kiểm tra: khóa kép, bấm tim 2 lần liên tiếp, IDOR.
```

### #2 – F10 Gắn không gian + sản phẩm vào bài viết (Huy, đứng tên Vy)
```
Dùng agent homenest-planner lập kế hoạch cho F10: gắn không gian và sản phẩm liên quan vào bài viết
(cột posts.space_id, bảng post_products). Ghi ra docs/plans/f10-post-links.md.
Author trong header file mới: Nguyen Ngoc Tuong Vy. Sửa file có sẵn thì thêm khối EDIT1.

Yêu cầu:
- Form /admin/posts: chọn 1 không gian (có thể để trống), chọn tối đa N sản phẩm (ô tìm sản phẩm, đề xuất N).
- Trang /posts/{slug}: khối "Sản phẩm trong bài" (thẻ sản phẩm, chỉ sản phẩm khách được thấy); /posts lọc được theo không gian.
- Không truy vấn thẳng bảng của F2: dùng hàm có sẵn trong ProductCatalogLocal / CategoryServiceLocal / ProductServiceLocal.
  Nếu thiếu hàm thì đề xuất thêm hàm vào interface của Đăng (ghi rõ chữ ký) để tôi báo Đăng.
- Sản phẩm bị ẩn sau khi gắn: bài viết tự bỏ qua, không lỗi.
```

### #3 – F10 Đánh giá (Huy, đứng tên Vy)
```
Dùng agent homenest-planner lập kế hoạch cho F10 Đánh giá sản phẩm (bảng reviews).
Ghi ra docs/plans/f10-reviews.md. Author: Nguyen Ngoc Tuong Vy.
ReviewService / ReviewServiceLocal hiện là bản khung (ném error.notImplemented), viết thật.

Theo HomeNest_Spec.md mục 5 F10:
- Chỉ đánh giá món của đơn đã giao: kiểm bằng OrderServiceLocal.findDeliveredItem(orderItemId, userId).
- Mỗi dòng đơn (order_item) tối đa 1 đánh giá; 1–5 sao, nội dung, ảnh lưu JSON (tải lên bằng UploadService, giới hạn số ảnh).
- Nút "Viết đánh giá" ở trang Đơn của tôi (/account/orders) cạnh từng món của đơn DELIVERED.
- Trang chi tiết sản phẩm: điểm trung bình + số lượt (ReviewService.summary), danh sách đánh giá phân trang, lọc theo số sao.
- Quản trị /admin/reviews (bật menu nav.reviews): xem, tìm, ẩn / hiện (đặc tả: Admin ẩn). Đề xuất STAFF được làm gì.
- Đánh giá bị ẩn không tính vào điểm trung bình.
Câu hỏi cần chốt: khách có sửa / xóa đánh giá của mình không; đơn đã trả hàng (RETURNED) có được đánh giá không.
```

### #4 – F2 Combo theo không gian (Đăng)
```
Dùng agent homenest-planner lập kế hoạch cho F2 Combo theo không gian (bảng combos, combo_items).
Ghi ra docs/plans/f2-combos.md. Author: Nguyen Van Dang.

Theo HomeNest_Spec.md mục 5 F2:
- Quản trị /admin/combos (thay nút mẫu nav.roomBundles trong _sidebar.jspf): thêm / sửa / ẩn combo; chọn không gian,
  nhiều biến thể kèm số lượng, giảm giá 0–50%, ảnh (UploadService). Phân quyền giống sản phẩm.
- Trang khách: danh sách combo theo không gian, chi tiết combo (tổng giá gốc, giá sau giảm, tiết kiệm bao nhiêu).
- Nút "Thêm combo vào giỏ": ProductCatalog.comboLines(comboId) tách thành từng món rồi CartService.addItems.
  Phân tích rõ: giảm giá combo áp vào giỏ thế nào (giỏ đang tính giá từng biến thể) – đưa phương án vào "Câu hỏi cần chốt".
- Combo có biến thể hết hàng / ngừng bán thì báo, không thêm được.
- KHÔNG làm combo 3D (đó là việc phụ ở CLAUDE.md 0.1.2).
```

### #5 – F12 Bảo hành & lắp đặt (Huy, đứng tên Vy)
```
Dùng agent homenest-planner lập kế hoạch cho F12 Bảo hành & lắp đặt (bảng warranty_claims).
Ghi ra docs/plans/f12-warranty.md. Author: Nguyen Ngoc Tuong Vy.
Entity WarrantyClaim + Facade đã có, chưa có service và trang nào.

Theo HomeNest_Spec.md mục 5 F12:
- Loại: REPAIR, MAINTENANCE, ASSEMBLY. Chỉ cho món của đơn đã giao (OrderServiceLocal.findDeliveredItem).
- Hạn bảo hành = delivered_at + products.warranty_months. Quá hạn: is_paid = 1, Staff nhập phí (fee).
- Vòng đời: NEW → ASSIGNED (bắt buộc technician_id + scheduled_at, kỹ thuật viên lấy từ UserService.listStaff)
  → IN_PROGRESS → DONE (bắt buộc completed_at) / REJECTED (bắt buộc result_note).
  Kiểm tra kỹ thuật viên không bị trùng lịch (tham khảo AppointmentService.staffBusy).
- Khách: gửi yêu cầu từ trang Đơn của tôi (mô tả, ảnh qua UploadService), trang "Bảo hành của tôi" xem tiến độ, hủy khi còn NEW.
- Quản trị /admin/warranty (thay nút mẫu nav.warranty): tab theo trạng thái, phân công, cập nhật kết quả.
- Email báo khách khi đổi trạng thái (MailService, tham khảo AppointmentMail).
Câu hỏi cần chốt (đặc tả mục 12): có thêm cột warranty_months vào order_items để chụp lại lúc mua không
(nếu có thì sửa database/FurnitureShop.sql + SeedData.sql và chỗ sửa trong OrderService.placeOrder – file của Nhật, dùng EDIT1).
```

### #6 – F9 Báo giá B2B (Huy, đứng tên Vy)
```
Dùng agent homenest-planner lập kế hoạch cho F9 Báo giá B2B (bảng quote_requests, quote_items).
Ghi ra docs/plans/f9-quotes.md. Author: Nguyen Ngoc Tuong Vy.
QuoteService đang là bản khung; OrderService.createFromQuote đang ném error.notImplemented.

Theo HomeNest_Spec.md mục 5 F9 và mục 6:
- Gửi yêu cầu (khách vãng lai cũng được, user_id = NULL): công ty, người liên hệ, SĐT (PhoneUtil), email,
  nhóm không gian, diện tích, ngân sách, yêu cầu chi tiết → NEW. Email xác nhận cho khách.
- Staff lập báo giá: các dòng (biến thể, số lượng, đơn giá báo, có thể thấp hơn giá lẻ), quoted_total, valid_until → QUOTED,
  gửi email kèm link xem báo giá. Đặc tả: Admin duyệt giá giảm sâu – đề xuất ngưỡng (ví dụ giảm > X%).
- Khách đồng ý (ACCEPTED) / từ chối (REJECTED). Khách vãng lai xem báo giá bằng link có token (không đoán được, chống IDOR).
- Quá valid_until thì EXPIRED: phân tích nên kiểm khi đọc (lazy) hay dùng EJB @Schedule.
- Staff chuyển thành đơn: OrderService.createFromQuote(quoteId) (file của Nhật, dùng EDIT1) – dùng giá trong báo giá,
  trừ kho qua ProductCatalog.adjustStock, đơn PENDING, COD, ghi order_id, báo giá → CONVERTED, tất cả trong 1 transaction.
  Khách vãng lai: UserService.findOrCreateCustomer(email, name, phone). Địa chỉ giao lấy từ đâu → đưa vào câu hỏi.
- QuoteService.createFromAppointment(appointmentId): sau lịch khảo sát HOME_VISIT đã COMPLETED, nút "Tạo yêu cầu báo giá"
  ở /admin/appointments.
- Trang khách: form /quotes/new, "Báo giá của tôi" trong /account; quản trị /admin/quotes (thay nút mẫu common.businessQuotes).
Lưu ý CLAUDE.md 5.3: BusinessException rollback = true khi gọi chéo EJB.
```

### #7 – F8 Tư vấn AI (Huy)
```
Dùng agent homenest-planner lập kế hoạch cho F8 Tư vấn nội thất bằng AI (bảng ai_sessions, ai_messages).
Ghi ra docs/plans/f8-ai-consultant.md. Author: Pham Nhut Gia Huy.

Theo HomeNest_Spec.md mục 5 F8:
- Khách mở phiên: nhóm không gian (HOME/OFFICE/RESTAURANT), diện tích, ngân sách, phong cách, số người.
- Mỗi tin nhắn: server lấy sản phẩm thật bằng ProductCatalog.searchForAdvice(spaceGroup, style, maxPrice, limit),
  gửi kèm câu hỏi cho AI; AI CHỈ được gợi ý trong danh sách đó. Kiểm lại productId / variantId AI trả về,
  bỏ món không có trong danh sách.
- Lưu ai_messages; gợi ý lưu cột suggested_products JSON [{productId, variantId, qty, reason}] (dùng jakarta.json).
- Giao diện chat (trang khách), thẻ sản phẩm gợi ý, nút "Thêm tất cả vào giỏ" → CartService.addItems.
- Quản trị: STAFF / ADMIN xem lịch sử phiên (thay nút mẫu nav.aiConsultations).
- API key đặt bằng biến môi trường HOMENEST_AI_KEY (xem README mục 2.4), KHÔNG đặt bằng JVM option
  (GlassFish ghi giá trị JVM option vào server.log). Chưa đặt key thì trang báo "tạm ngừng" và không lỗi.
  Không commit key (repo public).
- Giới hạn chi phí demo: số tin nhắn / phiên, số phiên / ngày / khách, giới hạn token, thời gian chờ (timeout) gọi API.
- Gọi HTTP bằng java.net.http.HttpClient (không thêm thư viện nếu không cần).
Câu hỏi cần chốt: so sánh 2–3 nhà cung cấp AI (chất lượng tiếng Việt, giá, có gói miễn phí / thử không, cách lấy key)
và đề xuất 1; khách chưa đăng nhập có chat được không.
Thiết kế phần gọi AI thành 1 lớp dùng chung (ví dụ AiClient) vì chức năng Thu cũ đổi mới (#8) sẽ dùng lại.
```

### #8 – Thu cũ đổi mới (Huy)
```
Chỉ chạy khi docs/plans/f8-ai-consultant.md đã chốt (cần lớp AiClient của F8).
Dùng agent homenest-planner lập kế hoạch cho chức năng Thu cũ đổi mới. Ghi ra docs/plans/trade-in.md.
Author: Pham Nhut Gia Huy.
Chức năng này CHƯA có trong HomeNest_Spec.md: ngoài kế hoạch, viết thêm 1 mục đặc tả theo mẫu F1–F12
(bảng, luồng, vòng đời, hợp đồng EJB) để tôi chép vào HomeNest_Spec.md.

Các quyết định đã chốt (CLAUDE.md mục 0.1.1 số 8):
1. Khách gửi yêu cầu thu: ảnh đồ cũ, mô tả. AI (dùng lại lớp gọi AI của F8) phân loại loại đồ + tình trạng A/B/C/D.
   AI lỗi hoặc chưa cấu hình thì khách tự chọn loại và tình trạng.
2. Giá thu lấy từ BẢNG KHUNG GIÁ do Admin quản lý (loại đồ × tình trạng), AI không tự đặt giá.
   Staff kiểm tra thực tế, có thể sửa tình trạng rồi chốt giá.
3. Chốt giá → tự phát mã giảm giá cá nhân, dùng 1 lần, qua CouponService.issuePersonal (làm hàm này trong chức năng này,
   file của Nhật, dùng EDIT1). Mã thu cũ KHÔNG dùng chung với mã giảm giá khác trên cùng 1 đơn
   (kiểm ở CouponService.preview / apply).
4. Tách kho: đồ thu về vào KHO CŨ riêng (chờ kiểm tra → đã thu → tái chế / thanh lý), không bao giờ hiện như hàng mới,
   không dùng ProductCatalog.adjustStock.
- Thiết kế bảng mới (thêm vào database/FurnitureShop.sql, dữ liệu mẫu khung giá vào SeedData.sql), vòng đời yêu cầu thu, trang khách, trang quản trị (yêu cầu thu, khung giá, kho cũ).
Câu hỏi cần chốt: khách có phải đăng nhập không; có thu tận nhà không (dùng lịch HOME_VISIT của F11?);
hạn dùng mã thu cũ; khách từ chối giá thì sao.
```

---

## 4. Mẹo

- Gọi agent bằng tên trong câu, ví dụ "Dùng agent homenest-planner…". Cũng có thể gõ `@homenest-planner` nếu Claude Code gợi ý.
- Agent chạy nền mà cần quyền (ví dụ planner ghi file vào `docs/plans/`) thì hộp xin quyền hiện ở phiên chính, có ghi tên agent. Bấm Esc chỉ từ chối đúng lệnh đó.
- Gõ `/agents` để xem / sửa 3 agent. Đang chạy 1 agent ở chế độ chờ mà muốn làm việc khác thì bấm Ctrl+B để đẩy nó xuống nền.
- Kế hoạch chưa ổn thì yêu cầu sửa: `Dùng homenest-planner sửa docs/plans/<file>: mục 3 bỏ cột X, mục 7 tách việc 4 thành 2 bước.`
- Nếu đang làm mà Claude đề xuất việc ngoài kế hoạch, trả lời: `Ghi vào CLAUDE.md mục 0.1.2, chưa làm.`
- Commit do bạn tự làm, hoặc nói rõ: `Commit với tác giả Pham Nhut Gia Huy <huyct481@gmail.com>, không thêm Co-Authored-By.`
- Trước khi nộp: đổi `EventServiceLocal.UNLIMITED_SPINS` về `false`.
