# Hướng dẫn phần Mua hàng, Vận chuyển, Cho thuê (Nhóm 3 – Nguyễn Sĩ Minh Nhật)

> Cập nhật 08/12/2026. Gồm: **F5** Mã giảm giá, **F6** Mua sắm & đơn hàng & thanh toán, **F7** Vận chuyển, **Cho thuê nội thất** (ngoài đặc tả).
> Nhánh Git: `nhat/f5-f7-cho-thue`. Nhật ký chi tiết từng lần sửa: `CLAUDE.md` mục 2.
> Đọc theo thứ tự: mục 1 (chạy được) → mục 2 (đã có gì) → mục 3 (còn thiếu gì) → mục 4 (code ở đâu, gọi hàm nào).

---

## 1. Cài đặt và chạy

Phần cài chung (SQL Server, GlassFish, JDBC driver, connection pool) làm theo `README.md` mục 2. Dưới đây chỉ ghi phần **thêm cho F5–F7 và cho thuê**.

### 1.1 CSDL

| Trường hợp | Chạy file (SSMS, theo thứ tự) |
| --- | --- |
| Tạo CSDL mới | `database/FurnitureShop.sql` → `database/SeedData_F2_F4.sql` → `database/SanPhamMau_2.sql` → `database/Patch_0812_MuaHang_ThueNoiThat.sql` |
| CSDL đã có từ trước 08/12 | Chỉ chạy `database/Patch_0812_MuaHang_ThueNoiThat.sql` (chạy lại nhiều lần không sao) |

Patch 0812 làm:
- Thêm `coupons.user_id` (mã chỉ 1 khách dùng được, `NULL` = dùng chung).
- Thêm `orders.return_reason`, `shipped_at`, `tracking_code`.
- Tạo 4 vùng giao hàng mẫu phủ đủ 34 tỉnh.
- Tạo 3 bảng cho thuê `rental_variants`, `rentals`, `rental_items`, kèm giá thuê mẫu cho 5 biến thể (sofa Oslo, sofa Milano).

Cuối file có câu `SELECT` kiểm tra: phải ra **41 bảng** và 4 vùng có tổng 34 tỉnh.

### 1.2 Build và chạy bằng NetBeans

1. Mở project cha `Furniture Shop (parent)`.
2. **GlassFish đang tắt:** chuột phải project cha → **Clean and Build**.
   **GlassFish đang chạy:** chỉ dùng **Build** (Run → Build Project). Clean lúc này hay báo lỗi vì file `.jar` trong `furniture-ear/target/gfdeploy` đang bị GlassFish giữ.
3. Chuột phải **Furniture Shop - EAR** → **Run**. Mở http://localhost:8080/furniture
4. Sau mỗi lần Run, session cũ mất, phải đăng nhập lại.

Tài khoản mẫu: `Admin` / `Admin123`, `Staff` / `Staff123`, `User` / `User123`.

### 1.3 Dữ liệu để thử

- **Địa chỉ:** đăng nhập `User` → *Sổ địa chỉ* → thêm 1 địa chỉ (chọn tỉnh, phường) và tick *mặc định*. Không có địa chỉ thì nút *Đặt hàng* và *Gửi yêu cầu thuê* bị khóa.
- **Mã giảm giá:** đăng nhập `Admin` → *Mã giảm giá* → *Thêm mã*. Ví dụ `TEST10`: giảm 10%, giảm tối đa 200.000, đơn tối thiểu 1.000.000. Muốn mã chỉ 1 người dùng được thì điền ô *Chỉ dành cho khách* (tên đăng nhập hoặc email).
- **Kho hàng:** sản phẩm phải có tồn kho > 0 mới thêm vào giỏ được. Kho được cộng qua *Phiếu nhập* (F4 của Đăng) khi phiếu được duyệt.
- **Đồ cho thuê:** *Cho thuê → Sản phẩm cho thuê* (ADMIN): đặt giá thuê / tháng, cọc, số tháng tối thiểu, tổng số món cho từng SKU.

### 1.4 Bật VNPAY (không bắt buộc, chưa bật thì chỉ dùng COD)

