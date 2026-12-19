# Claude.md – Ghi chú những phần đã làm

> File này ghi lại **những gì đã làm trong project** và **cách dùng đa ngôn ngữ VI | EN**, để cả nhóm (và Claude ở phiên sau) nắm nhanh.
> Hướng dẫn cài đặt / chạy xem `README.md`.
> **Đặc tả đầy đủ đề tài, 12 chức năng, luồng xử lý, hợp đồng EJB và việc còn lại: `HomeNest_Spec.md`. Chỉ đọc mục của chức năng đang làm.**
> Cập nhật lần cuối: 14/12/2026 (F8 Tư vấn AI xong; F9 Báo giá B2B xong; F12 Bảo hành & lắp đặt xong; F13 Thu cũ đổi mới xong; PR CSDL F12 + F9 + F13: 44 bảng).

Đặc tả: `HomeNest_Spec.md` – chỉ đọc mục của chức năng đang làm.

> ⚠️ **TRƯỚC KHI NỘP BÀI / DEMO CHÍNH THỨC:** đổi `EventServiceLocal.UNLIMITED_SPINS` từ `true` về **`false`** (file `furniture-ejb/src/main/java/com/furniture/service/EventServiceLocal.java`), rồi Clean and Build lại. Đang để `true` cho dễ test: khách quay vòng quay may mắn không giới hạn, trang `/events` hiện dải "Chế độ thử". Để `false` thì mỗi khách chỉ quay 1 lần / sự kiện.

> ⚠️ **TRƯỚC KHI NỘP / DEMO:** kiểm `-Dhomenest.ai.mock` **không** có trong JVM Options của GlassFish trên máy demo. Chế độ thử giả lập AI, lúc đó không gọi AI thật. Nếu có thì xóa rồi khởi động lại GlassFish.

---

## 0. Quy tắc viết code (bắt buộc, áp dụng cho mọi thành viên và Claude)

**Code phải ngắn gọn, không dài dòng lan man.** Chức năng vẫn phải đầy đủ, nhưng viết theo cách ngắn và dễ đọc nhất có thể.

- **Không chép lại đoạn code đã có.** Thấy đoạn giống nhau từ 2 chỗ trở lên thì tách thành hàm dùng chung. Trước khi viết hàm mới, xem các hàm sẵn có:

| Cần làm | Dùng hàm có sẵn |
| --- | --- |
| Kiểm tra chuỗi rỗng, cắt khoảng trắng | `TextUtil.isBlank(s)`, `TextUtil.trimToNull(s)` |
| Kiểm tra email | `TextUtil.isEmail(s)` |
| Tìm kiếm LIKE (thoát `%`, `_`) | `TextUtil.likePattern(kw)` + `LIKE :kw ESCAPE '\'` |
| Số điện thoại khách | `PhoneUtil.normalize(s)`, `PhoneUtil.isValid(s)` |
| Phân trang | `PageResult.fetch(countQuery, listQuery, params, page, size)` |
| Lỗi cho đúng 1 ô nhập | `throw BusinessException.field("price", "error.price.negative");` |
| Hiện lại form khi có lỗi (Servlet) | `I18n.showErrors(req, e);` |
| Tạo slug từ tiêu đề (bỏ dấu) | `TextUtil.slugify(title, maxLength)` |
| Kiểm tra link ảnh / link bấm (chặn `javascript:`) | `TextUtil.isSafeUrl(url, allowLocal)` |
| Lọc HTML người dùng soạn (chống XSS) | `HtmlUtil.clean(html)`, `HtmlUtil.hasContent(html)` |
| Phần đường dẫn sau `/admin/xxx/*` | `WebUtils.action(req)` |
| Form có ảnh tải lên (lưu ảnh, xóa ảnh cũ / ảnh rác) | `Uploads.save(req, uploadService, "ô file", "thư mục", ảnhCũ, url -> ...)`; nhiều file một lần: `uploadService.save("thư mục", in)` (xem `AdminProductServlet.saveImage`) |
| Slug không trùng trong bảng | `CatalogUtil.uniqueSlug(em, "Product", tên, độDàiCột, idĐangSửa)` |
| Đọc tiền / số nguyên người dùng nhập | `CatalogUtil.parseMoney(s)`, `CatalogUtil.parseInt(s)` |
| Giá trị thuộc tập cho phép (an toàn với `null`) | `CatalogUtil.isOneOf(set, value)` |
| Lớp cha cho servlet quản trị (điều hướng, chạy thao tác + flash) | `AbstractAdminServlet` |

- **Không tạo đối tượng thừa** chỉ để gọi một hàm kiểm tra (VD tạo `UserForm` chỉ để kiểm tra mật khẩu): sửa hàm để nhận thẳng tham số.
- **Hai hàm gần giống nhau** (VD xóa / đặt mặc định) thì gộp thành 1 hàm có tham số `boolean`.
- **Chú thích ít mà đúng chỗ:** chỉ ghi khi giải thích *vì sao* (lý do bảo mật, lỗi của thư viện...). Không ghi chú lặp lại điều code hoặc khóa i18n đã nói rõ (VD không viết `// Vui lòng nhập email.` phía trên `"error.email.required"`).
- Vẫn tuân thủ chuẩn CUSC (tóm tắt ngay bên dưới).

### Tóm tắt tiêu chuẩn lập trình Java CUSC (WEB1210_07.13 v1.1)

**1. Tổ chức file**
- Mỗi file `.java` chỉ có 1 public class / interface, đặt đầu tiên. File không quá **2000 dòng**.
- Thứ tự trong file: chú thích đầu file → `package` → `import` → class.
- Thứ tự trong class: Javadoc class → khai báo class → hằng số (`static final`) → biến `static` → biến instance → constructor → các method (nhóm theo chức năng) → getter/setter → inner class. Mỗi nhóm xếp theo `public` → `protected` → mặc định → `private`.

**2. Chú thích đầu file (bắt buộc)**
```java
//---------------------------- MAIN ----------------------------//
//  Filename		:	AppointmentService.java
//  Purpose			:	Nghiep vu dat lich showroom / khao sat tai nha
//  Create date		:	02/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
//---------------------------- EDIT1 ---------------------------//
//  Editor			:	<người sửa>          (thêm khi sửa file của người khác)
//  Edit date		:	<ngày sửa>
//  Content			:	<nội dung sửa>
//  ChangedSign		:	@ten (đánh dấu chỗ code bị đổi)
```

**3. Trình bày**
- Dòng ≤ **80 ký tự**. Thụt lề bằng **Tab**, mỗi cấp 1 Tab.
- `{` ở **cuối dòng**, `}` ở **dòng riêng**.
- Ngắt dòng: sau dấu phẩy, trước toán tử. Dòng tiếp theo thụt **2 Tab**. Không ngắt giữa cặp `( )` nếu tránh được.

**4. Chú thích**
- **Javadoc `/** */` cho mọi class và method**: mô tả mục đích + `@author`, `@param` (đủ từng tham số), `@return` (nếu không phải `void`). Có thể thêm `@throws`, `@see`. Getter/setter đơn giản được phép bỏ qua (code mẫu của chuẩn cũng vậy).
- *"Quá nhiều chú thích sẽ làm giảm chất lượng code"*: chỉ chú thích chỗ khó hiểu. Không đóng khung chú thích bằng ký tự đặc biệt. Không dùng `//` liên tục để viết đoạn văn (chỉ dùng để tạm tắt code).

