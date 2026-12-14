# HomeNest – Đặc tả đồ án và chức năng

> File này tổng hợp **đề tài, 12 chức năng, luồng xử lý, CSDL, quy ước code và việc còn lại** của đồ án HomeNest.
> Đọc file này trước khi viết code cho bất kỳ chức năng nào.
> Cách cài đặt và chạy: `README.md`. Nhật ký thay đổi và cách dùng đa ngôn ngữ VI | EN: `docs/NhatKy.md` (nhật ký) và `CLAUDE.md` (cách dùng đa ngôn ngữ).
> Cập nhật: 02/12/2026.

---

## 0. Ghi chú cho Claude Code

- Code chạy trên **Windows + NetBeans + GlassFish 7**. Môi trường của Claude Code có thể không tải được Maven Central, nên `mvn` có thể không chạy được. Khi đó, kiểm tra bằng cách đọc kỹ code, rồi nhờ người dùng **Clean and Build** trong NetBeans.
- **Repo GitHub là Public** (`Pallassad/HomeNest_Furniture`):
  - Không ghi mật khẩu CSDL, API key hay mật khẩu SMTP vào bất kỳ file nào được commit.
  - Mật khẩu thật chỉ nằm trong `furniture-ejb/src/main/setup/glassfish-resources.xml` (đã có trong `.gitignore`) và trong cấu hình GlassFish.
- Mọi file Java phải theo **chuẩn code CUSC** (mục 9). Viết code mới theo đúng mẫu của `UserService` và `AdminUserServlet`.
- Mọi chữ hiển thị phải đi qua **i18n VI | EN** (cách làm ở `Claude.md` mục 3–4). Không viết cứng chữ tiếng Việt trong JSP hay Servlet.
- Không tự đổi phân công giữa các thành viên, không thêm hay bớt chức năng bắt buộc. Những việc này nhóm đang bàn (mục 12).

---

## 1. Đề tài

| Mục | Nội dung |
| --- | --- |
| Tên đồ án | **HomeNest – Website bán nội thất** (Furniture E-commerce Website) |
| Môn học | Đồ án Java EE (EJB) – CUSC Mekong Delta Aptech |
| Nhóm | Nhóm 6 |
| Giảng viên | Lê Thị Minh Loan |
| Ý tưởng | Bán nội thất cho **gia đình, văn phòng và nhà hàng**. Khách tìm đồ theo *không gian* (phòng khách, phòng họp, nhà hàng…), được AI tư vấn, đặt lịch xem showroom và đặt hàng online. Doanh nghiệp xin báo giá sỉ (B2B). Sau bán hàng có bảo hành và lắp đặt. |

### Thành viên và phân công hiện tại

| Nhóm chức năng | Người phụ trách | Chức năng |
| --- | --- | --- |
| 1 – Tài khoản, tư vấn | **Phạm Nhựt Gia Huy** (trưởng nhóm) | F1 Người dùng · F8 Tư vấn AI · F11 Showroom |
| 2 – Hàng hóa, kho | **Nguyễn Văn Đăng** | F2 Sản phẩm · F3 Nhà cung cấp · F4 Nhập kho |
| 3 – Mua hàng, giao hàng | **Nguyễn Sĩ Minh Nhật** | F5 Mã giảm giá · F6 Mua sắm & đơn hàng · F7 Vận chuyển |
| 4 – Doanh nghiệp, sau bán | **Nguyễn Ngọc Tường Vy** | F9 Báo giá B2B · F10 Bài viết, banner, đánh giá · F12 Bảo hành & lắp đặt |

Nhóm **2 và 3 là trục của hệ thống**: `product_variants` và `orders` là hai bảng được nhiều nhóm khác dùng nhất.

### Lộ trình 6 tuần (theo giảng viên)

| Tuần | Yêu cầu |
| --- | --- |
| 1 | Form 1, 2, 6, 9 |
| 2 | Form 1–7, 9 + SQL hoàn chỉnh |
| 3 | Form 1–12 + giao diện chung. **Chốt interface `@Local` giữa các nhóm** |
| 4 | Đủ các form + demo trên 50% |
| 5 | Form bản cuối + demo trên 90% |
| 6 | Kiểm tra demo |

---

## 2. Công nghệ và cấu trúc project

- **Jakarta EE 10**: EJB (Stateless, `@Local`), JPA, Servlet, JSP/JSTL. Server **GlassFish 7**, **JDK 17** (`maven.compiler.release=17`).
- **SQL Server**, CSDL `FurnitureShop`, collation `Vietnamese_100_CI_AS`. JNDI `jdbc/FurnitureShop`, pool `FurnitureShopPool`.
- **Maven multi-module**: `furniture-ejb` (jar) + `furniture-web` (war) + `furniture-ear` (ear). Thư viện thêm: `jbcrypt 0.4`.
- Giao diện: JSP + CSS/JS thuần (`home.css` cho trang khách, `admin.css` cho trang quản trị). Font Be Vietnam Pro và IBM Plex đặt sẵn trong `assets/fonts`.

