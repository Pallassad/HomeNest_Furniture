# Kế hoạch: F9 Báo giá B2B (`quote_requests`, `quote_items`)

> Mục 0.1.1 số 6 của `CLAUDE.md`. Phụ trách: Huy, **đứng tên Nguyễn Ngọc Tường Vy** (header file mới: `Author : Nguyen Ngoc Tuong Vy`; file của người khác thêm khối `EDITn` kế tiếp với `ChangedSign : @vy`).
> Lập ngày 12/12/2026 trên nhánh `huy/f10-reviews`; **mục 9 đã chốt 12/12/2026** (Huy). **Làm SAU F10 Đánh giá (`docs/plans/f10-reviews.md`) và SAU F12 Bảo hành (`docs/plans/f12-warranty.md`)**:
> - F12 (đã chốt) thêm cột `order_items.warranty_months INT NOT NULL` **không DEFAULT** và sửa `OrderService.newItem` → `createFromQuote` của F9 **bắt buộc chụp cột này** (dùng chung `newItem`), nếu không INSERT `order_items` lỗi. F12 còn thêm trạng thái `CANCELLED` cho `warranty_claims` và hàm dùng chung kiểm nhân viên bận: không ảnh hưởng F9.
> - F10/F12 cùng sửa: 2 file i18n, `admin/_sidebar.jspf`, `TextUtil`, `FurnitureShop.sql`, `OrderService` → **đọc lại các file này lúc code, không chép theo kế hoạch**.
> - **Giữ đúng hợp đồng EJB `HomeNest_Spec.md` mục 6:** `OrderService.createFromQuote(Long quoteId)` và `QuoteService.createFromAppointment(Long appointmentId)` **không đổi chữ ký**.
> **CSDL (cập nhật 12/12/2026):** mọi thay đổi bảng / cột của F9 (mục 3) **đã chuyển sang PR CSDL `huy/db-f12-f9-f13` (`docs/plans/db-f12-f9-f13.md`)**, cùng với F12 và F13 Thu cũ đổi mới; PR làm ngay sau #3 F10, merge xong cả nhóm tạo lại CSDL 1 lần. **Coder F9 chỉ viết Java / JSP, không sửa `FurnitureShop.sql`, `SeedData.sql`.** `OrderService.newItem` đã có dòng chụp `warranty_months` (PR CSDL).

## 1. Mục tiêu & phạm vi

**Làm:**
- Form gửi yêu cầu báo giá `/quotes/new` (khách vãng lai hoặc đã đăng nhập): công ty, người liên hệ, SĐT, email, nhóm không gian, diện tích, ngân sách, yêu cầu chi tiết → `NEW`, mã `QR20261212-0001`, email xác nhận.
- Quản trị `/admin/quotes` (STAFF + ADMIN): tab trạng thái có số đếm, tìm; chi tiết: sửa thông tin yêu cầu (khi `NEW`), soạn dòng báo giá (biến thể, SL, đơn giá báo), gửi báo giá (`QUOTED`, `valid_until`, email kèm link có token), báo giá lại, từ chối yêu cầu (**bắt buộc lý do**), nhập địa chỉ giao + chuyển thành đơn (`CONVERTED`).
- Quy tắc **giảm sâu**: tổng giảm so với giá lẻ > 20 % thì chỉ ADMIN được gửi (STAFF bị chặn ở server).
- Khách xem báo giá và **Đồng ý / Từ chối** (lý do không bắt buộc): đã đăng nhập ở `/account/quotes` (lọc theo `user_id` session); khách vãng lai bằng link `/quotes/view?code=&t=` (token ngẫu nhiên, chỉ lưu SHA-256).
- Hết hạn: `QUOTED` quá `valid_until` → `EXPIRED` (EJB `@Schedule(persistent = false)` mỗi giờ + evict cache, vẫn kiểm khi đọc / khi đồng ý).
- `OrderService.createFromQuote(quoteId)` (file của Nhật, khối EDIT @vy, **giữ chữ ký**): đọc địa chỉ giao đã lưu trong báo giá, đơn `PENDING`, COD, giá theo báo giá, trừ kho qua `adjustStock`, chụp `warranty_months`; QuoteService ghi `order_id` + `CONVERTED` trong **cùng 1 transaction**.
- `QuoteService.createFromAppointment(appointmentId)` (**giữ chữ ký**): tạo yêu cầu `NEW` điền sẵn từ lịch khảo sát `HOME_VISIT` đã `COMPLETED` (nút *Tạo yêu cầu báo giá* đã có ở `/admin/appointments/view`), Staff bổ sung tên công ty / email ở form sửa của `/admin/quotes`.
- Menu: thay nút mẫu `common.businessQuotes` (sidebar) và `header.business` (header khách, máy tính + điện thoại) bằng link thật; thêm *Báo giá của tôi* vào `account/_nav.jspf`.

**KHÔNG làm (đợt này):**
- Xuất PDF báo giá, đính kèm file, chat / trao đổi qua lại trong báo giá.
- Thanh toán online / đặt cọc cho đơn B2B (chỉ COD).
- Phí giao tính riêng cho đơn B2B (giá báo đã gồm giao, phí giao 0).
- Khách tự nhập địa chỉ giao (Staff nhập lúc chuyển thành đơn).

**Vai trò:**
- Khách vãng lai: gửi yêu cầu, xem / đồng ý / từ chối bằng link token.
- Customer: như trên + *Báo giá của tôi* `/account/quotes`.
- Staff: mọi thao tác ở `/admin/quotes` trừ gửi báo giá giảm sâu.
- Admin: như Staff + gửi báo giá giảm sâu. `AuthFilter` **không đổi** (`/admin/*` đã chặn CUSTOMER; `/quotes/*` công khai; `/account/*` đã bắt đăng nhập).

## 2. Danh sách chức năng (user story)

| # | Ai | Muốn làm gì | Tiêu chí hoàn thành |
| --- | --- | --- | --- |
| 1 | Khách vãng lai / Customer | Gửi yêu cầu báo giá ở `/quotes/new` | Lưu `NEW`, mã `QR…`, `user_id` = id session hoặc NULL; flash có mã; email xác nhận (không có link); sai ô nào báo đúng ô đó |
| 2 | Customer | Xem *Báo giá của tôi* | `/account/quotes` chỉ liệt kê báo giá có `user_id` = mình; mở id của người khác → "Không tìm thấy" |
| 3 | Staff | Xem danh sách, lọc theo trạng thái, tìm | Tab NEW / QUOTED / ACCEPTED / CONVERTED / REJECTED / EXPIRED + Tất cả, có số đếm; tìm theo mã, công ty, người liên hệ, email, SĐT |
| 4 | Staff | Sửa thông tin yêu cầu khi `NEW` | Cùng quy tắc ô như form khách; dùng để bổ sung công ty / email cho yêu cầu tạo từ lịch hẹn |
| 5 | Staff | Soạn dòng báo giá cho yêu cầu NEW | Thêm / xóa dòng (biến thể đang bán, SL 1–9999, giá 1..giá lẻ); không trùng biến thể; tối đa 30 dòng; thấy tổng giá lẻ, tổng báo, % giảm |
| 6 | Staff | Gửi báo giá | `NEW → QUOTED`, ghi `staff_id`, `quoted_total` (= tổng dòng, server tính), `valid_until`, token mới; email có link xem. Chưa có email → `error.quote.emailMissing` |
| 7 | Staff / Admin | Gửi báo giá giảm > 20 % | STAFF: báo `error.quote.needsAdmin`, không đổi gì; ADMIN: gửi được |
| 8 | Khách (đăng nhập hoặc link) | Đồng ý / Từ chối báo giá QUOTED còn hạn | `ACCEPTED` / `REJECTED` (+ lý do nếu khách nhập); báo giá đã bị sửa / hết hạn trong lúc mở trang → báo lỗi, không đổi; email báo nhân viên phụ trách |
| 9 | Hệ thống | Hết hạn báo giá | `QUOTED` có `valid_until < hôm nay` → `EXPIRED` (timer mỗi giờ); trang hiện "Hết hạn" ngay cả khi timer chưa chạy |
| 10 | Staff | Báo giá lại | Từ QUOTED / EXPIRED / REJECTED (đã từng báo giá) → `NEW`, xóa token (link cũ hết hiệu lực) và `reject_reason`, sửa dòng rồi gửi lại |
| 11 | Staff | Từ chối yêu cầu NEW | Bắt buộc lý do (≤ 500) → `REJECTED`, lưu `reject_reason`, email báo khách kèm lý do |
| 12 | Staff | Chuyển báo giá ACCEPTED thành đơn | Nhập người nhận, SĐT, tỉnh, địa chỉ chi tiết (lưu vào báo giá) → đơn `PENDING` COD, giá theo báo giá, kho giảm, `order_id` ghi, `CONVERTED`; thiếu kho → lỗi, không đổi gì (kể cả địa chỉ); khách vãng lai được gắn tài khoản qua `findOrCreateCustomer` |
| 13 | Staff | Tạo yêu cầu từ lịch khảo sát tại nhà đã hoàn tất | Nút ở `/admin/appointments/view` tạo ngay `NEW` điền sẵn (liên hệ, SĐT, không gian, yêu cầu, địa chỉ giao gợi ý = địa chỉ khảo sát, email nếu khách có tài khoản); mỗi lịch tối đa 1 báo giá (đã có thì hiện link tới báo giá) |
| 14 | Staff | Tạo yêu cầu thủ công (khách gọi điện) | Form `/admin/quotes/new`, cùng hàm `submit` |

## 3. CSDL