**5. Khai báo**
- Mỗi dòng **1 biến**: `int level;` `int size;` (không viết `int level, size;`).
- Mảng: `int[] a` (không viết `int a[]`).
- Khởi tạo biến ngay khi khai báo nếu được. Khai báo ở **đầu block** (riêng biến đếm vòng `for` được khai báo trong `for`).
- Không đặt biến cùng tên che biến ở cấp ngoài.

**6. Câu lệnh**
- **Luôn có `{ }`**, kể cả `if` / `for` / `while` chỉ có 1 lệnh.
- Mỗi dòng **1 câu lệnh**.
- `switch` **luôn có `default`** (kèm `break`). Case cố ý rơi xuống case sau thì ghi `/* falls through */`.
- `return` không bọc ngoặc trừ khi giúp dễ đọc hơn.
- Vòng `for` không dùng quá 3 biến trong phần khởi tạo / cập nhật.

**7. Khoảng trắng**
- 2 dòng trống giữa các phần lớn của file (sau `import`, giữa các class); 1 dòng trống giữa các method và trước khối chú thích.
- Có dấu cách: sau từ khóa (`if (`, `while (`), sau dấu phẩy, hai bên toán tử (trừ `.`, `++`, `--`), sau ép kiểu `(int) x`.

**8. Đặt tên**
- Tên **có nghĩa**, nói rõ mục đích; dài **≤ 20 ký tự**; tránh viết tắt, tránh tên gần giống nhau.
- **Dấu gạch dưới chỉ dùng cho hằng số** (`MAX_PER_SLOT`). Class: `PascalCase`; method / biến: `camelCase`.
- Tên file không có khoảng trắng. (Quy ước `Dm…` / `DM_DS….xhtml` trong chuẩn dành cho dự án JSF; project này dùng JSP nên giữ cách đặt tên `XxxService`, `XxxServlet`, `xxx.jsp` hiện tại.)

---

## 0.1 Thứ tự ưu tiên: làm xong chức năng F trước (chốt 09/12/2026)

**Quy tắc:** làm hết các chức năng **F1–F12** của `HomeNest_Spec.md` và **Thu cũ đổi mới** (chức năng chính của Huy) trước. Việc phụ, cải tiến nhỏ và chức năng ngoài đặc tả **chỉ ghi vào mục 0.1.2**, không làm cho tới khi mục 0.1.1 xong hết. Mục đích: không ôm thêm việc (scope creep), dồn sức cho phần lõi trước hạn đóng băng 03/01/2027.

- Đang làm một chức năng F mà thấy việc phụ: **ghi vào mục 0.1.2, không làm luôn**. Chỉ sửa ngay nếu đó là lỗi làm hỏng chức năng F đang làm.
- Có yêu cầu làm việc phụ trong lúc mục 0.1.1 chưa xong: Claude nhắc lại quy tắc này và hỏi xác nhận trước khi làm.
- Ngoại lệ, làm bất cứ lúc nào: lỗi bảo mật và các bước bắt buộc trước khi nộp (ghi chú ⚠️ đầu file).

### 0.1.1 Chức năng chính còn lại (thứ tự làm: dễ → khó)

| # | Chức năng | Phụ trách | Việc chính | Đã có sẵn |
| --- | --- | --- | --- | --- |
| ✅ 1 | **F6** Danh sách yêu thích (`wishlists`) | Nhật | Nút tim ở trang / thẻ sản phẩm, `/account/wishlist`, thêm vào giỏ từ danh sách | Entity `Wishlist` + Facade; làm theo mẫu `CartService` |
| ✅ 2 | **F10** Gắn không gian + sản phẩm vào bài viết (`posts.space_id`, `post_products`) | Huy (đứng tên Vy) | Ô chọn trong form bài viết, khối "Sản phẩm trong bài" ở `/posts/{slug}` | Trang bài viết; đọc qua hàm của Đăng, không truy vấn thẳng bảng F2 |
| ✅ 3 | **F10** Đánh giá (`reviews`) | Huy (đứng tên Vy) | 1–5 sao, ảnh (JSON), mỗi dòng đơn 1 đánh giá, Admin ẩn; `ReviewService.summary` cho trang sản phẩm | `OrderService.findDeliveredItem`, `UploadService`; `ReviewService` đang là bản khung |
| 4 | **F2** Combo theo không gian (`combos`, `combo_items`) | Đăng | Quản trị combo (menu `nav.roomBundles` đang là nút mẫu), trang khách, nút *Thêm vào giỏ* | `ProductCatalog.comboLines`, `CartService.addItems` |
| ✅ 5 | **F12** Bảo hành & lắp đặt (`warranty_claims`) | Huy (đứng tên Vy) | Khách gửi yêu cầu; vòng đời NEW → ASSIGNED → IN_PROGRESS → DONE / REJECTED; hạn = ngày giao + `warranty_months`, quá hạn tính phí | Entity `WarrantyClaim`, `findDeliveredItem`, `UserService.listStaff`. Chốt khi làm: chụp `warranty_months` vào `order_items` (đặc tả mục 12) |
| ✅ 6 | **F9** Báo giá B2B (`quote_requests`, `quote_items`) | Huy (đứng tên Vy) | Gửi yêu cầu (cả khách vãng lai), Staff lập báo giá, khách đồng ý / từ chối, hết hạn; `QuoteService.createFromAppointment` (F11); `OrderService.createFromQuote` (cùng 1 transaction) | `UserService.findOrCreateCustomer` (đã làm, xem nhật ký 13/12) |
| ✅ 7 | **F8** Tư vấn AI (`ai_sessions`, `ai_messages`) | Huy | Chọn nhà cung cấp AI + nơi giữ API key, giao diện chat, gợi ý từ `searchForAdvice`, nút *Thêm tất cả vào giỏ* | `ProductCatalog.searchForAdvice`, `CartService.addItems` |
| ✅ 8 | **Thu cũ đổi mới** (F13 trong `HomeNest_Spec.md` mục 5) | Huy | Khách gửi yêu cầu thu (ảnh đồ cũ), AI phân loại đồ + tình trạng A/B/C/D (AI lỗi thì khách tự chọn), giá lấy từ bảng khung giá Admin quản lý, chốt giá thì phát **mã giảm giá cá nhân dùng 1 lần**, đồ thu về vào **kho cũ** riêng (chờ kiểm tra → đã thu → tái chế / thanh lý) | Cách gọi AI của F8; cần thêm `CouponService.issuePersonal` (làm cùng chức năng này) và bảng mới. Mã thu cũ không dùng chung với mã khác trên 1 đơn |

Xong mỗi dòng thì đánh dấu ✅ ở bảng tiến độ mục 1 và ghi nhật ký ở mục 2.

### 0.1.2 Việc phụ: để sau khi mục 0.1.1 xong

