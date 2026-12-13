# Kế hoạch: F10 Đánh giá sản phẩm (`reviews`)

> Mục 0.1.1 số 3 của `CLAUDE.md`. Phụ trách: Huy, **đứng tên Nguyễn Ngọc Tường Vy** (header file mới: `Author : Nguyen Ngoc Tuong Vy`; file của người khác thêm khối `EDITn` với `ChangedSign : @vy`).
> Lập ngày 12/12/2026 trên nhánh `huy/f10-reviews`.
> **Không đổi cấu trúc CSDL** (bảng `reviews` đã đủ cột và ràng buộc). **Có sửa `database/SeedData.sql`** (đơn DELIVERED + đánh giá mẫu, câu 9.6): cả nhóm **chưa** phải tạo lại CSDL ngay, ghi "cần tạo lại CSDL ở lần chung sau F12/F9"; coder tự tạo lại CSDL trên máy để test.
> **Câu hỏi mục 9 đã chốt ngày 12/12/2026** (xem mục 9). Chỗ nào trong kế hoạch còn ghi khác mục 9 thì **theo mục 9**.

## 1. Mục tiêu & phạm vi

**Làm:**
- Khách viết đánh giá cho từng món (dòng `order_items`) của đơn đã giao: 1–5 sao, nhận xét (không bắt buộc), tối đa 5 ảnh tải lên.
- Nút *Viết đánh giá* cạnh từng món ở trang chi tiết đơn `/account/orders/view?id=`; món đã đánh giá hiện *Đã đánh giá ★n*.
- Trang chi tiết sản phẩm `/products/{slug}`: điểm trung bình + số lượt (`ReviewService.summary`), thanh đếm theo từng mức sao, danh sách đánh giá phân trang, lọc theo số sao.
- Quản trị `/admin/reviews`: xem, tìm, lọc theo sao / trạng thái, ẩn / hiện. Bật menu `nav.reviews`.
- Viết thật `ReviewService` / `ReviewServiceLocal` (hết bản khung).

**KHÔNG làm (đợt này):**
- Khách sửa / xóa đánh giá (xem câu hỏi 9.1, mặc định: không).
- Shop trả lời đánh giá (bảng không có cột), duyệt đánh giá trước khi hiện (mặc định `VISIBLE`, khóa `dash.reviewsAwaitingApproval` của dashboard để nguyên).
- Hiện sao trên thẻ sản phẩm ở trang danh sách, trang chủ (ghi vào việc phụ).
- Trang "Đánh giá của tôi" riêng (khách xem đánh giá ngay ở chi tiết đơn).

**Vai trò:**
- Customer: viết đánh giá món của đơn mình đã giao; xem đánh giá (cả khách vãng lai).
- Staff: vào `/admin/reviews` **chỉ xem, tìm, lọc** (đề xuất, câu hỏi 9.3).
- Admin: như Staff + ẩn / hiện đánh giá (đúng đặc tả "Admin ẩn đánh giá").

## 2. Danh sách chức năng (user story)

| # | Ai | Muốn làm gì | Tiêu chí hoàn thành |
| --- | --- | --- | --- |
| 1 | Customer | Thấy nút *Viết đánh giá* cạnh từng món của đơn đã giao | Đơn có `deliveredAt` và trạng thái `DELIVERED` / `RETURN_REQUESTED` / `RETURNED`: mỗi món chưa đánh giá có link; món đã đánh giá hiện *Đã đánh giá* + số sao (+ nhãn *Đang bị ẩn* nếu Admin ẩn). Đơn chưa giao không có nút |
| 2 | Customer | Gửi đánh giá 1–5 sao, nhận xét, tối đa 5 ảnh | Lưu 1 dòng `reviews` `VISIBLE`, `images` là mảng JSON link `/uploads/reviews/...`; quay về chi tiết đơn với flash xanh |
| 3 | Customer | Bị chặn khi đánh giá món không phải của mình / đơn chưa giao / đã đánh giá | Báo `error.order.notDelivered` hoặc `error.review.exists`, không lưu, không sinh ảnh rác |
| 4 | Khách bất kỳ | Xem điểm trung bình, số lượt, đếm theo sao ở trang sản phẩm | Chỉ tính đánh giá `VISIBLE`; chưa có đánh giá thì hiện *Chưa có đánh giá nào* |
| 5 | Khách bất kỳ | Xem danh sách đánh giá, lọc theo số sao, sang trang | 5 đánh giá / trang, mới nhất trước; ảnh bấm mở to (tab mới) |
| 6 | Staff / Admin | Xem, tìm (tên sản phẩm, khách, nội dung), lọc sao / trạng thái ở `/admin/reviews` | Phân trang 20 dòng; STAFF không thấy nút Ẩn / Hiện |
| 7 | Admin | Ẩn / hiện đánh giá | Đánh giá ẩn biến mất khỏi trang sản phẩm và không tính vào điểm trung bình; hiện lại thì tính lại. STAFF gửi POST thẳng bị 403 |

## 3. CSDL

**Dùng lại, không đổi cấu trúc:** bảng `reviews` trong `database/FurnitureShop.sql`:
- `id`, `user_id` (FK `users`, NOT NULL), `order_item_id` (FK `order_items`, NOT NULL, **`uq_reviews_item` UNIQUE**), `rating TINYINT` (`ck_reviews_rating` 1–5), `content NVARCHAR(2000) NULL`, `images NVARCHAR(MAX) NULL` (`ck_reviews_images`: NULL hoặc `ISJSON = 1`), `status VARCHAR(10)` mặc định `VISIBLE` (`ck_reviews_status` VISIBLE / HIDDEN), `created_at`, `updated_at`.
- Không có `product_id`: sản phẩm suy ra qua `order_items.variant_id → product_variants.product_id` (JPQL `r.orderItem.variant.product.id`).
- Entity `Review` + `ReviewFacade` đã có; `persistence.xml` đã khai báo `Review` (không sửa).

**Index:** không thêm. Dữ liệu đồ án nhỏ, join qua khóa chính / khóa ngoại đủ nhanh.

