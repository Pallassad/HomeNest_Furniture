# Claude.md – Ghi chú những phần đã làm

> File này ghi lại **những gì đã làm trong project** và **cách dùng đa ngôn ngữ VI | EN**, để cả nhóm (và Claude ở phiên sau) nắm nhanh.
> Hướng dẫn cài đặt / chạy xem `README.md`.
> **Đặc tả đầy đủ đề tài, 12 chức năng, luồng xử lý, hợp đồng EJB và việc còn lại: `HomeNest_Spec.md`. Đọc file đó trước khi code.**
> Cập nhật lần cuối: 13/12/2026.

@HomeNest_Spec.md

> ⚠️ **TRƯỚC KHI NỘP BÀI / DEMO CHÍNH THỨC:** đổi `EventServiceLocal.UNLIMITED_SPINS` từ `true` về **`false`** (file `furniture-ejb/src/main/java/com/furniture/service/EventServiceLocal.java`), rồi Clean and Build lại. Đang để `true` cho dễ test: khách quay vòng quay may mắn không giới hạn, trang `/events` hiện dải "Chế độ thử". Để `false` thì mỗi khách chỉ quay 1 lần / sự kiện.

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
| 1 | **F6** Danh sách yêu thích (`wishlists`) | Nhật | Nút tim ở trang / thẻ sản phẩm, `/account/wishlist`, thêm vào giỏ từ danh sách | Entity `Wishlist` + Facade; làm theo mẫu `CartService` |
| ✅ 2 | **F10** Gắn không gian + sản phẩm vào bài viết (`posts.space_id`, `post_products`) | Huy (đứng tên Vy) | Ô chọn trong form bài viết, khối "Sản phẩm trong bài" ở `/posts/{slug}` | Trang bài viết; đọc qua hàm của Đăng, không truy vấn thẳng bảng F2 |
| ✅ 3 | **F10** Đánh giá (`reviews`) | Huy (đứng tên Vy) | 1–5 sao, ảnh (JSON), mỗi dòng đơn 1 đánh giá, Admin ẩn; `ReviewService.summary` cho trang sản phẩm | `OrderService.findDeliveredItem`, `UploadService`; `ReviewService` đang là bản khung |
| 4 | **F2** Combo theo không gian (`combos`, `combo_items`) | Đăng | Quản trị combo (menu `nav.roomBundles` đang là nút mẫu), trang khách, nút *Thêm vào giỏ* | `ProductCatalog.comboLines`, `CartService.addItems` |
| 5 | **F12** Bảo hành & lắp đặt (`warranty_claims`) | Huy (đứng tên Vy) | Khách gửi yêu cầu; vòng đời NEW → ASSIGNED → IN_PROGRESS → DONE / REJECTED; hạn = ngày giao + `warranty_months`, quá hạn tính phí | Entity `WarrantyClaim`, `findDeliveredItem`, `UserService.listStaff`. Chốt khi làm: chụp `warranty_months` vào `order_items` (đặc tả mục 12) |
| 6 | **F9** Báo giá B2B (`quote_requests`, `quote_items`) | Huy (đứng tên Vy) | Gửi yêu cầu (cả khách vãng lai), Staff lập báo giá, khách đồng ý / từ chối, hết hạn; `QuoteService.createFromAppointment` (F11); `OrderService.createFromQuote` (cùng 1 transaction) | `QuoteService` bản khung, `UserService.findOrCreateCustomer` |
| 7 | **F8** Tư vấn AI (`ai_sessions`, `ai_messages`) | Huy | Chọn nhà cung cấp AI + nơi giữ API key, giao diện chat, gợi ý từ `searchForAdvice`, nút *Thêm tất cả vào giỏ* | `ProductCatalog.searchForAdvice`, `CartService.addItems` |
| 8 | **Thu cũ đổi mới** (chức năng chính, chưa có trong `HomeNest_Spec.md`) | Huy | Khách gửi yêu cầu thu (ảnh đồ cũ), AI phân loại đồ + tình trạng A/B/C/D (AI lỗi thì khách tự chọn), giá lấy từ bảng khung giá Admin quản lý, chốt giá thì phát **mã giảm giá cá nhân dùng 1 lần**, đồ thu về vào **kho cũ** riêng (chờ kiểm tra → đã thu → tái chế / thanh lý) | Cách gọi AI của F8; cần thêm `CouponService.issuePersonal` (làm cùng chức năng này) và bảng mới. Mã thu cũ không dùng chung với mã khác trên 1 đơn |