**Dùng lại:** `quote_requests`, `quote_items` (đủ CHECK: `ck_qr_status`, `ck_qr_quoted`, `ck_qr_convert`, `ck_qr_group`, `ck_qr_area`, `ck_qr_budget`, `ck_qi_qty`, `ck_qi_price`, `uq_qi_line`, `uq_qr_code`, `ux_qr_order`), `orders`, `order_items` (có `warranty_months` NOT NULL sau F12), `appointments`, `users`.

**Lưu ý ràng buộc có sẵn:**
- `ck_qr_quoted`: trạng thái khác `NEW` / `REJECTED` bắt buộc `staff_id`, `quoted_total`, `valid_until` khác NULL → `send` gán cả 3 trước `flush`. `reopen` về `NEW` giữ nguyên 3 cột (không vi phạm).
- `ck_qr_convert`: `CONVERTED` ⇔ `order_id` khác NULL → gán `order` và `status` trong cùng 1 lần flush (JPA ghi 1 câu UPDATE).
- `orders.shipping_zone_id` cho phép NULL; `ck_orders_total`: `total = subtotal - discount + shipping_fee`.

**Thay đổi — ĐÃ LÀM ở PR CSDL `huy/db-f12-f9-f13` (`docs/plans/db-f12-f9-f13.md`), giữ lại để đối chiếu:**
1. Trong `CREATE TABLE [dbo].[quote_requests]`:
   - **Nới** `[email] [varchar](255) NOT NULL` thành `[email] [varchar](255) NULL` — để `createFromAppointment(appointmentId)` giữ chữ ký khi lịch hẹn là của khách vãng lai (bảng `appointments` không có email). Ràng buộc bù ở mục 2 (`ck_qr_email`).
   - Thêm sau `[order_id]`:
   ```sql
   	[appointment_id] [bigint] NULL,
   	[access_token] [char](64) NULL,
   	[reject_reason] [nvarchar](500) NULL,
   	[receiver_name] [nvarchar](100) NULL,
   	[receiver_phone] [varchar](15) NULL,
   	[province] [nvarchar](100) NULL,
   	[shipping_address] [nvarchar](400) NULL,
   ```
   - `access_token` = SHA-256 hex chữ thường của token gửi qua email; NULL khi chưa gửi / đã báo giá lại.
   - 4 cột giao hàng khớp cột `orders.receiver_name` (100), `receiver_phone` (15), `province` (100); `shipping_address` ở báo giá là **địa chỉ chi tiết** (số nhà, đường, phường) tối đa 400, khi tạo đơn ghép `chi tiết + ", " + tỉnh` vào `orders.shipping_address` (500).
2. Cạnh các CHECK `ck_qr_*`:
   ```sql
   ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [ck_qr_email] CHECK  (([email] IS NOT NULL OR [status]='NEW' OR [status]='REJECTED'))
   GO
   ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [ck_qr_email]
   GO
   ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [ck_qr_delivery] CHECK  (([status]<>'CONVERTED' OR [receiver_name] IS NOT NULL AND [receiver_phone] IS NOT NULL AND [province] IS NOT NULL AND [shipping_address] IS NOT NULL))
   GO
   ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [ck_qr_delivery]
   GO
   ```
   (`reject_reason` không có CHECK vì khách từ chối không bắt buộc lý do; Staff bắt buộc, kiểm ở EJB.)
3. Cạnh các FK `fk_qr_*`:
   ```sql
   ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [fk_qr_appt] FOREIGN KEY([appointment_id])
   REFERENCES [dbo].[appointments] ([id])
   GO
   ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [fk_qr_appt]
   GO
   ```
4. Cạnh index `ux_qr_order`:
   ```sql
   CREATE UNIQUE NONCLUSTERED INDEX [ux_qr_appt] ON [dbo].[quote_requests]
   ([appointment_id] ASC) WHERE ([appointment_id] IS NOT NULL)
   GO
   CREATE NONCLUSTERED INDEX [ix_qr_status] ON [dbo].[quote_requests]
   ([status] ASC, [valid_until] ASC)
   GO
   CREATE NONCLUSTERED INDEX [ix_qr_user] ON [dbo].[quote_requests]
   ([user_id] ASC) WHERE ([user_id] IS NOT NULL)
   GO
   ```
- F9 không thêm bảng. CSDL đã tạo lại sau PR CSDL (tổng 44 bảng gồm 3 bảng thu cũ).
- Dữ liệu mẫu: không thêm (kịch bản kiểm thử tự tạo qua giao diện).

## 4. Luồng dữ liệu

```
Khách:  Trình duyệt ─► LocaleFilter ─► CsrfFilter (POST) ─► (AuthFilter chỉ với /account/*)
  GET/POST /quotes/new ─► QuoteServlet ─► QuoteService.submit(form, userIdOrNull)
        ─► em.persist(QuoteRequest NEW) ─► servlet: QuoteMail.received ─► redirect + flash
  GET /quotes/view?code=&t= ─► QuoteService.findByToken(code, t) ─► quote/view.jsp (include quote/_detail.jspf)
  POST /quotes/respond (code, t, stamp, decision, reason) ─► QuoteService.respondByToken(...)
        ─► khóa dòng ─► ACCEPTED/REJECTED ─► QuoteMail.responded (gửi staff) ─► redirect /quotes/view
  /account/quotes[/view|/respond] ─► AccountQuoteServlet ─► listMine / findMine / respondMine (userId từ session)

Staff:  /admin/quotes/* ─► AdminQuoteServlet (extends AbstractAdminServlet)
  POST /update ─► update(id, form)              (NEW: sửa thông tin yêu cầu)
  POST /lines  ─► saveLines(id, lines)          (NEW)
  POST /send   ─► send(id, validUntil, actor) ─► trả token thô ─► QuoteMail.quoted(link)
  POST /decline ─► decline(id, reason) ─► QuoteMail.declined
  POST /convert ─► QuoteService.convert(id, QuoteDelivery d)
        ├─ khóa QuoteRequest (PESSIMISTIC_WRITE), kiểm ACCEPTED, kiểm + GHI 4 cột giao hàng vào báo giá
        ├─ user NULL → UserService.findOrCreateCustomer(email, contact, phone) → q.setUser
        ├─ em.flush()
        ├─ OrderService.createFromQuote(quoteId)   (chữ ký giữ nguyên, cùng transaction REQUIRED)
        │     ├─ đọc QuoteRequest (cùng persistence context): user, 4 cột giao hàng, items
        │     ├─ dựng Order PENDING/COD, newItem(o, variant, qty, giáBáo) (chụp warranty_months)
        │     ├─ persist + flush ─► ProductCatalog.adjustStock(variantId, -qty) từng dòng
        │     └─ trả Order
        └─ q.setOrder(o); q.setStatus(CONVERTED); flush ─► QuoteMail.converted
Timer:  @Schedule(minute = "5", hour = "*", persistent = false) QuoteService.expireOverdue()
        ─► UPDATE hàng loạt QUOTED → EXPIRED ─► getCache().evict(QuoteRequest.class)
F11:    /admin/appointments/view (COMPLETED + HOME_VISIT) ─► POST /admin/appointments/quote (có sẵn)
        ─► AppointmentService.requestQuote(id) (có sẵn) ─► QuoteService.createFromAppointment(appointmentId)
        ─► NEW điền sẵn ─► view lịch hẹn hiện link "Xem báo giá QR…" ─► Staff bổ sung ở /admin/quotes/view
```

| Method | URL | Quyền | Việc |
| --- | --- | --- | --- |
| GET | `/quotes/new` | Mọi người | Form gửi yêu cầu (đăng nhập thì điền sẵn họ tên, email, SĐT) |
| POST | `/quotes/new` | Mọi người | `submit` → flash `quotes.flash.submitted` → redirect: đã đăng nhập `/account/quotes/view?id=`, vãng lai `/quotes/new` |
| GET | `/quotes/view?code=&t=` | Có link token | Xem báo giá; sai code / token → trang "Không tìm thấy" (cùng 1 câu) |
| POST | `/quotes/respond` | Có link token | `code`, `t`, `stamp`, `decision=accept|reject`, `reason` (tùy chọn) |
| GET | `/account/quotes` | Đăng nhập | Danh sách của tôi, phân trang 10 |
| GET | `/account/quotes/view?id=` | Đăng nhập, chủ báo giá | Chi tiết |
| POST | `/account/quotes/respond` | Đăng nhập, chủ báo giá | `id`, `stamp`, `decision`, `reason` |
| GET | `/admin/quotes?status=&q=&page=` | STAFF, ADMIN | Danh sách + tab đếm |
| GET | `/admin/quotes/view?id=` | STAFF, ADMIN | Chi tiết + form sửa thông tin (NEW) + soạn dòng + các nút theo trạng thái |
| GET | `/admin/quotes/new` | STAFF, ADMIN | Form tạo yêu cầu thủ công |
| POST | `/admin/quotes/create` | STAFF, ADMIN | `submit(form, null)` |
| POST | `/admin/quotes/update` | STAFF, ADMIN | Sửa thông tin yêu cầu (NEW) |
| POST | `/admin/quotes/lines` | STAFF, ADMIN | Lưu dòng (mảng `variantId[]`, `qty[]`, `unitPrice[]`) |
| POST | `/admin/quotes/send` | STAFF (≤ 20 %), ADMIN | Gửi báo giá, `validUntil` |
| POST | `/admin/quotes/reopen` | STAFF, ADMIN | Báo giá lại → NEW |
| POST | `/admin/quotes/decline` | STAFF, ADMIN | NEW → REJECTED, `reason` bắt buộc |
| POST | `/admin/quotes/convert` | STAFF, ADMIN | `receiverName`, `receiverPhone`, `province`, `shippingAddress` → chuyển thành đơn |
| POST | `/admin/appointments/quote` | STAFF, ADMIN | **Có sẵn** (F11), chỉ đổi flash dùng mã báo giá |

## 5. Logic nghiệp vụ

