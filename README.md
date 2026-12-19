# HomeNest – Website bán nội thất · Java EE (EJB)

Đồ án nhóm 6 – CUSC Mekong Delta Aptech.

Phần đã làm và phần còn lại của từng người: xem **`CLAUDE.md` mục 1 (Tiến độ)** và **mục 5 (Việc còn lại)**.
Chức năng nào chưa làm thì nút bấm hiện thông báo "đang phát triển".

| Công nghệ | Phiên bản |
| --- | --- |
| Jakarta EE (EJB 4, JPA 3.1, Servlet 6, JSP + JSTL 3) | 10 |
| JDK | 17 |
| App server | GlassFish 7 |
| CSDL | SQL Server 2019/2022 |
| Build | Maven 3.9+ |

## 1. Cấu trúc project

```
furniture-shop/
├── pom.xml                         POM cha: phiên bản dùng chung, khai báo 3 module
├── furniture-ejb/                  EJB: Entity, Service, DTO
│   └── src/main/
│       ├── java/com/furniture/
│       │   ├── entity/             User, Role, UserStatus
│       │   ├── service/            UserService  (@Stateless – toàn bộ nghiệp vụ)
│       │   ├── dto/                SessionUser, UserForm, PageResult
│       │   ├── exception/          BusinessException
│       │   └── util/               PasswordUtil (BCrypt)
│       └── resources/META-INF/persistence.xml
├── furniture-web/                  WAR: Servlet, Filter, JSP
│   └── src/main/
│       ├── java/com/furniture/web/
│       │   ├── controller/         Home, Login, Logout, Register
│       │   ├── controller/admin/   AdminDashboardServlet, AdminUserServlet
│       │   ├── filter/             CsrfFilter, AuthFilter
│       │   └── util/               WebUtils
│       └── webapp/
│           ├── assets/             css, js
│           └── WEB-INF/views/      JSP (không truy cập trực tiếp từ trình duyệt được)
├── furniture-ear/                  Gói EJB + WAR + jbcrypt, jsoup thành 1 file .ear
└── scripts/setup-glassfish.*       Tạo kết nối SQL Server cho GlassFish
```

## Entity & Session Bean (đã sinh sẵn cho cả 32 bảng)

**Không cần chạy lại wizard "Entity Classes from Database"** – các class dưới đây sinh từ chính CSDL FurnitureShop trên SQL Server.

| Gói | Nội dung |
| --- | --- |
| `com.furniture.entity` | 30 Entity + `WishlistPK`, `ComboItemPK` (khóa chính kép) + enum `Role`, `UserStatus` |
| `com.furniture.session` | `AbstractFacade` + mỗi Entity 1 cặp `XxxFacade` (`@Stateless`) / `XxxFacadeLocal` (`@Local`) – CRUD cơ bản |
| `com.furniture.service` | Nghiệp vụ có kiểm tra: `UserService` / `UserServiceLocal` (đăng nhập, đăng ký, khóa…) |

Quy ước đã áp dụng:
- Tên class số ít: `products` → `Product`, `order_items` → `OrderItem`. Riêng `orders` → class `Order` nhưng **tên trong JPQL là `Orders`** (vì ORDER là từ khóa): `SELECT o FROM Orders o`.
- `product_spaces`, `post_products` không có class riêng: dùng `product.getSpaces()`, `post.getProducts()` (`@ManyToMany`).
- `wishlists`, `combo_items` có khóa kép: `wishlistFacade.find(new WishlistPK(userId, productId))`.
- Khóa ngoại → `@ManyToOne(fetch = LAZY)`. Danh sách con chỉ tạo ở chỗ cần: `Order.items/payments`, `Product.variants/images`, `Combo.items`, `QuoteRequest.items`, `StockReceipt.items`, `AiSession.messages`, `ShippingZone.provinces`, `Category.children`.
- Cột có giá trị mặc định trong SQL (status, is_active, version…) đã gán sẵn giá trị trong Java, `created_at`/`updated_at` tự điền bằng `@PrePersist`/`@PreUpdate`. Lý do: JPA luôn ghi rõ NULL nên DEFAULT của SQL Server không có tác dụng.
- `orders`, `product_variants`, `coupons` có `@Version` (khóa lạc quan: 2 người sửa cùng lúc thì người sau bị báo lỗi thay vì ghi đè).
- `order_items.line_total` là cột SQL tự tính → chỉ đọc.
- Entity mới phải khai báo `<class>` trong `persistence.xml` (đã khai báo đủ 30).
- **`User.java` giữ nguyên bản cũ** (enum, NamedQuery, hàm tiện ích) vì phần đăng nhập/quản lý người dùng đang dùng. Không sinh đè.