1. Đăng ký tài khoản test tại https://sandbox.vnpayment.vn/devreg/
   - Ô *Địa chỉ website* không nhận `localhost`: điền tạm một địa chỉ công khai, ví dụ `https://homenest-<tên>.example.com`.
   - Ô *IPN URL* điền tạm `https://homenest-<tên>.example.com/furniture/payment/vnpay-ipn`.
   - Email đã đăng ký rồi thì VNPAY báo trùng: tìm lại thư cũ (cả mục Spam) hoặc dùng email khác.
2. VNPAY gửi qua email **TmnCode** và **HashSecret**. **Không ghi 2 giá trị này vào file nào trong repo** (repo public).
3. Mở http://localhost:4848 (hoặc NetBeans → Services → Servers → chuột phải GlassFish → *View Domain Admin Console*) → **Configurations → server-config → JVM Settings → JVM Options** → *Add JVM Option* 2 lần:
   ```
   -Dhomenest.vnpay.tmnCode=MA_CUA_BAN
   -Dhomenest.vnpay.hashSecret=CHUOI_BI_MAT_CUA_BAN
   ```
   → **Save** → khởi động lại GlassFish.
   Không bắt buộc: `-Dhomenest.vnpay.payUrl=...` (mặc định là link sandbox).
4. Kiểm tra: trang `/admin/payments` không còn dòng *VNPAY chưa cấu hình*; trang thanh toán chọn được ô VNPAY.
5. Thẻ test (thẻ nội địa → ngân hàng NCB): số thẻ `9704198526191432198`, tên `NGUYEN VAN A`, ngày phát hành `07/15`, OTP `123456`.

JVM option chỉ lưu trên máy đã thêm. Mỗi người muốn dùng VNPAY phải tự thêm trên máy mình (có thể dùng chung 1 cặp mã test).

---

## 2. Đã có gì (đều đã chạy thật trên GlassFish 7.1.1 + SQL Server, 08/12)

### Phía khách

| URL | Chức năng |
| --- | --- |
| `/products/{slug}` | Nút *Thêm vào giỏ* (chọn phiên bản + số lượng); khối *Thuê theo tháng* nếu món đó có cho thuê |
| `/cart` | Giỏ hàng: sửa số lượng (1–99), xóa; báo hết hàng / không đủ hàng. Đầu trang hiện *Giỏ (n)* |
| `/checkout` | Chọn địa chỉ (phí giao tự tính lại), nhập mã giảm giá, chọn COD / VNPAY, ghi chú, đặt hàng |
| `/checkout/vnpay-return` | VNPAY đưa khách về sau khi trả tiền; kiểm chữ ký rồi ghi kết quả |
| `/payment/vnpay-ipn` | VNPAY gọi về server (chỉ tới được khi web có địa chỉ công khai) |
| `/account/orders` | Đơn của tôi: tiến độ, hủy khi *Chờ xác nhận*, yêu cầu trả trong 7 ngày sau khi giao, *Thanh toán lại* VNPAY |
| `/rentals` | Nội thất cho thuê theo tháng (không cần đăng nhập) |
| `/account/rentals/new?rv=` | Form thuê: số lượng, ngày bắt đầu, số tháng, địa chỉ; tính thử tiền thuê + cọc + phí giao; gửi thì lập hợp đồng *Chờ xác nhận* |
| `/account/rentals` | Thuê của tôi: tiến độ, hủy khi *Chờ xác nhận*, *Báo trả đồ* khi đang thuê |

`/cart`, `/checkout`, `/account/*` bắt đăng nhập (`AuthFilter`).

### Phía quản trị

| URL | Ai | Chức năng |
| --- | --- | --- |
| `/admin/coupons` | STAFF xem, ADMIN sửa | Tab Đang dùng được / Sắp diễn ra / Hết hạn / Đã tắt; thêm, sửa, bật tắt, xóa (mã đã dùng thì chỉ tắt) |
| `/admin/orders` | ADMIN, STAFF | Tab trạng thái, tìm; xác nhận → giao (mã vận đơn) → đã giao → nhận hàng trả; hủy có lý do |
| `/admin/payments` | ADMIN, STAFF | Các lần thanh toán COD / VNPAY, tab trạng thái, tìm theo mã đơn / mã giao dịch |
| `/admin/shipping` | STAFF xem, ADMIN sửa | Vùng giao hàng, phí, mức miễn phí; tick 34 tỉnh cho từng vùng |
| `/admin/rentals` | ADMIN, STAFF | Hợp đồng thuê: lập cho khách, xác nhận (giữ đồ) → giao → khách trả → nhận về (phí hư hỏng, hoàn cọc); hủy; tab *Quá hạn* |
| `/admin/rentals/items` | ADMIN | Giá thuê, cọc, thuê tối thiểu, số món cho từng SKU |