### 5.1 Gửi / sửa yêu cầu (`submit`, `update`) — DTO `QuoteForm`

| Ô | Quy tắc | Khóa lỗi |
| --- | --- | --- |
| `companyName` | `trimToNull`, bắt buộc, ≤ 200 | `error.quote.company` |
| `contactName` | bắt buộc, ≤ 100 | `error.quote.contact` |
| `phone` | `PhoneUtil.normalize` → rỗng: `error.phone.required`; `!PhoneUtil.isValid`: `error.phone.format` | có sẵn |
| `email` | bắt buộc (`error.email.required`), `TextUtil.isEmail` + ≤ `TextUtil.MAX_EMAIL` (`error.email.format`); lưu chữ thường | có sẵn |
| `spaceGroup` | `CatalogUtil.isOneOf(Set.of("HOME","OFFICE","RESTAURANT"), v)` | `error.quote.spaceGroup` |
| `area` | không bắt buộc; `new BigDecimal` sau khi thay `,` bằng `.`; 1–100000, làm tròn 1 số lẻ | `error.quote.area` |
| `budget` | không bắt buộc; `CatalogUtil.parseMoney`, > 0 | `error.quote.budget` |
| `requirement` | bắt buộc, ≤ 4000 | `error.quote.requirement` |

- Gom lỗi vào `Map` rồi ném `BusinessException` nhiều ô (như `UserService`), servlet dùng `I18n.showErrors(req, e)`. Hàm kiểm dùng chung: private `apply(QuoteRequest q, QuoteForm f)` cho cả `submit` và `update` (form khách và form Staff đều bắt buộc email, nên chỉ yêu cầu tạo từ lịch hẹn mới có email NULL).
- `submit`: `code = ShopUtil.nextCode(em, "QuoteRequest", "QR")`; `status = NEW`; `user` = `em.getReference(User.class, userIdOrNull)` nếu có.
- `update(id, form)`: khóa dòng, chỉ `NEW` (khác → `error.quote.badStatus`), gọi `apply`.
- Chống spam (servlet `QuoteServlet`): ô ẩn `website` (honeypot) có giá trị thì giả vờ thành công, không lưu; session attribute `quoteLastAt` — gửi lần 2 trong 60 giây → `error.quote.tooFast`.

### 5.2 Tạo từ lịch hẹn (`createFromAppointment(Long appointmentId)`, **giữ chữ ký**)
- `em.find(Appointment.class, appointmentId, PESSIMISTIC_WRITE)`; null / không `HOME_VISIT` / không `COMPLETED` → `error.appt.quoteNotAllowed` (có sẵn; `AppointmentService.requestQuote` đã kiểm, kiểm lại vì đây là hợp đồng công khai). Đã có báo giá (`findByAppointment` khác null) → `error.quote.apptUsed`.
- Điền sẵn từ cột NOT NULL của `quote_requests`:

| Cột | Lấy từ | Ghi chú |
| --- | --- | --- |
| `company_name` (NOT NULL) | `a.contactName` | Tạm thời, Staff sửa ở form `update`. Khách hộ gia đình thì giữ tên người |
| `contact_name`, `phone` | `a.contactName`, `a.phone` | Đều NOT NULL ở `appointments` |
| `email` (đã nới NULL) | `a.user.email` nếu có tài khoản, ngược lại NULL | `ck_qr_email` buộc phải có trước khi gửi báo giá |
| `space_group` (NOT NULL) | `a.spaceGroup`, NULL thì `HOME` | Staff sửa nếu sai |
| `requirement` (NOT NULL) | `a.note`, NULL thì `a.visitAddress` | Dữ liệu, không phải chữ giao diện |
| `user_id` | `a.user` | |
| `appointment_id` | `a` | |
| `receiver_name`, `receiver_phone`, `shipping_address` | `a.contactName`, `a.phone`, `a.visitAddress` (cắt 400) | Gợi ý cho form chuyển đơn; `province` để NULL (địa chỉ khảo sát là chữ tự do) |

- `code = ShopUtil.nextCode(...)`, `status = NEW`, `persist`, `flush()` trong try: `PersistenceException` → `error.quote.apptUsed` (bắt trùng song song nhờ `ux_qr_appt`).
- `AppointmentService.requestQuote` và `case "/quote"` của `AdminAppointmentServlet` **giữ nguyên**, chỉ sửa flash dùng `q.getCode()` thay `q.getId()`; view lịch hẹn hiện link sang báo giá.
- Kết luận: **giữ được chữ ký** nhờ nới `email` thành NULL + `ck_qr_email`; không cần câu hỏi mới.

### 5.3 Soạn dòng (`saveLines(id, List<QuoteLine>)`) — chỉ khi `NEW`
- Khóa dòng; khác `NEW` → `error.quote.badStatus` (`{0}` = mã).
- Bỏ dòng hoàn toàn trống; mỗi dòng: biến thể `productCatalog.findVariant` khác null và `status = ACTIVE` (`error.quote.variant`), SL `CatalogUtil.parseInt` 1–9999 (`error.quote.qty`), đơn giá `parseMoney` > 0 và ≤ `variant.price` (`error.quote.price`); trùng biến thể → `error.quote.duplicate`; > 30 dòng → `error.quote.tooManyLines`. Lỗi theo dòng: khóa ô `line{i}` (như form phiếu nhập).
- Thay toàn bộ `items` (`orphanRemoval` có sẵn): `q.getItems().clear(); em.flush();` rồi thêm mới (tránh vướng `uq_qi_line`).
- Không lưu `quoted_total` ở bước này.

### 5.4 Gửi báo giá (`String send(id, validUntil, actor)`)
- Khóa dòng; khác `NEW` → `error.quote.badStatus`; `email == null` → `error.quote.emailMissing` (yêu cầu tạo từ lịch hẹn của khách vãng lai); không có dòng → `error.quote.noLines`.
- `validUntil`: `LocalDate.parse` (sai → `error.quote.validUntil`), trong `[hôm nay + 1, hôm nay + 90]`; form mặc định hôm nay + 14.
- `retail = Σ qty × variant.price` (giá hiện tại), `total = Σ qty × unitPrice`; `percent = (retail − total) × 100 / retail`. `percent > QuoteServiceLocal.DEEP_DISCOUNT_PERCENT (20)` và `!actor.isAdmin()` → `BusinessException("error.quote.needsAdmin", percent)`.
- Gán `staff = em.getReference(User, actor.getId())`, `quotedTotal = total`, `validUntil`, `status = QUOTED`, `rejectReason = null`; token: `TextUtil.randomToken(32)` → lưu `TextUtil.sha256(token)` vào `accessToken`; trả token thô cho servlet dựng link `WebUtils.baseUrl(req) + "/quotes/view?code=" + code + "&t=" + token`.

### 5.5 Khách trả lời (`respondMine(id, userId, stamp, accept, reason)`, `respondByToken(code, token, stamp, accept, reason)` → chung `private respond(q, stamp, accept, reason)`)
- Tìm: `respondMine` lọc `q.user.id = :userId`; `respondByToken` tìm theo `code` rồi so `MessageDigest.isEqual(sha256(token), accessToken)`; không khớp → `error.quote.notFound` (cùng 1 câu cho mọi trường hợp sai).
- Khóa dòng (PESSIMISTIC_WRITE) **sau** khi tìm được id.
- `stamp` = `updatedAt` dạng epoch milli ở ô ẩn; khác → `error.quote.changed`.
- Khác `QUOTED` → `error.quote.badStatus`; `validUntil < hôm nay` → `error.quote.expired` (không tự đổi sang EXPIRED ở đây vì `BusinessException` rollback; timer sẽ đổi).
- Đồng ý → `ACCEPTED`. Từ chối → `REJECTED`, `rejectReason = trimToNull(reason)` (**không bắt buộc**, ≤ 500 → `error.quote.reasonTooLong`). Servlet gửi `QuoteMail.responded` cho `q.staff.email`.

### 5.6 Hết hạn — timer + kiểm khi đọc (đã chốt)
- `@Schedule(hour = "*", minute = "5", persistent = false)` trên `public void expireOverdue()` trong `QuoteService` (**không** khai báo trong interface Local). `persistent = false`: GlassFish không cần bảng timer (`__TimerPool`), không chạy bù khi khởi động.
- Thân: `em.createQuery("UPDATE QuoteRequest q SET q.status = 'EXPIRED', q.updatedAt = :now WHERE q.status = 'QUOTED' AND q.validUntil < :today")` → `executeUpdate()` → **`em.getEntityManagerFactory().getCache().evict(QuoteRequest.class)`** (CLAUDE.md 5.3: UPDATE hàng loạt không cập nhật cache EclipseLink).
- Kiểm khi đọc: entity `isOverdue()` = `QUOTED` và `validUntil < hôm nay`; `getDisplayStatus()` = `EXPIRED` nếu `isOverdue()`, ngược lại `status`. JSP luôn dùng `displayStatus`; nút Đồng ý chỉ hiện khi `status == 'QUOTED' and not q.overdue`. Kiểm khi đồng ý: mục 5.5.
- `ACCEPTED` **không** hết hạn.

### 5.7 Báo giá lại / Staff từ chối yêu cầu
- `reopen(id)`: từ `QUOTED`, `EXPIRED`, hoặc `REJECTED` có `staff != null` → `NEW`, `accessToken = null`, `rejectReason = null`. Khác → `error.quote.badStatus`.
- `decline(id, reason)`: chỉ `NEW`; `reason` **bắt buộc**, ≤ 500 (`error.quote.reasonRequired` / `error.quote.reasonTooLong`, ô `reason`) → `REJECTED`, lưu `rejectReason`. Servlet gửi `QuoteMail.declined` kèm lý do (bỏ qua nếu `email` NULL).
- Trang khách / quản trị hiện `rejectReason` khi có (nhãn `quotes.view.rejectReason`).