Dùng trong Servlet:
```java
@EJB private ProductFacadeLocal productFacade;

List<Product> page1 = productFacade.findRange(new int[]{0, 10});   // 10 sản phẩm đầu
Product p = productFacade.find(5L);
p.getVariants();     // biến thể – tự tải khi gọi (LAZY)
```
CRUD thô dùng Facade; khi có quy tắc nghiệp vụ (trừ kho, đổi trạng thái đơn, áp mã giảm giá) hãy viết Service riêng
`XxxService` + `XxxServiceLocal` giống `UserService`, bên trong gọi Facade hoặc `EntityManager`.

## Giao diện
Có 2 bộ giao diện tách riêng, **không dùng Bootstrap**, không cần Internet khi chạy.

| | Trang khách (`/`, `/login`, `/register`, trang lỗi) | Khu quản trị (`/admin/*`) |
| --- | --- | --- |
| CSS | `assets/css/home.css` | `assets/css/admin.css` |
| JS | `assets/js/home.js` | `assets/js/admin.js` |
| `<head>` | `WEB-INF/views/common/head.jspf` | `WEB-INF/views/admin/_head.jspf` |
| Cuối `<body>` | `common/scripts.jspf` | `admin/_scripts.jspf` |
| Phong cách | Nền trắng, khối màu đậm, hình chiếm nhiều diện tích | Menu trái tối, bảng dày thông tin, 1 màu nhấn xanh |
| Font | Be Vietnam Pro | IBM Plex Sans + IBM Plex Mono |

- `assets/css/fonts.css`: khai báo font cho cả 2 bên, file font nằm trong `assets/fonts` (giấy phép SIL OFL).
- `assets/vendor/`: thư viện tự host, không cần Internet: `leaflet` (bản đồ sổ địa chỉ), `quill` 2.0.3 (trình soạn bài viết ở `/admin/posts`).
- `common/illustrations.jspf`: hình minh họa nội thất (sofa, ghế, bàn, đèn…). Dùng `<svg><use href="#sofa"/></svg>`, đổi màu bằng `--c1`, `--c2`. Khi có ảnh thật, thay bằng `<img>`.
- `admin/_icons.jspf`: bộ icon Lucide (giấy phép ISC). Dùng `<svg class="ic"><use href="#i-pencil"/></svg>`.
- `common/flash.jspf`: thông báo sau redirect, dùng chung cho cả 2 bên.
- Nút có class `js-coming-soon` + `data-feature="Tên"` là **nút mẫu**: bấm sẽ hiện "đang phát triển".
- Khối có nhãn **Dữ liệu mẫu** trên trang Tổng quan (biểu đồ doanh thu, doanh thu theo không gian) đang dùng số liệu giả. Khi module Đơn hàng xong, Servlet chỉ cần tạo JSON trong thẻ `<script id="revData">` từ CSDL.

### Tạo trang quản trị mới (mẫu)
```jsp
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="products.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.products" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>
            <div class="ph"><div><h1><fmt:message key="common.products"/></h1><p><fmt:message key="products.intro"/></p></div></div>
            <div class="card"> ... bảng .tbl giống users/list.jsp ... </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
```
Chữ hiển thị KHÔNG viết thẳng vào JSP: thêm khóa (`products.title`, `products.intro`...) vào cả `messages_vi.properties` và `messages_en.properties` – xem **Claude.md › Đa ngôn ngữ**.
Servlet đặt `req.setAttribute("activeMenu", "products")`. Trong `_sidebar.jspf`, đổi nút `js-coming-soon` của mục đó thành `<a class="nav-a ${activeMenu == 'products' ? 'on' : ''}" href="${ctx}/admin/products">`. Ô tìm nhanh Ctrl+K tự nhận link mới.

Các thành phần có sẵn trong `admin.css`: `.btn` (`.pri`, `.ghost`, `.sm`, `.danger`), `.card`, `.kpi`, `.tabs`/`.tab`, `.toolbar`, `.tbl`, `.st.good|warning|critical|info` (chấm trạng thái), `.tag` (`.dark`, `.blue`), `.pop` (menu bật lên, mở bằng `data-pop="id"`), nút submit có `data-confirm="Tiêu đề|Mô tả"` sẽ hỏi lại trước khi gửi, `.set` + `.form` + `.fld` + `.inp` (form).