### Quy tắc nghiệp vụ đã cài

- **Đặt hàng** (`OrderService.placeOrder`) chạy trong 1 transaction đúng đặc tả: kiểm giá / trạng thái / tồn kho → tính phí giao → áp mã (`CouponService.apply`) → lưu đơn `PENDING` mã `OD20261208-0001` → trừ kho qua `ProductCatalog.adjustStock(-qty)` → xóa giỏ. Lỗi ở đâu thì hủy cả đơn.
- **Mã giảm giá:** mỗi khách dùng 1 mã 1 lần; mã có chủ thì chỉ chủ dùng được; hủy đơn thì hoàn lượt (`release`).
- **Thanh toán:** COD ghi 1 dòng `payments` SUCCESS khi admin bấm *Đã giao xong*. VNPAY: mỗi lần bấm trả tạo 1 dòng PENDING (`txn_ref` = mã đơn + số lần, ví dụ `OD20261208-0003-1`), trả xong thành SUCCESS. Mỗi đơn tối đa 1 SUCCESS.
- **Hủy đơn / trả hàng:** cộng lại kho, hoàn mã; thanh toán SUCCESS chuyển REFUNDED (chỉ ghi trạng thái, xem mục 3.2).
- **Phí giao:** theo vùng của tỉnh nhận; miễn phí khi tiền hàng ≥ mức miễn phí của vùng.
- **Cho thuê:** kho cho thuê tách riêng kho bán (`rental_variants.available_qty`); chỉ trừ khi nhân viên *xác nhận*, cộng lại khi hủy hợp đồng đã giữ đồ hoặc khi nhận đồ về. Hoàn cọc = cọc − phí hư hỏng.

---

## 3. Còn thiếu / cần làm tiếp

### 3.1 Chưa làm

| # | Việc | Ghi chú cách làm |
| --- | --- | --- |
| 1 | **Danh sách yêu thích (wishlist, F6)** | Đặc tả F6 có bảng `wishlists`, entity `Wishlist` + `WishlistFacade` đã sinh sẵn nhưng **chưa có chức năng**. Cần: nút tim ở trang sản phẩm / thẻ sản phẩm, trang `/account/wishlist`, nút *Thêm vào giỏ* từ danh sách. Làm giống `CartService` (thêm `WishlistService` @Stateless, servlet dưới `/account/wishlist` để `AuthFilter` tự chặn). |
| 2 | **Phát mã riêng cho người trúng vòng quay (F5 + sự kiện của Đăng)** | Hiện vòng quay phát mã dùng chung (`LUCKY5`...), ai biết mã cũng dùng được. Đề xuất thêm `Coupon CouponService.issuePersonal(Long templateCouponId, Long userId)`: chép điều kiện của mã mẫu, sinh mã mới không trùng (ví dụ `LUCKY5-7KQ2`), `usage_limit = 1`, gán `user_id`. Sau đó Đăng gọi hàm này trong `EventService.spin` khi trúng thưởng và hiện mã mới cho khách. Không sửa thẳng bảng `coupons` từ code của Đăng. |
| 3 | **Tạo đơn từ báo giá (`OrderService.createFromQuote`)** | Phải đợi **F9 báo giá B2B** (Vy / Huy) có bảng `quote_requests`, `quote_items` và entity. Hiện hàm này ném lỗi *chưa làm*. Khi làm: dùng giá trong báo giá (không đọc lại giá bán), vẫn trừ kho qua `adjustStock`, đơn ở trạng thái `PENDING`, phương thức thanh toán COD; ghi `order_id` vào báo giá và chuyển báo giá sang `CONVERTED` trong cùng transaction. |
| 4 | **Combo theo không gian: nút *Thêm vào giỏ* (F2 của Đăng)** | Giỏ hàng đã chạy. Đăng gọi `CartService.addItems(userId, lines)` (tách combo thành từng biến thể) hoặc gửi form `POST /cart/add` với `variantId`, `qty`, `back`. |