**Dữ liệu mẫu (chốt 9.6 = CÓ):** thêm vào cuối `database/SeedData.sql` (khối có chú thích `-- F10 Danh gia mau`): 2–3 đơn `DELIVERED` của tài khoản `User` (COD, có `delivered_at` trong quá khứ, `payments` COD SUCCESS như đơn COD đã giao thật, `order_items` chụp tên / phân loại / SKU / đơn giá đúng biến thể seed) và 6–8 đánh giá: đủ các mức 1–5 sao, 1 đánh giá `HIDDEN`, 1–2 đánh giá có ảnh (`images` là mảng JSON; dùng lại URL ảnh sẵn có trong seed nếu có, không có thì bỏ ảnh — ảnh `/uploads` không nằm trong Git). Lấy `user_id`, `variant_id` bằng truy vấn con theo `username` / `sku`, không ghi cứng id. Mã đơn dùng ngày quá khứ (ví dụ `OD20261120-0001`) để không đụng bộ sinh mã của `placeOrder`. Tồn kho seed giữ nguyên (đơn mẫu, không trừ kho). Đọc `FurnitureShop.sql` để đúng mọi cột NOT NULL / CHECK (`orders`, `order_items`, `payments`, `reviews`). Sau khi sửa: coder tự xóa + tạo lại CSDL trên máy (`FurnitureShop.sql` → `SeedData.sql`) để test; cả nhóm tạo lại ở lần chung sau F12/F9.

**Bẫy SQL Server:** `AVG(rating)` trên cột `TINYINT` trả số nguyên (4,5 thành 4). **Không dùng AVG trong JPQL**: đếm theo nhóm sao (`GROUP BY r.rating`) rồi tính trung bình bằng Java.

## 4. Luồng dữ liệu

```
(A) Viết đánh giá
Trình duyệt ─► LocaleFilter ─► CsrfFilter (token trên URL vì multipart) ─► AuthFilter (/account/*: bắt đăng nhập)
  GET  /account/reviews/new?item=ID ─► AccountReviewServlet ─► ReviewService.prepare(itemId, userId)
                                       └► OrderServiceLocal.findDeliveredItem(itemId, userId) + kiểm chưa có review
                                       ─► account/review-form.jsp
  POST /account/reviews/new?_csrf=… (multipart: item, rating, content, images[])
       ─► AccountReviewServlet: prepare(...) lại ─► Uploads.saveAll(req, uploadService, "images", "reviews", MAX, urls -> ...)
       ─► ReviewService.create(userId, itemId, rating, content, urls) ─► em.persist + flush ─► reviews
       ─► redirect /account/orders/view?id={orderId} + flash
       (lỗi: xóa các ảnh vừa lưu, hiện lại form với ${errors})

(B) Trang sản phẩm
GET /products/{slug}?stars=&rpage= ─► ProductServlet (Đăng, thêm EDIT @vy)
   ─► ReviewService.starCounts(pid), summary(pid), listForProduct(pid, stars, rpage, 5)
   ─► product/detail.jsp include product/_reviews.jspf

(C) Chi tiết đơn của khách
GET /account/orders/view?id= ─► AccountOrderServlet (Nhật, thêm EDIT @vy)
   ─► ReviewService.mapByOrder(orderId, userId) ─► account/order-view.jsp (nút / nhãn cạnh từng món)

(D) Quản trị
GET  /admin/reviews?q=&stars=&status=&page= ─► AdminReviewServlet ─► ReviewService.search(...) ─► admin/reviews/list.jsp
POST /admin/reviews/hide | /admin/reviews/show (id, back) ─► denyUnlessAdmin ─► ReviewService.setHidden(id, bool) ─► redirect back
```

| Method | URL | Quyền | Việc |
| --- | --- | --- | --- |
| GET | `/account/reviews/new?item={orderItemId}` | Customer đăng nhập (chủ đơn) | Mở form đánh giá |
| POST | `/account/reviews/new?_csrf=…` (multipart) | Như trên | Lưu đánh giá |
| GET | `/products/{slug}?stars=1..5&rpage=n#reviews` | Mọi người | Khối đánh giá ở trang sản phẩm |
| GET | `/account/orders/view?id=` | Chủ đơn | Thêm nút / nhãn đánh giá cạnh món |
| GET | `/admin/reviews?q=&stars=&status=VISIBLE\|HIDDEN&page=` | STAFF, ADMIN | Danh sách quản trị |
| POST | `/admin/reviews/hide` (`id`, `back`) | **Chỉ ADMIN** (servlet `denyUnlessAdmin`) | Ẩn |
| POST | `/admin/reviews/show` (`id`, `back`) | **Chỉ ADMIN** | Hiện lại |

`GET /account/reviews` (không có `/new`) → redirect `/account/orders`.

## 5. Logic nghiệp vụ

### 5.1 `ReviewServiceLocal` (thay toàn bộ file, giữ chữ ký `summary`)

```java
int MAX_IMAGES = 5;
int MAX_CONTENT = 2000;
String VISIBLE = "VISIBLE";   // hoặc đặt hằng trong entity Review (khuyên: entity)
String HIDDEN = "HIDDEN";

RatingSummary summary(Long productId);                       // hợp đồng F2, giữ nguyên = toSummary(starCounts(p))
long[] starCounts(Long productId);                           // mảng 6 phần tử, [1..5] = số lượt VISIBLE mỗi mức sao
static RatingSummary toSummary(long[] counts);               // tính TB bằng Java từ 5 số đếm, không query
PageResult<Review> listForProduct(Long productId, Integer stars, int page, int size);
DeliveredItem prepare(Long orderItemId, Long userId);        // kiểm được phép đánh giá
Review create(Long userId, Long orderItemId, Integer rating, String content, List<String> images);
Map<Long, Review> mapByOrder(Long orderId, Long userId);      // orderItemId -> review của khách trong đơn
PageResult<Review> search(String keyword, Integer stars, String status, int page, int size);
Review setHidden(Long id, boolean hidden);
```

Không đổi `RatingSummary` (DTO hợp đồng chung).

### 5.2 Từng hàm