```
furniture-shop/
├─ database/FurnitureShop.sql          # script tạo toàn bộ CSDL (44 bảng) + 2 tài khoản mẫu
├─ furniture-ejb/src/main/java/com/furniture/
│  ├─ entity/      # 1 entity / bảng (+ khóa kép ComboItemPK, WishlistPK, enum Role, UserStatus)
│  ├─ session/     # XxxFacade + XxxFacadeLocal (CRUD sinh từ NetBeans, kế thừa AbstractFacade)
│  ├─ service/     # EJB nghiệp vụ: XxxService + XxxServiceLocal  ← code chức năng đặt ở đây
│  ├─ dto/         # SessionUser, UserForm, PageResult
│  ├─ exception/   # BusinessException (message là KHÓA i18n)
│  └─ util/        # PasswordUtil (BCrypt)
├─ furniture-web/src/main/
│  ├─ java/com/furniture/web/
│  │  ├─ controller/        # HomeServlet, LoginServlet, LogoutServlet, RegisterServlet
│  │  ├─ controller/admin/  # AdminDashboardServlet, AdminUserServlet
│  │  ├─ filter/            # AuthFilter, CsrfFilter
│  │  ├─ i18n/              # I18n, LocaleFilter, LanguageServlet
│  │  └─ util/WebUtils.java
│  ├─ resources/i18n/messages_vi.properties, messages_en.properties
│  └─ webapp/WEB-INF/views/ (home.jsp, auth/, admin/, common/, error/)
└─ scripts/setup-glassfish.bat|.sh      # tạo pool + JNDI (không chứa mật khẩu thật)
```

Thứ tự filter: `LocaleFilter` → `CsrfFilter` → `AuthFilter`.

---

## 3. Hiện trạng code (kiểm tra ngày 02/12/2026)

| Hạng mục | Trạng thái |
| --- | --- |
| CSDL 44 bảng (`FurnitureShop.sql`) | ✅ Xong |
| Entity + Facade cho 32 bảng | ✅ Xong |
| Entity cho `showrooms`, `appointments`, `warranty_claims` | ❌ **Chưa có** |
| Trường `warrantyMonths` trong `Product.java` (cột `products.warranty_months`) | ❌ **Chưa có** |
| Đăng nhập / đăng ký / đăng xuất (BCrypt, CSRF, chống Session Fixation và Open Redirect) | ✅ Xong |
| Quản lý tài khoản trong admin (tìm, lọc, phân trang, thêm/sửa/xóa, khóa/mở khóa) | ✅ Xong (`UserService`, `AdminUserServlet`) |
| `AuthFilter`: chặn khách vào `/admin`, chặn STAFF vào `/admin/users` | ✅ Xong |
| Dashboard admin | ✅ Có khung (`AdminDashboardServlet`, dùng `UserService.stats()` và `latest()`) |
| Đa ngôn ngữ VI / EN | ✅ Xong |
| Mọi chức năng còn lại (F2–F12, phần còn thiếu của F1) | ⏳ Chưa làm. Menu đang là nút mẫu `js-coming-soon` |
| Tài khoản mẫu | `Admin`/`Admin123` (ADMIN), `User`/`User123` (CUSTOMER). **Chưa có tài khoản STAFF mẫu** |

**Service EJB đang có:** chỉ có `UserService` / `UserServiceLocal`, với các method `authenticate`, `register`, `create`, `findById`, `search`, `update`, `toggleLock`, `delete`, `stats`, `latest`.

**Lưu ý:** thư mục `furniture-ejb/src/main/java/com/furniture/Claude outputs/` chứa file xlsx và drawio. Đây là tài liệu, không phải code. Nên chuyển ra ngoài cây `src` (ví dụ `docs/`).

---

## 4. Vai trò và phân quyền

Chỉ có **3 vai trò** (`users.role`): `CUSTOMER`, `STAFF`, `ADMIN`. **Admin kế thừa mọi quyền của Staff.** Khách chưa đăng nhập (guest) xem được hàng, gửi được yêu cầu báo giá B2B và đặt lịch showroom.

| Chức năng | Khách hàng | Nhân viên (STAFF) | Admin (thêm) |
| --- | --- | --- | --- |
| F1 Người dùng | Đăng ký, hồ sơ, địa chỉ | Hồ sơ của mình | Quản lý mọi tài khoản |
| F2 Sản phẩm | Xem, lọc | Thêm, sửa, ẩn | Toàn quyền |
| F3 Nhà cung cấp | – | Xem, thêm, sửa | Toàn quyền |
| F4 Nhập kho | – | Lập phiếu nhập | Duyệt phiếu |
| F5 Mã giảm giá | Nhập mã khi mua | Xem | Tạo, sửa, tắt |
| F6 Mua sắm & đơn hàng | Giỏ, đặt, thanh toán, hủy, yêu cầu trả | Duyệt, đổi trạng thái đơn | Toàn quyền |
| F7 Vận chuyển | Xem phí giao | Cập nhật giao hàng | Cấu hình vùng và phí |
| F8 Tư vấn AI | Chat với AI | Xem lịch sử | Xem |
| F9 Báo giá B2B | Gửi yêu cầu, đồng ý/từ chối | Lập báo giá, chuyển thành đơn | Duyệt giá giảm sâu |
| F10 Bài viết, banner, đánh giá | Đọc, viết đánh giá | Viết bài | Banner, ẩn đánh giá |
| F11 Showroom | Đặt lịch | Xác nhận, hoàn tất lịch | Quản lý showroom |
| F12 Bảo hành & lắp đặt | Gửi yêu cầu | Phân công, cập nhật kết quả | Toàn quyền |
| F13 Thu cũ đổi mới | Gửi yêu cầu, đồng ý / từ chối giá | Hẹn, nhận đồ, kiểm tra + chốt giá, từ chối, xử lý kho cũ; xem khung giá | Sửa khung giá |