## 2. Cài đặt (làm 1 lần trên mỗi máy)

### 2.1 SQL Server
1. Tạo CSDL mới bằng SSMS, chạy lần lượt 2 file:
   1. `database/FurnitureShop.sql`: chỉ tạo cấu trúc (database `FurnitureShop`, 44 bảng, ràng buộc), không có dữ liệu. **Nếu CSDL `FurnitureShop` đã tồn tại, script báo lỗi và tự dừng, không thay đổi gì, không tự xóa CSDL cũ.**
   2. `database/SeedData.sql`: dữ liệu mẫu và 3 tài khoản mẫu (Admin, Staff, User, mật khẩu xem mục 3). Chỉ chạy trên CSDL vừa tạo; chạy lại lần 2 sẽ báo trùng khóa.
   Các file `Patch_*.sql`, `SeedData_F2_F4.sql`, `SanPhamMau_2.sql` cũ không còn dùng.
   **CSDL tạo từ bản cũ / muốn làm lại từ đầu:** sao lưu nếu cần, tự xóa CSDL `FurnitureShop` trong SSMS (chuột phải → Delete, sẽ mất hết dữ liệu), rồi chạy lại 2 file trên.
   **Muốn giữ CSDL cũ để xem lại:** đổi tên CSDL cũ (VD `FurnitureShop_cu`) **chưa đủ**, vì file vật lý vẫn tên `FurnitureShop.mdf`: `FurnitureShop.sql` sẽ báo lỗi tạo CSDL và chạy tiếp các lệnh tạo bảng vào `master`. Làm thế này: (a) tạo CSDL mới với tên file khác, VD `CREATE DATABASE [FurnitureShop] ON PRIMARY (NAME = N'FurnitureShop_moi', FILENAME = N'<thư mục DATA>\FurnitureShop_moi.mdf') LOG ON (NAME = N'FurnitureShop_moi_log', FILENAME = N'<thư mục DATA>\FurnitureShop_moi_log.ldf') COLLATE Vietnamese_100_CI_AS` (thư mục DATA xem bằng `SELECT SERVERPROPERTY('InstanceDefaultDataPath')`); (b) mở `FurnitureShop.sql`, bôi đen từ dòng `USE [FurnitureShop]` tới cuối rồi Execute; (c) chạy `SeedData.sql`.
   **Không commit bản SQL xuất (Generate Scripts) từ CSDL có dữ liệu thật** (họ tên, số điện thoại, email, mật khẩu băm của người dùng): repo là public. Muốn thêm dữ liệu mẫu thì sửa `SeedData.sql` bằng dữ liệu giả.
2. Bật đăng nhập bằng tài khoản SQL: SSMS → chuột phải tên server → **Properties → Security → SQL Server and Windows Authentication mode**. Đặt mật khẩu cho `sa` và bật (Enable) tài khoản này. Sau đó **khởi động lại dịch vụ SQL Server**.
3. Bật TCP/IP: mở **SQL Server Configuration Manager → SQL Server Network Configuration → Protocols for MSSQLSERVER**, chuyển **TCP/IP** sang **Enabled**. Trong **IP Addresses → IPAll**, đặt **TCP Port = 1433**. Khởi động lại dịch vụ.
   > Nếu bạn cài bản Express (`SQLEXPRESS`), mặc định nó dùng cổng động. Phải đặt cổng 1433 ở bước này, nếu không GlassFish sẽ không kết nối được.