- **`starCounts(productId)`** — `@TransactionAttribute(SUPPORTS)`. Named query `Review.countByStars`:
  `SELECT r.rating, COUNT(r) FROM Review r WHERE r.orderItem.variant.product.id = :p AND r.status = 'VISIBLE' GROUP BY r.rating`. `productId == null` → mảng 0.
- **`summary(productId)`** — SUPPORTS. `return ReviewServiceLocal.toSummary(starCounts(productId));`. `toSummary`: `count = Σ c[i]`, `average = Σ i*c[i] / count` (count 0 → `new RatingSummary(0, 0)`). Không dùng `AVG` (mục 3). **Không tải danh sách đánh giá** để tính điểm — chỉ 1 query `GROUP BY rating` (chỉ `VISIBLE`).
- **`listForProduct(productId, stars, page, size)`** — SUPPORTS. `PageResult.fetch` với cặp query dựng động: điều kiện `r.status = 'VISIBLE' AND r.orderItem.variant.product.id = :p`, thêm `AND r.rating = :s` **chỉ khi** `stars` ∈ 1..5 (không `setParameter` thừa — bẫy 5.3). Danh sách: `SELECT r FROM Review r JOIN FETCH r.user JOIN FETCH r.orderItem i WHERE … ORDER BY r.createdAt DESC, r.id DESC`.
- **`prepare(orderItemId, userId)`** — SUPPORTS. `DeliveredItem d = orderService.findDeliveredItem(orderItemId, userId)` (ném `error.order.notDelivered` nếu không phải món của khách / chưa giao); có review cho `orderItemId` (named query `Review.findByItem`) → `error.review.exists`. Trả `d`.
- **`create(...)`** — REQUIRED.
  1. `DeliveredItem d = orderService.findDeliveredItem(orderItemId, userId)` (kiểm quyền trước khi kiểm dữ liệu).
  2. Lỗi theo ô gom vào `Map<String,String> errors`:
     | Ô | Điều kiện | Khóa |
     | --- | --- | --- |
     | `rating` | `null` hoặc ngoài 1..5 | `error.review.rating` |
     | `content` | `TextUtil.trimToNull`, `CatalogUtil.tooLong(content, MAX_CONTENT)` | `error.review.contentTooLong` |
     | `images` | `size() > MAX_IMAGES` | `error.review.tooManyImages` |
     | `images` | link nào không bắt đầu bằng `/uploads/reviews/` | `error.review.image` |
     Có lỗi → `throw new BusinessException(errors)`.
  3. Đã có review cho món → `error.review.exists`.
  4. `new Review()`: `user = em.getReference(User.class, userId)`, `orderItem = em.getReference(OrderItem.class, d.getOrderItemId())`, `rating = (short)`, `content`, `images = toJson(images)` (rỗng → `null`), `status = VISIBLE`.
  5. `em.persist(r); try { em.flush(); } catch (PersistenceException ex) { throw new BusinessException("error.review.exists"); }` — chú thích: bấm gửi 2 lần cùng lúc thì lượt sau vướng `uq_reviews_item` (giống `EventService.spin`).
  - `toJson`: `jakarta.json.Json.createArrayBuilder()` thêm từng link, `.build().toString()` (jakarta.json có sẵn trong `jakartaee-api`, web đã dùng ở `RoomPlannerServlet`).
- **`mapByOrder(orderId, userId)`** — SUPPORTS. `SELECT r FROM Review r WHERE r.orderItem.order.id = :o AND r.user.id = :u` → `Map<Long, Review>` theo `r.getOrderItem().getId()`. Lọc theo `user_id` từ session (chống IDOR).
- **`search(keyword, stars, status, page, size)`** — SUPPORTS. Dựng JPQL động như `listForProduct`; `JOIN r.orderItem i JOIN r.user u`. `keyword` (`TextUtil.likePattern`) so với `LOWER(i.productName)`, `LOWER(u.username)`, `LOWER(u.fullName)`, `LOWER(r.content)` `LIKE :kw ESCAPE '\'`. `status` chỉ nhận qua `CatalogUtil.isOneOf(Set.of(VISIBLE, HIDDEN), status)` (bẫy `Set.of().contains(null)`). Thứ tự mới nhất trước.
- **`setHidden(id, hidden)`** — REQUIRED. `em.find(Review.class, id)`; `null` → `error.review.notFound`; đặt `status`. Trả review (servlet lấy tên sản phẩm cho flash).

### 5.3 Entity `Review` (thêm, không đổi ánh xạ cột)
- Hằng `STATUS_VISIBLE = "VISIBLE"`, `STATUS_HIDDEN = "HIDDEN"`.
- `@NamedQueries`: giữ `Review.findAll`; thêm `Review.findByItem` (`WHERE r.orderItem.id = :item`), `Review.countByStars`, `Review.findByOrder`.
- `getImageList()`: đọc `images` bằng `Json.createReader(new StringReader(images)).readArray()` → `List<String>` (lỗi / null → `List.of()`), cho JSP lặp ảnh.
- `getCreatedAtText()`: `dd/MM/yyyy HH:mm` (cùng kiểu `Post.getPublishedAtText`).
- `isHidden()`: `STATUS_HIDDEN.equals(status)`.
- Thêm khối `EDIT1` vào header (Author gốc "Nhom 6"), `ChangedSign : @vy`.

### 5.4 Hiển thị tên người đánh giá (chốt 9.7 = che tên)
- Thêm `public static String maskName(String fullName)` vào `furniture-ejb/.../util/TextUtil.java` (Javadoc đủ, header EDIT nếu cần): cắt khoảng trắng, tách theo khoảng trắng; chuẩn hóa NFC, đếm theo code point. **(Đổi 13/12 theo Huy)** Tên > 6 ký tự: 5 ký tự đầu + `..` + ký tự cuối (`Nguyễn Văn An` → `Nguyễ..n`); 2–6 ký tự: ký tự đầu + `..` + ký tự cuối (`Minh` → `M..h`); 1 ký tự giữ nguyên; bỏ khoảng trắng ngay trước `..` (`Tran Van B` → `Tran..B`). `null` / rỗng → trả `null`. Dùng `codePointAt` / `Character.toChars` để không cắt hỏng ký tự.
- Entity `Review`: thêm getter `getReviewerName()` = `TextUtil.maskName(user.fullName)`. **Không** dùng `username` làm phương án dự phòng (lộ tên đăng nhập).
- JSP trang sản phẩm chỉ in kết quả, không tự cắt chuỗi: `<c:out value="${r.reviewerName}"/>`, nếu rỗng thì `<fmt:message key="reviews.anonymous"/>` (khóa mới: VI `Khách hàng`, EN `Customer`). Kèm nhãn *Đã mua hàng* và phân loại `orderItem.variantDesc`.
- `/admin/reviews` (nội bộ) vẫn hiện họ tên đầy đủ + username để quản trị tra cứu.