| Việc | Loại | Ghi chú |
| --- | --- | --- |
| Vòng quay phát mã cá nhân | Cải tiến (sự kiện) | Mục 5.1 số 2. Dùng lại `issuePersonal` làm ở mục 0.1.1 số 8 |
| Dashboard: còn thiếu doanh thu theo không gian, số yêu cầu bảo hành quá hạn, thống kê kho cũ | Thống kê UC30 | 19/12 đã làm Tổng quan thật: doanh thu / đơn / khách mới / phiên AI (7 ngày, 30 ngày, 12 tháng, so kỳ trước), đơn theo trạng thái, việc cần xử lý, sắp hết hàng, xuất CSV (`DashboardService`, `/admin/dashboard/export`). Doanh thu = đơn đã giao theo ngày đặt |
| Sửa câu "đặt hàng không cần tài khoản" ở trang đăng nhập | Câu chữ | Nhóm chốt trước (mục 5.1) |
| Đổi tên 1 biến thể sofa Milano *Kem · Da PU* bị trùng | Dữ liệu mẫu | Sửa ở trang quản trị Sản phẩm |
| Nhãn "Quá hạn" cho lịch hẹn PENDING đã qua giờ; email cho khách vãng lai | Cải tiến F11 | Mục 5 |
| Gọi API hoàn tiền VNPAY | Cải tiến F6 | Hiện chỉ ghi `REFUNDED` trong CSDL |
| Phòng 3D: lưu theo tài khoản, cửa đi / cửa sổ, trọng lực, nút "Đặt thử trong phòng 3D" | Chức năng ngoài F1–F12 | Mục 5 |
| Cho thuê nội thất: nhóm chốt giữ hay bỏ | Chức năng ngoài F1–F12 | Không làm thêm cho tới khi chốt |
| Sửa ~20 dòng > 80 ký tự trong code F2–F4 | Chuẩn CUSC | Đăng |
| Lọc sản phẩm theo cả nhóm không gian (`spaceGroup`: Nhà ở / Văn phòng / Nhà hàng) | Cải tiến F2 | Thêm vào `ProductFilter` + `ProductService.browse` (của Đăng). Ô *Không gian văn phòng* trên trang chủ hiện chỉ dẫn tới 1 không gian |
| Dọn ảnh mồ côi (ảnh đã tải lên mà bài, không gian, sản phẩm không còn dùng) | Dọn dữ liệu | File vẫn nằm trong thư mục ảnh tải lên |
| Tô sáng dòng vừa lưu ở `/admin/categories`, `/admin/brands` | Cải tiến | Đã làm ở `/admin/spaces` (10/12) |
| Khối *Bài viết liên quan* ở trang chi tiết sản phẩm (đọc qua hàm của F10) | Cải tiến F10 | Chưa làm |
| Câu báo riêng khi xóa không gian đang có bài dùng (hiện dùng chung `error.catalog.inUse`) | Câu chữ | Xem mục 5.3 |
| Sao trên thẻ sản phẩm (`product/_card.jspf`) ở `/products`, trang chủ, sản phẩm liên quan | Cải tiến F10 | Cần hàm đọc điểm theo lô, tránh truy vấn từng sản phẩm |
| Sắp xếp `/products` theo điểm đánh giá | Cải tiến F10 | Cần điểm theo lô (như trên) |
| Shop trả lời đánh giá | Cải tiến F10 | Cần cột mới `reply`, `replied_at` (đổi CSDL) |
| Trang *Đánh giá của tôi* `/account/reviews` | Cải tiến F10 | Hiện khách xem đánh giá ngay ở chi tiết đơn |
| Khách sửa / xóa đánh giá | Cải tiến F10 | Chốt 12/12: chưa làm đợt này |
| Hiện yêu cầu bảo hành ở `/admin/orders/view`, nhãn *Đang bảo hành* cạnh món ở `account/order-view.jsp` | Cải tiến F12 | Chưa làm |
| Trang *Việc của tôi* cho kỹ thuật viên (lọc sẵn mình, sắp theo giờ) + lịch tuần gộp lịch hẹn F11 và việc F12 | Cải tiến F12 | Hiện lọc theo kỹ thuật viên ở `/admin/warranty` |
| Email cho khách theo ngôn ngữ của khách (chung F11, F12) | Cải tiến F11, F12 | Hiện gửi theo ngôn ngữ của nhân viên |
| Dashboard: số yêu cầu bảo hành mới / quá hạn xử lý | Thống kê UC30 | Gộp vào việc dashboard số liệu thật |
| Xuất / in báo giá PDF (mẫu in như phiếu nhập `/admin/stock-receipts/print`) | Cải tiến F9 | Chưa làm |
| Email nhắc khách khi báo giá sắp hết hạn (trước 2 ngày), dùng chung timer `expireOverdue` | Cải tiến F9 | Hiện chỉ có email lúc gửi và lúc đổi trạng thái |
| Nhãn *Đơn từ báo giá QR…* ở `/admin/orders/view` | Cải tiến F9 | Hiện chỉ có ghi chú `B2B QR…` trong đơn |
| Chống spam form báo giá mạnh hơn (CAPTCHA) khi đưa lên mạng thật | Cải tiến F9 | Hiện chỉ có ô ẩn và giới hạn 60 giây / phiên |
| Tab / bộ lọc *Cần Admin duyệt* (báo giá NEW có giảm trên 20 %) ở `/admin/quotes` | Cải tiến F9 | Hiện Staff chỉ thấy lỗi khi gửi |
| Cho khách tự nhập / chọn địa chỉ giao từ sổ địa chỉ khi đồng ý báo giá | Cải tiến F9 | Hiện Staff nhập lúc chuyển đơn |
| Trang quản trị hiện trạng AI (đang chạy / tạm ngừng tới mấy giờ / key đã đặt chưa) | Cải tiến F8 | Hiện Admin chỉ xem phiên ở `/admin/ai-sessions` |
| Lưu gợi ý dự phòng vào lịch sử phiên | Cải tiến F8 | Cần cột mới (đổi CSDL, cả nhóm tạo lại CSDL). Xem kế hoạch F8 mục 9.15.1 |
| Khách xóa / đổi tên phiên tư vấn; nút *Hỏi lại* cho câu bị bỏ dở | Cải tiến F8 | Đặc tả: khách không xóa phiên. Làm khi cần |
| Chữ trả lời AI xuống dòng đúng ý (kiểm lại trên trình duyệt; `advisor.css` đã có `pre-line`) | Cải tiến F8 | Huy báo chưa đúng |
| Tên *Bàn ăn gỗ óc chó 6 ghế* dễ khiến AI gợi ý thêm 6 ghế: đổi tên cho rõ | Dữ liệu mẫu | Báo Đăng. Không tự sửa `SeedData.sql` |
| `ProductCatalog.searchForAdvice` (Đăng): xếp theo giá tăng dần, chưa lọc danh mục ẩn | Cải tiến F8 | F8 tự lọc bằng `findVisible`. Nên xếp theo độ khớp phong cách / bán chạy |
| Đặt thử trong phòng 3D từ thẻ gợi ý; khối *Trợ lý chọn đồ* trên trang chủ hiện gợi ý thật | Cải tiến F8 | Chưa làm |
| Tự hết hạn giá chốt (`OFFERED`) sau n ngày | Cải tiến F13 | Dùng timer như F9. Hiện giá chốt không tự hết hiệu lực |
| Trang thanh toán gợi ý *Bạn có mã thu cũ chưa dùng* | Cải tiến F13 | Đọc mã cá nhân còn hạn của khách |
| Khối *Thu cũ đổi mới* trên trang chủ | Cải tiến F13 | Chưa làm |
| Thống kê kho cũ (tổng giá vốn, tổng thu thanh lý) ở Dashboard | Thống kê UC30 | Gộp vào việc dashboard số liệu thật |
| Ảnh đồ cũ của yêu cầu bị hủy / từ chối vẫn nằm trên đĩa | Dọn dữ liệu | Dọn chung với *Dọn ảnh mồ côi* |
| Giao diện mới: tên file CSS có `?v=2` đặt tay ở `common/head.jspf`, `admin/_head.jspf` | Giao diện (19/12) | Mỗi lần sửa CSS phải tăng số, nếu không trình duyệt giữ bản cũ. Có thể đổi sang số theo thời gian build |
| Giao diện mới: màu trong `home.css` / `admin.css` / `shop.css`... vẫn là mã màu cũ ghi cứng, `theme*.css` chỉ ghi đè | Giao diện (19/12) | Làm sau cùng: dồn về biến `--ink`, `--pine`... rồi bỏ tiền tố `:root` |
| Giao diện mới (19/12, đợt bố cục): đã đổi bố cục header / footer, trang chủ, sản phẩm, chi tiết, giỏ, thanh toán, khu tài khoản, đăng nhập / đăng ký. **Chưa đổi bố cục theo mẫu:** hồ sơ `/account` (mẫu: thẻ hồ sơ trái + thẻ nội dung phải), lịch hẹn, tư vấn AI, bài viết, vòng quay, thu cũ, báo giá, bảo hành, phòng 3D, và toàn bộ khu quản trị (mới chỉ có màu / bảng của `theme-admin.css`; mẫu admin có thêm biểu đồ, ngăn chi tiết bên phải ở Đơn hàng) | Giao diện (19/12) | Làm tiếp từng trang, so với `project/*.dc.html` của bản thiết kế. Không làm trang Combo (đã bỏ) |
| Giao diện mới: chưa rà các trang cần dữ liệu riêng (giỏ có hàng, thanh toán, chi tiết đơn / báo giá / bảo hành, chat AI, soạn bài viết) và trang khách ở màn hình điện thoại | Giao diện (19/12) | Rà bằng tay sau khi có dữ liệu thử |