### 5.8 Chuyển thành đơn (`QuoteService.convert(id, QuoteDelivery d)` + `OrderService.createFromQuote(quoteId)` giữ chữ ký)
- `QuoteService.convert` (REQUIRED):
  1. Khóa dòng; khác `ACCEPTED` → `error.quote.badStatus`.
  2. Kiểm `d` (tên ô form): `receiverName` bắt buộc ≤ 100 (`error.quote.receiver`), `receiverPhone` qua `PhoneUtil` (`error.phone.required` / `error.phone.format`), `province` `VnAdmin.isProvince` (`error.quote.province`), `shippingAddress` bắt buộc ≤ 400 (`error.quote.address`).
  3. Ghi 4 cột giao hàng vào `q`.
  4. `q.getUser() == null` → `q.setUser(userService.findOrCreateCustomer(q.getEmail(), q.getContactName(), q.getPhone()))`.
  5. `em.flush();` rồi `Order o = orderService.createFromQuote(q.getId());`
  6. `q.setOrder(o); q.setStatus(CONVERTED); em.flush();`
- `OrderService.createFromQuote(Long quoteId)` (Nhật, khối EDIT @vy; **chữ ký giữ nguyên** như `OrderServiceLocal` hiện tại):
  - `QuoteRequest q = em.find(QuoteRequest.class, quoteId)` (cùng persistence context nên thấy `user` và địa chỉ vừa ghi); null, khác `ACCEPTED`, `user == null` hoặc thiếu 1 trong 4 cột giao hàng → `error.quote.badStatus` (`{0}` = mã, `null` thì chuỗi rỗng).
  - Mỗi `QuoteItem`: biến thể phải `ACTIVE` (không → `error.checkout.unavailable` với SKU, khóa có sẵn).
  - `Order`: `code = ShopUtil.nextCode(em, "Orders", "OD")` (giống `placeOrder`; tên entity của `Order` là `Orders`), `user = q.getUser()`, `PENDING`, `COD`, `receiverName = q.receiverName`, `receiverPhone = q.receiverPhone`, `province = q.province`, `shippingAddress = q.shippingAddress + ", " + q.province`, `shippingZone = null`, `subtotal = Σ qty × unitPrice` (= `quotedTotal`), `discount = 0`, `shippingFee = 0`, `total = subtotal`, `note = "B2B " + q.getCode()`.
  - Dòng đơn: **tách `newItem`** thành `newItem(Order o, ProductVariant v, int qty, BigDecimal unitPrice)` (giữ phần chụp tên, `variantDesc`, SKU và **`warrantyMonths` của F12** — bắt buộc vì cột NOT NULL không DEFAULT); `placeOrder` gọi `newItem(o, c.getVariant(), c.getQty(), c.getVariant().getPrice())`.
  - `em.persist(o); em.flush();` rồi `productCatalog.adjustStock(v.getId(), -qty)` từng dòng (thiếu kho → `error.stock.notEnough`, cả transaction rollback: báo giá vẫn `ACCEPTED`, 4 cột giao hàng không lưu; servlet giữ lại giá trị form); `em.flush(); return o;`.
  - Không tạo `payments`; luồng COD có sẵn tự ghi SUCCESS khi `deliver`.
- QuoteService (không phải OrderService) ghi `order_id` + `CONVERTED` (mỗi nhóm chỉ ghi bảng của mình), vẫn cùng 1 transaction. Reporter sửa câu ở `CLAUDE.md` 5.1 số 3.

### 5.9 Trường hợp biên

| Trường hợp | Xử lý |
| --- | --- |
| Khách vãng lai dùng email trùng tài khoản đã có (kể cả bị khóa) | `findOrCreateCustomer` trả tài khoản đó; đơn gắn vào tài khoản ấy |
| Yêu cầu tạo từ lịch hẹn của khách vãng lai (email NULL) | Nhãn cảnh báo `quotes.admin.needEmail` ở view; nút Gửi bị chặn ở EJB (`error.quote.emailMissing`) tới khi Staff bổ sung email qua form sửa; Staff vẫn từ chối được (không gửi email) |
| Khách đăng nhập mở link token của báo giá vãng lai | Xem / trả lời được bằng token; không tự gắn `user_id` |
| Staff báo giá lại trong lúc khách đang mở trang | `stamp` khác → `error.quote.changed` (hoặc `quotes.notFound` vì token đã xóa) |
| 2 Staff cùng bấm Chuyển thành đơn | Khóa dòng: người sau thấy `CONVERTED` → `error.quote.badStatus` |
| Biến thể ngừng bán sau khi báo giá | Chuyển đơn báo `error.checkout.unavailable` (SKU); Staff báo giá lại |
| Giá lẻ đổi sau khi báo giá | Không ảnh hưởng (đơn dùng `unit_price` của báo giá); % giảm chỉ kiểm lúc gửi |
| 2 yêu cầu gửi cùng giây → trùng `code` | `uq_qr_code` báo lỗi; giống `placeOrder` hiện tại, chấp nhận (ghi rủi ro) |
| Lịch hẹn đã có báo giá | View lịch hẹn hiện link `quotes.fromAppt.view`; POST `/admin/appointments/quote` lần nữa → `error.quote.apptUsed` |
| Lỗi gửi email | Email gửi ở servlet **sau** khi EJB commit, `MailService` chỉ ghi log → không ảnh hưởng dữ liệu |

### 5.10 Giao dịch / đồng thời
- Mọi method ghi: `REQUIRED`. Hàm đọc mà servlet bắt lỗi để hiện trang (`findByToken`) đặt `@TransactionAttribute(SUPPORTS)` (CLAUDE.md 5.3: `BusinessException` rollback = true).
- `convert` gọi chéo `UserService`, `OrderService`, `ProductCatalog`: bên nào ném `BusinessException` → cả transaction hủy; **không `catch` rồi đi tiếp**.
- `AppointmentService.requestQuote` → `QuoteService.createFromAppointment` cùng transaction: lỗi `error.quote.apptUsed` rollback cả 2, `AdminAppointmentServlet` đã bắt và flash.
- Khóa dòng `quote_requests` bằng `em.find(QuoteRequest.class, id, LockModeType.PESSIMISTIC_WRITE)` trong `update`, `saveLines`, `send`, `reopen`, `decline`, `respond`, `convert` (bảng không có cột `version`).

## 6. Bảo mật & rủi ro

- **IDOR:** `/account/quotes*` luôn lọc `user_id = SessionUser.getId()`; servlet không nhận `userId` từ tham số. Link vãng lai cần cả `code` và `t`; token 32 byte `SecureRandom` (base64url), CSDL chỉ lưu SHA-256, so sánh `MessageDigest.isEqual`. Mọi trường hợp sai trả cùng 1 câu `error.quote.notFound`.
- **Rò token:** trang `/quotes/view` có `<meta name="referrer" content="no-referrer">`; không ghi token vào log; báo giá lại xóa token cũ.
- **CSRF:** mọi POST có `_csrf` (khách vãng lai cũng có session nên `CsrfFilter` chạy bình thường).
- **Phân quyền:** chặn giảm sâu ở **EJB** (`send` nhận `SessionUser actor`), JSP chỉ ẩn / ghi chú. `/admin/quotes` không thêm vào `adminOnly` của `AuthFilter`.
- **XSS:** mọi chữ người dùng nhập (công ty, liên hệ, yêu cầu, lý do từ chối, địa chỉ giao, tên sản phẩm) in bằng `<c:out>`; `requirement`, `rejectReason` xuống dòng dùng CSS `white-space: pre-line`. Tham số `<fmt:param>` là chữ người nhập phải bọc `fn:escapeXml` (CLAUDE.md 5.3). Email: `MailHtml.escape` cho mọi giá trị (lý do từ chối nằm trong email).
- **Link email:** gốc lấy từ `HOMENEST_BASE_URL` (chuyển `baseUrl` của `ForgotPasswordServlet` thành `WebUtils.baseUrl(req)` dùng chung), chống giả header `Host`.
- **Spam form công khai:** honeypot + giới hạn 60 giây / phiên.
- **Ràng buộc CSDL:** `ck_qr_quoted`, `ck_qr_convert`, `ck_qr_email`, `ck_qr_delivery`, `uq_qi_line` (xóa dòng cũ + `flush` trước khi thêm), `ux_qr_appt`, `ux_qr_order`.
- **Ảnh hưởng thành viên khác:** `OrderService` (Nhật: viết thân `createFromQuote`, tách `newItem`; **không đổi interface**); `AdminAppointmentServlet` (Huy F11: đổi 1 dòng flash + đặt `quote` cho view), `admin/appointments/view.jsp`, `UserService` + `ForgotPasswordServlet` (Huy F1, chỉ chuyển hàm dùng chung); `site-header.jspf`, `account/_nav.jspf`, `_sidebar.jspf`, 2 file i18n, `TextUtil`, `FurnitureShop.sql` (chung). Ghi nhật ký `CLAUDE.md`, báo Nhật.

## 7. Danh sách việc cho homenest-coder (theo thứ tự)