### 5.5 Trường hợp biên
| Tình huống | Xử lý |
| --- | --- |
| `item` không phải số / không tồn tại / của người khác | `findDeliveredItem` ném `error.order.notDelivered` → flash đỏ, về `/account/orders` (không lộ món có tồn tại hay không) |
| Đơn `PENDING`…`SHIPPING`, `CANCELLED` | Như trên |
| Đơn `RETURN_REQUESTED`, `RETURNED` | **Cho đánh giá** (đúng hành vi hiện tại của `findDeliveredItem`), câu hỏi 9.2 |
| Đã đánh giá (kể cả đang bị ẩn) | `error.review.exists`; không mở form |
| Chọn > 5 ảnh | Servlet đếm file có `size > 0` **trước khi lưu**: > 5 → `BusinessException.field("images", "error.review.tooManyImages")`, không lưu file nào |
| 1 ảnh sai định dạng / > 5 MB | `UploadService.save` ném lỗi → xóa các ảnh đã lưu trong lượt đó, báo vào ô `images` |
| Lưu CSDL lỗi sau khi đã lưu ảnh | Xóa toàn bộ ảnh vừa lưu (`uploadService.delete`) |
| Gửi 2 lần cùng lúc | `uq_reviews_item` → `error.review.exists`, ảnh của lượt sau bị xóa |
| Chỉ chọn sao, không nhận xét, không ảnh | Hợp lệ |
| `stars` trên URL ngoài 1..5 / chữ | Bỏ qua, hiện tất cả |
| `rpage` vượt số trang | `PageResult.fetch` tự kẹp |
| Sản phẩm bị ẩn sau khi có đánh giá | Trang sản phẩm 404 như cũ; review vẫn ở `/admin/reviews` |
| Admin ẩn rồi hiện lại | Điểm trung bình tính lại ngay (query mỗi lần, không cache) |

### 5.6 Giao dịch
- `create`, `setHidden`: REQUIRED. Các hàm đọc (`summary`, `starCounts`, `listForProduct`, `prepare`, `mapByOrder`, `search`): `@TransactionAttribute(SUPPORTS)` — `prepare` ném `BusinessException` (rollback = true) để servlet bắt và hiện lên trang (bẫy 5.3 của `CLAUDE.md`).
- Ảnh lưu trên đĩa **ngoài** transaction: servlet chịu trách nhiệm xóa khi EJB báo lỗi (theo mẫu `Uploads.save`).

## 6. Bảo mật & rủi ro

- **IDOR:** `userId` luôn lấy từ `WebUtils.currentUser(req).getId()`, không nhận từ form. `create`/`prepare` đi qua `findDeliveredItem(itemId, userId)`; `mapByOrder` lọc theo `user.id`.
- **Phân quyền:** `/account/*` đã được `AuthFilter` bắt đăng nhập (không sửa `AuthFilter`). `/admin/reviews` STAFF vào được (khu admin chung); POST `hide`/`show` gọi `denyUnlessAdmin` (403 cho STAFF). JSP ẩn nút với STAFF nhưng **server vẫn chặn**.
- **CSRF:** form multipart gửi `_csrf` trên URL (`action="${ctx}/account/reviews/new?_csrf=${sessionScope.csrfToken}"`, vì `CsrfFilter` đọc tham số trước khi servlet đọc multipart). Form ẩn / hiện là POST thường có ô `_csrf`.
- **XSS:** `content`, tên khách, tên sản phẩm, phân loại in bằng `<c:out>`; xuống dòng giữ bằng CSS `white-space: pre-line` (không `fn:replace` thành `<br>`). `<fmt:param>` chứa tên sản phẩm / tên khách dùng `${fn:escapeXml(...)}`. Link ảnh: chỉ nhận link do server sinh (`/uploads/reviews/`), JSP vẫn `<c:out>`.
- **Upload:** dùng `UploadService` (kiểm byte đầu, chặn SVG / HEIC, ≤ 5 MB). `@MultipartConfig` **không** đặt giới hạn (bẫy 5.3). Thư mục con `reviews` hợp lệ với regex `^[a-z]{2,20}$`.
- **Open redirect:** tham số `back` của admin hide/show qua `WebUtils.isSafeRedirect`, mặc định `/admin/reviews`.
- **Spam:** mỗi món 1 đánh giá (ràng buộc UNIQUE), chỉ người đã nhận hàng.
- **Ảnh hưởng thành viên khác:** sửa `ProductServlet` + `product/detail.jsp` (Đăng), `AccountOrderServlet` + `account/order-view.jsp` (Nhật) — chỉ thêm, có khối EDIT `@vy`; báo người phụ trách trong nhật ký `CLAUDE.md`.

## 7. Danh sách việc cho homenest-coder (theo thứ tự)