### 2.2 GlassFish 7
1. Tải GlassFish 7 tại https://glassfish.org/download, giải nén vào `C:\glassfish7`.
2. Đặt biến môi trường `GLASSFISH_HOME=C:\glassfish7` (System Properties → Environment Variables).
3. Tải **Microsoft JDBC Driver for SQL Server** (file `mssql-jdbc-12.x.x.jre11.jar`), chép vào:
   `C:\glassfish7\glassfish\domains\domain1\lib\`
   > Phải chép driver **trước** khi GlassFish khởi động. Nếu GlassFish đang chạy thì `asadmin restart-domain`.
4. **Cách 1:** chạy `scripts\setup-glassfish.bat` (macOS/Linux: `bash scripts/setup-glassfish.sh`). Script sẽ hỏi mật khẩu `sa` khi chạy, hoặc đặt sẵn biến môi trường `DB_PASS` (và `DB_USER`, `DB_HOST`, `DB_PORT` nếu khác mặc định). **Không ghi mật khẩu vào file script.** Nếu dòng cuối hiện `ping-connection-pool executed successfully` là kết nối được.
   **Cách 2 (NetBeans):** chép `furniture-ejb/src/main/setup/glassfish-resources.example.xml` thành `glassfish-resources.xml` cùng thư mục, sửa User/Password. NetBeans tự tạo pool + resource khi Run. File thật đã nằm trong `.gitignore`, không bị đẩy mật khẩu lên Git.

5. **Gửi email (không bắt buộc khi demo):** quên mật khẩu, xác nhận lịch hẹn... gửi mail qua `MailService`, cấu hình lấy từ JavaMail Session JNDI **`mail/HomeNest`**.
   - **Chưa tạo resource này thì web vẫn chạy bình thường.** Nội dung mail (kể cả link đặt lại mật khẩu) được ghi vào `server.log` thay vì gửi. Mở log bằng task `3. Xem log GlassFish` hoặc file `C:\glassfish7\glassfish\domains\domain1\logs\server.log`, tìm dòng `MailService`.
   - Muốn gửi thật qua Gmail:
     1. Bật xác minh 2 bước cho tài khoản Gmail, rồi tạo **Mật khẩu ứng dụng** (App Password, 16 ký tự) tại https://myaccount.google.com/apppasswords. Không dùng mật khẩu Gmail thật.
     2. Chạy lệnh dưới trong cửa sổ lệnh, thay `ten.ban@gmail.com`. Lệnh **không chứa mật khẩu**:
        ```bat
        asadmin create-javamail-resource --mailhost smtp.gmail.com --mailuser ten.ban@gmail.com --fromaddress ten.ban@gmail.com --property mail-smtp-port=587:mail-smtp-auth=true:mail-smtp-starttls-enable=true mail/HomeNest
        ```
     3. Thêm mật khẩu ứng dụng bằng giao diện quản trị, để mật khẩu không nằm trong lịch sử lệnh hay file nào của repo: mở http://localhost:4848 → **Resources → JavaMail Sessions → mail/HomeNest → Additional Properties → Add Property**, tên `mail-smtp-password`, giá trị là mật khẩu ứng dụng → **Save**.
     4. Khởi động lại GlassFish (`asadmin restart-domain`). Gửi thử bằng chức năng quên mật khẩu, log sẽ có dòng `MailService: da gui ...`.
   - GlassFish đổi dấu `-` trong tên thuộc tính thành dấu `.`, nên `mail-smtp-password` trở thành `mail.smtp.password` mà `MailService` đọc. **Tuyệt đối không ghi mật khẩu SMTP vào file nào trong repo** (repo là public).
   - **Link trong email quên mật khẩu** lấy địa chỉ gốc từ biến môi trường `HOMENEST_BASE_URL` (VD `http://localhost:8080/furniture-web`). Chạy trên máy mình có thể bỏ qua: web tự lấy theo địa chỉ đang mở. Khi đưa lên server thật **nên đặt** biến này (rồi khởi động lại GlassFish), vì header `Host` do trình duyệt gửi có thể bị giả để link trỏ sang trang lạ.

### 2.3 VNPAY sandbox (không bắt buộc, chưa bật thì chỉ thanh toán COD)
1. Đăng ký tài khoản test tại https://sandbox.vnpayment.vn/devreg/
   - Ô *Địa chỉ website* không nhận `localhost`: điền tạm một địa chỉ công khai, ví dụ `https://homenest-<tên>.example.com`.
   - Ô *IPN URL* điền tạm `https://homenest-<tên>.example.com/furniture/payment/vnpay-ipn`. Hai ô này chỉ để đăng ký, không ảnh hưởng khi chạy trên máy: mỗi lần thanh toán, code tự gửi link quay về `http://localhost:8080/furniture/checkout/vnpay-return`.
   - Báo "Email hoặc website đã được đăng ký": tìm lại thư cũ của VNPAY (cả mục Spam), hoặc đổi website / email khác.