Xong mỗi dòng thì đánh dấu ✅ ở bảng tiến độ mục 1 và ghi nhật ký ở mục 2.

### 0.1.2 Việc phụ: để sau khi mục 0.1.1 xong

| Việc | Loại | Ghi chú |
| --- | --- | --- |
| Vòng quay phát mã cá nhân | Cải tiến (sự kiện) | Mục 5.1 số 2. Dùng lại `issuePersonal` làm ở mục 0.1.1 số 8 |
| Dashboard số liệu thật (doanh thu, đơn theo trạng thái, bán chạy) | Thống kê UC30 | Đặc tả ghi không tính là chức năng riêng. Hiện chỉ có thống kê người dùng. Khóa `dash.reviewsAwaitingApproval` là chữ mẫu, đổi thành "Đánh giá mới 7 ngày" khi làm |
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
| CSDL `FurnitureShop` (41 bảng, ràng buộc, dữ liệu mẫu, 3 tài khoản mẫu) | ✅ `database/FurnitureShop.sql` (cấu trúc) + `database/SeedData.sql` (dữ liệu mẫu) |
| Maven EAR `furniture-ejb` / `furniture-web` / `furniture-ear` (GlassFish 7, Jakarta EE 10) | ✅ |
| Entity + Facade cho toàn bộ bảng (gồm `Showroom`, `Appointment`, `WarrantyClaim`, `Product.warrantyMonths`) | ✅ |
| Interface `@Local` + bản stub cho các nhóm (`ProductCatalog`, `CartService`, `CouponService`, `OrderService`, `ShippingService`, `QuoteService`, `ReviewService`) | ✅ Khung, thân ném `error.notImplemented` |
| `MailService` (SMTP qua JNDI `mail/HomeNest`, chưa cấu hình thì ghi nội dung vào `server.log`) | ✅ |
| Đa ngôn ngữ VI / EN (703 khóa mỗi file, khớp nhau) | ✅ |
| **F1** Đăng nhập / đăng ký / đăng xuất, quản lý người dùng | ✅ |
| **F1** Trang cá nhân `/account`: hồ sơ, đổi mật khẩu, sổ địa chỉ 2 cấp + bản đồ | ✅ (làm lại 02/12) |
| **F1** Quên mật khẩu qua email (token SHA-256, 30 phút, dùng 1 lần) | ✅ |
| **F11** Admin quản lý showroom `/admin/showrooms` (chỉ ADMIN) | ✅ |
| **F11** Đặt lịch `/appointments/new`, lịch của tôi `/account/appointments` | ✅ |
| **F11** Staff xác nhận + gán nhân viên, đổi giờ, hoàn tất (chỉ khi đã tới giờ), hủy kèm lý do `/admin/appointments` | ✅ |
| **F11** Email báo khách khi lịch được xác nhận / đổi giờ / hoàn tất / hủy | ✅ (chỉ khách có tài khoản) |
| **F11** Tạo yêu cầu báo giá sau khảo sát tại nhà | ⏳ Chờ F9 (`QuoteService` đang là stub) |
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
| **F6** Phía khách: giỏ hàng `/cart`, thanh toán `/checkout` (địa chỉ, mã giảm giá, COD / VNPAY), đơn của tôi `/account/orders` (hủy khi chờ xác nhận, yêu cầu trả trong 7 ngày, trả lại VNPAY); quản trị `/admin/payments` | ✅ (Claude 08/12 tối, chạy thật với COD và VNPAY sandbox). VNPAY chỉ bật khi có JVM option (mục 2); `createFromQuote` chờ F9 |
| **F7** Vùng giao hàng `/admin/shipping` (ADMIN sửa, 34 tỉnh tick chọn); `ShippingService.quote` chạy thật; 4 vùng mẫu phủ 34 tỉnh; phí giao tính ở trang thanh toán | ✅ (Claude 08/12, chạy thật) |
| Cho thuê nội thất `/admin/rentals`: hợp đồng thuê theo tháng (lập, giữ đồ, giao, nhận lại, hoàn cọc, hủy, lọc quá hạn) + `/admin/rentals/items` giá thuê từng biến thể (ADMIN) | ✅ (Claude 08/12, như trên). Chức năng **ngoài 12 chức năng của đặc tả**, cần nhóm chốt |
| Cho thuê phía khách: `/rentals`, khối *Thuê theo tháng* ở trang sản phẩm, gửi yêu cầu `/account/rentals/new`, *Thuê nội thất của tôi* `/account/rentals` (hủy khi chờ xác nhận, báo trả đồ) | ✅ (Claude 08/12 tối, chạy thật) |
| F8, F9, F12 (Huy); F6 yêu thích (Nhật); F2 combo (Đăng) | ⏳ Chưa làm. Thứ tự làm: xem **mục 0.1.1** |