| # | File (tạo mới / sửa) | Việc cần làm | Phụ thuộc |
| --- | --- | --- | --- |
| 1 | Sửa `furniture-ejb/.../entity/Review.java` | Mục 5.3: hằng trạng thái, 3 named query, `getImageList()`, `getCreatedAtText()`, `isHidden()`, khối EDIT1 @vy | — |
| 2 | Sửa `furniture-ejb/.../service/ReviewServiceLocal.java` | Chữ ký mục 5.1 kèm Javadoc; header EDIT1 (hoặc đổi Author thành Vy nếu trưởng nhóm cho phép, vì file khung do Huy tạo) | 1 |
| 3 | Sửa `furniture-ejb/.../service/ReviewService.java` | Viết thật mục 5.2; `@EJB OrderServiceLocal orderService`; bỏ "BẢN KHUNG" trong Javadoc; hàm private `toJson(List<String>)`, `buildWhere(...)` dùng chung cho `listForProduct`/`search` nếu gọn hơn | 2. **Build được sau bước này** |
| 4 | Sửa `furniture-web/.../web/util/Uploads.java` | Thêm `public static <T> T saveAll(HttpServletRequest req, UploadServiceLocal uploads, String field, String folder, int max, String tooManyKey, SaveAll<T> save)` + interface `SaveAll<T> { T run(List<String> urls); }`: đếm `Part` tên `field` có `size > 0`, vượt `max` thì ném `BusinessException.field(field, tooManyKey)` trước khi lưu file nào; lưu lần lượt bằng `uploads.save(folder, in)`, lỗi lưu ảnh thì xóa các ảnh đã lưu rồi ném `BusinessException.field(field, key lỗi)`; chạy `save.run(urls)`, lỗi thì xóa toàn bộ ảnh vừa lưu rồi ném lại. File đứng tên Vy, không cần EDIT | — |
| 5 | Tạo `furniture-web/.../web/controller/AccountReviewServlet.java` | `@WebServlet(urlPatterns = {"/account/reviews", "/account/reviews/*"})`, `@MultipartConfig` (không giới hạn). GET `/new`: `prepare` → `item` (DeliveredItem), `accountTab = "orders"`, forward `account/review-form.jsp`; lỗi → flash + redirect `/account/orders`. GET khác → redirect `/account/orders`. POST `/new`: `prepare` (lỗi → flash + redirect), rồi `Uploads.saveAll(req, uploadService, "images", "reviews", ReviewServiceLocal.MAX_IMAGES, "error.review.tooManyImages", urls -> reviewService.create(me.getId(), itemId, CatalogUtil.parseInt(rating), content, urls))` → flash `reviews.flash.created` (tham số tên sản phẩm) → redirect `/account/orders/view?id={item.orderId}`; `BusinessException` → `I18n.showErrors`, giữ `rating`, `content` vào request, forward lại form. `IOException/ServletException` khi đọc part → `error.upload.failed` | 3, 4 |
| 6 | Tạo `furniture-web/src/main/webapp/WEB-INF/views/account/review-form.jsp` | Bố cục giống `account/order-view.jsp` (include `_nav.jspf`), tiêu đề `reviews.form.heading`, tên món + `reviews.form.deliveredAt`. Form `enctype="multipart/form-data"`, `_csrf` trên URL + ô ẩn, ô ẩn `item`. 5 radio `rating` (value 5→1, CSS sao, `required`), `textarea content maxlength=2000`, `input type=file name=images accept="image/*" multiple`, gợi ý `reviews.form.imagesHint` (`{0}` = 5). Lỗi `${errors.rating}`, `${errors.content}`, `${errors.images}`, `${error}`. Nút Gửi + link Hủy về chi tiết đơn | 5 |
| 7 | Tạo `furniture-web/src/main/webapp/assets/css/review.css` | Sao chọn (radio ẩn + label ★, `flex-direction: row-reverse`, hover / checked tô vàng), thanh đếm theo sao, thẻ đánh giá, lưới ảnh nhỏ (80×80, `object-fit: cover`), `.rv-body { white-space: pre-line }`, nhãn *Đang bị ẩn*. Không sửa `shop.css` / `catalog.css` | — |
| 8 | Sửa `furniture-web/.../controller/AccountOrderServlet.java` (Nhật) | Khối EDIT @vy. `@EJB ReviewServiceLocal reviewService`; ở nhánh `/view` sau khi có `o`: nếu `o.getDeliveredAt() != null` thì `req.setAttribute("reviewed", reviewService.mapByOrder(o.getId(), me.getId()))` | 3. **Đọc lại file lúc code** (Nhật có thể đang sửa) |
| 9 | Sửa `furniture-web/.../views/account/order-view.jsp` (Nhật) | Nạp `review.css`. Trong vòng `order.items`, thêm sau giá: nếu `order.deliveredAt` không rỗng và `st` thuộc `DELIVERED`/`RETURN_REQUESTED`/`RETURNED`: có `reviewed[it.id]` → `<span>` `reviews.done` + ★ theo `rating` (+ `reviews.hiddenMine` nếu `hidden`); không có → `<a class="u small" href="${ctx}/account/reviews/new?item=${it.id}">` `reviews.write`. Cập nhật chú thích đầu file | 8. **Đọc lại file lúc code, không chép theo kế hoạch** |
| 10 | Sửa `furniture-web/.../controller/ProductServlet.java` (Đăng) | Khối EDIT @vy. `@EJB ReviewServiceLocal reviewService`; hằng `REVIEW_PAGE = 5`; trong nhánh chi tiết: đọc `stars` (`WebUtils.parseInt`, ngoài 1..5 → `null`), `rpage`; gọi `starCounts` **đúng 1 lần** → đặt `starCounts` (mảng, dùng luôn cho số trên nút lọc theo sao) và `rating = ReviewServiceLocal.toSummary(counts)` (không gọi thêm `summary`); `reviews` (`listForProduct`), `reviewStars`. `summary` vẫn phải chạy đúng vì là hợp đồng F2 | 3 |
| 11 | Tạo `furniture-web/.../views/product/_reviews.jspf` | `<section id="reviews" class="sec rv">`: điểm lớn (`fmt:formatNumber maxFractionDigits=1`), ★, `reviews.count`; 5 dòng thanh đếm 5→1 sao, mỗi dòng là link `?stars=n#reviews` (đang chọn tô đậm) + link `reviews.filterAll`; danh sách thẻ (tên, ★, ngày, phân loại, nhận xét, ảnh `<a target="_blank" rel="noopener">`); pager giống `shop-pager` của `product/list.jsp` với `rpage` và giữ `stars`; trống → `reviews.none` / `reviews.noneForStars` | 10 |
| 12 | Sửa `furniture-web/.../views/product/detail.jsp` (Đăng) | Nạp `review.css`; dưới `<h1>` thêm dòng tóm tắt (★ + điểm + link `#reviews` có `reviews.count`, chỉ khi `rating.count > 0`); include `_reviews.jspf` trước khối *Sản phẩm liên quan*. Thêm ghi chú @vy ở chú thích đầu file | 11. Đọc lại file lúc code |
| 13 | Tạo `furniture-web/.../controller/admin/AdminReviewServlet.java` | `extends AbstractAdminServlet`, `urlPatterns = {"/admin/reviews", "/admin/reviews/*"}`, `activeMenu = "reviews"`. GET `/`: `search(q, stars, status, page(req), 20)` + giữ bộ lọc, `canModerate = isAdmin(req)`. POST `/hide`, `/show`: `if (denyUnlessAdmin(req, resp)) return;` rồi `runAction(req, resp, back, () -> I18n.t(req, "reviews.flash.hidden"/"shown", tên sản phẩm))`; `back` qua `WebUtils.isSafeRedirect`, mặc định `/admin/reviews` | 3 |
| 14 | Tạo `furniture-web/.../views/admin/reviews/list.jsp` | Theo mẫu `admin/posts/list.jsp`: tiêu đề, ô tìm `q`, chọn sao, tab trạng thái (Tất cả / Đang hiện / Đã ẩn), bảng: Sản phẩm (link `/products/{slug}` mở tab mới), Khách, Sao, Nhận xét (cắt ~120 ký tự bằng CSS `line-clamp`), ảnh nhỏ, Ngày, Trạng thái, Thao tác. ADMIN: nút Ẩn / Hiện có `data-confirm` (`fn:escapeXml` cho tên sản phẩm); STAFF: dòng `reviews.admin.staffReadOnly`. Dùng `admin/_pager.jspf`. `.stars` đã có trong `admin.css` | 13 |
| 15 | Sửa `furniture-web/.../views/admin/_sidebar.jspf` | Thay `<button … js-coming-soon … nav.reviews>` bằng `<a class="nav-a ${activeMenu == 'reviews' ? 'on' : ''}" href="${ctx}/admin/reviews" …>` giữ icon `#i-star` | 13. **Đọc lại file lúc code** |
| 16 | Sửa `messages_vi.properties` **và** `messages_en.properties` | Thêm khối khóa ở bảng dưới, cuối file, cùng tên ở 2 file | Mọi bước có chữ. **Đọc lại 2 file lúc code, chỉ THÊM, không chép theo số dòng** |
| 17 | Sửa `furniture-ejb/.../util/TextUtil.java` | Thêm `maskName` (mục 5.4); `Review.getReviewerName()` (bước 1 hoặc bổ sung); khóa `reviews.anonymous` ở bước 16 | Trước bước 11 |
| 18 | Sửa `database/SeedData.sql` | Khối đơn DELIVERED + 6–8 đánh giá (mục 3 "Dữ liệu mẫu"). Tự tạo lại CSDL trên máy, chạy 2 script không lỗi, rồi mới chạy kịch bản 27–29 | 1. Đọc `FurnitureShop.sql` để đúng cột |
| — | `CLAUDE.md` | **Coder không sửa.** Reporter cập nhật sau khi Huy test xong (✅ mục 0.1.1 số 3, tiến độ, nhật ký; file người khác đã sửa: Nhật `AccountOrderServlet`, `order-view.jsp`; Đăng `ProductServlet`, `detail.jsp`; ghi "cần tạo lại CSDL ở lần chung sau F12/F9") | — |