2. VNPAY gửi qua email **TmnCode** và **HashSecret**. **Không ghi 2 giá trị này vào file nào trong repo** (repo public).
3. Mở http://localhost:4848 (hoặc NetBeans → Services → Servers → chuột phải GlassFish → *View Domain Admin Console*) → **Configurations → server-config → JVM Settings → JVM Options** → bấm *Add JVM Option* 2 lần, dán:
   ```
   -Dhomenest.vnpay.tmnCode=MA_CUA_BAN
   -Dhomenest.vnpay.hashSecret=CHUOI_BI_MAT_CUA_BAN
   ```
   → **Save** → khởi động lại GlassFish. Không bắt buộc: `-Dhomenest.vnpay.payUrl=...` (mặc định là link sandbox).
4. Kiểm tra: trang `/admin/payments` không còn dòng *VNPAY chưa cấu hình*, ô VNPAY ở trang thanh toán chọn được.
5. Thẻ test: *Thẻ nội địa* → ngân hàng **NCB**, số thẻ `9704198526191432198`, tên `NGUYEN VAN A`, ngày phát hành `07/15`, OTP `123456`.

JVM option chỉ lưu trên máy đã thêm. Ai muốn dùng VNPAY thì tự thêm trên máy mình (cả nhóm dùng chung 1 cặp mã test được).

### 2.4 Trợ lý tư vấn AI (không bắt buộc)
Chưa đặt key thì trang tư vấn vẫn chạy ở chế độ **dự phòng** (gợi ý theo bộ lọc, không gọi AI). Chỉ làm mục này khi muốn AI trả lời thật.
1. Tạo key miễn phí ở https://aistudio.google.com (đăng nhập Google, tạo *API key*). Mỗi người tự tạo key riêng. **Không dán key vào repo, file, chat hay commit.**
2. Đặt key bằng **biến môi trường** `HOMENEST_AI_KEY`, **không** đặt bằng JVM option (GlassFish ghi giá trị JVM option vào `server.log`). Trên Windows, mở CMD rồi chạy (thay `<key-cua-ban>` bằng key của bạn):
   ```
   setx HOMENEST_AI_KEY "<key-cua-ban>"
   ```
   Đóng rồi mở lại NetBeans (hoặc cửa sổ đang chạy GlassFish) để nhận biến mới, sau đó khởi động lại GlassFish.
3. JVM option tùy chọn: GlassFish → http://localhost:4848 → **Configurations → server-config → JVM Settings → JVM Options** → *Add JVM Option*, dán, **Save**, khởi động lại GlassFish. Hai dòng dưới có mặc định, có thể bỏ qua:
   ```
   -Dhomenest.ai.baseUrl=https://generativelanguage.googleapis.com/v1beta/openai/
   -Dhomenest.ai.model=gemini-3.1-flash-lite
   ```
   `-Dhomenest.ai.mock=true` chỉ để thử giao diện, không gọi AI thật. **Không bật khi demo hoặc nộp bài** (xem ⚠️ đầu `CLAUDE.md`). Đổi sang nhà cung cấp khác: đổi `baseUrl`, `model` và key; nhà cung cấp phải theo chuẩn OpenAI Chat Completions.
4. Kiểm tra: mở `/account/advisor/new`. Không còn dòng "Trợ lý AI tạm ngừng" là đã gọi được AI. `server.log` có dòng `AI config: ... key: đã đặt` (log không bao giờ ghi key).
5. Giới hạn: 5 phiên / ngày / khách, 20 câu / phiên, 500 ký tự / câu, 300 câu trả lời AI / ngày toàn hệ thống. Hết lượt thì chuyển sang gợi ý theo bộ lọc.
6. Gói miễn phí của Google dùng nội dung trò chuyện để cải tiến sản phẩm của Google, nên **chỉ nhập dữ liệu demo**, không nhập thông tin thật của khách.
7. Lỗi `PKIX path building failed` / `SSLHandshakeException`: xem `CLAUDE.md` mục 5.3.

### 2.5 Antigravity
Cài các extension: **Extension Pack for Java**, **Maven for Java**.
Project đã có sẵn các task trong `.vscode/tasks.json`. Mở bằng `Ctrl+Shift+P → Tasks: Run Task`:
- `1. Build (mvn clean package)`
- `2. Deploy lên GlassFish` (tự build trước rồi mới deploy)
- `3. Xem log GlassFish`

## 3. Chạy

