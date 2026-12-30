# HomeNest – Website bán nội thất · Java EE (EJB)

Đồ án Java EE (EJB) của **Nhóm 6 – CUSC Mekong Delta Aptech**.
HomeNest bán nội thất cho gia đình, văn phòng và nhà hàng: khách tìm đồ theo
không gian, được tư vấn bằng AI, đặt lịch xem showroom, đặt hàng online; doanh
nghiệp xin báo giá sỉ (B2B); sau bán có bảo hành, lắp đặt và thu cũ đổi mới.

Đặc tả chi tiết (luồng xử lý, quy tắc nghiệp vụ, phân quyền, CSDL):
[`HomeNest_Spec.md`](HomeNest_Spec.md). Hồ sơ biểu mẫu: `docs/`.

## Công nghệ

| Thành phần | Phiên bản |
| --- | --- |
| Jakarta EE (EJB, JPA, Servlet, JSP + JSTL) | 10 |
| JDK | 17 trở lên (`maven.compiler.release=17`) |
| Máy chủ ứng dụng | GlassFish 7 |
| CSDL | SQL Server 2019 / 2022, collation `Vietnamese_100_CI_AS` |
| Build | Maven 3.9+ (multi-module) |
| Thư viện thêm | jBCrypt 0.4 (băm mật khẩu), jsoup 1.17.2 (lọc HTML), Quill 2.0.3 (soạn bài viết) |
| Giao diện | JSP + CSS/JS thuần, song ngữ VI / EN |

## Thành viên

| Người phụ trách | Chức năng |
| --- | --- |
| Phạm Nhựt Gia Huy (trưởng nhóm) | F1 Người dùng · F8 Tư vấn AI · F11 Showroom · F13 Thu cũ đổi mới |
| Nguyễn Văn Đăng | F2 Sản phẩm · F3 Nhà cung cấp · F4 Nhập kho |
| Nguyễn Sĩ Minh Nhật | F5 Mã giảm giá · F6 Mua sắm & đơn hàng · F7 Vận chuyển |
| Nguyễn Ngọc Tường Vy | F9 Báo giá B2B · F10 Bài viết, banner, đánh giá · F12 Bảo hành & lắp đặt |

Giảng viên hướng dẫn: Lê Thị Minh Loan.

## Chức năng

| Mã | Chức năng | Trang chính | Trạng thái |
| --- | --- | --- | --- |
| F1 | Đăng nhập / đăng ký, hồ sơ, đổi mật khẩu, sổ địa chỉ, quên mật khẩu qua email, quản lý người dùng | `/login`, `/account`, `/admin/users` | ✅ |
| F2 | Sản phẩm (biến thể, ảnh, không gian), danh mục 2 cấp, thương hiệu | `/products`, `/admin/products` | ✅ (bỏ phần Combo) |
| F3 | Nhà cung cấp | `/admin/suppliers` | ✅ |
| F4 | Phiếu nhập kho: lập, duyệt, hủy, in | `/admin/stock-receipts` | ✅ |
| F5 | Mã giảm giá | `/admin/coupons` | ✅ |
| F6 | Giỏ hàng, yêu thích, thanh toán COD / VNPAY sandbox, đơn hàng, trả hàng | `/cart`, `/checkout`, `/account/orders`, `/admin/orders` | ✅ |
| F7 | Vùng giao hàng và phí giao | `/admin/shipping` | ✅ |
| F8 | Tư vấn nội thất AI (có gợi ý dự phòng khi AI lỗi) | `/account/advisor`, `/admin/ai-sessions` | ✅ |
| F9 | Báo giá B2B, chuyển báo giá thành đơn | `/quotes/new`, `/account/quotes`, `/admin/quotes` | ✅ |
| F10 | Bài viết, banner, đánh giá sản phẩm | `/posts`, `/admin/posts`, `/admin/banners`, `/admin/reviews` | ✅ |
| F11 | Showroom, đặt lịch, xác nhận / đổi giờ / hủy, email báo khách | `/showrooms`, `/admin/appointments` | ✅ |
| F12 | Bảo hành & lắp đặt | `/account/warranty`, `/admin/warranty` | ✅ |
| F13 | Thu cũ đổi mới: phân loại, khung giá, mã giảm giá `THUCU`, kho đồ cũ | `/trade-in`, `/admin/trade-ins` | ✅ |
| – | Dashboard quản trị (doanh thu, đơn, khách mới, xuất CSV) | `/admin` | ✅ |
| – | Thêm: thiết kế phòng 3D, vòng quay may mắn, cho thuê nội thất | `/room-planner`, `/events`, `/rentals` | ✅ |