**Tài khoản mẫu:** `Admin` / `Admin123` (vào `/admin`) · `Staff` / `Staff123` (nhân viên, vào `/admin` nhưng không vào Người dùng, Showroom) · `User` / `User123` (khách). Mật khẩu phân biệt hoa/thường. Cài CSDL mới (xem README mục 2.1): chạy `database/FurnitureShop.sql` (chỉ tạo cấu trúc 41 bảng; nếu CSDL `FurnitureShop` đã tồn tại thì script tự dừng, không xóa gì) rồi chạy `database/SeedData.sql` (dữ liệu mẫu + 3 tài khoản trên). Muốn tạo lại từ đầu thì tự xóa CSDL cũ trong SSMS trước. Từ 12/12 bỏ các file `Patch_*.sql`; CSDL cũ thì tạo lại bằng `FurnitureShop.sql` + `SeedData.sql` (mất dữ liệu thử cũ). **Không commit bản SQL xuất từ CSDL có dữ liệu thật** (repo public).

---

## 2. Nhật ký thay đổi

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
| 1 | **Danh sách yêu thích (`wishlists`, F6)** chưa có chức năng | Entity `Wishlist` + `WishlistFacade` đã sinh sẵn. Cần: nút tim ở trang sản phẩm / thẻ sản phẩm, trang `/account/wishlist`, nút *Thêm vào giỏ* từ danh sách. Làm giống `CartService`: thêm `WishlistService` @Stateless, servlet dưới `/account/wishlist` để `AuthFilter` tự chặn. |
| 2 | **Vòng quay phát mã dùng chung** (`LUCKY5`...), ai biết mã cũng dùng được | Thêm `Coupon CouponService.issuePersonal(Long templateCouponId, Long userId)`: chép điều kiện của mã mẫu, sinh mã mới không trùng (ví dụ `LUCKY5-7KQ2`), `usage_limit = 1`, gán `user_id` (cột đã có). Sau đó Đăng gọi trong `EventService.spin` khi trúng thưởng và hiện mã mới cho khách. Code của Đăng không sửa thẳng bảng `coupons`. |
| 3 | **`OrderService.createFromQuote(quoteId)`** đang ném `error.notImplemented` | Chờ F9 có bảng `quote_requests`, `quote_items` và entity. Khi làm: dùng giá trong báo giá (không đọc lại giá bán), trừ kho qua `adjustStock`, đơn `PENDING`, COD; ghi `order_id` vào báo giá và chuyển báo giá sang `CONVERTED` trong cùng transaction. |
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
| `ShippingServiceLocal.quote(province, amount)` | F6, cho thuê | Phí giao theo tỉnh, có cờ miễn phí |
| `OrderServiceLocal.findDeliveredItem(orderItemId, userId)` | F10 (đánh giá), F12 (bảo hành) | Món thuộc khách này và đơn đã giao; trả ngày giao |
| `OrderServiceLocal.createFromQuote(quoteId)` | F9 | **Chưa làm** (mục 5.1 số 3) |

File chính: `service/CouponService`, `ShippingService`, `CartService`, `OrderService`, `RentalService`; `web/util/Vnpay` (ký HMAC-SHA512); `web/filter/CartCountFilter`; servlet `Cart`, `Checkout`, `VnpayIpn`, `AccountOrder`, `RentalCatalog`, `AccountRental`, `admin/AdminCoupon|Order|Payment|Shipping|Rental`; JSP `shop/*`, `account/orders|order-view|rentals|rental-new|rental-view`, `admin/coupons|orders|payments|shipping|rentals/*`; `assets/css/shop.css`, `assets/js/checkout.js`, `rental.js`.