**Bằng lệnh:**
```bash
mvn clean package
asadmin deploy --force=true --name furniture furniture-ear/target/furniture-ear.ear
```

**Bằng NetBeans:**
1. Mở project cha `Furniture Shop (parent)`.
2. GlassFish **đang tắt**: chuột phải project cha → **Clean and Build**.
   GlassFish **đang chạy**: chỉ **Build** (Run → Build Project). Clean lúc này hay lỗi vì file `.jar` trong `furniture-ear/target/gfdeploy` đang bị GlassFish giữ.
3. Chuột phải **Furniture Shop - EAR** → **Run**. Sau mỗi lần Run, session cũ mất, phải đăng nhập lại.

Mở **http://localhost:8080/furniture**

| Tài khoản | Mật khẩu | Sau khi đăng nhập |
| --- | --- | --- |
| `Admin` | `Admin123` | Vào trang quản trị `/admin` |
| `Staff` | `Staff123` | Vào trang quản trị `/admin` với quyền nhân viên (không vào được `/admin/users`) |
| `User` | `User123` | Về trang chủ khách hàng |

**Dữ liệu cần tạo trước khi thử mua hàng / thuê:**
- **Địa chỉ:** đăng nhập `User` → *Sổ địa chỉ* → thêm 1 địa chỉ, tick *mặc định*. Chưa có địa chỉ thì nút *Đặt hàng* và *Gửi yêu cầu thuê* bị khóa.
- **Mã giảm giá:** đăng nhập `Admin` → *Mã giảm giá* → *Thêm mã*, ví dụ `TEST10`: giảm 10%, tối đa 200.000, đơn tối thiểu 1.000.000. Ô *Chỉ dành cho khách* (tên đăng nhập hoặc email) để mã chỉ 1 người dùng được.
- **Tồn kho:** biến thể phải có tồn kho > 0 mới thêm vào giỏ được. Kho cộng qua *Phiếu nhập* khi phiếu được duyệt.
- **Đồ cho thuê:** *Cho thuê → Sản phẩm cho thuê* (ADMIN) đặt giá thuê / tháng, cọc, số tháng tối thiểu, số món cho từng SKU. `SeedData.sql` đã tạo sẵn 3 SKU cho thuê mẫu.

## 4. Luồng chức năng

| URL | Ai vào được | Chức năng |
| --- | --- | --- |
| `/` | Mọi người | Trang chủ khách hàng (trang đầu tiên) |
| `/login` | Mọi người | Đăng nhập bằng username **hoặc** email. ADMIN/STAFF vào `/admin`, CUSTOMER về `/` |
| `/register` | Mọi người | Khách tự đăng ký, luôn có vai trò CUSTOMER, đăng ký xong tự đăng nhập |
| `/logout` | Đã đăng nhập | Đăng xuất (POST) |
| `/admin` | ADMIN, STAFF | Tổng quan: số liệu người dùng là thật, các ô khác để trống |
| `/admin/users` | Chỉ ADMIN | Danh sách + tìm kiếm + lọc theo vai trò/trạng thái + phân trang |
| `/admin/users/new` | Chỉ ADMIN | Tạo tài khoản, được chọn vai trò (đây là "Register" của admin) |
| `/admin/users/edit?id=` | Chỉ ADMIN | Sửa thông tin, đổi vai trò/trạng thái, đặt lại mật khẩu |
| Nút khóa / xóa | Chỉ ADMIN | Khóa / mở khóa, xóa (có hỏi xác nhận) |

### Mua hàng, vận chuyển, cho thuê (F5, F6, F7 – Nhật)