| # | File (tạo mới / sửa) | Việc cần làm | Phụ thuộc |
| --- | --- | --- | --- |
| 1 | — | **Kiểm PR CSDL `huy/db-f12-f9-f13` (`docs/plans/db-f12-f9-f13.md`) đã merge vào `main` và CSDL trên máy đã tạo lại** (có `quote_requests.appointment_id`, `access_token`, 4 cột giao hàng, `reject_reason`, `email` NULL, `ck_qr_email`). Chưa đủ thì dừng, báo người dùng. **Không sửa SQL** | PR CSDL, F12 xong |
| 2 | Sửa `furniture-ejb/.../entity/QuoteRequest.java` | Khối EDIT1 @vy. `email` bỏ `nullable = false`. Hằng `NEW, QUOTED, ACCEPTED, REJECTED, EXPIRED, CONVERTED`; trường `@ManyToOne(fetch = LAZY) @JoinColumn(name = "appointment_id") Appointment appointment`, `accessToken` (64), `rejectReason` (500), `receiverName` (100), `receiverPhone` (15), `province` (100), `shippingAddress` (400) + getter/setter; `getItemsTotal()`, `getRetailTotal()`, `getDiscountPercent()` (int, retail 0 → 0), `isOverdue()`, `getDisplayStatus()`, `getStamp()` (epoch milli của `updatedAt`), `getCreatedAtText()`, `getValidUntilText()` (`dd/MM/yyyy`). Named query `QuoteRequest.findByCode`, `QuoteRequest.findByAppointment`. Javadoc đủ | 1 |
| 3 | Sửa `furniture-ejb/.../entity/QuoteItem.java` | EDIT1 @vy: `getLineTotal()` (`unitPrice × qty`), `getRetailPrice()` (`variant.getPrice()`) | 2 |
| 4 | Sửa `furniture-ejb/.../util/TextUtil.java` | Thêm `public static String randomToken(int bytes)` và `public static String sha256(String s)` (chuyển nguyên từ `UserService`, `SecureRandom` hằng `static final`) | **Đọc lại file lúc code** (F10 vừa thêm `maskName`) |
| 5 | Sửa `furniture-ejb/.../service/UserService.java` | EDIT @vy: bỏ 2 hàm private `randomToken`, `sha256`, gọi bản trong `TextUtil`. Không đổi gì khác | 4 |
| 6 | Tạo `furniture-ejb/.../dto/QuoteForm.java`, `QuoteLine.java`, `QuoteDelivery.java` | `QuoteForm`: `companyName, contactName, phone, email, spaceGroup, area, budget, requirement` (String) + `normalize()` + `static QuoteForm from(QuoteRequest q)` (điền form sửa); `QuoteLine(Long variantId, String qty, String unitPrice)` (servlet tự dựng danh sách từ mảng tham số); `QuoteDelivery`: `receiverName, receiverPhone, province, shippingAddress` + `normalize()` + `static from(QuoteRequest q)` (điền sẵn form chuyển đơn). Tất cả `Serializable` | — |
| 7 | Sửa `furniture-ejb/.../service/OrderService.java` (Nhật) | Khối EDIT mới @vy. **Không sửa `OrderServiceLocal`.** Viết thân `createFromQuote(Long quoteId)` theo mục 5.8 (Javadoc bỏ "TODO"); tách `newItem(Order, ProductVariant, int, BigDecimal)` giữ dòng chụp `warrantyMonths` của F12, sửa chỗ `placeOrder` gọi. Không sửa chỗ khác. **Build được sau bước này** | 2, PR CSDL (dòng chụp `warrantyMonths` có sẵn trong `newItem`). **Đọc lại file lúc code** |
| 8 | Sửa `furniture-ejb/.../service/QuoteServiceLocal.java` | Header EDIT1 @vy. Hằng `DEEP_DISCOUNT_PERCENT = 20`, `MAX_LINES = 30`, `MAX_VALID_DAYS = 90`, `DEFAULT_VALID_DAYS = 14`, `MAX_REASON = 500`. Giữ nguyên `QuoteRequest createFromAppointment(Long appointmentId)` (cập nhật Javadoc: điền sẵn, email có thể NULL, bỏ chữ "ĐOÁN"). Thêm: `submit(QuoteForm, Long userIdOrNull)`, `update(Long id, QuoteForm)`, `search(String keyword, String status, int page, int size)`, `Map<String, Long> countByStatus()`, `findDetail(Long)`, `findByAppointment(Long)`, `saveLines(Long, List<QuoteLine>)`, `String send(Long, String validUntil, SessionUser actor)`, `reopen(Long)`, `decline(Long, String reason)`, `listMine(Long userId, int page, int size)`, `findMine(Long id, Long userId)`, `findByToken(String code, String token)`, `respondMine(Long id, Long userId, long stamp, boolean accept, String reason)`, `respondByToken(String code, String token, long stamp, boolean accept, String reason)`, `convert(Long id, QuoteDelivery d)` | 6 |
| 9 | Sửa `furniture-ejb/.../service/QuoteService.java` | Header EDIT1 @vy, bỏ chữ "BẢN KHUNG". `@EJB ProductCatalogLocal`, `OrderServiceLocal`, `UserServiceLocal`. Viết theo mục 5.1–5.8; private `lock(id)`, `apply(q, form)`, `respond(q, stamp, accept, reason)`, `byToken(code, token)`, `reason(String, boolean required)`. `search` dùng `PageResult.fetch` + `TextUtil.likePattern` (`LIKE :kw ESCAPE '\'`), chỉ `setParameter` cho tham số có trong câu (CLAUDE.md 5.3); `countByStatus` = `ShopUtil.countByStatus(em, "QuoteRequest")`; `findDetail` / `findMine` / `findByToken` `JOIN FETCH` items, variant, product. `expireOverdue()` có `@Schedule(persistent = false)` + evict cache (mục 5.6). **Build được sau bước này** | 7, 8 |
| 10 | Sửa `furniture-web/.../web/util/WebUtils.java`, `controller/ForgotPasswordServlet.java` | Chuyển `baseUrl(req)` của `ForgotPasswordServlet` thành `public static String baseUrl(HttpServletRequest req)` trong `WebUtils` (giữ `BASE_URL_ENV`); `ForgotPasswordServlet` gọi `WebUtils.baseUrl` (EDIT @vy) | — |
| 11 | Tạo `furniture-web/.../web/util/QuoteMail.java` | Theo mẫu `AppointmentMail` + `MailHtml`: `received(req, mail, q)`, `quoted(req, mail, q, link)` (mã, tổng, hạn, link), `declined(req, mail, q)` (kèm `rejectReason`), `converted(req, mail, q)` (mã đơn + câu `mail.quote.converted.account`), `responded(req, mail, q)` (gửi `q.staff.email`, kèm lý do nếu khách từ chối có nhập). `q.email` NULL thì bỏ qua. Mọi giá trị qua `MailHtml.escape` | 10 |
| 12 | Tạo `furniture-web/.../controller/QuoteServlet.java` | `@WebServlet(urlPatterns = {"/quotes/*"})`. GET `/new` (điền sẵn từ `SessionUser`), POST `/new` (honeypot, throttle, `submit`, `QuoteMail.received`, flash, redirect như bảng mục 4; lỗi → `I18n.showErrors` + giữ `form`), GET `/view` (`findByToken`; null → trang `quotes.notFound` 404), POST `/respond` (`respondByToken`, `QuoteMail.responded`, flash, redirect `/quotes/view?code=&t=`; lỗi → flash `danger` + redirect). GET khác → redirect `/quotes/new` | 9, 11 |
| 13 | Tạo `views/quote/new.jsp`, `views/quote/view.jsp`, `views/quote/_detail.jspf` | Bố cục trang khách như `appointment/new.jsp`. `new.jsp`: ô mục 5.1 (`select spaceGroup` dùng `appt.space.*` có sẵn), ô ẩn `website` (`class="hp"`, `tabindex=-1`, `autocomplete=off`), lỗi từng ô. `_detail.jspf`: mã, nhãn `quotes.status.${q.displayStatus}`, bảng dòng (sản phẩm · phân loại, SL, giá lẻ gạch ngang, giá báo, thành tiền), tổng giá lẻ / tổng báo / % giảm, hạn, `quotes.view.shippingIncluded`, lý do từ chối nếu có; form Đồng ý / Từ chối (ô ẩn `stamp`, `decision`; textarea `reason` maxlength 500 không bắt buộc cạnh nút Từ chối, `data-confirm`) chỉ khi `status == 'QUOTED' and not q.overdue`; `CONVERTED` → mã đơn (đăng nhập + đúng chủ thì link `/account/orders/view?id=`). `view.jsp` có `<meta name="referrer" content="no-referrer">` + ô ẩn `code`, `t` | 12 |
| 14 | Tạo `furniture-web/.../controller/AccountQuoteServlet.java` | `urlPatterns = {"/account/quotes", "/account/quotes/*"}`, `accountTab = "quotes"`. GET `/` `listMine(me.getId(), page, 10)`; GET `/view` `findMine` (null → flash `error.quote.notFound` + redirect danh sách); POST `/respond` `respondMine` → flash → redirect view | 9, 11 |
| 15 | Tạo `views/account/quotes.jsp`, `views/account/quote-view.jsp` | Theo `account/appointments.jsp` / `order-view.jsp`, include `_nav.jspf`; danh sách: mã, công ty, ngày gửi, trạng thái (`displayStatus`), tổng báo; rỗng → `quotes.mine.empty` + link `/quotes/new`. `quote-view.jsp` include `../quote/_detail.jspf` | 13, 14 |
| 16 | Sửa `views/account/_nav.jspf` | Thêm link `/account/quotes` (`quotes.mine.nav`) sau *Lịch hẹn*, cập nhật chú thích đầu file (`accountTab` thêm `quotes`) | **Đọc lại file lúc code** |
| 17 | Tạo `furniture-web/.../controller/admin/AdminQuoteServlet.java` | `extends AbstractAdminServlet`, `urlPatterns = {"/admin/quotes", "/admin/quotes/*"}`, `activeMenu = "quotes"`. GET `/` (search + `counts` + giữ bộ lọc), `/view` (`findDetail`; `form = QuoteForm.from(q)`, `delivery = QuoteDelivery.from(q)`, `variants = productService.listActiveVariants()`, `canDeep = isAdmin(req)`, `provinces = VnAdmin.provinces()`, `defaultValidUntil`, `minDate`, `maxDate`), `/new`. POST `/create`, `/update`, `/lines` (dựng `List<QuoteLine>` như `AdminStockReceiptServlet.save`), `/send` (token → `QuoteMail.quoted(req, mail, findDetail(id), WebUtils.baseUrl(req) + …)`), `/reopen`, `/decline` (lỗi ô `reason` → flash lỗi; thành công `QuoteMail.declined`), `/convert` (lỗi ô → forward lại view với `errors` và `delivery` vừa nhập; thành công → `QuoteMail.converted` + flash có mã đơn + redirect view). `runAction` cho nút không có ô | 9, 11 |
| 18 | Tạo `views/admin/quotes/list.jsp`, `view.jsp`, `form.jsp` + `assets/js/quote-form.js` | `list.jsp` theo `admin/orders/list.jsp` (tab + đếm, ô tìm, bảng mã / công ty / liên hệ / không gian / ngày / tổng / trạng thái, `_pager.jspf`). `view.jsp`: khối thông tin yêu cầu (khi NEW là form sửa dùng chung `form.jsp`-style ô, POST `/update`; `requirement` `white-space: pre-line`; lịch hẹn nguồn nếu có; `email` NULL → cảnh báo `quotes.admin.needEmail`), bảng soạn dòng (chỉ khi NEW; mẫu `admin/receipts/form.jsp`: `<template id="lineTpl">`, select biến thể SKU — tên (phân loại) — giá lẻ qua `data-price`, ô SL, ô giá báo), dòng tổng (giá lẻ, báo giá, % giảm; > 20 % tô cảnh báo + `quotes.admin.deepHint` nếu `!canDeep`), form Gửi (date `validUntil`), nút Báo giá lại (`data-confirm`, `data-confirm-ok`), form Từ chối (textarea `reason` bắt buộc), form Chuyển thành đơn khi ACCEPTED (4 ô điền sẵn từ `delivery`, select tỉnh), CONVERTED → địa chỉ giao đã lưu + link `/admin/orders/view?id=`, REJECTED → lý do. `form.jsp`: ô mục 5.1 cho `/new`. `quote-form.js`: thêm / xóa dòng, tính thành tiền, tổng, % giảm (theo `stock-receipt.js`, chữ qua `data-*`) | 17 |
| 19 | Sửa `views/admin/_sidebar.jspf` | Thay `<button … js-coming-soon … common.businessQuotes>` bằng `<a class="nav-a ${activeMenu == 'quotes' ? 'on' : ''}" href="${ctx}/admin/quotes" …>` giữ icon `#i-briefcase-business` | 17. **Đọc lại file lúc code** (F10, F12 vừa sửa) |
| 20 | Sửa `views/common/site-header.jspf` | 2 nút `js-coming-soon` dùng `header.business` (máy tính + điện thoại) → `<a href="${ctx}/quotes/new">` giữ chữ `header.business` | 12. **Đọc lại file lúc code** |
| 21 | Sửa `controller/admin/AdminAppointmentServlet.java`, `views/admin/appointments/view.jsp` (Huy, F11) | EDIT @vy. Servlet: `case "/quote"` giữ nguyên, flash đổi tham số sang `q.getCode()`; GET `/view` thêm `req.setAttribute("quote", quoteService.findByAppointment(id))` (thêm `@EJB QuoteServiceLocal`). JSP khối `COMPLETED and homeVisit`: có `quote` → link `/admin/quotes/view?id=` (`quotes.fromAppt.view`, tham số mã); không → giữ form POST hiện tại. **Không sửa `AppointmentService`** | 9, 17 |
| 22 | Sửa 2 file i18n `messages_vi.properties`, `messages_en.properties` | Thêm khóa bên dưới (cuối file, khối `# F9 Bao gia`); sửa `appt.flash.quoted` thành câu dùng mã (`Đã tạo yêu cầu báo giá {0}.` / `Quote request {0} created.`). Không dùng `"`, `'`; `&` → `&amp;`. Đối chiếu 2 file khớp | Mọi bước. **Đọc lại file lúc code** |
| 23 | Tạo `assets/css/quote.css` (nếu cần) | Nhãn trạng thái, giá gạch ngang, `.hp { position:absolute; left:-9999px }`. Có thể dùng lại `shop.css` | 13 |
| — | `CLAUDE.md` | **Coder không sửa.** Reporter cập nhật: ✅ mục 0.1.1 số 6; tiến độ (cả dòng F11 "Tạo yêu cầu báo giá sau khảo sát"); nhật ký (CSDL đã đổi ở PR CSDL `huy/db-f12-f9-f13`; báo Nhật đã viết `createFromQuote` + tách `newItem`); mục 5.1 số 3 (QuoteService ghi `order_id` + `CONVERTED`; địa chỉ giao đọc từ báo giá) và 5.2 dòng `createFromQuote` | Cuối |