**Khóa i18n cần thêm (VI / EN):**

| Khóa | VI | EN |
| --- | --- | --- |
| `reviews.heading` | Đánh giá của khách hàng | Customer reviews |
| `reviews.count` | {0} lượt đánh giá | {0} reviews |
| `reviews.outOf5` | {0}/5 | {0}/5 |
| `reviews.starsAria` | {0} trên 5 sao | {0} out of 5 stars |
| `reviews.filterAll` | Tất cả | All |
| `reviews.filterStars` | {0} sao | {0} stars |
| `reviews.none` | Chưa có đánh giá nào. | No reviews yet. |
| `reviews.noneForStars` | Chưa có đánh giá {0} sao. | No {0}-star reviews yet. |
| `reviews.verified` | Đã mua hàng | Verified purchase |
| `reviews.anonymous` | Khách hàng | Customer |
| `reviews.write` | Viết đánh giá | Write a review |
| `reviews.done` | Đã đánh giá | Reviewed |
| `reviews.hiddenMine` | Đang bị ẩn | Hidden by admin |
| `reviews.form.title` | Viết đánh giá · HomeNest | Write a review · HomeNest |
| `reviews.form.heading` | Đánh giá sản phẩm | Review this product |
| `reviews.form.deliveredAt` | Đã giao ngày {0} | Delivered on {0} |
| `reviews.form.rating` | Số sao | Rating |
| `reviews.form.content` | Nhận xét (không bắt buộc) | Comment (optional) |
| `reviews.form.images` | Ảnh thực tế | Photos |
| `reviews.form.imagesHint` | Tối đa {0} ảnh, mỗi ảnh không quá 5 MB. | Up to {0} photos, 5 MB each. |
| `reviews.form.submit` | Gửi đánh giá | Submit review |
| `reviews.flash.created` | Cảm ơn bạn đã đánh giá {0}. | Thank you for reviewing {0}. |
| `reviews.admin.title` | Đánh giá · Quản trị HomeNest | Reviews · HomeNest Admin |
| `reviews.admin.intro` | Đánh giá của khách cho các món đã giao. Đánh giá bị ẩn không tính vào điểm trung bình. | Customer reviews of delivered items. Hidden reviews do not count toward the average. |
| `reviews.admin.search` | Tìm theo sản phẩm, khách, nội dung… | Search product, customer, comment… |
| `reviews.admin.product` / `.customer` / `.rating` / `.content` / `.images` / `.date` / `.status` | Sản phẩm / Khách hàng / Số sao / Nhận xét / Ảnh / Ngày / Trạng thái | Product / Customer / Rating / Comment / Photos / Date / Status |
| `reviews.admin.allStars` | Mọi mức sao | All ratings |
| `reviews.admin.empty` | Không có đánh giá phù hợp. | No matching reviews. |
| `reviews.admin.staffReadOnly` | Chỉ Admin được ẩn / hiện đánh giá. | Only Admin can hide or show reviews. |
| `reviews.status.VISIBLE` / `reviews.status.HIDDEN` | Đang hiện / Đã ẩn | Visible / Hidden |
| `reviews.action.hide` / `reviews.action.show` | Ẩn / Hiện lại | Hide / Show |
| `reviews.confirm.hide` / `reviews.confirm.show` | Ẩn đánh giá của sản phẩm {0}? / Hiện lại đánh giá của sản phẩm {0}? | Hide this review of {0}? / Show this review of {0} again? |
| `reviews.flash.hidden` / `reviews.flash.shown` | Đã ẩn đánh giá của {0}. / Đã hiện lại đánh giá của {0}. | Review of {0} hidden. / Review of {0} is visible again. |
| `error.review.rating` | Vui lòng chọn từ 1 đến 5 sao. | Please choose 1 to 5 stars. |
| `error.review.contentTooLong` | Nhận xét tối đa 2000 ký tự. | Comment must be at most 2000 characters. |
| `error.review.tooManyImages` | Chỉ được tải tối đa 5 ảnh. | You can upload at most 5 photos. |
| `error.review.image` | Ảnh đánh giá không hợp lệ. | Invalid review photo. |
| `error.review.exists` | Bạn đã đánh giá món này rồi. | You have already reviewed this item. |
| `error.review.notFound` | Không tìm thấy đánh giá. | Review not found. |