| URL | Ai vào được | Chức năng |
| --- | --- | --- |
| `/products/{slug}` | Mọi người | Nút *Thêm vào giỏ*; khối *Thuê theo tháng* nếu món đó có cho thuê |
| `/cart` | Đã đăng nhập | Giỏ hàng: sửa số lượng (1–99), xóa. Đầu trang hiện *Giỏ (n)* |
| Nút trái tim | Mọi người (chưa đăng nhập thì chuyển tới đăng nhập rồi quay lại) | Trên thẻ sản phẩm và trang chi tiết: thích / bỏ thích |
| `/account/wishlist` | Đã đăng nhập | Sản phẩm yêu thích: chọn phiên bản → *Thêm vào giỏ*, *Bỏ thích*; sản phẩm ngừng bán / hết hàng vẫn hiện kèm nhãn. Menu tài khoản hiện *Yêu thích (n)* |
| `/checkout` | Đã đăng nhập | Chọn địa chỉ (phí giao tự tính lại), nhập mã giảm giá, COD / VNPAY, ghi chú, đặt hàng |
| `/checkout/vnpay-return` | VNPAY đưa khách về | Kiểm chữ ký, ghi kết quả thanh toán |
| `/payment/vnpay-ipn` | VNPAY gọi server | Chỉ tới được khi web có địa chỉ công khai |
| `/account/orders` | Đã đăng nhập | Đơn của tôi: tiến độ, hủy khi *Chờ xác nhận*, yêu cầu trả trong 7 ngày sau khi giao, *Thanh toán lại* VNPAY |
| `/rentals` | Mọi người | Nội thất cho thuê theo tháng |
| `/account/rentals/new?rv=` | Đã đăng nhập | Form thuê: số lượng, ngày bắt đầu, số tháng, địa chỉ; tính thử tiền thuê + cọc + phí giao; gửi thì lập hợp đồng *Chờ xác nhận* |
| `/account/rentals` | Đã đăng nhập | Thuê của tôi: tiến độ, hủy khi *Chờ xác nhận*, *Báo trả đồ* khi đang thuê |
| `/admin/coupons` | STAFF xem, ADMIN sửa | Mã giảm giá: tab trạng thái, thêm, sửa, bật tắt, xóa (mã đã dùng thì chỉ tắt) |
| `/admin/orders` | ADMIN, STAFF | Xác nhận → giao (mã vận đơn) → đã giao → nhận hàng trả; hủy có lý do |
| `/admin/payments` | ADMIN, STAFF | Các lần thanh toán COD / VNPAY, tìm theo mã đơn / mã giao dịch |
| `/admin/shipping` | STAFF xem, ADMIN sửa | Vùng giao, phí, mức miễn phí; tick 34 tỉnh cho từng vùng |
| `/admin/rentals` | ADMIN, STAFF | Hợp đồng thuê: lập cho khách, xác nhận (giữ đồ) → giao → khách trả → nhận về (phí hư hỏng, hoàn cọc); hủy; tab *Quá hạn* |
| `/admin/rentals/items` | STAFF xem, ADMIN sửa | Giá thuê, cọc, thuê tối thiểu, số món cho từng SKU |

- **Đặt hàng** chạy trong 1 transaction: kiểm giá / tồn kho → phí giao → áp mã → lưu đơn `PENDING` (mã `OD20261208-0001`) → trừ kho qua `ProductCatalog.adjustStock` → xóa giỏ. Lỗi ở đâu thì hủy cả đơn.
- **Mã giảm giá:** mỗi khách dùng 1 mã 1 lần; mã có chủ thì chỉ chủ dùng được; hủy đơn thì hoàn lượt.
- **Thanh toán:** COD ghi 1 dòng `payments` SUCCESS khi admin bấm *Đã giao xong*. VNPAY: mỗi lần trả tạo 1 dòng (mã giao dịch = mã đơn + số lần, ví dụ `OD20261208-0003-1`). Mỗi đơn tối đa 1 lần SUCCESS. Hủy / trả hàng thì SUCCESS thành REFUNDED.
- **Phí giao:** theo vùng của tỉnh nhận; miễn phí khi tiền hàng ≥ mức miễn phí của vùng.
- **Cho thuê:** kho cho thuê tách riêng kho bán; chỉ trừ khi nhân viên *xác nhận*, cộng lại khi hủy hợp đồng đã giữ đồ hoặc khi nhận đồ về. Khách trả tiền khi nhận đồ. Hoàn cọc = cọc − phí hư hỏng.

### Quy tắc nghiệp vụ đã cài
- Mật khẩu băm BCrypt, dài 6–72 ký tự, phải có cả chữ và số.
- Username: 3–50 ký tự, chỉ gồm chữ không dấu, số, `_` và `.`. Không phân biệt hoa thường, không sửa được sau khi tạo.
- Email lưu chữ thường, không được trùng.
- Thông báo khi đăng nhập sai luôn giống nhau, để người khác không dò được username nào có thật.
- Tài khoản bị khóa không đăng nhập được.
- Admin không tự khóa, tự xóa hay tự đổi vai trò của chính mình được.
- Luôn còn ít nhất 1 ADMIN đang hoạt động, nên không ai làm mất quyền vào trang quản trị của toàn hệ thống.
- Tài khoản đã có đơn hàng hoặc đánh giá thì không xóa được (CSDL chặn). Hệ thống sẽ báo dùng **Khóa** thay cho xóa.