### 5.3 Bẫy kỹ thuật đã gặp (đọc trước khi sửa code)

- **`BusinessException` có `rollback = true`.** EJB gọi EJB khác mà bên kia ném lỗi thì transaction bị đánh dấu hủy, kể cả khi bên gọi đã `catch`. Hàm chỉ đọc mà cần bắt lỗi để hiện lên trang (ví dụ `OrderService.summarize`, `RentalService.preview`) phải đặt `@TransactionAttribute(TransactionAttributeType.SUPPORTS)`, nếu không trang báo lỗi 500.
- **Nội dung HTML người dùng soạn (bài viết...) phải lọc ở cả 2 đầu:** `HtmlUtil.clean` lúc lưu (`PostService`) và lúc hiển thị (`PostServlet`, form sửa bài trong `AdminPostServlet`). Lý do: dữ liệu có thể bị chèn thẳng vào CSDL, và Quill 2.0.3 (bản mới nhất) vẫn thuộc advisory XSS GHSA-v3m3-f69x-jf25, chưa có bản vá. In HTML thô (`${body}`) chỉ với chuỗi đã qua `HtmlUtil.clean`; chữ thường in bằng `<c:out>`.
- **`<fmt:message>` không tự thoát ký tự cho `<fmt:param>`.** Tham số là chữ người dùng / nhân viên nhập (tên, tiêu đề, mã, email, username, ghi chú...) phải viết `<fmt:param value="${fn:escapeXml(x.name)}"/>` (hoặc `<fmt:param><c:out value="${...}"/></fmt:param>`); số, ngày, enum thì giữ nguyên. Không bọc thì chữ có `"` hoặc `<` phá thuộc tính HTML (`aria-label`, `data-confirm`), gây XSS. Đã rà toàn bộ `views/` ngày 10/12.
- **Xóa / sửa hàng loạt bằng JPQL không cập nhật cache của EclipseLink.** Sau `DELETE` / `UPDATE` hàng loạt gọi `em.getEntityManagerFactory().getCache().evict(TenEntity.class)` (xem `ShippingService.moveProvinces`).
- **Nút tính lại (GET) nằm trong form POST** thì token `_csrf` bị đưa lên URL. `checkout.js`, `rental.js` tắt ô `_csrf` trước khi gửi GET.
- **So sánh `BigDecimal` trong EL** bằng `== 0` sai khi số có phần thập phân (`0.00`). Dùng `${x.signum() == 0}`.
- **`data-confirm`:** trang khách dùng `confirm()` của trình duyệt, trang quản trị dùng hộp riêng trong `admin.js` (nút xác nhận lấy chữ từ `data-confirm-ok`). Test tự động phải bấm nút trong hộp đó.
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

**Kịch bản kiểm tra nhanh F5–F7 + cho thuê (chạy lại sau mỗi lần sửa phần này):**
1. `User`: thêm 2 phiên bản vào giỏ → sửa số lượng → xóa 1 dòng → *Giỏ (n)* đúng.
2. Thanh toán: nhập mã sai (báo lỗi dưới ô, không 500) → mã đúng (thấy dòng giảm giá) → đặt COD → giỏ về 0, kho giảm.
3. Đặt đơn thứ 2 rồi tự hủy → kho cộng lại.
4. `Admin`: đơn 1 xác nhận → giao → đã giao → `/admin/payments` có dòng COD *Đã thanh toán*.
5. `User` yêu cầu trả → `Admin` nhận hàng trả → kho về như cũ, thanh toán *Đã hoàn tiền*.
6. Cho thuê: `/rentals` → Thuê → thử 2 tháng (báo tối thiểu) → gửi → `Admin` xác nhận (kho cho thuê giảm) → giao → `User` báo trả → `Admin` nhận về với phí hư hỏng → hoàn cọc đúng, kho về đủ.
7. Có VNPAY: đặt đơn VNPAY → trả bằng thẻ test → đơn *Đã thanh toán*, `/admin/payments` có mã giao dịch.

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