Dùng lại: `error.order.notDelivered`, `error.upload.*`, `common.*` (Hủy, Tìm…), `nav.reviews`. Không dùng dấu `"` và `'` trong chữ (lưu ý mục 4 `CLAUDE.md`).

## 8. Kịch bản kiểm thử cho homenest-coder

Chuẩn bị (Playwright, `http://localhost:8080/furniture`): đăng nhập `User`/`User123`, thêm 2 biến thể khác sản phẩm vào giỏ, thanh toán COD (cần địa chỉ) → đơn A. Đặt thêm đơn B (1 món, để nguyên PENDING). `Admin`/`Admin123` ở `/admin/orders`: đơn A xác nhận → giao (mã vận đơn bất kỳ) → đã giao. Chuẩn bị ảnh: 2 JPG thật, 1 SVG, 6 JPG nhỏ, 1 file `.jpg` giả (text).

| # | Vai trò | URL | Bước | Kết quả mong đợi |
| --- | --- | --- | --- | --- |
| 1 | User | `/account/orders/view?id={B}` | Mở đơn PENDING | Không có link *Viết đánh giá* |
| 2 | User | `/account/orders/view?id={A}` | Mở đơn đã giao | Mỗi món có link *Viết đánh giá* |
| 3 | User | `/account/reviews/new?item={món của B}` | Gõ URL trực tiếp | Về `/account/orders`, flash đỏ *Chỉ thực hiện được với sản phẩm trong đơn hàng đã giao.* |
| 4 | User | `/account/reviews/new?item=abc` và `?item=999999` | Gõ URL | Như #3, không lỗi 500 |
| 5 | User | form món 1 của A | Không chọn sao, bấm Gửi (bỏ `required` bằng JS nếu cần) | Lỗi dưới ô sao *Vui lòng chọn từ 1 đến 5 sao.*, form giữ nội dung đã gõ |
| 6 | User | form món 1 | Chọn 6 ảnh | Lỗi *Chỉ được tải tối đa 5 ảnh.*; thư mục `homenest-uploads/reviews` không có file mới |
| 7 | User | form món 1 | Chọn 1 SVG + 1 JPG | Lỗi ảnh SVG ở ô ảnh; không còn file JPG vừa lưu trong thư mục (Cần người dùng kiểm thư mục nếu Playwright không đọc được ổ đĩa) |
| 8 | User | form món 1 | 4 sao, nhận xét có `<script>alert(1)</script>` + 2 dòng, 2 JPG, Gửi | Về chi tiết đơn A, flash xanh *Cảm ơn bạn đã đánh giá …*; món 1 hiện *Đã đánh giá* ★★★★ |
| 9 | User | `/account/reviews/new?item={món 1}` | Mở lại | Flash *Bạn đã đánh giá món này rồi.* |
| 10 | User | form món 2 | 5 sao, không nhận xét, không ảnh | Lưu được |
| 11 | Khách (chưa đăng nhập) | `/products/{slug món 1}` | Mở trang | Tóm tắt 4/5 · 1 lượt đánh giá; khối đánh giá có thẻ: tên khách, ★4, phân loại, nhận xét hiện **nguyên chữ** `<script>…`, không bật alert, xuống dòng đúng; 2 ảnh nhỏ bấm mở tab mới |
| 12 | Khách | `/products/{slug}?stars=5#reviews` | Bấm lọc 5 sao | *Chưa có đánh giá 5 sao.*; bấm *Tất cả* hiện lại |
| 13 | Khách | `/products/{slug}?stars=9&rpage=99` | Gõ URL | Hiện tất cả, trang cuối, không 500 |
| 14 | Khách | `/account/reviews/new?item=1` | Chưa đăng nhập | Chuyển tới `/login` |
| 15 | User | (curl / Playwright `request.post`) `POST /account/reviews/new` không `_csrf` | Gửi | Bị `CsrfFilter` chặn (403 / trang lỗi CSRF) |
| 16 | Staff | `/admin/reviews` | Mở menu *Đánh giá* (không còn "đang phát triển") | Thấy 2 đánh giá, không có nút Ẩn / Hiện, có dòng *Chỉ Admin được ẩn / hiện đánh giá.* |
| 17 | Staff | `POST /admin/reviews/hide` (gửi kèm `_csrf` hợp lệ, `id`) | Gửi bằng request | 403, đánh giá vẫn hiện |
| 18 | Admin | `/admin/reviews?q=<một phần tên sản phẩm>` rồi `?status=HIDDEN`, `?stars=4` | Tìm / lọc | Kết quả đúng; `q` có `%` hoặc `_` không làm lỗi |
| 19 | Admin | `/admin/reviews` | Bấm Ẩn đánh giá 4 sao → bấm nút xác nhận trong hộp của `admin.js` | Flash xanh; trạng thái *Đã ẩn* |
| 20 | Khách | `/products/{slug món 1}` | Mở lại | Không còn thẻ đánh giá, không có dòng tóm tắt sao (count = 0) |
| 21 | User | `/account/orders/view?id={A}` | Mở | Món 1 hiện *Đã đánh giá* + *Đang bị ẩn* |
| 22 | Admin | `/admin/reviews?status=HIDDEN` | Hiện lại | Trang sản phẩm có lại 4/5 · 1 lượt |
| 23 | Admin | `/admin/orders` | Đơn A: (User) yêu cầu trả món → Admin nhận hàng trả (RETURNED) | Với mặc định câu 9.2: món chưa đánh giá trong đơn RETURNED vẫn có *Viết đánh giá* (nếu đơn A còn món chưa đánh giá; nếu không, dùng đơn C 1 món) |
| 24 | Tất cả | Các trang trên | Bấm EN | Mọi chữ mới dịch đúng, không có `???…???` |
| 25 | Admin | — | Thêm 6 đánh giá trên cùng sản phẩm (6 món / nhiều đơn) hoặc **Cần người dùng thử** chèn tay bằng SSMS | `/products/{slug}` phân trang 5 / trang, `rpage=2` giữ `stars` |
| 26 | — | SSMS | **Cần người dùng thử:** `SELECT rating, images, status FROM reviews` | `images` là mảng JSON `["/uploads/reviews/…"]`, `NULL` khi không ảnh |
| 27 | Khách | `/products/{slug có đánh giá mẫu}` (CSDL tạo lại từ seed mới) | Mở trang | Điểm TB đúng (tính tay từ seed, đánh giá `HIDDEN` không tính); số trên 5 nút lọc sao khớp `SELECT rating, COUNT(*) FROM reviews WHERE status='VISIBLE' GROUP BY rating` |
| 28 | Khách | trang sản phẩm như #27 | Xem tên người đánh giá | Hiện dạng che tên (VD `Khách..u`); tài khoản không có họ tên → *Khách hàng* (EN: *Customer*); không lộ username. `/admin/reviews` vẫn thấy tên đầy đủ |
| 29 | User | `/account/orders` | Mở đơn mẫu DELIVERED | Món đã có đánh giá mẫu hiện *Đã đánh giá*; món chưa có thì có *Viết đánh giá* |
| 30 | — | (kiểm code / log SQL) | Mở trang chi tiết sản phẩm | Chỉ 1 query đếm theo sao cho phần điểm + nút lọc (không gọi `summary` riêng, không tải hết đánh giá) |
| 31 | — | Unit nhỏ (javac / `main` tạm, không commit) | `maskName("Nguyễn Văn An")`, `"Nguyen Van A"`, `"Minh"`, `"Tran Van B"`, `"A"`, `""`, `null` | `Nguyễ..n`, `Nguye..A`, `M..h`, `Tran..B`, `A`, `null`, `null` |