### Bảo mật
- **CSRF**: mọi form POST đều kèm token `_csrf` (`CsrfFilter`).
- **Session fixation**: đổi session id sau khi đăng nhập hoặc đăng ký.
- **XSS**: mọi dữ liệu người dùng nhập đều được in ra qua `<c:out>`.
- **Open redirect**: tham số `?next=` chỉ nhận đường dẫn nội bộ.
- **Phân quyền**: `AuthFilter` chặn toàn bộ `/admin/*`. Trang quản trị không lưu cache, nên đăng xuất xong bấm Back sẽ không xem lại được.

## 5. Thêm chức năng mới (cho các thành viên khác)
1. Entity → `furniture-ejb/.../entity/`, rồi khai báo `<class>` trong `persistence.xml`.
2. Service `@Stateless` → `furniture-ejb/.../service/`. Lỗi nghiệp vụ thì ném `BusinessException("error.xxx")` (khóa, không phải câu chữ).
3. Servlet → `furniture-web/.../controller/admin/`, đặt `urlPatterns = "/admin/<tên>/*"`.
4. JSP → `WEB-INF/views/admin/<tên>/`, dùng `_sidebar.jspf` và `_topbar.jspf` như `users/list.jsp`.
5. Trong `_sidebar.jspf`, đổi `<button class="js-coming-soon">` của mục đó thành `<a href="${ctx}/admin/<tên>">`.
6. Mọi chữ hiển thị (JSP, flash message, lỗi) lấy từ `src/main/resources/i18n/messages_vi|en.properties` – xem **Claude.md**.

## 6. Lỗi thường gặp

| Lỗi | Cách sửa |
| --- | --- |
| `ping-connection-pool` báo `Login failed for user 'sa'` | Chưa bật SQL Authentication, hoặc sai mật khẩu (mục 2.1) |
| `The TCP/IP connection to the host localhost, port 1433 has failed` | Chưa bật TCP/IP hoặc chưa đặt cổng 1433 (mục 2.1), nhớ khởi động lại dịch vụ |
| `Class name is wrong or classpath is not set for: com.microsoft.sqlserver...` | Chưa chép driver vào `domain1/lib`, hoặc chép rồi nhưng chưa restart GlassFish |
| `PKIX path building failed` / lỗi SSL | Thiếu `trustServerCertificate=true` trong connection pool |
| Đăng nhập `Admin/Admin123` báo sai | Chưa chạy `database/SeedData.sql` (chạy sau `FurnitureShop.sql`) |
| `Invalid column name 'warranty_months'` (hoặc thiếu bảng `showrooms`, `appointments`, `warranty_claims`) | CSDL tạo từ bản cũ. Tự xóa CSDL cũ trong SSMS rồi chạy lại `FurnitureShop.sql` → `SeedData.sql` (mục 2.1) |
| Chữ tiếng Việt bị lỗi dấu | Cột trong CSDL phải là `NVARCHAR` (script đã dùng sẵn) |
| `Invalid column name 'return_reason'` / thiếu bảng `rentals`, `rental_variants` | CSDL tạo từ bản cũ. Tự xóa CSDL cũ trong SSMS rồi chạy lại `FurnitureShop.sql` → `SeedData.sql` (mục 2.1) |
| Clean and Build báo không xóa được file trong `furniture-ear/target/gfdeploy` | GlassFish đang giữ file. Chỉ dùng **Build**, hoặc tắt GlassFish rồi mới Clean |
| Trang thanh toán: nút *Đặt hàng* bị khóa | Khách chưa có địa chỉ: vào *Sổ địa chỉ* thêm 1 địa chỉ |
| Ô VNPAY bị khóa, ghi *Cửa hàng chưa bật thanh toán VNPAY* | Chưa thêm 2 JVM option VNPAY hoặc chưa khởi động lại GlassFish (mục 2.3) |
| VNPAY báo *Sai chữ ký* / *Invalid signature* | `hashSecret` sai hoặc thừa dấu cách khi dán vào JVM option |
| Đã chép code mới nhưng web vẫn chạy bản cũ | Build project cha rồi Run lại **EAR**, không chỉ deploy riêng phần web |