Cách làm trong code: `AuthFilter` chặn chung khu `/admin`. Từng servlet admin tự kiểm `SessionUser.isAdmin()` cho các việc ở cột Admin.

---

## 5. 12 chức năng: luồng xử lý và quy tắc

Mã use case (UC01–UC30) khớp với Form 02A và sơ đồ use case.

### Nhóm 1 – Huy

#### F1 Người dùng · bảng `users`, `addresses`, `password_reset_tokens`
- **Đăng ký (UC02):** username (≥ 3 ký tự, không khoảng trắng, duy nhất), email (duy nhất), mật khẩu → lưu `role=CUSTOMER`, mật khẩu băm BCrypt. ✅
- **Đăng nhập (UC01):** username hoặc email + mật khẩu. Tài khoản `LOCKED` bị từ chối. Cập nhật `last_login_at`. Đổi session ID sau khi đăng nhập. ✅
- **Quên mật khẩu:** nhập email → tạo token ngẫu nhiên, chỉ lưu **SHA-256** của token vào `token_hash`, kèm `expires_at` (ví dụ 30 phút) → gửi link qua email → đặt mật khẩu mới → `used=1`. Cần `MailService`. ⏳
- **Hồ sơ và địa chỉ (UC03):** sửa họ tên, số điện thoại, đổi mật khẩu (phải nhập mật khẩu cũ). Địa chỉ gồm receiver, phone, province, ward, detail. Mỗi khách **tối đa 1 địa chỉ mặc định** (có unique index có điều kiện trong SQL). ⏳
- **Quản lý tài khoản (UC24, Admin):** ✅
- Chạy chung với: mọi nhóm (`SessionUser`, `AuthFilter`). F6 lấy địa chỉ giao hàng, F11 và F12 lấy danh sách STAFF.

#### F8 Tư vấn AI · bảng `ai_sessions`, `ai_messages`
- Khách mở phiên tư vấn: nhóm không gian (HOME/OFFICE/RESTAURANT), diện tích, ngân sách, phong cách, số người.
- Khi chat, server gọi `ProductCatalog.searchForAdvice(spaceGroup, style, maxPrice, limit)` để lấy danh sách **sản phẩm thật đang bán**, gửi kèm câu hỏi cho AI. AI chỉ được gợi ý trong danh sách đó.
- Câu trả lời lưu vào `ai_messages`. Các món được gợi ý lưu ở cột `suggested_products` dạng JSON: `[{productId, variantId, qty, reason}]`.
- Nút "Thêm tất cả vào giỏ" gọi `CartService.addItems`.
- **API key của AI đặt trong cấu hình server** (biến môi trường hoặc JNDI), không commit. Chưa chốt dùng nhà cung cấp AI nào.
- Chạy chung với: F2 (đọc sản phẩm), F6 (giỏ hàng).

#### F11 Showroom · bảng `showrooms`, `appointments`
- Admin quản lý showroom: tên, tỉnh, địa chỉ, giờ mở/đóng, link bản đồ, trạng thái. **UC29**
- Khách (hoặc guest) đặt lịch, **UC11**:
  - `type=SHOWROOM` thì bắt buộc có `showroom_id`.
  - `type=HOME_VISIT` thì bắt buộc có `visit_address`.
  - Lịch mới có status `PENDING` và một mã lịch hẹn mới.
- Staff xác nhận và gán nhân viên, **UC21**: status chuyển `CONFIRMED`. **Một nhân viên không có 2 lịch CONFIRMED cùng giờ** (unique index `ux_appt_staff_time`).
- Kết thúc lịch: `COMPLETED`, hoặc `CANCELLED` kèm `cancel_reason`.
- Khảo sát tại nhà xong, Staff có thể tạo yêu cầu báo giá: `QuoteService.createFromAppointment` (F9).
- **Chưa có entity.**

### Nhóm 2 – Đăng