### 3.2 Đã làm nhưng còn giới hạn

- **VNPAY IPN** (VNPAY tự gọi về server) chỉ tới được khi web có địa chỉ công khai. Chạy trên máy thì đơn được cập nhật nhờ trang quay về `/checkout/vnpay-return`, demo không ảnh hưởng.
- **Hoàn tiền VNPAY** chỉ ghi `REFUNDED` trong CSDL, không gọi API hoàn tiền của VNPAY. Ghi rõ trong báo cáo.
- **Chưa chạy thử:** hủy một đơn VNPAY đã trả (phải ra *Đã hoàn tiền*). Code đã có (`OrderService.doCancel`).
- **Khách chưa đăng nhập không đặt hàng được** (đặc tả mục 12 còn để mở). Hiện bắt đăng nhập ở `/cart` và `/checkout`. Nhóm cần chốt và sửa câu chữ trang đăng nhập nếu cần.
- **Cho thuê không trả tiền online:** khách trả tiền thuê, cọc, phí giao khi nhận đồ; nhân viên bấm *Đã giao đồ, đã thu tiền*.
- **Cho thuê nằm ngoài 12 chức năng của đặc tả:** cả nhóm cần đồng ý giữ lại và ghi vào báo cáo.
- **Dữ liệu mẫu:** sofa Milano có 2 phiên bản cùng tên *Kem · Da PU* (khác SKU), nên trang `/rentals` hiện 2 dòng giống nhau. Sửa tên 1 phiên bản ở trang quản trị Sản phẩm.

### 3.3 Việc với nhóm

1. Tạo **Pull Request** từ `nhat/f5-f7-cho-thue` vào `main`, nhờ 1 người xem rồi gộp.
2. Sau khi gộp, báo cả nhóm chạy `database/Patch_0812_MuaHang_ThueNoiThat.sql`.
3. Báo Đăng: giỏ hàng đã chạy (mục 3.1 số 4); hàm phát mã riêng khi làm xong (mục 3.1 số 2).
4. Trước khi nộp: `EventServiceLocal.UNLIMITED_SPINS = false` (phần của Đăng).

---

## 4. Code ở đâu

### 4.1 Hàm cho nhóm khác gọi (hợp đồng EJB, `@Local`)

| Hàm | Ai gọi | Làm gì |
| --- | --- | --- |
| `CartServiceLocal.addItems(userId, List<CartLine>)` | F8 (AI), F2 (combo) | Thêm nhiều món vào giỏ, cộng dồn nếu đã có |
| `CartServiceLocal.add / update / list / count` | Web | Giỏ hàng của 1 khách |
| `CouponServiceLocal.preview(code, userId, subtotal)` | F6 | Kiểm mã và tính tiền giảm, **không ghi CSDL** |
| `CouponServiceLocal.apply(code, userId, orderId, subtotal)` | F6 | Gọi trong transaction đặt hàng; khóa dòng mã, tăng lượt dùng |
| `CouponServiceLocal.release(orderId)` | F6 | Hoàn lượt khi hủy đơn |
| `ShippingServiceLocal.quote(province, amount)` | F6, cho thuê | Phí giao theo tỉnh, có cờ miễn phí |
| `OrderServiceLocal.findDeliveredItem(orderItemId, userId)` | F10 (đánh giá), F12 (bảo hành) | Món thuộc khách này và đơn đã giao; trả ngày giao |
| `OrderServiceLocal.createFromQuote(quoteId)` | F9 | **Chưa làm** (mục 3.1 số 3) |

### 4.2 File chính

- **EJB** (`furniture-ejb/src/main/java/com/furniture/`):
  - `service/CouponService`, `ShippingService`, `CartService`, `OrderService`, `RentalService` (+ `...Local`)
  - `dto/CouponForm`, `ZoneForm`, `CheckoutForm`, `CheckoutSummary`, `RentalForm`, `RentalVariantForm`, `RentalRequest`
  - `entity/Rental`, `RentalItem`, `RentalVariant` (bảng mới); `util/ShopUtil` (tìm khách, sinh mã `OD` / `RT`, đếm theo trạng thái)
