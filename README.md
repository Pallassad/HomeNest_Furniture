# HomeNest – Website bán nội thất · Java EE (EJB)

Đồ án nhóm 6 – CUSC Mekong Delta Aptech.

Phần đã làm: **Trang chủ, Đăng nhập, Đăng ký, Quản lý người dùng (CRUD)**.
Các chức năng khác (sản phẩm, đơn hàng, AI…) mới chỉ là nút bấm, khi bấm sẽ hiện thông báo "đang phát triển".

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
├── furniture-ear/                  Gói EJB + WAR + jbcrypt thành 1 file .ear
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
1. Chạy file `database/FurnitureShop.sql` bằng SSMS. Script sẽ tạo database `FurnitureShop`, 35 bảng và 3 tài khoản mẫu (Admin, Staff, User).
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

### 2.3 Antigravity
Cài các extension: **Extension Pack for Java**, **Maven for Java**.
Project đã có sẵn các task trong `.vscode/tasks.json`. Mở bằng `Ctrl+Shift+P → Tasks: Run Task`:
- `1. Build (mvn clean package)`
- `2. Deploy lên GlassFish` (tự build trước rồi mới deploy)
- `3. Xem log GlassFish`

## 3. Chạy

```bash
mvn clean package
asadmin deploy --force=true --name furniture furniture-ear/target/furniture-ear.ear
```
Mở **http://localhost:8080/furniture**

| Tài khoản | Mật khẩu | Sau khi đăng nhập |
| --- | --- | --- |
| `Admin` | `Admin123` | Vào trang quản trị `/admin` |
| `Staff` | `Staff123` | Vào trang quản trị `/admin` với quyền nhân viên (không vào được `/admin/users`) |
| `User` | `User123` | Về trang chủ khách hàng |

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

Mua hàng, thanh toán VNPAY, vận chuyển, mã giảm giá, cho thuê nội thất (phần của Nhật): xem **`docs/HuongDan_MuaHang_ThueNoiThat.md`** (cách chạy, dữ liệu để thử, việc còn thiếu).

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
| Đăng nhập `Admin/Admin123` báo sai | Chưa chạy phần INSERT cuối file `database/FurnitureShop.sql` |
| `Invalid column name 'warranty_months'` (hoặc thiếu bảng `showrooms`, `appointments`, `warranty_claims`) | CSDL tạo từ `FurnitureShop.sql` bản trước 02/12. Chạy `database/Patch_0212.sql` (không mất dữ liệu, chạy lại nhiều lần được) |
| Chữ tiếng Việt bị lỗi dấu | Cột trong CSDL phải là `NVARCHAR` (script đã dùng sẵn) |