#### F2 Sản phẩm · bảng `categories`, `spaces`, `brands`, `products`, `product_spaces`, `product_variants`, `product_images`, `combos`, `combo_items`
- **Danh mục:** tối đa 2 cấp (`parent_id`).
- **Sản phẩm:** giữ thông tin chung. **Giá và tồn kho nằm ở từng biến thể** (`product_variants`: sku duy nhất, màu, chất liệu, kích thước, giá, tồn kho).
- **Hình ảnh:** mỗi sản phẩm có 1 ảnh chính (`is_primary`).
- **Xóa:** sản phẩm đã bán thì **ẩn** (`status=HIDDEN`), không xóa.
- **Trang khách (UC04):** tìm theo từ khóa, danh mục, không gian, phong cách, khoảng giá; có phân trang. Chỉ hiện sản phẩm `ACTIVE`.
- **Combo theo không gian:** gồm nhiều biến thể, giảm giá 0–50%. Khi thêm combo vào giỏ thì tách ra thành từng món (`comboLines`).
- **Tồn kho:** chỉ được đổi qua **`ProductCatalog.adjustStock(variantId, delta)`**, ném lỗi nếu tồn kho < 0.
- **Đề xuất của Đăng, chưa chốt:** nâng cấp "Combo theo không gian" thành **xem/sắp xếp phòng 3D bằng Three.js**. Nếu làm thì cần thêm các cột `width_cm`, `depth_cm`, `height_cm`, `model_url` (bảng `product_variants`) và `pos_x`, `pos_z`, `rotation` (bảng `combo_items`). Chỉ làm sau khi CRUD sản phẩm đã chạy.
- Chạy chung với: F4 (cộng tồn kho), F6 (giá, trừ tồn kho), F8 (gợi ý), F9 (báo giá), F10 (bài viết gắn sản phẩm, điểm đánh giá).

#### F3 Nhà cung cấp · bảng `suppliers`
- Thêm, sửa, ẩn nhà cung cấp. Tên là duy nhất. Nhà cung cấp `HIDDEN` không hiện khi lập phiếu nhập mới.
- Chạy chung với: F4.

#### F4 Nhập kho · bảng `stock_receipts`, `stock_receipt_items`
1. Staff lập phiếu: nhà cung cấp + các dòng (biến thể, số lượng, đơn giá nhập) → `DRAFT`.
2. Admin duyệt phiếu (**UC25**), chạy trong **một transaction**: status `CONFIRMED`, ghi `confirmed_at`, rồi gọi `adjustStock(+qty)` cho từng dòng.
3. Phiếu `DRAFT` có thể hủy (`CANCELLED`); tồn kho không đổi.

### Nhóm 3 – Nhật

#### F5 Mã giảm giá · bảng `coupons`, `coupon_usages`
- Loại `PERCENT` (có `max_discount`) hoặc `AMOUNT`. Có thêm `min_order`, thời gian bắt đầu/kết thúc, `usage_limit`, `used_count`, `is_active`. Mã lưu chữ HOA.
- `CouponService.preview(code, userId, subtotal)`: kiểm điều kiện và tính số tiền giảm, **không ghi gì vào CSDL**.
- `apply(...)`: gọi khi đặt hàng, trong transaction của đơn. Tăng `used_count` và ghi `coupon_usages`. **Mỗi khách chỉ dùng 1 mã một lần.**
- `release(...)`: hoàn lại lượt dùng khi đơn bị hủy.

#### F6 Mua sắm & đơn hàng · bảng `cart_items`, `wishlists`, `orders`, `order_items`, `payments`
- **Giỏ hàng:** số lượng 1–99. Giá **đọc lại lúc thanh toán**, không lưu trong giỏ.
- **`OrderService.placeOrder` chạy trong MỘT transaction:**
  1. Kiểm lại giá, trạng thái và tồn kho của từng biến thể.
  2. Tính phí giao: `ShippingService.quote(province, subtotal)`.
  3. Áp mã giảm giá: `CouponService.apply(...)`.
  4. Lưu `orders` (status `PENDING`, mã kiểu `OD20261102-0001`, `total = subtotal - discount + shipping_fee`) và `order_items`. Mỗi dòng **chụp lại** tên, mô tả biến thể, sku và đơn giá lúc mua. `line_total` là cột tính toán.
  5. Trừ tồn kho bằng `adjustStock(-qty)`, rồi xóa giỏ.
  6. Bước nào lỗi thì rollback toàn bộ đơn.
- **Thanh toán:** COD, hoặc **VNPAY sandbox**. Mỗi lần thanh toán ghi một dòng `payments`; `txn_ref` là duy nhất, và mỗi đơn chỉ có tối đa 1 lần thanh toán `SUCCESS` (unique index có điều kiện).
- **Vòng đời đơn hàng:**

| Từ | Sang | Ai | Ghi chú |
| --- | --- | --- | --- |
| PENDING | CONFIRMED | Staff | |
| PENDING | CANCELLED | Khách / Staff | ghi `cancel_reason`, cộng lại tồn kho, `CouponService.release` |
| CONFIRMED | SHIPPING | Staff | F7 |
| SHIPPING | DELIVERED | Staff | ghi `delivered_at` |
| DELIVERED | RETURN_REQUESTED | Khách | chỉ trong **7 ngày** sau `delivered_at` |
| RETURN_REQUESTED | RETURNED | Staff | cộng lại tồn kho |

- `OrderService.createFromQuote(quoteId)`: tạo đơn từ báo giá B2B, dùng giá trong báo giá (F9 gọi).
- `OrderService.findDeliveredItem(orderItemId, userId)`: kiểm tra món đó thuộc khách này và đơn đã giao; trả về ngày giao (F10, F12 gọi).