## 9. Câu hỏi cần chốt — ĐÃ CHỐT 12/12/2026 (Huy)

1. **Khách sửa / xóa đánh giá:** **KHÔNG** sửa, không xóa. ("Khách sửa đánh giá" ghi vào 0.1.2.)
2. **Đơn `RETURN_REQUESTED` / `RETURNED` được đánh giá:** **CÓ** (theo `findDeliveredItem` hiện tại, không sửa hàm của Nhật).
3. **STAFF ở `/admin/reviews`:** chỉ xem, tìm, lọc; ẩn / hiện chỉ ADMIN.
4. **Hạn viết đánh giá:** không giới hạn.
5. **Số ảnh:** tối đa 5 ảnh, mỗi ảnh ≤ 5 MB (`MAX_IMAGES = 5`).
6. **Dữ liệu mẫu:** **CÓ, làm luôn trong #3.** Thêm vào `database/SeedData.sql` 2–3 đơn `DELIVERED` của tài khoản `User` và khoảng 6–8 đánh giá (đủ 1–5 sao, 1 đánh giá bị ẩn, 1–2 đánh giá có ảnh nếu dễ). Chưa bắt cả nhóm tạo lại CSDL; ghi trong kết quả **"cần tạo lại CSDL ở lần chung sau F12/F9"**. Coder tự tạo lại CSDL trên máy để test. Chi tiết: mục 3 "Dữ liệu mẫu", bước 18, kịch bản 27–29.
7. **Tên người đánh giá:** **che tên** (đổi 13/12: 5 ký tự đầu + `..` + ký tự cuối, VD `Nguyễ..n`) bằng hàm dùng chung `TextUtil.maskName(String)`, không xử lý trong JSP; tên 1 chữ giữ nguyên; `null` / rỗng hiện *Khách hàng* (khóa `reviews.anonymous`). Chi tiết: mục 5.4, bước 17, kịch bản 28, 31.

**Thêm (Huy):** `ReviewService.summary` không tải hết đánh giá: 1 query đếm theo từng mức sao (`GROUP BY rating`, chỉ `VISIBLE`), Java tính trung bình từ 5 số đếm (`ReviewServiceLocal.toSummary`); trang sản phẩm dùng luôn mảng đếm đó cho nút lọc theo sao (bước 10, kịch bản 30).

## Việc phụ ghi lại cho 0.1.2

- Hiện số sao + số lượt trên thẻ sản phẩm (`product/_card.jspf`) ở `/products`, trang chủ, sản phẩm liên quan (cần hàm đọc theo lô, tránh N+1 truy vấn).
- Sắp xếp `/products` theo điểm đánh giá.
- Shop trả lời đánh giá (cần cột mới `reply`, `replied_at`).
- Trang *Đánh giá của tôi* `/account/reviews` liệt kê mọi đánh giá của khách.
- Khách sửa đánh giá (chốt 9.1: chưa làm đợt này).
- Dashboard: khóa `dash.reviewsAwaitingApproval` đang là chữ mẫu; nếu không có quy trình duyệt thì đổi thành "Đánh giá mới 7 ngày" khi làm Dashboard số liệu thật.