**Khóa i18n cần thêm (VI / EN), tiền tố `quotes.*`, `error.quote.*`, `mail.quote.*`:**

| Khóa | VI | EN |
| --- | --- | --- |
| `quotes.title` | Yêu cầu báo giá doanh nghiệp | Business quote request |
| `quotes.intro` | Gửi nhu cầu nội thất cho văn phòng, nhà hàng hoặc dự án. Chúng tôi phản hồi trong 24 giờ. | Tell us what your office, restaurant or project needs. We reply within 24 hours. |
| `quotes.field.company` / `contact` / `phone` / `email` / `spaceGroup` / `area` / `budget` / `requirement` | Tên công ty / Người liên hệ / Số điện thoại / Email / Nhóm không gian / Diện tích (m²) / Ngân sách dự kiến (VND) / Yêu cầu chi tiết | Company / Contact person / Phone / Email / Space type / Area (m²) / Expected budget (VND) / Requirements |
| `quotes.submit` | Gửi yêu cầu | Send request |
| `quotes.flash.submitted` | Đã gửi yêu cầu {0}. Chúng tôi sẽ liên hệ sớm. | Request {0} sent. We will contact you soon. |
| `quotes.status.NEW` / `QUOTED` / `ACCEPTED` / `REJECTED` / `EXPIRED` / `CONVERTED` | Mới / Đã báo giá / Đã đồng ý / Đã từ chối / Hết hạn / Đã thành đơn | New / Quoted / Accepted / Rejected / Expired / Converted |
| `quotes.tab.all` | Tất cả | All |
| `quotes.col.code` / `company` / `created` / `total` / `status` / `validUntil` | Mã / Công ty / Ngày gửi / Tổng báo giá / Trạng thái / Hiệu lực đến | Code / Company / Sent on / Quoted total / Status / Valid until |
| `quotes.line.product` / `qty` / `retail` / `price` / `lineTotal` | Sản phẩm / SL / Giá lẻ / Giá báo / Thành tiền | Product / Qty / Retail / Quoted price / Line total |
| `quotes.sum.retail` / `quoted` / `discount` | Tổng giá lẻ / Tổng báo giá / Giảm {0}% | Retail total / Quoted total / {0}% off |
| `quotes.view.shippingIncluded` | Giá báo đã gồm giao hàng. Thanh toán khi nhận hàng. | Price includes delivery. Pay on delivery. |
| `quotes.view.accept` / `reject` / `rejectConfirm` | Đồng ý báo giá / Từ chối / Bạn chắc chắn từ chối báo giá này? | Accept quote / Decline / Decline this quote? |
| `quotes.view.reasonOptional` / `rejectReason` | Lý do (không bắt buộc) / Lý do từ chối | Reason (optional) / Reason for declining |
| `quotes.view.order` | Đã tạo đơn hàng {0}. | Order {0} has been created. |
| `quotes.view.pending` | Chúng tôi đang chuẩn bị báo giá cho bạn. | We are preparing your quote. |
| `quotes.notFound` | Không tìm thấy báo giá hoặc link đã hết hiệu lực. | Quote not found or the link is no longer valid. |
| `quotes.flash.accepted` / `rejected` | Bạn đã đồng ý báo giá {0}. / Bạn đã từ chối báo giá {0}. | You accepted quote {0}. / You declined quote {0}. |
| `quotes.mine.nav` / `mine.title` / `mine.empty` | Báo giá của tôi / Báo giá của tôi / Bạn chưa có yêu cầu báo giá nào. | My quotes / My quotes / You have no quote requests yet. |
| `quotes.admin.title` / `search` / `new` | Báo giá doanh nghiệp / Tìm mã, công ty, email, SĐT / Tạo yêu cầu | Business quotes / Search code, company, email, phone / New request |
| `quotes.admin.editInfo` / `saveInfo` | Thông tin yêu cầu / Lưu thông tin | Request details / Save details |
| `quotes.admin.needEmail` | Yêu cầu chưa có email. Bổ sung email trước khi gửi báo giá. | This request has no email. Add one before sending the quote. |
| `quotes.admin.addLine` / `removeLine` / `saveLines` | Thêm dòng / Xóa dòng / Lưu dòng báo giá | Add line / Remove line / Save lines |
| `quotes.admin.send` / `sendConfirm` | Gửi báo giá / Gửi báo giá này cho khách qua email? | Send quote / Email this quote to the customer? |
| `quotes.admin.deepHint` | Giảm hơn {0}% so với giá lẻ: chỉ Admin được gửi. | More than {0}% below retail: only an Admin can send it. |
| `quotes.admin.reopen` / `reopenConfirm` | Báo giá lại / Đưa báo giá về trạng thái Mới để sửa? Link cũ sẽ hết hiệu lực. | Re-quote / Move back to New for editing? The old link will stop working. |
| `quotes.admin.decline` / `declineReason` | Từ chối yêu cầu / Lý do từ chối (gửi cho khách) | Decline request / Reason (sent to the customer) |
| `quotes.admin.convert` / `convertHint` | Chuyển thành đơn hàng / Đơn COD, giá theo báo giá, trừ kho ngay. | Convert to order / COD order at quoted prices; stock is deducted now. |
| `quotes.admin.receiver` / `receiverPhone` / `province` / `address` | Người nhận / SĐT người nhận / Tỉnh / thành / Địa chỉ chi tiết | Receiver / Receiver phone / Province / Street address |
| `quotes.admin.delivery` | Địa chỉ giao hàng | Delivery address |
| `quotes.admin.fromAppt` | Từ lịch khảo sát {0} | From site visit {0} |
| `quotes.admin.staff` | Nhân viên báo giá | Quoted by |
| `quotes.fromAppt.view` | Xem báo giá {0} | View quote {0} |
| `quotes.flash.created` / `updated` / `linesSaved` / `sent` / `reopened` / `declined` / `converted` | Đã tạo yêu cầu {0}. / Đã lưu thông tin yêu cầu. / Đã lưu dòng báo giá. / Đã gửi báo giá {0}. / Đã đưa {0} về trạng thái Mới. / Đã từ chối yêu cầu {0}. / Đã tạo đơn {0} từ báo giá. | Request {0} created. / Request details saved. / Lines saved. / Quote {0} sent. / {0} moved back to New. / Request {0} declined. / Order {0} created from the quote. |
| `error.quote.company` / `contact` / `spaceGroup` / `area` / `budget` / `requirement` | Vui lòng nhập tên công ty (tối đa 200 ký tự). / Vui lòng nhập người liên hệ (tối đa 100 ký tự). / Vui lòng chọn nhóm không gian. / Diện tích từ 1 đến 100.000 m². / Ngân sách phải lớn hơn 0. / Vui lòng nhập yêu cầu (tối đa 4.000 ký tự). | Enter the company name (max 200 characters). / Enter a contact person (max 100 characters). / Choose a space type. / Area must be 1 to 100,000 m². / Budget must be greater than 0. / Enter your requirements (max 4,000 characters). |
| `error.quote.tooFast` | Bạn vừa gửi yêu cầu, vui lòng chờ 1 phút. | You just sent a request. Please wait a minute. |
| `error.quote.notFound` | Không tìm thấy báo giá. | Quote not found. |
| `error.quote.badStatus` | Báo giá {0} không ở trạng thái cho phép thao tác này. | Quote {0} is not in a state that allows this action. |
| `error.quote.changed` | Báo giá vừa được cập nhật. Vui lòng xem lại rồi thử lại. | The quote was just updated. Please review it and try again. |
| `error.quote.expired` | Báo giá đã hết hạn. | This quote has expired. |
| `error.quote.emailMissing` | Vui lòng bổ sung email của khách trước khi gửi báo giá. | Add the customer email before sending the quote. |
| `error.quote.variant` / `qty` / `price` / `duplicate` / `tooManyLines` / `noLines` | Chọn sản phẩm đang bán. / Số lượng từ 1 đến 9.999. / Giá báo phải lớn hơn 0 và không cao hơn giá lẻ. / Sản phẩm bị trùng dòng. / Tối đa 30 dòng. / Báo giá chưa có dòng nào. | Choose a product on sale. / Quantity must be 1 to 9,999. / Quoted price must be above 0 and not above retail. / Duplicate product line. / At most 30 lines. / The quote has no lines. |
| `error.quote.validUntil` | Hạn báo giá từ ngày mai đến tối đa 90 ngày. | Validity must be from tomorrow up to 90 days. |
| `error.quote.needsAdmin` | Báo giá giảm {0}% so với giá lẻ, cần Admin gửi. | This quote is {0}% below retail and must be sent by an Admin. |
| `error.quote.apptUsed` | Lịch hẹn này đã có yêu cầu báo giá. | This appointment already has a quote request. |
| `error.quote.reasonRequired` / `reasonTooLong` | Vui lòng nhập lý do từ chối. / Lý do tối đa 500 ký tự. | Enter a reason. / Reason must be at most 500 characters. |
| `error.quote.receiver` / `province` / `address` | Vui lòng nhập người nhận. / Vui lòng chọn tỉnh / thành. / Vui lòng nhập địa chỉ chi tiết (tối đa 400 ký tự). | Enter the receiver. / Choose a province. / Enter the street address (max 400 characters). |
| `mail.quote.received.subject` / `intro` | HomeNest đã nhận yêu cầu báo giá {0} / Cảm ơn bạn. Chúng tôi sẽ gửi báo giá trong 24 giờ. | HomeNest received quote request {0} / Thank you. We will send a quote within 24 hours. |
| `mail.quote.quoted.subject` / `intro` / `button` | Báo giá {0} từ HomeNest / Báo giá của bạn đã sẵn sàng, có hiệu lực đến {0}. / Xem báo giá | Quote {0} from HomeNest / Your quote is ready and valid until {0}. / View quote |
| `mail.quote.declined.subject` / `intro` | Về yêu cầu báo giá {0} / Rất tiếc, chúng tôi chưa thể báo giá cho yêu cầu này. Lý do: {0} | About quote request {0} / Sorry, we are unable to quote this request. Reason: {0} |
| `mail.quote.converted.subject` / `intro` / `account` | Đã tạo đơn hàng từ báo giá {0} / Đơn hàng {0} đã được tạo, thanh toán khi nhận hàng. / Bạn có thể theo dõi đơn bằng tài khoản dùng email này (chọn Quên mật khẩu nếu chưa có mật khẩu). | Order created from quote {0} / Order {0} was created, pay on delivery. / Track it with the account for this email (use Forgot password if you have no password). |
| `mail.quote.accepted.subject` / `rejected.subject` | Khách đã đồng ý báo giá {0} / Khách đã từ chối báo giá {0} | Customer accepted quote {0} / Customer declined quote {0} |