#### F7 Vận chuyển · bảng `shipping_zones`, `shipping_zone_provinces`
- Mỗi tỉnh thuộc đúng 1 vùng. Phí giao = `fee` của vùng; **miễn phí** khi subtotal ≥ `free_ship_min`.
- Admin cấu hình vùng và phí (**UC27**). Staff cập nhật trạng thái giao hàng (**UC19**).

### Nhóm 4 – Vy

#### F9 Báo giá B2B · bảng `quote_requests`, `quote_items`
- Gửi yêu cầu (guest cũng được, khi đó `user_id` để NULL): tên công ty, người liên hệ, điện thoại, email, nhóm không gian, diện tích, ngân sách, yêu cầu chi tiết. Status `NEW`.
- Staff lập báo giá: các dòng (biến thể, số lượng, đơn giá báo, có thể thấp hơn giá lẻ), `quoted_total`, `valid_until`. Status `QUOTED`.
- Khách đồng ý (`ACCEPTED`) hoặc từ chối (`REJECTED`). Quá `valid_until` thì `EXPIRED`.
- Staff chuyển thành đơn: `OrderService.createFromQuote`. Status `CONVERTED` và ghi `order_id`.
- Từ lịch khảo sát F11: `QuoteService.createFromAppointment(appointmentId)`.

#### F10 Bài viết, banner, đánh giá · bảng `posts`, `post_products`, `banners`, `reviews`
- **Bài viết:** `DRAFT` → `PUBLISHED` (ghi `published_at`) / `HIDDEN`. Có thể gắn không gian và sản phẩm liên quan; có đếm `view_count`.
- **Banner** (Admin): thứ tự hiển thị, thời gian bắt đầu/kết thúc, bật/tắt.
- **Đánh giá:** chỉ được đánh giá món của **đơn đã giao** (`findDeliveredItem`), **1 đánh giá cho mỗi dòng đơn**. Điểm 1–5 sao, ảnh lưu dạng JSON. Admin có thể ẩn (`HIDDEN`).
- `ReviewService.summary(productId)` trả về điểm trung bình và số lượt đánh giá cho trang sản phẩm (F2).

#### F12 Bảo hành & lắp đặt · bảng `warranty_claims`
- Loại yêu cầu: `REPAIR`, `MAINTENANCE`, `ASSEMBLY`. Chỉ áp dụng cho món của đơn đã giao.
- **Hạn bảo hành = `delivered_at` + `products.warranty_months`.** Quá hạn thì `is_paid=1` và tính phí (`fee`).
- **Vòng đời:**
  1. `NEW`.
  2. `ASSIGNED`: bắt buộc có `technician_id` và `scheduled_at`.
  3. `IN_PROGRESS`.
  4. `DONE`: bắt buộc có `completed_at`.
  5. Hoặc `REJECTED`: bắt buộc có `result_note` ghi lý do.
- **Chưa có entity.**

#### F13 Thu cũ đổi mới · bảng `trade_in_types`, `trade_in_requests`, `used_items`
*(Chức năng chính bổ sung của Nhóm 1 – Huy, không thuộc 12 chức năng của Form 02A.)*
- **Ý tưởng:** khách đổi món nội thất cũ lấy **mã giảm giá cá nhân dùng 1 lần** khi mua đồ mới. Không trả tiền mặt.
- **Khung giá (Admin):** bảng `trade_in_types`.
  - Mỗi loại đồ (mã, tên, thứ tự, bật / tắt) có **4 giá theo tình trạng**: A như mới, B tốt, C cũ cần sửa, D hỏng nặng chỉ tái chế.
  - Ràng buộc A ≥ B ≥ C ≥ D ≥ 0.
  - Staff chỉ xem. Loại đã có yêu cầu thì không xóa, chỉ tắt.
- **Hẹn nhận đồ:** Staff chọn ngày giờ + nhân viên; kiểm trùng giờ bằng `StaffSchedule` dùng chung với F11, F12 (thu đồ chiếm ±90 phút, lịch hẹn ±60, bảo hành ±120; khoảng chặn = khoảng lớn hơn). F11, F12 cũng kiểm cả lịch thu đồ.
- **Gửi yêu cầu (UC mới, khách đã đăng nhập):**
  - 1 yêu cầu = 1 món: 1–5 ảnh, mô tả, SĐT, cách giao (mang tới showroom / nhân viên nhận tại địa chỉ trong sổ địa chỉ).
  - Mã `TC20261212-0001`, status `NEW`.
  - Giới hạn: 3 yêu cầu đang mở, 3 yêu cầu / ngày / khách.
- **Phân loại bằng AI** (dùng lại `AiClient` của F8, gọi **ngoài transaction**):
  - AI nhìn ảnh, chọn **loại đồ trong danh sách khung giá + tình trạng A/B/C/D**, kèm nhận xét ngắn.
  - **AI không biết giá và không đặt giá.** Giá dự kiến = giá trong khung của (loại, tình trạng).
  - AI không sẵn sàng (chưa có key, hoặc đang tạm ngừng 60 giây sau lỗi, dùng chung với F8): khách tự chọn loại + tình trạng trên form. AI lỗi / trả sai lúc gửi: yêu cầu vẫn lưu ở dạng *chưa phân loại*, khách tự chọn sau. Không trường hợp nào báo lỗi 500.