- **Web** (`furniture-web/src/main/java/com/furniture/web/`):
  - `controller/CartServlet`, `CheckoutServlet`, `VnpayIpnServlet`, `AccountOrderServlet`, `RentalCatalogServlet`, `AccountRentalServlet`
  - `controller/admin/AdminCouponServlet`, `AdminOrderServlet`, `AdminPaymentServlet`, `AdminShippingServlet`, `AdminRentalServlet`
  - `filter/CartCountFilter` (số món trên nút *Giỏ*), `util/Vnpay` (ký và kiểm chữ ký HMAC-SHA512)
- **JSP** (`WEB-INF/views/`): `shop/cart|checkout|rentals`, `account/orders|order-view|rentals|rental-new|rental-view`, `admin/coupons|orders|payments|shipping|rentals/*`
- **CSS / JS:** `assets/css/shop.css`, `assets/js/checkout.js`, `assets/js/rental.js`
- **Chữ:** khóa `cart.*`, `checkout.*`, `coupon.*`, `order.*`, `payment.*`, `shipping.*`, `rental.*`, `error.cart|checkout|coupon|order|rental|shipping|vnpay.*` trong `messages_vi|en.properties`

### 4.3 Bẫy đã gặp (đọc trước khi sửa)

- **`BusinessException` có `rollback = true`.** Một EJB gọi EJB khác mà bên kia ném lỗi thì transaction bị đánh dấu hủy, kể cả khi bên gọi đã `catch`. Hàm chỉ đọc mà cần bắt lỗi để hiện lên trang (ví dụ `OrderService.summarize`, `RentalService.preview`) phải đặt `@TransactionAttribute(TransactionAttributeType.SUPPORTS)`. Nếu không, trang báo lỗi 500.
- **Xóa hàng loạt bằng JPQL không cập nhật cache của EclipseLink.** Sau `DELETE` / `UPDATE` hàng loạt phải gọi `em.getEntityManagerFactory().getCache().evict(TenEntity.class)` (xem `ShippingService.moveProvinces`).
- **Nút tính lại (GET) nằm trong form POST** thì token `_csrf` bị đưa lên URL. `checkout.js` và `rental.js` tắt ô `_csrf` trước khi gửi GET.
- **So sánh `BigDecimal` trong EL** bằng `== 0` sai khi số có phần thập phân (`0.00`). Dùng `${x.signum() == 0}`.
- **Hộp hỏi lại `data-confirm`**: trang khách dùng `confirm()` của trình duyệt, trang quản trị dùng hộp riêng trong `admin.js`. Khi test tự động phải bấm nút trong hộp đó.
- **File `.properties`**: không dùng dấu `'` hay `"` trong câu (MessageFormat nuốt dấu `'`); 2 file vi / en phải có đủ khóa giống nhau.
- **Chuẩn CUSC**: thụt lề Tab, dòng ≤ 80 ký tự (Tab tính 4), header MAIN, sửa file người khác thì thêm khối EDIT + `ChangedSign`, Javadoc cho mọi hàm.

### 4.4 Kịch bản kiểm tra nhanh sau khi sửa code

1. `User`: thêm 2 phiên bản vào giỏ → sửa số lượng → xóa 1 dòng → *Giỏ (n)* đúng.
2. Thanh toán: nhập mã sai (báo lỗi dưới ô, không 500) → nhập mã đúng (thấy dòng giảm giá) → đặt COD → giỏ về 0, kho giảm.
3. Đặt đơn thứ 2 rồi tự hủy → kho cộng lại.
4. `Admin`: đơn 1 xác nhận → giao → đã giao → `/admin/payments` có dòng COD *Đã thanh toán*.
5. `User`: yêu cầu trả → `Admin`: nhận hàng trả → kho về như cũ, thanh toán *Đã hoàn tiền*.
6. Cho thuê: `/rentals` → Thuê → thử 2 tháng (báo tối thiểu) → gửi → `Admin` xác nhận (kho cho thuê giảm) → giao → `User` báo trả → `Admin` nhận về với phí hư hỏng → hoàn cọc đúng, kho về đủ.
7. Nếu có VNPAY: đặt đơn VNPAY → trả bằng thẻ test → đơn *Đã thanh toán*, `/admin/payments` có mã giao dịch.