**Làm bất cứ lúc nào (không tính là việc phụ):** chạy thử banner trên GlassFish (bài viết đã chạy 10/12); đổi mật khẩu `sa` (mật khẩu cũ còn trong lịch sử Git); trước khi nộp đổi `UNLIMITED_SPINS` về `false`.

---

## 1. Tình trạng project (10/12/2026)

### Phân công hiện tại

| Thành viên | Chức năng |
| --- | --- |
| **Phạm Nhựt Gia Huy** (trưởng nhóm) | F1 Người dùng · F8 Tư vấn AI · F11 Showroom · **F9 Báo giá B2B · F10 Bài viết, banner, đánh giá · F12 Bảo hành & lắp đặt** (nhận lại phần của Vy từ 03/12) |
| Nguyễn Văn Đăng | F2 Sản phẩm, combo · F3 Nhà cung cấp · F4 Nhập kho |
| Nguyễn Sĩ Minh Nhật | F5 Mã giảm giá · F6 Mua sắm & đơn hàng · F7 Vận chuyển |

**Tên tác giả trong header (`Author`):** trên giấy tờ nộp, Nhóm 4 (F9, F10, F12) đứng tên **Nguyễn Ngọc Tường Vy** cho đủ số thành viên, còn người code thực tế là Huy. Vì vậy các file thuộc F9, F10, F12 ghi `Author : Nguyen Ngoc Tuong Vy` cho khớp bảng phân công. F1, F8, F11 vẫn ghi `Pham Nhut Gia Huy`.

### Tiến độ trên nhánh `main`