- **Vòng đời yêu cầu:**

| Từ | Sang | Ai | Ghi chú |
| --- | --- | --- | --- |
| — | NEW | Khách | Có / chưa có phân loại dự kiến |
| NEW, SCHEDULED | SCHEDULED | Staff | Bắt buộc `scheduled_at`, `staff_id`; nhân viên không bận (`StaffSchedule`) |
| NEW, SCHEDULED | RECEIVED | Staff | Đồ vào kho cũ `CHECKING` |
| NEW, SCHEDULED, RECEIVED, OFFERED | OFFERED | Staff | Kiểm tra thực tế, có thể sửa loại / tình trạng; `final_price` = giá khung lúc chốt |
| OFFERED | COMPLETED | Khách | Cùng 1 transaction: `CouponService.issuePersonal` (giá > 0), kho cũ `STORED` |
| OFFERED | DECLINED | Khách | Kho cũ `RETURNED` (trả đồ) |
| NEW, SCHEDULED | REJECTED | Staff | Bắt buộc lý do |
| NEW, SCHEDULED | CANCELLED | Khách | |

- **Mã thu cũ:**
  - `THUCU-XXXXXXXX`, loại `AMOUNT` = giá chốt, `user_id` = khách, `usage_limit = 1`, hạn 90 ngày, `coupons.source = TRADE_IN`.
  - Cột `coupons.source`: `MANUAL` (Admin tạo), `TRADE_IN` (thu cũ), `EVENT` (vòng quay phát sau này). Mã khác `MANUAL` Admin không sửa được, chỉ tắt.
  - **Mã `TRADE_IN` không dùng chung với mã khác trên 1 đơn:** kiểm ở `CouponService.apply` theo `source` (hiện mỗi đơn 1 mã, `uq_cu_order`).
- **Kho cũ `used_items` (tách hẳn khỏi tồn kho hàng mới):**
  - `CHECKING` (chờ kiểm tra) → `STORED` (đã thu) → `RECYCLED` (tái chế) / `LIQUIDATED` (thanh lý, ghi giá); hoặc `RETURNED`.
  - **Không bao giờ** đi qua `ProductCatalog.adjustStock`, không hiện ở trang sản phẩm.
- Chạy chung với:
  - F1: `AddressService`, `UserService.listStaff`, `MailService`.
  - F5: `CouponService.issuePersonal`.
  - F8: `AiClient`.
  - F11: danh sách showroom.
  - `UploadService`.

### Thống kê (Dashboard, UC30)

Không tính là chức năng riêng. Hiển thị doanh thu, số đơn theo trạng thái và sản phẩm bán chạy theo khoảng thời gian.

---

## 6. Hợp đồng EJB giữa các nhóm

Mỗi nhóm công bố các method dưới đây trong interface `@Local` của mình **trước tuần 3**. Nhóm khác chỉ gọi qua interface, **không truy vấn thẳng bảng của nhóm khác**. Muốn đổi chữ ký method phải báo cả nhóm.

| Nhóm cung cấp | Method | Nhóm gọi | Việc làm |
| --- | --- | --- | --- |
| 1 | `UserService.findById(id)` | 2, 3, 4 | Thông tin người dùng / nhân viên |
| 1 | `AddressService.getDefault(userId)` | 3 | Địa chỉ giao hàng và tỉnh để tính phí |
| 1 | `UserService.listStaff()` | 1 (F11), 4 (F12) | Danh sách nhân viên / kỹ thuật viên |
| 1 | `UserService.findOrCreateCustomer(email, name, phone)` | 4 (F9) | Tạo đơn cho báo giá của guest |
| 1 | `MailService.send(to, subject, html)` | 1, 3, 4 | Gửi email dùng chung |
| 2 | `ProductCatalog.findVariant(id)` | 1, 3, 4 | Giá, tồn kho, trạng thái, tên biến thể |
| 2 | `ProductCatalog.adjustStock(variantId, delta)` | 2 (F4), 3 (F6) | **Cửa duy nhất** để đổi tồn kho |
| 2 | `ProductCatalog.searchForAdvice(spaceGroup, style, maxPrice, limit)` | 1 (F8) | Danh sách sản phẩm gửi cho AI |
| 2 | `ProductCatalog.comboLines(comboId)` | 3 (F6) | Tách combo thành từng món |
| 3 | `CartService.addItems(userId, lines)` | 1 (F8) | Thêm gợi ý AI vào giỏ |
| 3 | `CouponService.preview / apply / release` | 3 (F6) | Tính giảm giá, ghi và hoàn lượt dùng |
| 3 | `ShippingService.quote(province, amount)` | 3 (F6) | Phí giao |
| 3 | `OrderService.createFromQuote(quoteId)` | 4 (F9) | Tạo đơn từ báo giá |
| 3 | `OrderService.findDeliveredItem(orderItemId, userId)` | 4 (F10, F12) | Kiểm món đã giao, trả về ngày giao |
| 4 | `QuoteService.createFromAppointment(appointmentId)` | 1 (F11) | Lập yêu cầu báo giá sau khảo sát |
| 4 | `ReviewService.summary(productId)` | 2 (F2) | Điểm đánh giá trên trang sản phẩm |
| 3 | `CouponService.issuePersonal(userId, prefix, amount, validDays, description)` | 1 (F13), 2 (vòng quay, sau này) | Phát mã giảm tiền cá nhân, dùng 1 lần; tiền tố `THUCU` → `source = TRADE_IN`, `LUCKY` → `EVENT` (Huy viết, file của Nhật) |
| 1 | `StaffSchedule.isBusy(em, staffId, when, job, excludeId)` (lớp tiện ích) | 1 (F11, F13), 4 (F12) | Kiểm nhân viên bận: lịch hẹn, bảo hành, thu đồ cũ |
| 1 | `AiClient.complete / extractJson / toDataUrl / isEnabled / isDown / markDown / mockFault` (lớp tiện ích, không phải EJB; key ở biến môi trường `HOMENEST_AI_KEY`) | 1 (F8, F13) | Gọi AI chuẩn OpenAI Chat Completions; dùng chung cờ tạm ngừng 60 giây và chế độ thử |