## 8. Kịch bản kiểm thử cho homenest-coder

Gốc: `http://localhost:8080/furniture`. Tài khoản: `Admin`/`Admin123`, `Staff`/`Staff123`, `User`/`User123`. Email chưa cấu hình SMTP thì `MailService` ghi nội dung vào `server.log` (`glassfish7/glassfish/domains/domain1/logs/server.log`) → coder dùng Bash `grep` lấy link có token. Trước khi chạy: CSDL đã tạo lại theo PR CSDL `huy/db-f12-f9-f13`, Clean and Build, Run EAR.

| # | Vai trò | URL | Bước | Kết quả mong đợi |
| --- | --- | --- | --- | --- |
| 1 | Khách | `/` | Bấm *Doanh nghiệp* trên header (máy tính và khung điện thoại 390px) | Mở `/quotes/new` |
| 2 | Khách | `/quotes/new` | Gửi form trống | Lỗi dưới công ty, liên hệ, SĐT, email, nhóm không gian, yêu cầu; không 500 |
| 3 | Khách | `/quotes/new` | SĐT `123`, email `abc`, diện tích `0`, ngân sách `-5` | Đúng 4 lỗi `error.phone.format`, `error.email.format`, `error.quote.area`, `error.quote.budget`; các ô khác giữ giá trị |
| 4 | Khách | `/quotes/new` | Nhập hợp lệ (công ty `XSS a"><b>x Co`, OFFICE, 120 m², 200.000.000) → Gửi | Flash có mã `QR2026…-0001`; `server.log` có email xác nhận |
| 5 | Khách | `/quotes/new` | Gửi lần 2 ngay | `error.quote.tooFast` |
| 6 | Khách | `/quotes/new` | Dùng DevTools điền ô ẩn `website` rồi gửi | Báo thành công nhưng `/admin/quotes` không có thêm dòng |
| 7 | User | `/quotes/new` | Đăng nhập, mở form | Họ tên, email, SĐT điền sẵn; gửi → về `/account/quotes/view?id=`, trạng thái *Mới* |
| 8 | User | `/account/quotes` | Mở menu trái | Có *Báo giá của tôi*, thấy báo giá bước 7, không thấy báo giá vãng lai bước 4 |
| 9 | Staff | `/admin/quotes` | Mở menu *Báo giá doanh nghiệp* | Tab có số đếm; tìm `XSS` ra báo giá bước 4, tên công ty hiện nguyên chữ (không sinh thẻ `<b>`) |
| 10 | Staff | `/admin/quotes/view?id=` (bước 4) | Sửa thông tin: xóa trống email → Lưu thông tin; rồi nhập lại email đúng → Lưu | Lần 1 lỗi `error.email.required`; lần 2 flash `quotes.flash.updated` |
| 11 | Staff | như trên | Thêm 2 dòng cùng biến thể → Lưu | `error.quote.duplicate` |
| 12 | Staff | như trên | Giá báo > giá lẻ; SL 0 | `error.quote.price`, `error.quote.qty` |
| 13 | Staff | như trên | 2 dòng hợp lệ, giảm ~10 % → Lưu → Gửi, hạn mặc định | *Đã báo giá*, tổng báo đúng, hạn = hôm nay + 14; `server.log` có link `/quotes/view?code=…&t=…` |
| 14 | Staff | báo giá bước 7 | Dòng giảm 30 % → Gửi | `error.quote.needsAdmin` (30), vẫn *Mới*, dòng vẫn còn |
| 15 | Admin | như trên | Gửi | *Đã báo giá* |
| 16 | Khách | link bước 13 | Mở link | Bảng dòng, giá lẻ gạch ngang, % giảm, nút Đồng ý / Từ chối; HTML có `meta referrer no-referrer` |
| 17 | Khách | `/quotes/view?code=<đúng>&t=abc` và `code=QR…9999&t=<đúng>` | Mở | Cả 2 hiện cùng câu `quotes.notFound` |
| 18 | Khách + Staff | link bước 13 (tab 1), `/admin/quotes/view` (tab 2) | Staff *Báo giá lại* rồi gửi lại; tab 1 bấm Đồng ý | Tab 1 báo `quotes.notFound` / `error.quote.changed`; không thành ACCEPTED |
| 19 | Khách | link mới (server.log) | Đồng ý | *Đã đồng ý*; nút biến mất; `server.log` có email báo Staff |
| 20 | User | `/account/quotes/view?id=` (bước 15) | Nhập lý do `Giá còn cao` → Từ chối (xác nhận `confirm`) | *Đã từ chối*, hiện *Lý do từ chối: Giá còn cao*; email báo Staff có lý do |
| 21 | User | `/account/quotes/view?id=<id báo giá bước 4>` | Đổi id trên URL | Flash `error.quote.notFound`, về danh sách |
| 22 | Staff | báo giá bước 19 (ACCEPTED) | Chuyển thành đơn, để trống tỉnh | Lỗi `error.quote.province` dưới ô, các ô khác giữ giá trị; không tạo đơn |
| 23 | Staff | như trên | Điền đủ → Chuyển | Flash có mã `OD…`; `/admin/orders/view` đơn PENDING COD, người nhận / địa chỉ đúng `chi tiết, tỉnh`, tổng = tổng báo, phí giao 0; tồn kho 2 biến thể giảm đúng SL; báo giá *Đã thành đơn*, hiện địa chỉ giao đã lưu |
| 24 | Admin | `/admin/users` | Tìm email khách vãng lai bước 4 | Có tài khoản CUSTOMER mới; đơn bước 23 thuộc tài khoản này |
| 25 | Staff | báo giá ACCEPTED có SL > tồn kho | Chuyển thành đơn | `error.stock.notEnough`; báo giá vẫn *Đã đồng ý*, chưa lưu địa chỉ giao, không có đơn mới, kho không đổi |
| 26 | Staff | báo giá đã CONVERTED | POST `/admin/quotes/convert` lần nữa (Playwright `request.post` với `_csrf`) | `error.quote.badStatus`, không có đơn thứ 2 |
| 27 | Staff | `/admin/quotes/view` báo giá NEW | Bấm Từ chối với lý do trống, rồi với lý do `Ngoài phạm vi cung cấp` | Lần 1 `error.quote.reasonRequired`; lần 2 *Đã từ chối*, lý do hiện ở trang; email báo khách có lý do trong `server.log` |
| 28 | Staff | `/admin/appointments/view?id=` lịch HOME_VISIT đã COMPLETED **của khách vãng lai** (tạo bằng luồng F11: đặt lịch khi chưa đăng nhập → xác nhận → hoàn tất khi đã tới giờ) | Bấm *Tạo yêu cầu báo giá* | Flash có mã `QR…`; view lịch hẹn hiện *Xem báo giá QR…*; mở báo giá: *Mới*, công ty = tên liên hệ, email trống + cảnh báo `quotes.admin.needEmail`, địa chỉ khảo sát nằm ở ô yêu cầu / địa chỉ giao gợi ý |
| 29 | Staff | báo giá bước 28 | Thêm dòng → Gửi khi chưa có email | `error.quote.emailMissing`; bổ sung công ty + email ở form sửa → Gửi được |
| 30 | Staff | lịch bước 28 | POST `/admin/appointments/quote` lần nữa (`request.post`) | `error.quote.apptUsed`, không có báo giá thứ 2 |
| 31 | Hệ thống | SSMS | `UPDATE quote_requests SET valid_until = DATEADD(day,-1,CAST(GETDATE() AS date)) WHERE code = '…'` cho 1 báo giá QUOTED; mở link khách và `/admin/quotes` | Trang hiện *Hết hạn*, không có nút Đồng ý; POST đồng ý → `error.quote.expired`. Sau phút :05 giờ kế tiếp, tab *Hết hạn* đếm thêm 1 và trang vẫn đúng (cache đã evict). **Cần người dùng thử** (sửa CSDL bằng SSMS, chờ timer) |
| 32 | Customer | `/admin/quotes` | Đăng nhập `User` mở | 403 |
| 33 | Khách | POST `/quotes/respond` không có `_csrf` | Playwright `request.post` | Bị `CsrfFilter` chặn (403) |
| 34 | Cả 3 | Đổi EN trên các trang trên | Bấm EN | Không có `???key???`; 2 file i18n khớp số khóa (đếm bằng Bash) |