| Hạng mục | Trạng thái |
| --- | --- |
| CSDL `FurnitureShop` (44 bảng gồm cấu trúc F12, F9, F13 đã chốt; ràng buộc, dữ liệu mẫu, 3 tài khoản mẫu) | ✅ `database/FurnitureShop.sql` (cấu trúc) + `database/SeedData.sql` (dữ liệu mẫu) |
| Maven EAR `furniture-ejb` / `furniture-web` / `furniture-ear` (GlassFish 7, Jakarta EE 10) | ✅ |
| Entity + Facade cho toàn bộ bảng (gồm `Showroom`, `Appointment`, `WarrantyClaim`, `Product.warrantyMonths`) | ✅ |
| Interface `@Local` + bản stub cho các nhóm (`ProductCatalog`, `CartService`, `CouponService`, `OrderService`, `ShippingService`, `ReviewService`) | ✅ Khung, thân ném `error.notImplemented` |
| `MailService` (SMTP qua JNDI `mail/HomeNest`, chưa cấu hình thì ghi nội dung vào `server.log`) | ✅ |
| Đa ngôn ngữ VI / EN (2200 khóa mỗi file, khớp nhau; đếm 14/12/2026) | ✅ |
| **F1** Đăng nhập / đăng ký / đăng xuất, quản lý người dùng | ✅ |
| **F1** Trang cá nhân `/account`: hồ sơ, đổi mật khẩu, sổ địa chỉ 2 cấp + bản đồ | ✅ (làm lại 02/12) |
| **F1** Quên mật khẩu qua email (token SHA-256, 30 phút, dùng 1 lần) | ✅ |
| **F11** Admin quản lý showroom `/admin/showrooms` (chỉ ADMIN) | ✅ |
| **F11** Đặt lịch `/appointments/new`, lịch của tôi `/account/appointments` | ✅ |
| **F11** Staff xác nhận + gán nhân viên, đổi giờ, hoàn tất (chỉ khi đã tới giờ), hủy kèm lý do `/admin/appointments` | ✅ |
| **F11** Email báo khách khi lịch được xác nhận / đổi giờ / hoàn tất / hủy | ✅ (chỉ khách có tài khoản) |
| **F11** Tạo yêu cầu báo giá sau khảo sát tại nhà | ✅ (13/12; `QuoteService.createFromAppointment`, Staff bổ sung công ty / email ở `/admin/quotes`) |
| Menu quản trị sắp theo F1 → F12, bỏ các mục không thuộc đồ án | ✅ (02/12) |
| **F10** Bài viết: quản trị `/admin/posts` (STAFF + ADMIN), trang khách `/posts`, `/posts/{slug}`, mục Cảm hứng trên trang chủ | ✅ (03/12; 10/12 chạy thử bằng Playwright trên GlassFish) |
| **F10** Đánh giá sản phẩm (`reviews`): khách viết khi đơn đã giao (1–5 sao, tối đa 5 ảnh), trang sản phẩm có điểm + lọc sao + phân trang, `/admin/reviews` (Admin ẩn / hiện) | ✅ (13/12; Playwright 31/31 theo báo cáo coder, Huy thử tay luồng chính). Xem nhật ký 13/12 |
| **F10** Gắn không gian + sản phẩm vào bài (tối đa 8), lọc `/posts?spaceId=`, trình soạn Quill 2.0.3 + nút tải ảnh, lọc HTML 2 đầu | ✅ (09–10/12; Playwright 10/12 đạt, xem mục 2) |
| `/admin/spaces`: tô sáng dòng vừa lưu, ô tải ảnh; menu *Không gian* xổ theo 3 nhóm (`ShopNavFilter`, cache 60 giây) | ✅ (10/12; Playwright 10/12 đạt) |
| **F10** Banner trang chủ: quản trị `/admin/banners` (chỉ ADMIN), banner chạy tự động trên trang chủ | ✅ (03/12, chưa chạy thử trên GlassFish) |
| `UploadService` + `/uploads/*`: lưu ảnh ngoài file WAR, dùng chung cho F2, F10, F12 | ✅ (03/12; 10/12 thêm AVIF, BMP, từ chối SVG và HEIC/HEIF) |
| **F2** Quản trị sản phẩm `/admin/products` (biến thể, ảnh, không gian), danh mục 2 cấp `/admin/categories`, thương hiệu `/admin/brands`, không gian `/admin/spaces` (3 trang riêng) | ✅ (Đăng, ghép vào main 04/12) |
| **F2** `ProductCatalog`: `findVariant`, `adjustStock`, `searchForAdvice`, `comboLines` (hết bản khung) | ✅ (Đăng) |
| **F3** Nhà cung cấp `/admin/suppliers` | ✅ (Đăng) |
| **F4** Phiếu nhập `/admin/stock-receipts`: lập nháp, sửa, duyệt (ADMIN, cộng kho), hủy, in phiếu | ✅ (Đăng) |
| **F2** Trang khách `/products` (tìm, lọc danh mục / không gian / phong cách / giá, phân trang), chi tiết `/products/{slug}`, khối Hàng mới về trên trang chủ | ✅ (Đăng) |
| Thiết kế phòng 3D `/room-planner` (vẽ phòng, đặt sản phẩm đúng kích thước, lưu trên trình duyệt) | ✅ (Claude 04/12, chạy thử giao diện bằng Chrome không đầu với dữ liệu giả; chưa chạy trên GlassFish) |
| Sự kiện vòng quay may mắn: quản trị `/admin/events` (chỉ ADMIN), khách đã đăng nhập quay tại `/events` | ✅ (Đăng 07/12, biên dịch + chạy thử giao diện bằng Chrome không đầu; chưa chạy trên GlassFish) |
| F2 Combo theo không gian, nút Thêm vào giỏ (chờ F6) | ⏳ Chưa làm (Đăng) |
| **F5** Mã giảm giá `/admin/coupons` (STAFF xem, ADMIN thêm / sửa / bật tắt / xóa); `CouponService.preview / apply / release` chạy thật; khách nhập mã ở trang thanh toán | ✅ (Claude 08/12, chạy thật trên GlassFish) |
| **F6** Quản trị đơn hàng `/admin/orders`: tab trạng thái, tìm, chi tiết, xác nhận → giao → đã giao, hủy (lý do, cộng kho, hoàn mã), nhận hàng trả; `findDeliveredItem` chạy thật | ✅ (Claude 08/12, chạy thật) |
| **F6** Phía khách: giỏ hàng `/cart`, thanh toán `/checkout` (địa chỉ, mã giảm giá, COD / VNPAY), đơn của tôi `/account/orders` (hủy khi chờ xác nhận, yêu cầu trả trong 7 ngày, trả lại VNPAY); quản trị `/admin/payments` | ✅ (Claude 08/12 tối, chạy thật với COD và VNPAY sandbox). VNPAY chỉ bật khi có JVM option (mục 2) |
| **F7** Vùng giao hàng `/admin/shipping` (ADMIN sửa, 34 tỉnh tick chọn); `ShippingService.quote` chạy thật; 4 vùng mẫu phủ 34 tỉnh; phí giao tính ở trang thanh toán | ✅ (Claude 08/12, chạy thật) |
| Cho thuê nội thất `/admin/rentals`: hợp đồng thuê theo tháng (lập, giữ đồ, giao, nhận lại, hoàn cọc, hủy, lọc quá hạn) + `/admin/rentals/items` giá thuê từng biến thể (ADMIN) | ✅ (Claude 08/12, như trên). Chức năng **ngoài 12 chức năng của đặc tả**, cần nhóm chốt |
| Cho thuê phía khách: `/rentals`, khối *Thuê theo tháng* ở trang sản phẩm, gửi yêu cầu `/account/rentals/new`, *Thuê nội thất của tôi* `/account/rentals` (hủy khi chờ xác nhận, báo trả đồ) | ✅ (Claude 08/12 tối, chạy thật) |
| **F12** Bảo hành & lắp đặt (`/account/warranty`, `/admin/warranty`, `StaffSchedule` dùng chung F11–F13) | ✅ (13/12; 36 kịch bản kế hoạch đạt theo báo cáo coder trên GlassFish, Huy thử tay đạt; kịch bản 31, 36 cần chạy SQL thủ công. Xem nhật ký 13/12 trong `docs/NhatKy.md`) |
| **F9** Báo giá B2B (`/quotes/new`, `/account/quotes`, `/admin/quotes`; `QuoteService`, `OrderService.createFromQuote`, timer hết hạn) | ✅ (13/12; 34 kịch bản kế hoạch đạt theo báo cáo coder trên GlassFish, Huy thử tay 5 bước đạt. Xem nhật ký 13/12 trong `docs/NhatKy.md`) |
| **F8** Tư vấn nội thất AI (`/account/advisor`, `/admin/ai-sessions`; `AiService`, `AiClient`; dự phòng khi AI lỗi) | ✅ (14/12; chế độ thử A1–A30, không key B1–B8, AI thật 4 tin đạt, Huy thử tay đạt. Xem nhật ký 14/12 trong `docs/NhatKy.md`) |
| **F13** Thu cũ đổi mới (`trade_in_types`, `trade_in_requests`, `used_items`; `/trade-in`, `/account/trade-ins`, `/admin/trade-ins`, `/admin/trade-ins/prices`, `/admin/trade-ins/stock`; mã `THUCU` qua `CouponService.issuePersonal`) | ✅ (14/12; nhóm không AI 23 bước đạt, chế độ thử 21/22, Huy thử tay với AI thật đạt. Xem nhật ký 14/12 trong `docs/NhatKy.md`) |
| **F6** Danh sách yêu thích: nút trái tim trên thẻ sản phẩm (trang chủ, `/products`, sản phẩm liên quan, bài viết) và trang chi tiết; `/account/wishlist` (chọn phiên bản → *Thêm vào giỏ*, *Bỏ thích*); mục *Yêu thích (n)* ở menu tài khoản | ✅ (Claude 15/12, chạy thật trên GlassFish. Xem nhật ký 15/12 trong `docs/NhatKy.md`) |
| F2 combo (Đăng) | ⏳ Chưa làm. Thứ tự làm: xem **mục 0.1.1** |

**Tài khoản mẫu:** `Admin` / `Admin123` (vào `/admin`) · `Staff` / `Staff123` (nhân viên, vào `/admin` nhưng không vào Người dùng, Showroom) · `User` / `User123` (khách). Mật khẩu phân biệt hoa/thường. Cài CSDL mới (xem README mục 2.1): chạy `database/FurnitureShop.sql` (chỉ tạo cấu trúc 44 bảng; nếu CSDL `FurnitureShop` đã tồn tại thì script tự dừng, không xóa gì) rồi chạy `database/SeedData.sql` (dữ liệu mẫu + 3 tài khoản trên). Muốn tạo lại từ đầu thì tự xóa CSDL cũ trong SSMS trước. Từ 12/12 bỏ các file `Patch_*.sql`; CSDL cũ thì tạo lại bằng `FurnitureShop.sql` + `SeedData.sql` (mất dữ liệu thử cũ). **Không commit bản SQL xuất từ CSDL có dữ liệu thật** (repo public).

---

## 2. Nhật ký thay đổi

Xem `docs/NhatKy.md`.

---

## 3. Đa ngôn ngữ VI | EN – cách hoạt động

```
Trình duyệt ──► LocaleFilter (chạy đầu tiên)
                 │ đọc cookie "lang" (vi|en), không có -> "vi"
                 │ request.setAttribute("lang", "vi")
                 │ + đặt locale cho thư viện JSTL <fmt:...>
                 ▼
             CsrfFilter ─► AuthFilter ─► Servlet ─► JSP
                                          │          │
                         I18n.t(req,"khóa")          <fmt:message key="khóa"/>
                                          ▼          ▼
                         i18n/messages_vi.properties  hoặc  messages_en.properties

Bấm "EN" ─► GET /lang?l=en&back=/admin/users?page=2
            LanguageServlet: lưu cookie lang=en (1 năm) ─► redirect về trang cũ
```