Vai trò: `CUSTOMER`, `STAFF`, `ADMIN` (Admin có mọi quyền của Staff). Khách chưa
đăng nhập vẫn xem hàng được; đặt lịch showroom và gửi yêu cầu báo giá phải đăng
nhập tài khoản khách hàng.
Staff chỉ dùng được các chức năng quản trị Admin đã cấp (xem
[Phân quyền chức năng](#phân-quyền-chức-năng-cho-staff)).

### Phân quyền chức năng cho Staff

Admin vào **Người dùng → Thêm / Sửa**, chọn vai trò *Nhân viên* rồi tick các
chức năng ở khối **Chức năng được phép dùng** (có nút Chọn tất cả / Bỏ chọn tất
cả, đổi vai trò thì khối tự ẩn / hiện). Mỗi mục trên sidebar quản trị là một
mã quyền (enum `Permission`, 23 mã theo 5 nhóm của sidebar; 3 mục Thu cũ dùng
chung `TRADE_IN`). Chỉ có 1 mức: được dùng hoặc không.

- `ADMIN` luôn toàn quyền, không lưu dòng quyền nào. `CUSTOMER` không vào khu
  quản trị. Chỉ `STAFF` có dòng trong bảng `user_permissions`, ít nhất 1 chức năng.
- 4 chức năng chỉ dành cho Admin, không cấp được cho Staff: `USERS`,
  `SHOWROOMS`, `BANNERS`, `EVENTS` (Staff có `USERS` sẽ tự nâng mình lên Admin
  được). Staff cấp được 19 chức năng còn lại; danh sách người dùng hiện
  `x/19`, Admin hiện *Toàn quyền*.
- Chặn ở server: `AuthFilter` tra bảng `AdminPermissions` (đường dẫn
  `/admin/**` → mã quyền); thiếu quyền trả trang 403. Đường dẫn chưa khai báo
  thì Staff bị chặn. Staff không có quyền Tổng quan vào `/admin` được chuyển
  tới chức năng đầu tiên được dùng.
- Sidebar, menu Tạo nhanh, ô Ctrl+K và các thẻ / liên kết trên Dashboard chỉ
  hiện mục được dùng (JSP đọc `currentUser.can['MÃ']`).
- Quyền nạp vào session khi đăng nhập. Admin sửa / khóa / xóa tài khoản thì
  `PermissionStamps` đánh dấu, request kế tiếp của người đó tự nạp lại quyền
  (tài khoản bị khóa / xóa thì bị đăng xuất), không cần đăng nhập lại.

File thêm: `entity/Permission.java`, `web/filter/AdminPermissions.java`,
`web/util/PermissionStamps.java`.
File sửa: `User`, `SessionUser`, `UserForm`, `UserService(Local)`,
`AuthFilter`, `AdminUserServlet`, `admin/_sidebar.jspf`, `admin/_scripts.jspf`,
`admin/dashboard.jsp`, `admin/users/form.jsp`, `admin/users/list.jsp`,
`admin.js` (mục 9), `admin.css`, `messages_vi/en.properties`,
`FurnitureShop.sql`, `SeedData.sql`.

**Thêm module mới vào bảng quyền** (VD `/admin/combos`):

1. `Permission.java`: thêm hằng `COMBOS(Group.CATALOG, "khóa.tên.mục", true)`
   đúng nhóm sidebar (`false` nếu chỉ Admin dùng, hoặc module chưa làm xong:
   mã vẫn khai báo nhưng không hiện trên form).
2. `AdminPermissions.java`: thêm `PATHS.put("/admin/combos", Permission.COMBOS);`.
3. Thêm `'COMBOS'` vào CHECK `ck_up_permission` trong `FurnitureShop.sql`
   (và vào danh sách quyền cấp sẵn cho Staff mẫu trong `SeedData.sql` nếu
   Staff được dùng), rồi tạo lại CSDL bằng 2 file này.
4. `_sidebar.jspf`: bọc mục mới bằng `<c:if test="${sbCan['COMBOS']}">`.
5. Staff cũ chưa có quyền mới: Admin tick thêm trên form Sửa người dùng.

## Cấu trúc project

```
HomeNest_Furniture/
├── pom.xml                      POM cha: phiên bản dùng chung, 3 module
├── database/
│   ├── FurnitureShop.sql        Tạo CSDL FurnitureShop (45 bảng, chưa có dữ liệu)
│   └── SeedData.sql             Dữ liệu mẫu + 3 tài khoản mẫu (Staff có sẵn mọi quyền cấp được)
├── furniture-ejb/               Module EJB (jar)
│   └── src/main/
│       ├── java/com/furniture/
│       │   ├── entity/          Entity JPA, 1 class / bảng (+ khóa kép, enum)
│       │   ├── session/         XxxFacade + XxxFacadeLocal (CRUD, AbstractFacade)
│       │   ├── service/         EJB nghiệp vụ @Stateless + interface @Local
│       │   ├── dto/             Form, bộ lọc, kết quả trả cho tầng web
│       │   ├── exception/       BusinessException (message là khóa i18n)
│       │   └── util/            PasswordUtil, TextUtil, HtmlUtil, AiClient...
│       ├── resources/META-INF/persistence.xml
│       └── setup/glassfish-resources.example.xml
├── furniture-web/               Module web (war)
│   └── src/main/
│       ├── java/com/furniture/web/
│       │   ├── controller/      Servlet trang khách và tài khoản
│       │   ├── controller/admin/ Servlet quản trị (kế thừa AbstractAdminServlet)
│       │   ├── filter/          LocaleFilter, CsrfFilter, AuthFilter...
│       │   ├── i18n/            I18n, LanguageServlet
│       │   └── util/            WebUtils, Vnpay, Uploads, mẫu email
│       ├── resources/i18n/      messages_vi.properties, messages_en.properties
│       └── webapp/
│           ├── assets/          css, js, fonts, vendor (Quill)
│           └── WEB-INF/views/   JSP (không mở trực tiếp từ trình duyệt)
├── furniture-ear/               Gói ejb + war + thư viện thành furniture-ear.ear
├── scripts/setup-glassfish.bat|.sh   Tạo connection pool + JNDI cho GlassFish
├── docs/                        Hồ sơ đồ án, bảng phân công
└── HomeNest_Spec.md             Đặc tả chức năng
```

Luồng xử lý: JSP ← Servlet (`@EJB XxxServiceLocal`) → Service (kiểm tra
nghiệp vụ, transaction) → Facade → Entity → SQL Server.
Thứ tự filter: `LocaleFilter` → `CsrfFilter` → `AuthFilter`.

## Cài đặt và chạy

### 1. CSDL (SQL Server)

1. Mở SSMS, chạy lần lượt:
   1. `database/FurnitureShop.sql`: tạo CSDL `FurnitureShop` với 45 bảng.
      Nếu CSDL này đã có, script báo lỗi và dừng, không xóa dữ liệu cũ.
      Muốn làm lại từ đầu thì tự xóa CSDL cũ trong SSMS rồi chạy lại.
   2. `database/SeedData.sql`: dữ liệu mẫu. Chỉ chạy 1 lần trên CSDL vừa tạo.
   CSDL đã tạo **trước 20/12/2026** (chưa có bảng `user_permissions`): xóa
   CSDL cũ trong SSMS rồi chạy lại 2 file trên (dữ liệu tự nhập thêm sẽ mất).
2. Bật đăng nhập SQL: chuột phải server → **Properties → Security →
   SQL Server and Windows Authentication mode**, đặt mật khẩu và bật tài khoản
   `sa`, rồi khởi động lại dịch vụ SQL Server.
3. Bật TCP/IP: **SQL Server Configuration Manager → Protocols for
   MSSQLSERVER → TCP/IP = Enabled**, mục **IPAll** đặt **TCP Port = 1433**,
   khởi động lại dịch vụ. (Bản Express mặc định dùng cổng động, phải đặt 1433.)

### 2. GlassFish 7

1. Tải GlassFish 7 tại https://glassfish.org/download, giải nén vào
   `C:\glassfish7`, đặt biến môi trường `GLASSFISH_HOME=C:\glassfish7`.
2. Chép **Microsoft JDBC Driver for SQL Server** (`mssql-jdbc-12.x.x.jre11.jar`)
   vào `C:\glassfish7\glassfish\domains\domain1\lib\`, rồi khởi động
   (hoặc `asadmin restart-domain`) GlassFish.
3. Tạo kết nối CSDL (JNDI `jdbc/FurnitureShop`, pool `FurnitureShopPool`),
   chọn 1 trong 2 cách:
   - **Script:** chạy `scripts\setup-glassfish.bat`
     (macOS/Linux: `bash scripts/setup-glassfish.sh`). Script hỏi mật khẩu `sa`
     hoặc đọc biến môi trường `DB_PASS` (`DB_USER`, `DB_HOST`, `DB_PORT` nếu
     khác mặc định). Thấy `ping-connection-pool executed successfully` là xong.
   - **NetBeans:** chép `furniture-ejb/src/main/setup/glassfish-resources.example.xml`
     thành `glassfish-resources.xml` cùng thư mục, sửa User / Password.
     File này đã nằm trong `.gitignore`.

### 3. Build và deploy

Bằng lệnh:

```bash
mvn clean package
asadmin deploy --force=true --name furniture furniture-ear/target/furniture-ear.ear
```

Bằng NetBeans: mở project cha `Furniture Shop (parent)` → **Clean and Build**
(khi GlassFish đang chạy thì chỉ **Build**) → chuột phải
**Furniture Shop - EAR** → **Run**.

Bằng VS Code: `Ctrl+Shift+P → Tasks: Run Task` → `1. Build`, `2. Deploy lên
GlassFish`, `3. Xem log GlassFish` (cần Extension Pack for Java).

Mở **http://localhost:8080/furniture**

| Tài khoản | Mật khẩu | Vai trò |
| --- | --- | --- |
| `Admin` | `Admin123` | Quản trị, vào `/admin` |
| `Staff` | `Staff123` | Nhân viên, vào `/admin` (không quản lý người dùng) |
| `User` | `User123` | Khách hàng |

Trước khi thử mua hàng: đăng nhập `User` thêm 1 địa chỉ mặc định; sản phẩm phải
còn tồn kho (kho cộng khi phiếu nhập được duyệt).

### 4. Cấu hình tùy chọn

Không cấu hình thì web vẫn chạy đầy đủ, chỉ tắt phần tương ứng.

| Phần | Cách bật | Khi chưa bật |
| --- | --- | --- |
| Tư vấn AI (F8, F13) | Biến môi trường `HOMENEST_AI_KEY` (key Gemini tạo ở https://aistudio.google.com), khởi động lại GlassFish. Tùy chọn JVM: `-Dhomenest.ai.baseUrl`, `-Dhomenest.ai.model` | Gợi ý theo bộ lọc, không gọi AI |
| Email (quên mật khẩu, lịch hẹn...) | JavaMail Session JNDI `mail/HomeNest` (Gmail App Password, thêm thuộc tính `mail-smtp-password` trong trang quản trị GlassFish :4848) | Nội dung email ghi vào `server.log` |
| VNPAY sandbox | JVM option `-Dhomenest.vnpay.tmnCode=...` và `-Dhomenest.vnpay.hashSecret=...` (đăng ký tại https://sandbox.vnpayment.vn/devreg/) | Chỉ thanh toán COD |
| Link trong email | Biến môi trường `HOMENEST_BASE_URL`, ví dụ `http://localhost:8080/furniture` | Lấy theo địa chỉ đang mở |
| Thư mục ảnh tải lên | Biến môi trường `HOMENEST_UPLOAD_DIR` | `C:\Users\<tên>\homenest-uploads` |

Key AI đặt bằng **biến môi trường**, không đặt bằng JVM option (GlassFish ghi
JVM option vào `server.log`). Thẻ test VNPAY: ngân hàng NCB, số thẻ
`9704198526191432198`, tên `NGUYEN VAN A`, ngày phát hành `07/15`, OTP `123456`.

## Quy tắc viết code

- **Chuẩn code Java CUSC:** đầu file có khối header `MAIN` (Filename, Purpose,
  Create date, Author, Version, Copyright); thụt lề bằng **Tab**; mỗi dòng
  **tối đa 80 ký tự**; mọi `if`/`for`/`while` có `{ }`; class và method có
  **Javadoc** (`@author`, `@param`, `@return`). Mẫu: `UserService`,
  `AdminUserServlet`.
- **Đặt tên:** class `PascalCase`, biến / method `camelCase`, hằng
  `UPPER_SNAKE_CASE`, bảng / cột CSDL `snake_case`.
- **Phân tầng:** nghiệp vụ và kiểm tra dữ liệu đặt ở `service/`; servlet chỉ
  nhận form, gọi service, redirect sau POST (PRG) và báo bằng flash. Lỗi nghiệp
  vụ ném `BusinessException("error.xxx")` với khóa i18n, không viết câu chữ.
- **Dùng lại hàm có sẵn** thay vì viết lại: `TextUtil`, `PhoneUtil`,
  `PageResult.fetch`, `CatalogUtil`, `HtmlUtil.clean`, `WebUtils`, `Uploads`,
  `AbstractAdminServlet`. Tồn kho chỉ đổi qua `ProductCatalog.adjustStock`.
- **Bảo mật:** mọi form POST có token `_csrf`; in dữ liệu người dùng bằng
  `<c:out>` (tham số `<fmt:param>` bọc `fn:escapeXml`); HTML bài viết lọc bằng
  `HtmlUtil.clean` cả lúc lưu và lúc hiển thị; mật khẩu băm BCrypt.
- **Không commit bí mật:** repo là public. Mật khẩu CSDL, key AI, mật khẩu SMTP,
  mã VNPAY chỉ đặt trong cấu hình máy / GlassFish.

### Đa ngôn ngữ VI | EN

Mọi chữ hiển thị lấy từ `furniture-web/src/main/resources/i18n/`:
`messages_vi.properties` và `messages_en.properties`. Thêm chữ mới thì thêm khóa
vào **cả 2 file**; trong JSP dùng `<fmt:message key="..."/>`, trong Java dùng
`I18n.t(req, "...")`. Khóa đặt theo dạng `<khu vực>.<tên>`
(`products.*`, `orders.*`, `error.*`, `flash.*`...). Ngôn ngữ lưu bằng cookie
`lang`, đổi qua `/lang?l=en`. Dữ liệu trong CSDL (tên sản phẩm, bài viết) không
tự dịch.

### Lưu ý kỹ thuật

- `BusinessException` có `rollback = true`: hàm chỉ đọc mà cần bắt lỗi để hiện
  lên trang phải đặt `@TransactionAttribute(SUPPORTS)`.
- Sau `UPDATE` / `DELETE` hàng loạt bằng JPQL, xóa cache EclipseLink:
  `em.getEntityManagerFactory().getCache().evict(TenEntity.class)`.
- Entity `Order` có tên JPQL là `Orders` (`ORDER` là từ khóa):
  `SELECT o FROM Orders o`.
- So sánh `BigDecimal` trong EL dùng `${x.signum() == 0}`, không dùng `== 0`.
- Ghép code: làm trên nhánh riêng và tạo Pull Request, không chép đè thư mục.

## Lỗi thường gặp

| Lỗi | Cách xử lý |
| --- | --- |
| GlassFish không kết nối được CSDL | Kiểm TCP/IP bật, cổng 1433, chế độ đăng nhập SQL, driver JDBC đã chép vào `domain1/lib` |
| Tạo 45 bảng vào `master` | Đã đổi tên CSDL cũ nhưng file `.mdf` vẫn tên cũ; xóa hẳn CSDL cũ rồi chạy lại `FurnitureShop.sql` |
| Clean and Build báo file `.jar` bị khóa | GlassFish đang chạy: chỉ Build, hoặc tắt GlassFish rồi Clean |
| `PKIX path building failed` khi gọi AI | `AiClient` đã tin cả kho chứng chỉ Windows; kiểm proxy / antivirus chèn chứng chỉ |
| Sau khi Run phải đăng nhập lại | Bình thường: deploy lại làm mất session cũ |
| Staff vào trang quản trị báo 403 *chưa được cấp chức năng* | Admin vào Người dùng → Sửa, tick chức năng cho Staff đó. CSDL tạo trước 20/12 thì tạo lại bằng `FurnitureShop.sql` + `SeedData.sql` |
| Lỗi `Invalid object name 'user_permissions'` | CSDL tạo trước 20/12: xóa CSDL cũ, chạy lại `FurnitureShop.sql` + `SeedData.sql` |

## Trước khi nộp bài / demo

1. Đổi `UNLIMITED_SPINS` trong
   `furniture-ejb/src/main/java/com/furniture/service/EventServiceLocal.java`
   về **`false`**, rồi Clean and Build lại (đang để `true` để thử vòng quay).
2. Xóa JVM option `-Dhomenest.ai.mock` trên máy demo nếu có.
3. Kiểm tra không có mật khẩu, key hay mã bí mật thật trong repo.
4. Đổi mật khẩu `sa` trên SQL Server (mật khẩu cũ còn trong lịch sử Git).