## 9. Câu hỏi cần chốt — ĐÃ CHỐT 12/12/2026 (Huy)

1. **Cột mới `appointment_id`, `access_token`:** **CÓ** (theo đề xuất). Gộp với các cột ở câu 6, 11 và nới `email` NULL; ~~cả nhóm tạo lại CSDL chung 1 lần sau khi F9 xong~~ **đổi 12/12/2026: gom vào PR CSDL `huy/db-f12-f9-f13` (`docs/plans/db-f12-f9-f13.md`), tạo lại 1 lần trước khi code F12 / F9.**
2. **Ngưỡng giảm sâu:** **CÓ** theo đề xuất — tổng báo giá thấp hơn tổng giá lẻ hiện tại quá 20 % (`DEEP_DISCOUNT_PERCENT`), STAFF không gửi được, ADMIN gửi được, không thêm trạng thái chờ duyệt.
3. **Hết hạn:** `@Schedule` mỗi giờ phút 05, **`persistent = false`**, UPDATE hàng loạt `QUOTED → EXPIRED` rồi **evict cache `QuoteRequest`**; **vẫn kiểm khi đọc** (`getDisplayStatus`) **và khi đồng ý** (`error.quote.expired`). `ACCEPTED` không hết hạn.
4. **Địa chỉ / phí giao:** Staff nhập ở form *Chuyển thành đơn*, phí giao 0 (giá báo đã gồm giao). Chi tiết lưu trữ theo câu 6.
5. **Khách vãng lai khi chuyển đơn:** **CÓ** theo đề xuất — `findOrCreateCustomer(email, contactName, phone)`, gắn `quote_requests.user_id`.
6. **Hợp đồng EJB:** **KHÔNG đổi chữ ký** `OrderService.createFromQuote(Long quoteId)` và `QuoteService.createFromAppointment(Long appointmentId)` (giữ đúng `HomeNest_Spec.md` mục 6).
   - Thêm 4 cột giao hàng vào `quote_requests`: `receiver_name` NVARCHAR(100), `receiver_phone` VARCHAR(15), `province` NVARCHAR(100), `shipping_address` NVARCHAR(400) (địa chỉ chi tiết), + `ck_qr_delivery` (bắt buộc khi `CONVERTED`). Staff nhập lúc chuyển đơn (`QuoteService.convert` ghi vào báo giá), `createFromQuote` đọc từ báo giá.
   - `createFromAppointment(appointmentId)`: tạo `NEW` điền sẵn từ lịch hẹn, Staff bổ sung công ty / email ở form sửa (`update`). Cột NOT NULL cản: `company_name` điền tạm tên liên hệ, `space_group` NULL thì `HOME`, `requirement` lấy ghi chú hoặc địa chỉ khảo sát; riêng `email` **nới thành NULL** kèm `ck_qr_email` (bắt buộc khi khác `NEW` / `REJECTED`) và `send` báo `error.quote.emailMissing`. Giữ `AppointmentService.requestQuote` và nút POST hiện có. → Giữ được chữ ký, **không phát sinh câu hỏi mới**.
7. **Ai ghi `order_id` + `CONVERTED`:** **`QuoteService.convert`** theo đề xuất (cùng 1 transaction với `createFromQuote`); sửa câu ở `CLAUDE.md` 5.1 số 3.
8. **Giá báo ≤ giá lẻ:** **CÓ** theo đề xuất (1 ≤ giá báo ≤ giá lẻ hiện tại).
9. **Báo giá lại:** **CÓ** theo đề xuất — `QUOTED` / `EXPIRED` / `REJECTED` (đã từng báo giá) về `NEW`, xóa token và lý do từ chối; không sửa khi `ACCEPTED` / `CONVERTED`.
10. **Staff tự tạo yêu cầu ở `/admin/quotes/new`:** **CÓ** theo đề xuất.
11. **Lý do từ chối:** **THÊM cột `reject_reason` NVARCHAR(500) NULL.** Staff từ chối yêu cầu `NEW`: **bắt buộc** lý do (gửi kèm email cho khách). Khách từ chối báo giá: **không bắt buộc** (≤ 500). Không có CHECK trong CSDL (vì khách được để trống), kiểm ở EJB. Báo giá lại thì xóa lý do cũ.
12. **Hạn link token:** **không có hạn riêng** theo đề xuất; đổi khi báo giá lại; sau `CONVERTED` vẫn xem được.
13. **Thanh toán B2B:** **chỉ COD** theo đề xuất.
14. **Hiệu lực báo giá:** **mặc định hôm nay + 14 ngày, tối đa 90 ngày** theo đề xuất.

Không còn câu hỏi mở.

## Việc phụ ghi lại cho 0.1.2

- Xuất / in báo giá PDF (mẫu in như phiếu nhập `/admin/stock-receipts/print`).
- Email nhắc khách khi báo giá sắp hết hạn (2 ngày trước), dùng chung timer `expireOverdue`.
- Hiện nhãn *Đơn từ báo giá QR…* ở `/admin/orders/view` (hiện chỉ có ghi chú `B2B QR…`).
- Chống spam form công khai mạnh hơn (CAPTCHA) nếu đưa lên mạng thật.
- Tab / bộ lọc *Cần Admin duyệt* (báo giá NEW có giảm > 20 %) ở `/admin/quotes`.
- Cho khách tự nhập / chọn địa chỉ giao từ sổ địa chỉ khi bấm Đồng ý (hiện Staff nhập lúc chuyển đơn).