- **Lưu bằng cookie, không dùng session**, nên đăng xuất xong vẫn giữ ngôn ngữ đã chọn.
- `back` chỉ nhận đường dẫn nội bộ (`WebUtils.isSafeRedirect`) để chặn lỗ hổng Open Redirect.
- Trang hiện ra sau POST trong khu admin (ví dụ form báo lỗi ở `/admin/users/create`) không mở lại bằng GET được. Với những trang này, nút ngôn ngữ quay về `crumbHref` (ví dụ `/admin/users`).
- Bản tiếng Việt dùng file `messages_vi.properties`. Không có file gốc `messages.properties`, nên mỗi chữ chỉ phải viết ở **2 file**.

### Đặt tên khóa

`<khu vực>.<tên>`: ví dụ `common.users`, `nav.payments`, `dash.title`, `users.confirm.delete.msg`, `error.email.taken`.

| Tiền tố | Dùng cho |
| --- | --- |
| `common.*` | chữ dùng ở nhiều trang (Hủy, Đăng nhập, Người dùng…) |
| `header.*`, `footer.*`, `home.*`, `login.*`, `register.*` | trang khách |
| `nav.*`, `topbar.*`, `admin.*`, `dash.*`, `users.*`, `userForm.*` | khu quản trị |
| `role.*`, `status.*` | enum `Role`, `UserStatus` (`.short` = nhãn gọn trong bảng) |
| `error.*` | trang lỗi + lỗi nghiệp vụ EJB ném ra |
| `flash.*` | thông báo sau thao tác (Servlet) |
| `js.*` | chữ trong `admin.js` / `home.js` |

Module mới nên dùng tiền tố riêng, ví dụ `products.*`, `orders.*`, `posts.*`, để các thành viên không đụng khóa của nhau.

---

## 4. Thêm chữ mới – làm thế nào?

**Bước 1: thêm khóa vào CẢ HAI file** `furniture-web/src/main/resources/i18n/`.

```properties
# messages_vi.properties
products.title=Sản phẩm · Quản trị HomeNest
products.deleted=Đã xóa sản phẩm {0}.

# messages_en.properties
products.title=Products · HomeNest Admin
products.deleted=Deleted product {0}.
```

**Bước 2: dùng khóa trong code.** Mỗi trường hợp viết như sau:

| Trường hợp | Viết như sau |
| --- | --- |
| Chữ thường trong JSP | `<h1><fmt:message key="common.products"/></h1>` |
| Trong thuộc tính HTML | `placeholder="<fmt:message key='products.search'/>"` (bên trong dùng nháy **đơn**) |
| Có tham số `{0}` | `<fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message>` |
| Gán vào biến | `<fmt:message key="common.products" var="crumb"/>` (thay cho `<c:set var="crumb" value="Sản phẩm"/>`) |
| Khóa đổi theo điều kiện | `<fmt:message key="${isEdit ? 'userForm.saveChanges' : 'common.createAccount'}"/>` |
| Enum | `<fmt:message key="role.${u.role}"/>` (không dùng `${u.role.label}` nữa) |
| Flash trong Servlet | `WebUtils.flash(req, "success", I18n.t(req, "products.deleted", p.getName()));` |
| Lỗi nghiệp vụ trong EJB | `throw new BusinessException("error.product.outOfStock");` |
| Lỗi theo ô nhập (EJB) | `errors.put("price", "error.price.negative");` |
| Hiện lỗi EJB ở Servlet | `req.setAttribute("error", I18n.message(req, e));` · `req.setAttribute("errors", I18n.fieldErrors(req, e));` |
| Chữ trong JS | thêm `data-xxx="<fmt:message key='js.xxx'/>"` vào `<div id="i18n">` trong `_scripts.jspf`, trong JS gọi `t('xxx')` |

**Ví dụ đầy đủ: Servlet xóa sản phẩm**

```java
try {
    productService.delete(id);
    WebUtils.flash(req, "success", I18n.t(req, "products.deleted", name));
} catch (BusinessException e) {
    WebUtils.flash(req, "danger", I18n.message(req, e));   // e.getMessage() là KHÓA, I18n dịch ra chữ
}
```

### Lưu ý khi viết file `.properties`

1. **Thiếu khóa thì không làm sập trang:**
   - JSP hiện `???products.title???`, nhìn thấy ngay để sửa.
   - `I18n.t()` hiện nguyên chuỗi truyền vào, nên code cũ còn ném câu tiếng Việt vẫn chạy.
2. **Câu có `{0}`** được xử lý bằng `MessageFormat`, nên dấu nháy đơn `'` phải viết 2 lần: `''`. Tốt nhất là tránh dùng `'`. Tiếng Anh viết `cannot`, `do not`, hoặc dùng nháy cong `’`.
3. **Không dùng dấu `"`** trong nội dung, vì chữ được in thẳng vào thuộc tính HTML (`title="..."`, `data-confirm="..."`).
4. **Dấu `&`** trong chữ HTML viết là `&amp;` (ví dụ `Kho &amp; phiếu nhập`).
5. File lưu bằng **UTF-8**. Java 11+ đọc `.properties` theo UTF-8. Nếu NetBeans hiện sai dấu khi mở file, kiểm tra **Project Properties › Sources › Encoding = UTF-8**.
6. **Thêm khóa mới thì thêm vào cả 2 file**, đúng cùng tên khóa.

---

## 5. Giới hạn và việc còn lại

### 5.1 F5, F6, F7 và cho thuê (Nhật) – còn thiếu

Cách chạy, bật VNPAY, dữ liệu để thử: `README.md` mục 2.1, 2.3, 3, 4. Nhánh `nhat/f5-f7-cho-thue` đã gộp vào `main` ngày 09/12.

| # | Việc | Cách làm |
| --- | --- | --- |
| 1 | ✅ **Danh sách yêu thích (`wishlists`, F6)** (đã làm 15/12) | `WishlistService` (thích / bỏ thích, tối đa 100 món, chỉ thích được sản phẩm khách xem được, cùng điều kiện `ProductService.PUBLIC`), `AccountWishlistServlet` dưới `/account/wishlist` (AuthFilter tự chặn), nút tim `product/_fav.jspf` dùng chung cho thẻ và trang chi tiết. Tập mã đã thích nằm ở session `wishIds` (`CartCountFilter` nạp 1 lần, servlet cập nhật); `CartCountFilter` còn ghi `here` (đường dẫn trang đang xem) để nút tim quay lại đúng trang. Không đổi CSDL. |
| 2 | **Vòng quay phát mã dùng chung** (`LUCKY5`...), ai biết mã cũng dùng được | Đã có hàm `Coupon CouponService.issuePersonal(Long userId, String prefix, BigDecimal amount, int validDays, String description)` (F13, 14/12). Đăng gọi `issuePersonal(userId, "LUCKY", số tiền của mã mẫu, số ngày, tên sự kiện)` trong `EventService.spin` khi trúng thưởng, cùng transaction. Mã mới dạng `LUCKY-XXXXXXXX`, dùng 1 lần, `user_id` = khách, `source = EVENT`; hiện mã cho khách. Code của Đăng không sửa thẳng bảng `coupons`. |
| 3 | ✅ **`OrderService.createFromQuote(quoteId)`** (đã làm 13/12, F9) | Giá theo báo giá (không đọc lại giá bán), đơn `PENDING` COD, trừ kho qua `adjustStock`, chụp `warranty_months`. `QuoteService.convert` ghi `order_id` + `CONVERTED` trong cùng transaction; địa chỉ giao đọc từ báo giá (Staff nhập lúc chuyển đơn). |
| 4 | **Combo theo không gian: nút *Thêm vào giỏ*** (F2 của Đăng) | Giỏ hàng đã chạy. Gọi `CartService.addItems(userId, lines)` (tách combo thành từng biến thể) hoặc gửi form `POST /cart/add` với `variantId`, `qty`, `back`. |