Quy ước chung:
- Method ghi dữ liệu dùng transaction của container (`REQUIRED`).
- Lỗi nghiệp vụ ném `BusinessException("error.xxx")`.
- Ảnh tải lên (F2, F10, F12) dùng chung một `UploadService` và lưu **ngoài file WAR**, để redeploy không mất ảnh.

---

## 7. CSDL – 44 bảng theo nhóm

Chi tiết từng cột và ràng buộc: `database/FurnitureShop.sql` (hoặc Form 06 trong hồ sơ).

| Nhóm | Bảng |
| --- | --- |
| 1 | `users`, `addresses`, `password_reset_tokens`, `ai_sessions`, `ai_messages`, `showrooms`, `appointments`, `trade_in_types`, `trade_in_requests`, `used_items` (F13) |
| 2 | `categories`, `spaces`, `brands`, `suppliers`, `products`, `product_spaces`, `product_variants`, `product_images`, `combos`, `combo_items`, `stock_receipts`, `stock_receipt_items` |
| 3 | `cart_items`, `wishlists`, `coupons`, `coupon_usages`, `orders`, `order_items`, `payments`, `shipping_zones`, `shipping_zone_provinces` |
| 4 | `quote_requests`, `quote_items`, `posts`, `post_products`, `banners`, `reviews`, `warranty_claims` |

F13 (12/12/2026) thêm 3 bảng Nhóm 1 ở trên; bảng `coupons` (Nhóm 3) có thêm cột `source` (`MANUAL` / `TRADE_IN` / `EVENT`). Các thay đổi CSDL của F12, F9, F13 nằm trong PR CSDL `huy/db-f12-f9-f13`.

Quy ước chung của bảng:
- Khóa chính `id BIGINT IDENTITY`.
- Có `created_at` và `updated_at` (`DATETIME2`, mặc định `SYSDATETIME()`; `updated_at` được JPA `@PreUpdate` cập nhật).
- Bảng hay bị sửa cùng lúc có cột `version` (JPA `@Version`, optimistic locking).
- Trạng thái lưu bằng `VARCHAR` + `CHECK IN (...)`. Tiền lưu `DECIMAL(18,0)` (đơn vị VND).

---

## 8. Mẫu làm một chức năng mới

1. **Entity:** đã có trong `entity/`. Nếu bảng chưa có entity thì tạo mới theo mẫu `User.java`.
2. **Service:** `service/XxxService.java` (`@Stateless`) + `XxxServiceLocal.java` (`@Local`).
   - Gọi `XxxFacadeLocal` để truy cập dữ liệu.
   - Kiểm tra dữ liệu ở đây. Lỗi theo từng ô nhập: `errors.put("price", "error.price.negative")`.
3. **Servlet:** `web/controller/...` (trang admin đặt trong `controller/admin/`, đường dẫn `/admin/xxx`).
   - Dùng `@EJB XxxServiceLocal`.
   - Sau khi POST thì redirect về (mẫu PRG) và báo bằng flash: `WebUtils.flash(...)`.
4. **JSP:** `WEB-INF/views/...`. Form POST phải có token CSRF (xem form trong `admin/users/form.jsp`).
5. **i18n:** thêm khóa mới vào **cả 2 file** `messages_vi` và `messages_en`, mỗi module dùng tiền tố riêng (`products.*`, `orders.*`…).
6. **Menu:** trong `_sidebar.jspf`, thay nút mẫu `js-coming-soon` bằng link thật.

---

## 9. Chuẩn code CUSC (bắt buộc)

- **Đầu mỗi file** có khối ghi chú đúng mẫu dưới đây (xem `AuthFilter.java`):
  ```java
  //---------------------------- MAIN ----------------------------//
  //  Filename		:	XxxService.java
  //  Purpose			:	...
  //  Create date		:	dd/MM/yyyy
  //  Author			:	Nhom 6
  //  Version			:	1.0
  //  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
  ```