**Đã làm nhưng còn giới hạn:**
- VNPAY chỉ bật khi có JVM option `homenest.vnpay.tmnCode` / `hashSecret` (README mục 2.3).
- **VNPAY IPN** (VNPAY tự gọi về server) chỉ tới được khi web có địa chỉ công khai. Chạy trên máy thì đơn cập nhật nhờ trang quay về `/checkout/vnpay-return`, demo không ảnh hưởng.
- **Hoàn tiền VNPAY** chỉ ghi `REFUNDED` trong CSDL, không gọi API hoàn tiền của VNPAY. Ghi rõ trong báo cáo.
- Chưa chạy thử: hủy một đơn VNPAY **đã trả** (phải ra *Đã hoàn tiền*). Code đã có ở `OrderService.doCancel`.
- **Khách chưa đăng nhập không đặt hàng được** (đặc tả mục 12 còn để mở). Hiện bắt đăng nhập ở `/cart`, `/checkout`. Nhóm cần chốt và sửa câu chữ trang đăng nhập nếu cần.
- **Cho thuê không trả tiền online:** khách trả tiền thuê, cọc, phí giao khi nhận đồ.
- **Cho thuê nằm ngoài 12 chức năng của đặc tả:** cả nhóm cần đồng ý giữ lại và ghi vào báo cáo.
- Dữ liệu mẫu: sofa Milano có 2 phiên bản cùng tên *Kem · Da PU* (khác SKU) nên `/rentals` hiện 2 dòng giống nhau. Sửa tên 1 phiên bản ở trang quản trị Sản phẩm.

**Việc với nhóm:** đã gộp vào `main` (09/12). Cả nhóm chạy `Patch_0812_MuaHang_ThueNoiThat.sql`; báo Đăng mục 2 và 4 ở bảng trên. *(10/12: đã gộp vào `FurnitureShop.sql`.)*

### 5.2 Hàm F5, F6, F7 cho nhóm khác gọi (`@Local`)

| Hàm | Ai gọi | Làm gì |
| --- | --- | --- |
| `CartServiceLocal.addItems(userId, List<CartLine>)` | F8 (AI), F2 (combo) | Thêm nhiều món vào giỏ, cộng dồn nếu đã có |
| `CouponServiceLocal.preview(code, userId, subtotal)` | F6 | Kiểm mã và tính tiền giảm, **không ghi CSDL** |
| `CouponServiceLocal.apply(code, userId, orderId, subtotal)` | F6 | Gọi trong transaction đặt hàng; khóa dòng mã, tăng lượt dùng |
| `CouponServiceLocal.release(orderId)` | F6 | Hoàn lượt khi hủy đơn |
| `CouponServiceLocal.issuePersonal(userId, prefix, amount, validDays, description)` | F13 (`THUCU`), vòng quay (`LUCKY`) | Phát mã cá nhân dùng 1 lần; `source` theo tiền tố (`THUCU` → `TRADE_IN`, `LUCKY` → `EVENT`). Chạy trong transaction của bên gọi |
| `ShippingServiceLocal.quote(province, amount)` | F6, cho thuê | Phí giao theo tỉnh, có cờ miễn phí |
| `OrderServiceLocal.findDeliveredItem(orderItemId, userId)` | F10 (đánh giá), F12 (bảo hành) | Món thuộc khách này và đơn đã giao; trả ngày giao |
| `OrderServiceLocal.createFromQuote(quoteId)` | F9 (`QuoteService.convert`) | Đã làm 13/12 (mục 5.1 số 3) |
| `AiClient.complete(system, turns, maxTokens)`, `isEnabled()`, `isDown()`, `markDown()`, `mockFault(text)`, `toDataUrl(bytes, mime)` (static, không phải EJB) | #8 Thu cũ đổi mới | Gọi AI, gửi được ảnh qua `Turn`. Dùng chung cờ 60 giây và chế độ thử. Gọi **ngoài** transaction (xem `docs/plans/f8-ai-consultant.md` mục 5.11) |

File chính: `service/CouponService`, `ShippingService`, `CartService`, `WishlistService`, `OrderService`, `RentalService`; `web/util/Vnpay` (ký HMAC-SHA512); `web/filter/CartCountFilter`; servlet `Cart`, `Checkout`, `VnpayIpn`, `AccountOrder`, `AccountWishlist`, `RentalCatalog`, `AccountRental`, `admin/AdminCoupon|Order|Payment|Shipping|Rental`; JSP `shop/*`, `account/orders|order-view|rentals|rental-new|rental-view`, `admin/coupons|orders|payments|shipping|rentals/*`; `assets/css/shop.css`, `assets/js/checkout.js`, `rental.js`.

### 5.3 Bẫy kỹ thuật đã gặp (đọc trước khi sửa code)

- **`BusinessException` có `rollback = true`.** EJB gọi EJB khác mà bên kia ném lỗi thì transaction bị đánh dấu hủy, kể cả khi bên gọi đã `catch`. Hàm chỉ đọc mà cần bắt lỗi để hiện lên trang (ví dụ `OrderService.summarize`, `RentalService.preview`) phải đặt `@TransactionAttribute(TransactionAttributeType.SUPPORTS)`, nếu không trang báo lỗi 500.
- **Nội dung HTML người dùng soạn (bài viết...) phải lọc ở cả 2 đầu:** `HtmlUtil.clean` lúc lưu (`PostService`) và lúc hiển thị (`PostServlet`, form sửa bài trong `AdminPostServlet`). Lý do: dữ liệu có thể bị chèn thẳng vào CSDL, và Quill 2.0.3 (bản mới nhất) vẫn thuộc advisory XSS GHSA-v3m3-f69x-jf25, chưa có bản vá. In HTML thô (`${body}`) chỉ với chuỗi đã qua `HtmlUtil.clean`; chữ thường in bằng `<c:out>`.
- **`<fmt:message>` không tự thoát ký tự cho `<fmt:param>`.** Tham số là chữ người dùng / nhân viên nhập (tên, tiêu đề, mã, email, username, ghi chú...) phải viết `<fmt:param value="${fn:escapeXml(x.name)}"/>` (hoặc `<fmt:param><c:out value="${...}"/></fmt:param>`); số, ngày, enum thì giữ nguyên. Không bọc thì chữ có `"` hoặc `<` phá thuộc tính HTML (`aria-label`, `data-confirm`), gây XSS. Đã rà toàn bộ `views/` ngày 10/12.
- **Không đặt bí mật bằng JVM option:** GlassFish ghi giá trị JVM options vào `server.log` khi sửa lúc đang chạy. Bí mật (key AI...) đặt bằng biến môi trường (VD `HOMENEST_AI_KEY`). Khi đọc `server.log` không in các dòng chứa `jvm-options` hoặc `Property homenest`; chỉ grep `AI config` / `HomeNest 500` / `SEVERE` của ứng dụng.
- **Gọi HTTPS ra ngoài (AI...) có thể lỗi `SSLHandshakeException` / `PKIX path building failed`** vì kho chứng chỉ JDK của GlassFish thiếu chứng chỉ gốc (hoặc máy qua proxy / antivirus chèn chứng chỉ). `AiClient` tạo `SSLContext` riêng tin cả kho JDK (`cacerts`) lẫn kho Windows (`Windows-ROOT`, chỉ khi chạy trên Windows); không sửa cấu hình GlassFish, không tắt kiểm chứng chỉ.
- **Xóa / sửa hàng loạt bằng JPQL không cập nhật cache của EclipseLink.** Sau `DELETE` / `UPDATE` hàng loạt gọi `em.getEntityManagerFactory().getCache().evict(TenEntity.class)` (xem `ShippingService.moveProvinces`).
- **Nút tính lại (GET) nằm trong form POST** thì token `_csrf` bị đưa lên URL. `checkout.js`, `rental.js` tắt ô `_csrf` trước khi gửi GET.
- **So sánh `BigDecimal` trong EL** bằng `== 0` sai khi số có phần thập phân (`0.00`). Dùng `${x.signum() == 0}`.
- **`data-confirm`:** trang khách dùng `confirm()` của trình duyệt, trang quản trị dùng hộp riêng trong `admin.js` (nút xác nhận lấy chữ từ `data-confirm-ok`). Test tự động phải bấm nút trong hộp đó.
- **Đổi tên CSDL cũ để giữ lại rồi chạy `FurnitureShop.sql` sẽ hỏng:** tên file vật lý (`FurnitureShop.mdf`) không đổi theo tên CSDL, nên `CREATE DATABASE` báo lỗi "already exists"; SSMS vẫn chạy tiếp các batch sau ở CSDL đang chọn (thường là `master`) và **tạo 44 bảng vào `master`**. Muốn giữ CSDL cũ: tạo trước CSDL `FurnitureShop` với tên file khác, rồi chỉ chạy `FurnitureShop.sql` từ dòng `USE [FurnitureShop]` trở xuống (README mục 2.1).
- **Query có tham số tùy chọn:** không `setParameter` cho tham số không có trong câu JPQL (EclipseLink báo lỗi). Xem `RentalService.listRentable`.
- **Làm tròn điểm sao:** `fmt:formatNumber` (JSTL) không có thuộc tính `roundingMode`. Làm tròn xuống bằng cách cắt phần thập phân của chuỗi số bằng `fn:substringBefore`, không cộng 0.5.
- **NetBeans có thể mở nhầm `HomeNest_Furniture-main`** (bản tải ZIP, không có Git). Run trong NetBeans khi đó chạy code cũ. Phải mở `HomeNest_Furniture-git`.