- Thụt lề bằng **tab**. Mỗi dòng **tối đa 80 ký tự**.
- Dấu `}` đứng một mình trên dòng riêng. Mọi `if`, `for`, `while` đều có `{ }`, kể cả khi chỉ có 1 lệnh.
- Mỗi class và method có **Javadoc** kèm `@author`, `@param`, `@return`.
- Đặt tên: class `PascalCase`, biến và method `camelCase`, hằng `UPPER_SNAKE_CASE`, bảng và cột CSDL `snake_case`.

---

## 10. Bảo mật và cấu hình

- Mật khẩu người dùng: BCrypt (`PasswordUtil`). Token quên mật khẩu: chỉ lưu SHA-256 của token.
- `CsrfFilter` chặn mọi POST không có token hợp lệ.
- Tham số redirect `next` và `back` chỉ nhận đường dẫn nội bộ (`WebUtils.isSafeRedirect`).
- Mật khẩu CSDL thật chỉ nằm trong GlassFish và trong `glassfish-resources.xml` (đã có trong `.gitignore`). File `.example.xml` và `setup-glassfish.bat` **không được** chứa mật khẩu thật.
- API key của AI, mật khẩu SMTP (Gmail App Password) và mã VNPAY: đặt trong cấu hình server, không commit.

---

## 11. Việc cần làm (ưu tiên từ trên xuống)

1. Thêm entity `Showroom`, `Appointment`, `WarrantyClaim` và Facade tương ứng. Thêm trường `warrantyMonths` vào `Product.java`.
2. Thêm 1 tài khoản **STAFF** mẫu vào `FurnitureShop.sql` (mật khẩu băm BCrypt `$2a$10$…`), để demo phân quyền.
3. Chuyển thư mục `Claude outputs/` ra khỏi `furniture-ejb/src/main/java`.
4. Từng nhóm tạo interface `@Local` theo mục 6 (có thể để thân method trống) để các nhóm khác code song song.
5. **F1:** quên mật khẩu, hồ sơ và địa chỉ, `MailService`.
6. Các chức năng F2–F12 theo mục 5.
7. Dashboard: thay số liệu mẫu bằng doanh thu và số đơn thật khi F6 xong.

**Lỗi môi trường đang tồn tại:** GlassFish báo `Login failed for user 'sa'`.
- Đăng nhập bằng SSMS vào server `PALLAS` thì được, nhưng NetBeans kết nối qua `localhost:1433` thì lỗi.
- Nghi do một trong các nguyên nhân:
  - cổng 1433 thuộc một instance SQL Server khác;
  - TCP/IP chưa được bật;
  - chưa bật chế độ đăng nhập Mixed Mode.
- Cách kiểm tra: `SELECT @@SERVICENAME, SERVERPROPERTY('IsIntegratedSecurityOnly'); EXEC xp_readerrorlog 0,1,N'Login failed';`

---

## 12. Quyết định còn mở (cần nhóm chốt)

- [ ] **Phân công:** Đăng đề xuất đổi cụm (lấy Mã giảm giá, hoặc lấy Sản phẩm + Đơn hàng + Thanh toán). Đề xuất của trưởng nhóm: **giữ nguyên**, vì F5, F6 và F7 chạy chung một transaction đặt hàng. Mini game/event săn mã của Đăng chỉ gọi `CouponService` để phát mã. Chưa chốt.
- [ ] **F2 có làm 3D không**, và làm tới mức nào (xem combo 3D / kéo thả sắp xếp phòng).
- [ ] **Khách chưa đăng nhập có được đặt hàng không?** Trang đăng nhập ghi "đặt hàng được không cần tài khoản", nhưng `orders.user_id` và `cart_items.user_id` đều NOT NULL. Đề xuất: bắt đăng nhập khi thanh toán và sửa lại câu chữ trên trang.
- [ ] **Hạn bảo hành bị đổi ngược:** nếu Admin sửa `warranty_months` sau khi đã bán, hạn bảo hành của đơn cũ cũng đổi theo. Đề xuất: thêm cột `warranty_months` vào `order_items` để chụp lại lúc mua.
- [ ] **AI cho F8:** dùng nhà cung cấp nào, ai giữ API key, giới hạn chi phí khi demo.
- [ ] **VNPAY sandbox:** đăng ký tài khoản merchant thử nghiệm sớm.
- [ ] **Email:** dùng chung 1 `MailService` và 1 tài khoản SMTP.

---

## 13. Tài liệu liên quan

- Hồ sơ biểu mẫu `Docx_HomeNest_Nhom6.docx`: đã có Form 02A (CRS, 30 use case) và Form 06 (ER + mô tả 35 bảng).
- Sơ đồ use case: `UseCase_HomeNest_VI.drawio.xml`, `UseCase_HomeNest_EN.drawio.xml` (mở bằng app.diagrams.net).
- Bảng phân công: `PhanCong_HomeNest_Nhom6.xlsx`.
- Bản thống kê chức năng (Claude Docs): https://claude.ai/artifact/3waeraF9dG4s8gyXSLkthe