- **Trước khi nộp bài: đổi `EventServiceLocal.UNLIMITED_SPINS` về `false`** (đang `true` để test vòng quay không giới hạn).
- **Dữ liệu trong CSDL không tự song ngữ.** Họ tên, tên sản phẩm, bài viết vẫn giữ nguyên như đã nhập. Ví dụ tài khoản Admin có họ tên là "Quản trị viên", nên bản tiếng Anh hiện "Hello, Quản trị viên". Muốn song ngữ dữ liệu phải thêm cột (`name_en`…), đây là việc lớn và không bắt buộc cho đồ án.
- Ngày giờ vẫn hiển thị `dd/MM/yyyy HH:mm` ở cả 2 ngôn ngữ (`User.getCreatedAtText()`).
- Enum `Role` / `UserStatus` vẫn giữ `label` tiếng Việt cho code Java cũ, nhưng JSP đã dùng khóa `role.*` / `status.*`.
- Sản phẩm, giá, bài viết trên trang chủ là **dữ liệu mẫu** để trong file properties (`home.*`). Khi có module Sản phẩm / Bài viết, thay bằng `<c:forEach>` lấy từ CSDL rồi xóa các khóa đó.
- Nhãn task VS Code (`.vscode/tasks.json`) và README vẫn viết tiếng Việt (tài liệu nội bộ của nhóm).
- **Khách vãng lai** đặt lịch không nhận được email báo thay đổi, vì bảng `appointments` không lưu email. Họ chỉ nhận email lúc đặt.
- Lịch PENDING đã quá giờ hẹn chưa được tự xử lý (chưa có nhãn "Quá hạn").
- Ô Tìm kiếm chuyển sang trang `/products`.
- Khoảng 20 dòng trong code F2–F4 còn dài hơn 80 ký tự (chuẩn CUSC), Đăng nên sửa khi làm tiếp.
- **Thiết kế phòng 3D:** chỉ lưu 1 phòng trên mỗi trình duyệt, chưa lưu vào tài khoản, chưa xuất / chia sẻ được; chưa có cửa đi / cửa sổ; chưa có trọng lực (đồ nâng lên vẫn lơ lửng, không tự rơi xuống mặt đồ bên dưới khi kéo ra chỗ trống); va chạm kiểm theo khối hộp nên đồ có chân / gầm (bàn, ghế) cũng không cho đồ khác lọt vào gầm; khối 3D là hộp chữ nhật (đồ tròn cũng là hộp). Khung 3D dùng CSS 3D nên hơn khoảng 100 món sẽ chậm. Chưa có nút "Đặt thử trong phòng 3D" ở trang chi tiết sản phẩm (đã có sẵn `data-length|width|height` để làm).
- **Mật khẩu `sa` cũ (`123456`) vẫn nằm trong lịch sử Git** của repo public. Cần đổi mật khẩu `sa` trên SQL Server.
- **Trình soạn bài viết (Quill 2.0.3, tự host `assets/vendor/quill/`):** advisory GHSA-v3m3-f69x-jf25 (XSS ở phần xuất HTML) chưa có bản vá, nên phòng thủ chính là `HtmlUtil.clean` ở server. Không hỗ trợ bảng (`<table>`): bài cũ có bảng được mở bằng ô HTML thường. Không có nút căn lề. Dán từ Word để lại thẻ `<p></p>` rỗng chỗ ảnh bị bỏ. Ảnh trong bài chèn bằng nút tải ảnh (`/admin/posts/upload-image`) hoặc link.
- **`admin.js` tách `data-confirm` bằng dấu `|`:** tên chứa `|` làm hỏng tiêu đề hộp xác nhận (chưa sửa).
- **`error.catalog.inUse` dùng chung:** xóa không gian đang có bài dùng hiện câu "đang được sản phẩm sử dụng", kể cả khi chỉ bài viết dùng. Ô *Không gian văn phòng* trên trang chủ dẫn tới không gian văn phòng đầu tiên A–Z (ví dụ Phòng họp), không phải cả nhóm.
- **Dòng > 80 ký tự:** còn khoảng 4–8 dòng mỗi file Java liên quan F10, chưa phân biệt dòng cũ / mới.
- **Ảnh tải lên** lưu ở `C:\Users\<tên>\homenest-uploads` (đổi bằng biến môi trường `HOMENEST_UPLOAD_DIR`), không nằm trong Git. Máy khác chạy project sẽ không có ảnh đã tải ở máy mình.
- **Form có ảnh gửi multipart** nên token CSRF được gửi kèm trên URL (`?_csrf=`), vì `CsrfFilter` đọc tham số trước khi servlet nhận multipart. Không đặt giới hạn trong `@MultipartConfig` (vượt giới hạn thì lỗi 500 ở filter); `UploadService` tự chặn ảnh > 5 MB.
- **Ghép code thành viên:** không chép đè cả thư mục; làm trên nhánh riêng và tạo Pull Request. Tồn kho chỉ đổi qua `ProductCatalog.adjustStock`. Code theo chuẩn CUSC (tab, dòng ≤ 80 ký tự, header MAIN, Javadoc).

---

## 6. Kiểm tra đã chạy

Xem cuối `docs/NhatKy.md` (mục *Kiểm tra đã chạy*).
