# Kế hoạch: F12 Bảo hành & lắp đặt (`warranty_claims`)

> Mục 0.1.1 số 5 của `CLAUDE.md`. Phụ trách: Huy, **đứng tên Nguyễn Ngọc Tường Vy** (header file mới: `Author : Nguyen Ngoc Tuong Vy`; file của người khác thêm khối `EDITn` với `ChangedSign : @vy`).
> Lập 12/12/2026 trên nhánh `huy/f10-reviews`; **mục 9 đã chốt 12/12/2026** (Huy), kế hoạch đã sửa theo.
> **Làm SAU F10 Đánh giá** (`docs/plans/f10-reviews.md`): F12 dùng lại `Uploads.saveAll` (đã có trong cây làm việc), và cùng sửa `account/order-view.jsp`, `database/SeedData.sql` (khối đơn mẫu F10), 2 file i18n, `admin/_sidebar.jspf`.
> **CSDL (cập nhật 12/12/2026):** mọi thay đổi bảng / cột + dữ liệu mẫu của F12 **đã chuyển sang PR CSDL `huy/db-f12-f9-f13` (`docs/plans/db-f12-f9-f13.md`)**, làm ngay sau #3 F10 và merge trước khi làm F12; merge xong cả nhóm tạo lại CSDL 1 lần. PR đó cũng đã thêm field `OrderItem.warrantyMonths` và dòng chụp trong `OrderService.newItem`. **Coder F12 chỉ viết Java / JSP, không sửa `FurnitureShop.sql`, `SeedData.sql`.**

## 1. Mục tiêu & phạm vi

**Làm:**
- Khách gửi yêu cầu sửa chữa (`REPAIR`), bảo trì (`MAINTENANCE`), lắp đặt (`ASSEMBLY`) cho 1 món của đơn đã giao, từ trang chi tiết đơn `/account/orders/view?id=`: loại, mô tả, tối đa 5 ảnh, địa chỉ làm việc (chọn trong sổ địa chỉ), ngày mong muốn (không bắt buộc).
- Hạn bảo hành = `delivered_at` + số tháng bảo hành **chụp lúc mua** (`order_items.warranty_months`, cột mới); quá hạn hoặc sản phẩm 0 tháng thì `is_paid = 1` (có tính phí). Mọi loại yêu cầu cùng một quy tắc.
- Trang *Bảo hành của tôi* `/account/warranty` (danh sách + chi tiết có thanh tiến độ); khách hủy khi còn `NEW` → trạng thái **`CANCELLED`** (giữ dòng và ảnh).
- Quản trị `/admin/warranty` (STAFF + ADMIN): tab theo trạng thái (có *Đã hủy*) kèm số đếm, tìm, lọc loại / kỹ thuật viên; chi tiết: phân công / đổi lịch (kiểm trùng lịch **2 chiều với lịch hẹn F11**), bắt đầu, hoàn tất (kết quả, phí), từ chối (lý do).
- **Hàm kiểm nhân viên bận dùng chung** cho F11 và F12 (`util/StaffSchedule`), sửa `AppointmentService` dùng hàm này.
- Email báo khách khi phân công, đổi lịch, hoàn tất, từ chối (`WarrantyMail`, mẫu `AppointmentMail`).
- 4 yêu cầu bảo hành mẫu trong `SeedData.sql`.
- Viết `WarrantyService` / `WarrantyServiceLocal`; bật menu `nav.warranty`.

**KHÔNG làm (đợt này):**
- Khách vãng lai gửi yêu cầu (bảng bắt buộc `user_id`, `order_item_id`).
- Thu phí online (khách trả tiền mặt cho kỹ thuật viên).
- Trang "Việc của tôi" riêng cho kỹ thuật viên (dùng bộ lọc kỹ thuật viên ở `/admin/warranty`).
- Hiện yêu cầu bảo hành trong `/admin/orders/view` (ghi 0.1.2).
- Nhân viên tự bật / tắt "Có tính phí" (câu 9.5).

**Vai trò:**
- Customer: gửi, xem, hủy (khi `NEW`) yêu cầu của mình.
- Staff: xem, phân công, cập nhật tiến độ / kết quả (đặc tả mục 4).
- Admin: như Staff (không có thao tác riêng; `AuthFilter` không đổi).

## 2. Danh sách chức năng (user story)

| # | Ai | Muốn làm gì | Tiêu chí hoàn thành |
| --- | --- | --- | --- |
| 1 | Customer | Thấy link *Yêu cầu bảo hành* cạnh từng món của đơn đã giao | Đơn có `deliveredAt` và trạng thái `DELIVERED` / `RETURN_REQUESTED`: mỗi món có link; đơn chưa giao, đã hủy, `RETURNED` thì không |
| 2 | Customer | Mở form, thấy hạn bảo hành của món | *Còn bảo hành đến dd/MM/yyyy*, *Đã hết hạn bảo hành (…), có tính phí* hoặc *Sản phẩm không có bảo hành, có tính phí* |
| 3 | Customer | Gửi yêu cầu | Lưu 1 dòng `NEW`, mã `BH20261212-0001`, `is_paid` đúng hạn, `images` mảng JSON; về `/account/warranty/view?id=` với flash xanh |
| 4 | Customer | Bị chặn khi gửi cho món không phải của mình / chưa giao / đã trả hàng / đang có yêu cầu mở | Báo `error.order.notDelivered`, `error.warranty.returned`, `error.warranty.openExists`; không lưu, không sinh ảnh rác |
| 5 | Customer | Xem danh sách + chi tiết yêu cầu của mình | Chỉ thấy của mình (id người khác → *Không tìm thấy*); chi tiết có thanh tiến độ NEW → ASSIGNED → IN_PROGRESS → DONE, kỹ thuật viên, giờ hẹn, phí, kết quả / lý do |
| 6 | Customer | Hủy yêu cầu còn `NEW` | Trạng thái `CANCELLED`, ảnh giữ nguyên; gửi lại yêu cầu mới cho món đó được; trạng thái khác báo `error.warranty.notNew` |
| 7 | Staff / Admin | Xem danh sách theo tab, tìm, lọc | Tab Tất cả / Mới / Đã phân công / Đang xử lý / Hoàn tất / Từ chối / Đã hủy có số đếm; tìm theo mã, mã đơn, sản phẩm, khách |
| 8 | Staff / Admin | Phân công kỹ thuật viên + giờ hẹn (`NEW`), đổi lịch (`ASSIGNED`) | `ASSIGNED`; kỹ thuật viên có việc bảo hành khác ±120 phút **hoặc lịch hẹn F11 CONFIRMED ±120 phút** → `error.warranty.techBusy`; email báo khách |
| 9 | Staff / Admin | Xác nhận lịch hẹn F11 cho nhân viên đang có việc bảo hành gần giờ đó | Bị chặn `error.appt.staffBusy` (chiều ngược lại) |
| 10 | Staff / Admin | Bắt đầu xử lý | `ASSIGNED` → `IN_PROGRESS`, chỉ khi đã tới giờ hẹn (`scheduled_at` ≤ bây giờ, so tới phút); hoàn tất cũng vậy (`WarrantyClaim.isStarted()`) |
| 11 | Staff / Admin | Hoàn tất | `DONE`, `completed_at = now`; có tính phí thì bắt buộc nhập phí ≥ 0; email |
| 12 | Staff / Admin | Từ chối kèm lý do | `REJECTED` (từ `NEW` / `ASSIGNED` / `IN_PROGRESS`), `result_note` bắt buộc; email |

## 3. CSDL

**Dùng lại** bảng `warranty_claims` (đủ cột): `code VARCHAR(20) UNIQUE`, `order_item_id`, `user_id`, `type` (`ck_wc_type`), `description NVARCHAR(2000) NOT NULL`, `images` (`ck_wc_images` ISJSON), `service_address NVARCHAR(500) NOT NULL`, `preferred_date DATE NULL`, `technician_id`, `scheduled_at DATETIME2(0)`, `is_paid BIT`, `fee DECIMAL(18,0)`, `status VARCHAR(12)`, `result_note NVARCHAR(1000)`, `completed_at`.

Ràng buộc code phải tôn trọng (đặt đủ cột trước `flush`):
- `ck_wc_assign` (sau khi sửa ở dưới): trạng thái khác `NEW` / `REJECTED` / `CANCELLED` thì **bắt buộc** `technician_id` + `scheduled_at` (nên `IN_PROGRESS`, `DONE` cũng cần — không bao giờ xóa 2 cột này sau khi phân công).
- `ck_wc_done`: `DONE` thì `completed_at` NOT NULL. `ck_wc_reject`: `REJECTED` thì `result_note` NOT NULL.
- `ck_wc_fee`: `fee >= 0` và (`is_paid = 1` hoặc `fee = 0`) → không tính phí thì luôn ghi `fee = 0`.
- Không có `version` → khóa dòng `PESSIMISTIC_WRITE` khi đổi trạng thái (mục 5.4).

**Sửa `database/FurnitureShop.sql`** — **ĐÃ LÀM ở PR CSDL `huy/db-f12-f9-f13` (`docs/plans/db-f12-f9-f13.md`), giữ lại để đối chiếu** (sửa thẳng, không tạo `Patch_*.sql`; đọc lại file lúc code, chỉ sửa đúng các chỗ sau):
1. `CREATE TABLE [dbo].[order_items]`: thêm cột sau `[qty]`: `[warranty_months] [int] NOT NULL,` — **không DEFAULT** (chỗ chèn nào quên chụp số tháng thì lỗi ngay).
2. Khu CHECK, cạnh `ck_oi_qty`:
   ```sql
   ALTER TABLE [dbo].[order_items]  WITH CHECK ADD  CONSTRAINT [ck_oi_warranty] CHECK  (([warranty_months]>=(0) AND [warranty_months]<=(120)))
   GO
   ALTER TABLE [dbo].[order_items] CHECK CONSTRAINT [ck_oi_warranty]
   GO
   ```
3. Thay biểu thức `ck_wc_status`:
   ```sql
   ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [ck_wc_status] CHECK  (([status]='CANCELLED' OR [status]='REJECTED' OR [status]='DONE' OR [status]='IN_PROGRESS' OR [status]='ASSIGNED' OR [status]='NEW'))
   ```
4. Thay biểu thức `ck_wc_assign` (yêu cầu hủy từ `NEW` không có kỹ thuật viên):
   ```sql
   ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [ck_wc_assign] CHECK  (([status]='CANCELLED' OR [status]='REJECTED' OR [status]='NEW' OR [technician_id] IS NOT NULL AND [scheduled_at] IS NOT NULL))
   ```
5. Khu index, cạnh `ix_wc_tech` — mỗi món chỉ 1 yêu cầu đang mở (chặn gửi 2 lần cùng lúc); `CANCELLED`, `DONE`, `REJECTED` không tính:
   ```sql
   CREATE UNIQUE NONCLUSTERED INDEX [ux_wc_open] ON [dbo].[warranty_claims]
   (
   	[order_item_id] ASC
   )
   WHERE ([status] IN ('NEW','ASSIGNED','IN_PROGRESS'))
   GO
   ```

**Sửa `database/SeedData.sql`** — **ĐÃ LÀM ở PR CSDL `huy/db-f12-f9-f13` (`docs/plans/db-f12-f9-f13.md`), giữ lại để đối chiếu** (khối *F10 Danh gia mau* do coder F10 vừa thêm; **đọc lại file lúc code**, không chép theo kế hoạch):
1. Câu `INSERT dbo.order_items (...)` của khối F10: thêm cột `warranty_months` vào danh sách cột và `p.warranty_months` vào `SELECT` (đã `JOIN dbo.products p`). Không sửa thì `SeedData.sql` lỗi vì cột NOT NULL.
2. Thêm khối mới **ngay sau** khối F10 (cùng kiểu: `SET XACT_ABORT ON; BEGIN TRANSACTION; … COMMIT TRANSACTION; GO`, chú thích `-- F12 Bao hanh mau: 4 yeu cau cua User tren don mau F10`), `@uid` = `User`, `@tech` = `(SELECT id FROM dbo.users WHERE username = N'Staff')`, nối `orders.code` + `order_items.sku` như khối F10. `service_address` = `N'Khách hàng mẫu · 0900000002 · Địa chỉ mẫu, Cần Thơ'`. Mọi sản phẩm mẫu đều ≥ 12 tháng và giao trong tháng 11–12/2026 nên `is_paid = 0`, `fee = 0`:

   | code | Đơn / SKU | type | status | technician / scheduled_at | completed_at / result_note | created_at |
   | --- | --- | --- | --- | --- | --- | --- |
   | `BH20261125-0001` | `OD20261120-0001` / `SOFA-OSLO-XAM` | MAINTENANCE | DONE | `@tech` / `2026-11-27T14:00:00` | `2026-11-27T15:30:00` / N'Đã siết lại khung, vệ sinh nệm.' | `2026-11-25T08:00:00` |
   | `BH20261201-0001` | `OD20261124-0001` / `GA-HAGIANG-XANH` | ASSEMBLY | CANCELLED | NULL / NULL | NULL / NULL | `2026-12-01T20:00:00` |
   | `BH20261205-0001` | `OD20261129-0001` / `KS-3T-160` | REPAIR | ASSIGNED | `@tech` / `2026-12-29T09:00:00` | NULL / NULL | `2026-12-05T09:00:00` |
   | `BH20261210-0001` | `OD20261124-0001` / `SOFA-OSLO-BE` | REPAIR | NEW | NULL / NULL | NULL / NULL | `2026-12-10T10:00:00` |

   Mô tả ngắn tiếng Việt cho từng dòng (VD kệ "bị xước một góc khi nhận hàng" khớp đánh giá 1 sao mẫu). `images` = NULL (ảnh không nằm trong Git). `preferred_date` để NULL hoặc 1–2 ngày sau `created_at`. `updated_at` = `created_at` (DONE: = `completed_at`).
   - Không có 2 dòng mở trên cùng món (đúng `ux_wc_open`); DONE / ASSIGNED có kỹ thuật viên + giờ (đúng `ck_wc_assign`); `fee = 0` với `is_paid = 0` (đúng `ck_wc_fee`).
   - Giờ hẹn mẫu `2026-12-29 09:00` của `Staff`: kịch bản kiểm thử trùng lịch chéo (mục 8) dùng giờ này.
   - Món còn trống để thử gửi mới: `DEN-GOM-HA`, `BT-MAY-80`, `GVP-ERGO-DEN`.

## 4. Luồng dữ liệu

```
(A) Khách gửi yêu cầu
Trình duyệt ─► LocaleFilter ─► CsrfFilter (token trên URL vì multipart) ─► AuthFilter (/account/*)
  GET  /account/warranty/new?item=ID ─► AccountWarrantyServlet
       ─► WarrantyService.prepare(itemId, userId)
            └► OrderServiceLocal.findDeliveredItem(itemId, userId)  (quyền + đã giao)
            └► em.find(OrderItem): đơn RETURNED? có yêu cầu mở?
       ─► AddressServiceLocal.listByUser(userId) ─► account/warranty-form.jsp
  POST /account/warranty/new?_csrf=… (multipart: item, type, description, addressId, preferredDate, images[])
       ─► prepare(...) lại ─► Uploads.saveAll(req, uploadService, "images", "warranty", 5, key, urls ->
              warrantyService.create(userId, form, urls))
            └► AddressServiceLocal.findOwned ─► ShopUtil.nextCode(em, "WarrantyClaim", "BH") ─► persist + flush
       ─► redirect /account/warranty/view?id= + flash

(B) Khách xem / hủy
  GET  /account/warranty           ─► listMine ─► account/warranty.jsp
  GET  /account/warranty/view?id=  ─► findMine ─► account/warranty-view.jsp
  POST /account/warranty/cancel    ─► cancelMine (status = CANCELLED) ─► redirect /account/warranty/view?id=

(C) Quản trị
  GET  /admin/warranty?status=&type=&techId=&q=&page= ─► AdminWarrantyServlet ─► search + countByStatus ─► admin/warranty/list.jsp
  GET  /admin/warranty/view?id= ─► findById + UserServiceLocal.listStaff() ─► admin/warranty/view.jsp
  POST /admin/warranty/assign ─► WarrantyService.assign ─► StaffSchedule.isBusy(em, …, WARRANTY, id)
                                   (đọc appointments CONFIRMED + warranty_claims ASSIGNED/IN_PROGRESS + trade_in_requests SCHEDULED)
  POST /admin/warranty/start|complete|reject ─► WarrantyService.xxx ─► WarrantyMail.send ─► redirect view

(D) F11 (sửa)
  AppointmentService.confirm / reschedule ─► StaffSchedule.isBusy(em, …, APPT, apptId)
```

Không có vòng gọi EJB: `StaffSchedule` là lớp tiện ích tĩnh (nhận `EntityManager` của EJB gọi), không phải EJB; `AppointmentService` và `WarrantyService` không gọi nhau.

| Method | URL | Quyền | Việc |
| --- | --- | --- | --- |
| GET | `/account/warranty?page=` | Customer đăng nhập | Danh sách của tôi |
| GET | `/account/warranty/new?item={orderItemId}` | Chủ đơn | Mở form |
| POST | `/account/warranty/new?_csrf=…` (multipart) | Chủ đơn | Gửi yêu cầu |
| GET | `/account/warranty/view?id=` | Chủ yêu cầu | Chi tiết |
| POST | `/account/warranty/cancel` (`id`) | Chủ yêu cầu, còn `NEW` | Hủy (→ `CANCELLED`) |
| GET | `/admin/warranty?status=&type=&techId=&q=&page=` | STAFF, ADMIN | Danh sách |
| GET | `/admin/warranty/view?id=` | STAFF, ADMIN | Chi tiết + nút xử lý |
| POST | `/admin/warranty/assign` (`id`, `technicianId`, `date`, `time`, `fee`) | STAFF, ADMIN | Phân công / đổi lịch |
| POST | `/admin/warranty/start` (`id`) | STAFF, ADMIN | Bắt đầu |
| POST | `/admin/warranty/complete` (`id`, `resultNote`, `fee`) | STAFF, ADMIN | Hoàn tất |
| POST | `/admin/warranty/reject` (`id`, `resultNote`) | STAFF, ADMIN | Từ chối |

## 5. Logic nghiệp vụ

### 5.1 `WarrantyServiceLocal` (mới, `@Local`)

```java
int MAX_IMAGES = 5;
int MAX_DESCRIPTION = 2000;
int MAX_NOTE = 1000;
int MAX_DAYS_AHEAD = 60;      // giờ hẹn / ngày mong muốn tối đa 60 ngày tới

OrderItem prepare(Long orderItemId, Long userId);
WarrantyClaim create(Long userId, WarrantyForm form, List<String> images);
PageResult<WarrantyClaim> listMine(Long userId, int page, int size);
WarrantyClaim findMine(Long id, Long userId);
WarrantyClaim cancelMine(Long id, Long userId);
PageResult<WarrantyClaim> search(String keyword, String status, String type,
		Long technicianId, int page, int size);
Map<String, Long> countByStatus();
WarrantyClaim findById(Long id);
WarrantyClaim assign(Long id, Long technicianId, String date, String time, String fee);
WarrantyClaim start(Long id);
WarrantyClaim complete(Long id, String resultNote, String fee);
WarrantyClaim reject(Long id, String resultNote);
```

Khoảng cách giờ **không** đặt ở đây mà ở `StaffSchedule` (mục 5.2a), cạnh hằng của F11.

DTO mới `dto/WarrantyForm` (getter/setter): `orderItemId` (Long), `type`, `description`, `addressId` (Long), `preferredDate` (String `yyyy-MM-dd`).

### 5.2 Entity

**`WarrantyClaim`** (Author gốc "Nhom 6" → khối `EDIT1 @vy`, không đổi ánh xạ cột):
- Hằng `NEW`, `ASSIGNED`, `IN_PROGRESS`, `DONE`, `REJECTED`, `CANCELLED`; `Set<String> TYPES = Set.of("REPAIR", "MAINTENANCE", "ASSEMBLY")`; `List<String> STATUSES` (thứ tự tab: NEW, ASSIGNED, IN_PROGRESS, DONE, REJECTED, CANCELLED).
- `@NamedQueries`: giữ `findAll`; thêm
  - `WarrantyClaim.countOpenByItem`: `SELECT COUNT(x) FROM WarrantyClaim x WHERE x.orderItem.id = :item AND x.status IN ('NEW','ASSIGNED','IN_PROGRESS')`
  - `WarrantyClaim.countTechBusy`: `SELECT COUNT(x) FROM WarrantyClaim x WHERE x.technician.id = :staffId AND x.status IN ('ASSIGNED','IN_PROGRESS') AND x.scheduledAt > :from AND x.scheduledAt < :to AND x.id <> :excludeId` (cùng tên tham số với `Appointment.countStaffBusy`).
- `getImageList()` (qua `JsonUtil.toList`, mục 5.6), `isOpen()` (NEW / ASSIGNED / IN_PROGRESS), `getCreatedAtText()`, `getScheduledAtText()`, `getCompletedAtText()` (`dd/MM/yyyy HH:mm`), `getPreferredDateText()` (`dd/MM/yyyy`), `getScheduledDateIso()` / `getScheduledTimeIso()` (điền sẵn ô khi đổi lịch, giống `Appointment`).

**`OrderItem`** (Nhóm 3 → khối `EDITn @vy`):
- `@Column(name = "warranty_months", nullable = false) private Integer warrantyMonths;` + getter / setter — **đã thêm ở PR CSDL**, coder F12 chỉ thêm 3 hàm dưới (khối EDIT kế tiếp @vy).
- `getWarrantyUntil()`: `order.getDeliveredAt() == null || warrantyMonths == null` → `null`; ngược lại `deliveredAt.toLocalDate().plusMonths(warrantyMonths)`.
- `isUnderWarranty()`: `warrantyMonths > 0 && until != null && !LocalDate.now().isAfter(until)`.
- `getWarrantyUntilText()` (`dd/MM/yyyy`, rỗng nếu `null`). Một chỗ tính hạn duy nhất cho service và JSP.

**`OrderService`** — **ĐÃ LÀM ở PR CSDL** (khối `EDIT2 @vy`): trong `newItem` (được `placeOrder` gọi) thêm 1 dòng `it.setWarrantyMonths(v.getProduct().getWarrantyMonths());` kèm dấu `// @vy`. F9 `createFromQuote` sau này cũng phải chụp cột này (ghi vào `CLAUDE.md` mục 5.2).

### 5.2a Hàm dùng chung kiểm nhân viên bận — `com.furniture.util.StaffSchedule` (mới)

Lý do đặt ở `util` (lớp tĩnh, nhận `EntityManager`, giống `ShopUtil`, `CatalogUtil`): cả `AppointmentService` (F11) và `WarrantyService` (F12) gọi được mà không EJB nào phụ thuộc EJB kia, không vòng gọi. Hai bảng đều thuộc phần của Huy nên đọc thẳng không vi phạm hợp đồng giữa các nhóm.

```java
public final class StaffSchedule {
	/** Loại việc. */
	public static final String APPT = "APPT";
	public static final String WARRANTY = "WARRANTY";
	public static final String TRADE_IN = "TRADE_IN";
	/** Lịch hẹn showroom / khảo sát (F11) chiếm ±60 phút. */
	public static final long APPT_GAP_MINUTES = 60;
	/** Việc bảo hành / lắp đặt (F12) chiếm ±120 phút. */
	public static final long WARRANTY_GAP_MINUTES = 120;
	/** Thu đồ cũ tại nhà / showroom (F13) chiếm ±90 phút. */
	public static final long TRADE_IN_GAP_MINUTES = 90;

	public static boolean isBusy(EntityManager em, Long staffId,
			LocalDateTime when, String job, Long excludeId);
}
```

*(Cập nhật 12/12/2026 theo câu 9.2 của `trade-in.md`: thêm việc thu đồ cũ F13; tham số `boolean warrantyJob` + 2 id loại trừ đổi thành `String job` + 1 `excludeId`.)*

Quy tắc: khoảng chặn = khoảng **lớn hơn** của 2 việc đang so (`gap(job)` so với `gap(việc kia)`).
- So với lịch hẹn F11 `CONFIRMED` (named query có sẵn `Appointment.countStaffBusy`).
- So với việc bảo hành `ASSIGNED` / `IN_PROGRESS` (`WarrantyClaim.countTechBusy`).
- So với yêu cầu thu cũ `SCHEDULED` (bảng `trade_in_requests`, cột `staff_id`, `scheduled_at`, index `ix_tir_staff` — **bảng có sẵn nhờ PR CSDL**). Lúc làm F12 chưa có entity `TradeInRequest`, nên đếm bằng **native query** (hằng `String` trong lớp): `SELECT COUNT(*) FROM trade_in_requests WHERE staff_id = ?1 AND status = 'SCHEDULED' AND scheduled_at > ?2 AND scheduled_at < ?3 AND id <> ?4`. Kết quả ép `((Number) …).longValue()`. Coder #8 không phải sửa lại `StaffSchedule`.
- `excludeId` chỉ áp cho bản ghi **cùng loại** với `job` (đổi giờ không tự chặn chính nó); loại khác truyền `-1L`. `null` → `-1L`.
- Trả `true` nếu 1 trong 3 đếm > 0.
- Gọi: F11 `isBusy(em, staffId, when, APPT, a.getId())`; F12 `isBusy(em, techId, when, WARRANTY, id)`; F13 (`TradeInService.schedule`, coder #8) `isBusy(em, staffId, at, TRADE_IN, id)`.

**Sửa `AppointmentService`** (Huy, F11; khối `EDITn @vy` hoặc `@huy`): xóa hằng `STAFF_GAP_MINUTES` và hàm private `staffBusy`; 2 chỗ gọi (`confirm`, `reschedule`) đổi thành `StaffSchedule.isBusy(em, staffId, when, StaffSchedule.APPT, a.getId())`. Javadoc chỗ nào nhắc `STAFF_GAP_MINUTES` sửa theo. Lỗi giữ khóa `error.appt.staffBusy` / `error.appt.staffBusyNewTime` nhưng **sửa câu chữ** (mục 7 i18n) vì giờ có thể bận do việc bảo hành hoặc thu đồ cũ.

### 5.3 Từng hàm của `WarrantyService`

- **`prepare(orderItemId, userId)`** — `@TransactionAttribute(SUPPORTS)` (ném lỗi để servlet hiện, bẫy 5.3 `CLAUDE.md`).
  1. `orderService.findDeliveredItem(orderItemId, userId)` (sai chủ / chưa giao → `error.order.notDelivered`).
  2. `OrderItem it = em.find(OrderItem.class, orderItemId)`; đơn `RETURNED` → `error.warranty.returned`.
  3. `countOpenByItem > 0` → `error.warranty.openExists`.
  4. Trả `it` (JSP đọc `productName`, `variantDesc`, `order.code`, `warrantyUntilText`, `underWarranty`, `warrantyMonths`).
  > Đọc `order_items` / `orders` qua quan hệ JPA của món (như F10 đọc `r.orderItem.variant.product`), không viết truy vấn vào bảng của Nhóm 3.
- **`create(userId, form, images)`** — REQUIRED.
  1. `OrderItem it = prepare(form.getOrderItemId(), userId)`.
  2. Lỗi theo ô (gom `Map<String,String> errors`, ném `new BusinessException(errors)` 1 lần):
     | Ô | Điều kiện | Khóa |
     | --- | --- | --- |
     | `type` | không thuộc `TYPES` (`CatalogUtil.isOneOf`) | `error.warranty.type` |
     | `description` | `TextUtil.trimToNull` rỗng | `error.warranty.descRequired` |
     | `description` | `CatalogUtil.tooLong(…, MAX_DESCRIPTION)` | `error.warranty.descTooLong` |
     | `addressId` | `addressService.findOwned(addressId, userId) == null` | `error.warranty.address` |
     | `preferredDate` | có nhập mà sai định dạng, trước ngày mai, hoặc sau `today + MAX_DAYS_AHEAD` | `error.warranty.preferredDate` |
     | `images` | `size() > MAX_IMAGES` | `error.warranty.tooManyImages` |
     | `images` | link không bắt đầu bằng `/uploads/warranty/` | `error.warranty.image` |
  3. `service_address` = `receiver + " · " + phone + " · " + address.getFullText()`, cắt 500 ký tự (bảng không có cột điện thoại).
  4. `paid = !it.isUnderWarranty()`, `fee = ZERO`, `status = NEW`, `code = ShopUtil.nextCode(em, "WarrantyClaim", "BH")`, `user = em.getReference(User.class, userId)`, `orderItem = it`, `images = JsonUtil.toArray(images)`.
  5. `em.persist(c); try { em.flush(); } catch (PersistenceException ex) { throw new BusinessException("error.warranty.conflict"); }` — chú thích: gửi 2 lần cùng lúc vướng `ux_wc_open` hoặc trùng `uq_wc_code`.
- **`listMine`** — SUPPORTS. `PageResult.fetch`, `WHERE x.user.id = :u ORDER BY x.createdAt DESC, x.id DESC`, `JOIN FETCH x.orderItem`.
- **`findMine(id, userId)`** — SUPPORTS. `JOIN FETCH x.orderItem i JOIN FETCH i.order LEFT JOIN FETCH x.technician WHERE x.id = :id AND x.user.id = :u`; không có → `null` (chống IDOR).
- **`cancelMine(id, userId)`** — REQUIRED. Tìm như `findMine` + khóa `PESSIMISTIC_WRITE`; `null` → `error.warranty.notFound`; khác `NEW` → `error.warranty.notNew`; `status = CANCELLED` (không xóa dòng, không xóa ảnh; `fee` vẫn 0, không có kỹ thuật viên → đúng `ck_wc_assign` mới). Trả bản ghi (flash lấy `code`).
- **`search(keyword, status, type, technicianId, page, size)`** — SUPPORTS. JPQL dựng động (chỉ `setParameter` tham số có trong câu; `status`/`type` qua `CatalogUtil.isOneOf`). `JOIN x.orderItem i JOIN i.order o JOIN x.user u`. `keyword` (`TextUtil.likePattern`): `LOWER(x.code)`, `LOWER(o.code)`, `LOWER(i.productName)`, `LOWER(u.username)`, `LOWER(u.fullName)`, `u.phone` `LIKE :kw ESCAPE '\'`. Sắp **mới nhất trước**; riêng tab `ASSIGNED` sắp `x.scheduledAt ASC`.
- **`countByStatus()`** — SUPPORTS. `ShopUtil.countByStatus(em, "WarrantyClaim")` (có `ALL`, gồm cả `CANCELLED`).
- **`findById(id)`** — SUPPORTS. Như `findMine` nhưng không lọc user, `JOIN FETCH x.user`.
- **`assign(id, technicianId, date, time, fee)`** — REQUIRED.
  1. `lock(id)` (private: `em.find(WarrantyClaim.class, id, LockModeType.PESSIMISTIC_WRITE)`, `null` → `error.warranty.notFound`).
  2. Phải `NEW` hoặc `ASSIGNED` → ngược lại `error.warranty.notAssignable`.
  3. Lỗi theo ô:
     | Ô | Điều kiện | Khóa |
     | --- | --- | --- |
     | `technicianId` | không có / không `ACTIVE` / không phải STAFF, ADMIN (như `AppointmentService.confirm`) | `error.warranty.techInvalid` |
     | `time` | `date` / `time` trống hoặc sai | `error.warranty.timeRequired` |
     | `time` | trước `now` | `error.warranty.timePast` |
     | `time` | sau `today + MAX_DAYS_AHEAD` | `error.warranty.timeTooFar` |
     | `fee` | `paid`, có nhập mà `CatalogUtil.parseMoney` null / < 0 | `error.warranty.fee` |
     | `technicianId` | `StaffSchedule.isBusy(em, techId, when, StaffSchedule.WARRANTY, id)` | `error.warranty.techBusy` |
  4. `technician`, `scheduledAt` (bỏ giây), `status = ASSIGNED`; `paid`: `fee` = phí dự kiến (trống giữ nguyên); không `paid`: `fee = 0`. `em.flush()`.
- **`start(id)`** — REQUIRED. `lock`; khác `ASSIGNED` → `error.warranty.notAssigned`; giờ hẹn sau bây giờ (tới phút) → `error.warranty.notYet`; `status = IN_PROGRESS`. `complete` cũng kiểm `isStarted()` (kể cả bản ghi IN_PROGRESS có hẹn ở tương lai).
- **`complete(id, resultNote, fee)`** — REQUIRED. `lock`; khác `IN_PROGRESS` → `error.warranty.notInProgress`. `resultNote` không bắt buộc, quá `MAX_NOTE` → ô `resultNote` `error.warranty.noteTooLong`. `paid`: `fee` bắt buộc ≥ 0 → ô `fee` `error.warranty.feeRequired`; không `paid`: `fee = 0`. `completedAt = now`, `status = DONE`.
- **`reject(id, resultNote)`** — REQUIRED. `lock`; không `isOpen()` → `error.warranty.closed`. `resultNote` trống → `error.warranty.reasonRequired`; quá dài → `error.warranty.noteTooLong`. `status = REJECTED`, `fee = 0`. Giữ `technician`, `scheduledAt` nếu có.

### 5.4 Trường hợp biên

| Tình huống | Xử lý |
| --- | --- |
| `item` chữ / không tồn tại / của người khác / đơn chưa giao | `error.order.notDelivered` → flash đỏ, về `/account/orders` |
| Đơn `RETURNED` | `error.warranty.returned`; link không hiện |
| Đơn `RETURN_REQUESTED` | Cho gửi (hàng còn ở nhà khách) |
| Sản phẩm 0 tháng | `paid = 1` ngay; *Sản phẩm không có bảo hành…* |
| Đúng ngày hết hạn | Vẫn trong hạn |
| Admin sửa `warranty_months` sản phẩm sau khi bán | Không ảnh hưởng đơn cũ (đã chụp) |
| Đã có yêu cầu `DONE` / `REJECTED` / `CANCELLED` cho món | Cho gửi mới (`ux_wc_open` chỉ tính yêu cầu mở) |
| Khách chưa có địa chỉ | Form báo + link `/account/addresses/new`, nút Gửi `disabled` |
| > 5 ảnh / SVG / > 5 MB, hoặc lưu CSDL lỗi | `Uploads.saveAll` chặn trước khi lưu / xóa ảnh vừa lưu, báo ô `images` |
| Gửi 2 lần cùng lúc | `ux_wc_open` → `error.warranty.conflict` |
| Hai nhân viên cùng thao tác 1 yêu cầu | Khóa dòng; người sau nhận lỗi trạng thái |
| Phân công đồng thời cùng kỹ thuật viên cùng giờ (2 yêu cầu, hoặc 1 lịch hẹn F11 + 1 yêu cầu) | Có thể lọt (không biểu diễn được khung ±phút bằng unique index); chấp nhận, ghi mục 6 |
| Đổi lịch yêu cầu `ASSIGNED` sang giờ gần giờ cũ | Không tự chặn chính nó (`excludeClaimId = id`) |
| Đổi giờ lịch hẹn F11 | `excludeApptId = a.getId()` như cũ |
| `status`, `type` trên URL sai | Bỏ qua, hiện tất cả |

### 5.5 Giao dịch
- Ghi (`create`, `cancelMine`, `assign`, `start`, `complete`, `reject`): REQUIRED. Đọc: SUPPORTS.
- Ảnh trên đĩa ngoài transaction: `Uploads.saveAll` dọn khi lỗi. Hủy không xóa ảnh.
- Email gửi ở servlet sau khi EJB trả về; `MailService` chạy nền, lỗi chỉ ghi log.

### 5.6 Dùng chung với F10 (không chép code)
- `Uploads.saveAll(req, uploads, field, folder, max, tooManyKey, save)` + `Uploads.SaveAll<T>`: đã có trong cây làm việc (F10). F12 gọi với `"images"`, `"warranty"`, `WarrantyServiceLocal.MAX_IMAGES`, `"error.warranty.tooManyImages"`.
- **Tạo `util/JsonUtil.java`** (Author Vy): `static String toArray(List<String> items)` (rỗng / null → `null`, dùng `jakarta.json.Json.createArrayBuilder`) và `static List<String> toList(String json)` (null / lỗi → `List.of()`). Sửa `ReviewService` (hàm tạo JSON, hiện dùng `Json.createArrayBuilder`) và `Review.getImageList` (hiện dùng `Json.createReader`) gọi `JsonUtil`.

## 6. Bảo mật & rủi ro

- **IDOR:** `userId` luôn từ `WebUtils.currentUser(req).getId()`. `prepare`/`create` qua `findDeliveredItem(itemId, userId)`; `findMine`/`cancelMine` lọc `x.user.id = :u`; `addressId` qua `AddressService.findOwned`.
- **Phân quyền:** `/account/*` đã bắt đăng nhập; `/admin/*` đã chặn CUSTOMER. Không sửa `AuthFilter`.
- **CSRF:** form multipart gửi `_csrf` trên URL; các form POST khác có ô ẩn `_csrf`.
- **XSS:** `description`, `serviceAddress`, `resultNote`, tên khách / sản phẩm / kỹ thuật viên in bằng `<c:out>`; xuống dòng bằng `white-space: pre-line`. `<fmt:param>` là chữ người dùng nhập bọc `${fn:escapeXml(...)}`. Email qua `MailHtml`.
- **Upload:** `UploadService` (byte đầu, chặn SVG / HEIC, ≤ 5 MB); `@MultipartConfig` không giới hạn. Ảnh `/uploads/warranty/…` ai có link đều xem được (giống ảnh đánh giá) — chấp nhận cho đồ án.
- **Dữ liệu cá nhân:** `service_address` có tên + SĐT; chỉ hiện ở trang chủ yêu cầu và khu quản trị. Yêu cầu `CANCELLED` vẫn giữ (đúng quyết định câu 9.3).
- **Trùng lịch lúc đồng thời** (cả chéo F11–F12): không có ràng buộc CSDL, có thể lọt khi 2 người bấm cùng lúc; chấp nhận.
- **Hồi quy F11:** sửa `AppointmentService` (xác nhận, đổi giờ) — phải chạy lại kịch bản F11 ở mục 8.
- **Email theo ngôn ngữ của nhân viên** (giống `AppointmentMail`).
- **Ảnh hưởng thành viên khác:** `OrderItem` (3 hàm hạn bảo hành), `account/order-view.jsp` (Nhật). `OrderService.newItem`, `FurnitureShop.sql`, `SeedData.sql` đã sửa ở PR CSDL. Ghi nhật ký `CLAUDE.md`, báo Nhật.

## 7. Danh sách việc cho homenest-coder (theo thứ tự)

| # | File (tạo mới / sửa) | Việc cần làm | Phụ thuộc |
| --- | --- | --- | --- |
| 0 | — | **Kiểm PR CSDL `huy/db-f12-f9-f13` (`docs/plans/db-f12-f9-f13.md`) đã merge vào `main` và CSDL trên máy đã tạo lại** (có `order_items.warranty_months`, `ux_wc_open`, bảng `trade_in_requests`, field `OrderItem.warrantyMonths`). Kiểm F10 đã xong (`Uploads.saveAll`). Chưa đủ thì dừng, báo người dùng | PR CSDL, F10 |
| 1 | ~~Sửa `database/FurnitureShop.sql`~~ | **Đã làm ở PR CSDL `huy/db-f12-f9-f13`.** Không sửa | — |
| 2 | ~~Sửa `database/SeedData.sql`~~ | **Đã làm ở PR CSDL** (cột `warranty_months` cho đơn mẫu F10, 4 yêu cầu bảo hành mẫu, `full_name` User = `Nguyễn Văn An`). Không sửa | — |
| 3 | Sửa `entity/OrderItem.java` (Nhóm 3) | Mục 5.2: field `warrantyMonths` **đã có từ PR CSDL**; chỉ thêm `getWarrantyUntil`, `isUnderWarranty`, `getWarrantyUntilText` (khối EDIT kế tiếp @vy) | 0 |
| 4 | ~~Sửa `service/OrderService.java`~~ | **Đã làm ở PR CSDL** (dòng chụp `warrantyMonths` trong `newItem`). Không sửa | — |
| 5 | Tạo `util/JsonUtil.java`; sửa `ReviewService`, `Review` (F10) | Mục 5.6 | F10 xong |
| 6 | Sửa `entity/WarrantyClaim.java` | Mục 5.2; khối EDIT1 @vy | 5 |
| 7 | Tạo `util/StaffSchedule.java` (Author Vy) | Mục 5.2a (bản cập nhật: 3 loại việc, đếm cả `trade_in_requests` SCHEDULED bằng native query) | 6 |
| 8 | Sửa `service/AppointmentService.java` (Huy, F11) | Mục 5.2a: bỏ `STAFF_GAP_MINUTES`, `staffBusy`; gọi `StaffSchedule.isBusy`. Khối EDIT. **Build được** | 7 |
| 9 | Tạo `dto/WarrantyForm.java` | Mục 5.1 | — |
| 10 | Tạo `service/WarrantyServiceLocal.java`, `WarrantyService.java` | Mục 5.1, 5.3. `@EJB OrderServiceLocal`, `@EJB AddressServiceLocal`; private `lock(id)`, `when(date, time)`. **Build được** | 3, 6, 7, 9 |
| 11 | Tạo `web/util/WarrantyMail.java` | Mẫu `AppointmentMail`: hằng `ASSIGNED`, `RESCHEDULED`, `DONE`, `REJECTED`; `send(req, mail, claim, kind)`; bảng: mã, sản phẩm, loại, trạng thái, kỹ thuật viên, giờ hẹn, địa chỉ, phí (khi `paid`), kết quả / lý do. Bỏ qua nếu `user.email` null | 10 |
| 12 | Tạo `controller/AccountWarrantyServlet.java` | `urlPatterns = {"/account/warranty", "/account/warranty/*"}`, `@MultipartConfig` (không giới hạn), `accountTab = "warranty"`. GET `/` `listMine(…, 10)`; GET `/view` `findMine` (null → flash `error.warranty.notFound` + về danh sách); GET `/new` `prepare` (lỗi → flash + `/account/orders`), `addresses`, `todayIso`, `maxDateIso`. POST `/new`: `prepare` lại, dựng `WarrantyForm`, `Uploads.saveAll(…, urls -> warrantyService.create(me.getId(), form, urls))` → flash `warranty.flash.created` → `/account/warranty/view?id=`; `BusinessException` → `I18n.showErrors`, giữ `form`, forward lại. POST `/cancel`: `cancelMine` → flash `warranty.flash.cancelled` → về `/account/warranty/view?id=`; lỗi → `AccountAppointmentServlet.firstError` | 10 |
| 13 | Tạo `views/account/warranty-form.jsp` | Như `account/review-form.jsp`: tên món + phân loại + mã đơn; khối hạn (`warranty.form.until` / `.paid` / `.none`). Form multipart (`_csrf` trên URL + ô ẩn), ô ẩn `item`; radio `type` 3 loại + gợi ý `warranty.typeHint.*`; `textarea description maxlength=2000 required`; `select addressId` (mặc định địa chỉ mặc định; trống → `warranty.form.noAddress` + link, nút `disabled`); `input type=date preferredDate min/max` + `warranty.form.preferredHint`; `input type=file images multiple accept="image/*"` + `warranty.form.imagesHint`. Lỗi `${errors.*}`, `${error}` | 12 |
| 14 | Tạo `views/account/warranty.jsp` | Thẻ (mẫu `orders.jsp`): mã, sản phẩm, loại, trạng thái, ngày gửi, nhãn *Có tính phí*; trống → `warranty.mine.empty` + `warranty.mine.howTo`; phân trang | 12 |
| 15 | Tạo `views/account/warranty-view.jsp` | Thanh tiến độ 4 bước (`ord-steps` của `shop.css`); `REJECTED` / `CANCELLED` không hiện thanh, hiện hộp trạng thái (lý do nếu có). `acc-facts`: loại, sản phẩm + link đơn, hạn, địa chỉ, ngày mong muốn, kỹ thuật viên, giờ hẹn, phí (`paid`: số tiền hoặc `warranty.feePending`), kết quả, hoàn tất; mô tả `pre-line`; ảnh mở tab mới. `NEW`: form POST `/account/warranty/cancel` `data-confirm` (`warranty.confirm.cancel`, `fn:escapeXml(code)`) | 12 |
| 16 | Tạo `assets/css/warranty.css` | `.wc-photos` (80×80 `object-fit: cover`), `.wc-body { white-space: pre-line }`, nhãn hạn (xanh / cam), nhãn `CANCELLED` (xám), radio loại dạng thẻ | — |
| 17 | Sửa `views/account/order-view.jsp` (Nhật) | Trong vòng `order.items`, cạnh nút đánh giá F10: `not empty order.deliveredAt` và `st` là `DELIVERED`/`RETURN_REQUESTED` → link `/account/warranty/new?item=${it.id}` (`warranty.request`). Cập nhật chú thích đầu file (@vy) | 12. **Đọc lại file lúc code** |
| 18 | Sửa `views/account/_nav.jspf` | Link `/account/warranty`, `accountTab == 'warranty'`, `warranty.mine.nav` (sau *Lịch hẹn*); cập nhật chú thích đầu file | **Đọc lại file lúc code** |
| 19 | Sửa `views/common/site-header.jspf` | Menu tài khoản: link `/account/warranty` cạnh lịch hẹn / thuê | **Đọc lại file lúc code** |
| 20 | Tạo `controller/admin/AdminWarrantyServlet.java` | `extends AbstractAdminServlet`, `urlPatterns = {"/admin/warranty", "/admin/warranty/*"}`, `activeMenu = "warranty"`, `PAGE_SIZE = 15`. GET `/`: `q`, `status`, `type`, `techId`, `page(req)` → `result`, `counts`, `statuses`, `staffList`. GET `/view`: `findById` (null → flash + danh sách), `claim`, `staffList`, `todayIso`, `maxDateIso`. POST `/assign` (trạng thái trước `ASSIGNED` → email `RESCHEDULED`, không thì `ASSIGNED`), `/start`, `/complete`, `/reject` → flash `warranty.flash.*` → `WarrantyMail.send` (trừ `start`); lỗi → flash lỗi ô đầu (như `AdminAppointmentServlet`). Luôn về `/admin/warranty/view?id=` | 10, 11 |
| 21 | Tạo `views/admin/warranty/list.jsp` | Mẫu `admin/appointments/list.jsp`: 7 tab (gồm *Đã hủy*) + số đếm, ô tìm, chọn loại, chọn kỹ thuật viên; bảng: Mã, Sản phẩm, Khách, Loại, Giờ hẹn, Kỹ thuật viên, Tính phí, Trạng thái, Ngày gửi; `_pager.jspf` | 20 |
| 22 | Tạo `views/admin/warranty/view.jsp` | Mẫu `admin/appointments/view.jsp`: thông tin + khách + mã đơn (link `/admin/orders/view?id=`) + hạn, mô tả, ảnh. Thao tác: `NEW`/`ASSIGNED` → form phân công (kỹ thuật viên, `date`, `time`, `fee` khi `paid`; nút `warranty.action.assign` / `.reschedule`); `ASSIGNED` → Bắt đầu (khóa + `warranty.admin.notStartedHint` nếu chưa tới giờ hẹn; `IN_PROGRESS` chưa tới giờ: nút Hoàn tất khóa + cùng dòng giải thích); `IN_PROGRESS` → form hoàn tất; còn mở → `<details>` Từ chối. `CANCELLED`: chỉ xem, ghi `warranty.admin.cancelledByCustomer` | 20 |
| 23 | Sửa `views/admin/_sidebar.jspf` | Thay nút `js-coming-soon` `nav.warranty` bằng `<a class="nav-a ${activeMenu == 'warranty' ? 'on' : ''}" href="${ctx}/admin/warranty">`, giữ `#i-shield-check` | 20. **Đọc lại file lúc code** |
| 24 | Sửa `messages_vi.properties` **và** `messages_en.properties` | Thêm khối khóa ở bảng dưới (cuối file); **sửa câu** 2 khóa có sẵn `error.appt.staffBusy`, `error.appt.staffBusyNewTime`; đếm lại cho 2 file khớp | **Đọc lại 2 file lúc code** |
| 25 | `CLAUDE.md` — **coder không sửa, reporter làm sau khi Huy test** | ✅ dòng 5 mục 0.1.1; tiến độ mục 1; nhật ký mục 2 (ghi: CSDL đã đổi ở PR CSDL `huy/db-f12-f9-f13`; file người khác: Nhật `OrderItem`, `OrderService`, `order-view.jsp`; F11 `AppointmentService` dùng `StaffSchedule`; F10 `ReviewService`, `Review`, `SeedData.sql`); mục 5.2 ghi `createFromQuote` phải chụp `warranty_months`; mục 5.3 thêm bẫy "chèn `order_items` phải có `warranty_months`" | Cuối cùng |

**Sửa câu 2 khóa có sẵn (F11):**

| Khóa | VI mới | EN mới |
| --- | --- | --- |
| `error.appt.staffBusy` | Nhân viên này đã có lịch hẹn, việc bảo hành hoặc lịch thu đồ cũ gần giờ này. | This staff member already has an appointment, warranty job or trade-in pickup near this time. |
| `error.appt.staffBusyNewTime` | Nhân viên phụ trách đã có lịch hẹn, việc bảo hành hoặc lịch thu đồ cũ gần giờ mới. | The assigned staff already has an appointment, warranty job or trade-in pickup near the new time. |

**Khóa i18n thêm mới (VI / EN)** — không dùng `"` và `'`; `&` viết `&amp;`:

| Khóa | VI | EN |
| --- | --- | --- |
| `warranty.mine.nav` | Bảo hành của tôi | My warranty requests |
| `warranty.mine.title` | Bảo hành của tôi · HomeNest | My warranty requests · HomeNest |
| `warranty.mine.empty` | Bạn chưa gửi yêu cầu bảo hành nào. | You have no warranty requests yet. |
| `warranty.mine.howTo` | Mở Đơn của tôi, chọn đơn đã giao rồi bấm Yêu cầu bảo hành cạnh sản phẩm. | Open My orders, choose a delivered order and click Request service next to the item. |
| `warranty.request` | Yêu cầu bảo hành | Request service |
| `warranty.code` / `.product` / `.order` / `.type` / `.status` / `.description` / `.images` / `.address` / `.preferredDate` / `.technician` / `.scheduledAt` / `.fee` / `.resultNote` / `.completedAt` / `.createdAt` / `.customer` | Mã / Sản phẩm / Đơn hàng / Loại yêu cầu / Trạng thái / Mô tả / Ảnh / Địa chỉ làm việc / Ngày mong muốn / Kỹ thuật viên / Giờ hẹn / Phí / Kết quả / Hoàn tất lúc / Ngày gửi / Khách hàng | Code / Product / Order / Request type / Status / Description / Photos / Service address / Preferred date / Technician / Appointment / Fee / Result / Completed at / Submitted / Customer |
| `warranty.type.REPAIR` / `.MAINTENANCE` / `.ASSEMBLY` | Sửa chữa / Bảo trì / Lắp đặt | Repair / Maintenance / Assembly |
| `warranty.typeHint.REPAIR` / `.MAINTENANCE` / `.ASSEMBLY` | Sản phẩm hư hỏng, lỗi kỹ thuật. / Vệ sinh, siết lại, kiểm tra định kỳ. / Lắp ráp, lắp lại hoặc dời vị trí. | Damaged or faulty product. / Cleaning, tightening, routine check. / Assemble, reassemble or relocate. |
| `warranty.status.NEW` / `.ASSIGNED` / `.IN_PROGRESS` / `.DONE` / `.REJECTED` / `.CANCELLED` | Mới gửi / Đã phân công / Đang xử lý / Hoàn tất / Từ chối / Đã hủy | New / Assigned / In progress / Done / Rejected / Cancelled |
| `warranty.paid` / `warranty.free` | Có tính phí / Trong bảo hành | Chargeable / Under warranty |
| `warranty.feePending` | Nhân viên sẽ báo phí. | Staff will confirm the fee. |
| `warranty.form.title` | Yêu cầu bảo hành · HomeNest | Request service · HomeNest |
| `warranty.form.heading` | Yêu cầu bảo hành &amp; lắp đặt | Warranty &amp; assembly request |
| `warranty.form.until` | Còn bảo hành đến {0}. | Under warranty until {0}. |
| `warranty.form.paid` | Đã hết hạn bảo hành ({0}), yêu cầu này có tính phí. | Warranty expired ({0}); this request is chargeable. |
| `warranty.form.none` | Sản phẩm không có bảo hành, yêu cầu này có tính phí. | This product has no warranty; this request is chargeable. |
| `warranty.form.noAddress` | Bạn chưa có địa chỉ. Thêm địa chỉ để kỹ thuật viên tới làm. | You have no address yet. Add one so our technician can visit. |
| `warranty.form.imagesHint` | Tối đa {0} ảnh, mỗi ảnh không quá 5 MB. | Up to {0} photos, 5 MB each. |
| `warranty.form.preferredHint` | Không bắt buộc. Nhân viên sẽ gọi để chốt giờ. | Optional. Our staff will call to confirm the time. |
| `warranty.form.submit` | Gửi yêu cầu | Submit request |
| `warranty.confirm.cancel` | Hủy yêu cầu {0}? | Cancel request {0}? |
| `warranty.action.cancel` / `.assign` / `.reschedule` / `.start` / `.complete` / `.reject` | Hủy yêu cầu / Phân công / Đổi lịch / Bắt đầu xử lý / Hoàn tất / Từ chối | Cancel request / Assign / Reschedule / Start / Complete / Reject |
| `warranty.flash.created` / `.cancelled` | Đã gửi yêu cầu {0}. / Đã hủy yêu cầu {0}. | Request {0} submitted. / Request {0} cancelled. |
| `warranty.flash.assigned` / `.started` / `.completed` / `.rejected` | Đã phân công yêu cầu {0}. / Yêu cầu {0} đang được xử lý. / Đã hoàn tất yêu cầu {0}. / Đã từ chối yêu cầu {0}. | Request {0} assigned. / Request {0} is in progress. / Request {0} completed. / Request {0} rejected. |
| `warranty.admin.title` | Bảo hành &amp; lắp đặt · Quản trị HomeNest | Warranty &amp; assembly · HomeNest Admin |
| `warranty.admin.intro` | Yêu cầu sửa chữa, bảo trì, lắp đặt cho món của đơn đã giao. | Repair, maintenance and assembly requests for delivered items. |
| `warranty.admin.search` | Tìm mã, mã đơn, sản phẩm, khách… | Search code, order, product, customer… |
| `warranty.admin.allTypes` / `.allTechs` / `.all` | Mọi loại / Mọi kỹ thuật viên / Tất cả | All types / All technicians / All |
| `warranty.admin.empty` | Không có yêu cầu phù hợp. | No matching requests. |
| `warranty.admin.until` | Hạn bảo hành | Warranty until |
| `warranty.admin.feeEstimate` / `.feeFinal` | Phí dự kiến (VND) / Phí (VND) | Estimated fee (VND) / Fee (VND) |
| `warranty.admin.notStartedHint` | Chưa tới giờ hẹn, chưa bắt đầu hoặc hoàn tất được. | The appointment time has not come yet, so you cannot start or complete. |
| `warranty.admin.cancelledByCustomer` | Khách đã tự hủy yêu cầu này. | The customer cancelled this request. |
| `mail.warranty.greeting` | Chào {0}, | Hello {0}, |
| `mail.warranty.assigned.subject` / `.intro` | [HomeNest] Yêu cầu {0} đã được phân công / Kỹ thuật viên {0} sẽ tới vào {1}. | [HomeNest] Request {0} has been scheduled / Technician {0} will visit at {1}. |
| `mail.warranty.rescheduled.subject` / `.intro` | [HomeNest] Yêu cầu {0} đổi lịch / Lịch làm việc đã đổi: kỹ thuật viên {0}, lúc {1}. | [HomeNest] Request {0} rescheduled / New schedule: technician {0} at {1}. |
| `mail.warranty.done.subject` / `.intro` | [HomeNest] Yêu cầu {0} đã hoàn tất / Yêu cầu của bạn đã được xử lý xong. | [HomeNest] Request {0} completed / Your request has been completed. |
| `mail.warranty.rejected.subject` / `.intro` | [HomeNest] Yêu cầu {0} bị từ chối / Rất tiếc, yêu cầu không được chấp nhận. Lý do: {0} | [HomeNest] Request {0} was rejected / Sorry, your request was not accepted. Reason: {0} |
| `error.warranty.notFound` | Không tìm thấy yêu cầu bảo hành. | Warranty request not found. |
| `error.warranty.returned` | Đơn đã trả hàng, không gửi yêu cầu bảo hành được. | This order was returned; no service request is possible. |
| `error.warranty.openExists` | Món này đang có yêu cầu chưa xử lý xong. | This item already has an open request. |
| `error.warranty.conflict` | Yêu cầu bị trùng, vui lòng tải lại trang và thử lại. | Duplicate request, please reload and try again. |
| `error.warranty.type` | Vui lòng chọn loại yêu cầu. | Please choose a request type. |
| `error.warranty.descRequired` / `.descTooLong` | Vui lòng mô tả tình trạng. / Mô tả tối đa 2000 ký tự. | Please describe the problem. / Description must be at most 2000 characters. |
| `error.warranty.address` | Vui lòng chọn địa chỉ trong sổ địa chỉ. | Please choose an address from your address book. |
| `error.warranty.preferredDate` | Ngày mong muốn phải từ ngày mai đến 60 ngày tới. | Preferred date must be between tomorrow and 60 days ahead. |
| `error.warranty.tooManyImages` / `.image` | Chỉ được tải tối đa 5 ảnh. / Ảnh không hợp lệ. | You can upload at most 5 photos. / Invalid photo. |
| `error.warranty.notNew` | Chỉ hủy được yêu cầu chưa được phân công. | Only requests not yet assigned can be cancelled. |
| `error.warranty.notAssignable` / `.notAssigned` / `.notInProgress` / `.closed` | Yêu cầu không còn phân công được. / Yêu cầu chưa được phân công. / Yêu cầu chưa ở trạng thái đang xử lý. / Yêu cầu đã kết thúc. | This request can no longer be assigned. / This request is not assigned. / This request is not in progress. / This request is already closed. |
| `error.warranty.notYet` | Chưa tới giờ hẹn. | The appointment time has not come yet. |
| `error.warranty.techInvalid` | Vui lòng chọn kỹ thuật viên đang hoạt động. | Please choose an active technician. |
| `error.warranty.techBusy` | Kỹ thuật viên đã có lịch hẹn, lịch thu đồ cũ hoặc việc bảo hành khác trong khoảng 2 giờ quanh giờ này. | The technician has another appointment or warranty job within 2 hours of this time. |
| `error.warranty.timeRequired` / `.timePast` / `.timeTooFar` | Vui lòng chọn ngày và giờ hẹn. / Giờ hẹn đã qua. / Giờ hẹn tối đa 60 ngày tới. | Please choose a date and time. / That time has passed. / Appointment must be within 60 days. |
| `error.warranty.fee` / `.feeRequired` | Phí không hợp lệ. / Vui lòng nhập phí (0 nếu miễn phí). | Invalid fee. / Please enter the fee (0 if free). |
| `error.warranty.reasonRequired` / `.noteTooLong` | Vui lòng nhập lý do từ chối. / Tối đa 1000 ký tự. | Please enter a reason. / At most 1000 characters. |

Dùng lại: `error.order.notDelivered`, `error.upload.*`, `nav.warranty`, `common.*`, `mail.signature`.

## 8. Kịch bản kiểm thử cho homenest-coder

Chuẩn bị (Playwright, `http://localhost:8080/furniture`):
- CSDL đã tạo lại theo PR CSDL `huy/db-f12-f9-f13` (kiểm script thuộc kế hoạch `db-f12-f9-f13.md` mục 8, không kiểm lại ở đây).
- `Admin` ở `/admin/products`: chọn sản phẩm P0, đặt *Bảo hành (tháng)* = 0; P12 giữ ≥ 12 tháng.
- `User`: có ≥ 1 địa chỉ; đặt đơn A (COD) gồm 1 biến thể P12 + 1 biến thể P0; đơn B (1 món) để PENDING. `Admin`: đơn A xác nhận → giao → đã giao.
- Ảnh: 2 JPG thật, 1 SVG, 6 JPG nhỏ.

| # | Vai trò | URL | Bước | Kết quả mong đợi |
| --- | --- | --- | --- | --- |
| 1 | Staff | `/admin/warranty` | Mở menu *Bảo hành & lắp đặt* | Dữ liệu mẫu: tab *Mới gửi (1)*, *Đã phân công (1)*, *Hoàn tất (1)*, *Đã hủy (1)* |
| 2 | User | `/account/warranty` | Mở | 4 yêu cầu mẫu; `BH20261201-0001` *Đã hủy*, không có nút Hủy |
| 3 | User | `/account/orders/view?id={B}` | Mở đơn PENDING | Không có link *Yêu cầu bảo hành* |
| 4 | User | `/account/orders/view?id={A}` | Mở đơn đã giao | Mỗi món có link (cùng hàng với *Viết đánh giá* F10) |
| 5 | User | `/account/warranty/new?item={món P12}` | Mở form | *Còn bảo hành đến {ngày giao + N tháng}* |
| 6 | User | `/account/warranty/new?item={món P0}` | Mở form | *Sản phẩm không có bảo hành, yêu cầu này có tính phí.* |
| 7 | User | `/account/warranty/new?item={món B}`, `?item=abc`, `?item=999999` | Gõ URL | Về `/account/orders`, flash *Chỉ thực hiện được với sản phẩm trong đơn hàng đã giao.*; không 500 |
| 8 | User | form món P12 | Bỏ trống mô tả (gỡ `required`), Gửi | Lỗi dưới ô mô tả, giữ lựa chọn |
| 9 | User | form món P12 | Chọn 6 ảnh | *Chỉ được tải tối đa 5 ảnh.*; không có file mới trong `homenest-uploads/warranty` (Cần người dùng kiểm thư mục nếu Playwright không đọc được ổ đĩa) |
| 10 | User | form món P12 | SVG + JPG | Lỗi SVG ở ô ảnh; JPG vừa lưu bị xóa |
| 11 | User | form món P12 | `request.post` với `addressId` của Admin | *Vui lòng chọn địa chỉ trong sổ địa chỉ.* |
| 12 | User | form món P12 | REPAIR, mô tả `<script>alert(1)</script>` + 2 dòng, 2 JPG, ngày mai, Gửi | Về chi tiết, flash *Đã gửi yêu cầu BH…*; *Mới gửi*, *Trong bảo hành*; mô tả nguyên chữ, không alert; 2 ảnh mở tab mới |
| 13 | User | `/account/warranty/new?item={món P12}` | Mở lại | *Món này đang có yêu cầu chưa xử lý xong.* |
| 14 | User | chi tiết yêu cầu P12 | Bấm Hủy, xác nhận | Flash *Đã hủy yêu cầu …*; trạng thái *Đã hủy*, ảnh vẫn hiện; mở lại form món P12 được (yêu cầu hủy không chặn) → gửi lại yêu cầu mới |
| 15 | User | form món P0 | ASSEMBLY, không ảnh | Lưu, nhãn *Có tính phí* |
| 16 | Staff | `/account/warranty/view?id={yêu cầu của User}` | Gõ URL | *Không tìm thấy yêu cầu bảo hành.* (IDOR) |
| 17 | Staff | `/admin/warranty?status=CANCELLED`, `?q={mã đơn A}`, `?q=%_` | Lọc / tìm | Đúng kết quả, không lỗi |
| 18 | Staff | chi tiết P12 mới | Phân công không chọn kỹ thuật viên; giờ hôm qua | *Vui lòng chọn kỹ thuật viên đang hoạt động.*; *Giờ hẹn đã qua.* |
| 19 | Staff | chi tiết P12 | `Staff`, hôm nay + 2 giờ (đã quá 21:00 thì ngày mai, bỏ #23) | *Đã phân công…*; email *đã được phân công* (chưa có SMTP thì xem `server.log`) |
| 20 | Staff | chi tiết P0 | Phân công `Staff` lệch 1 giờ so với #19 | *Kỹ thuật viên đã có lịch hẹn hoặc việc bảo hành khác…*; lệch 3 giờ thì được; ô phí dự kiến chỉ có ở P0 |
| 21 | Staff | chi tiết P12 | Đổi lịch lệch 30 phút so với giờ cũ của chính nó | Được (không tự chặn) |
| 22 | — | **Trùng lịch chéo F11 → F12:** `Admin` đặt lịch showroom tại `/appointments/new` lúc ngày X 10:00, rồi `/admin/appointments/view` xác nhận gán `Staff` | Staff ở chi tiết P0 phân công `Staff` ngày X 11:30 | Báo *Kỹ thuật viên đã có lịch hẹn hoặc việc bảo hành khác…* (cách 90 phút < 120); ngày X 12:30 thì được |
| 23 | — | **Trùng lịch chéo F12 → F11:** dùng yêu cầu mẫu `BH20261205-0001` (`Staff`, 29/12/2026 09:00) | Đặt lịch showroom 29/12/2026 10:00, xác nhận gán `Staff` | Báo *Nhân viên này đã có lịch hẹn hoặc việc bảo hành gần giờ này.*; gán `Admin` thì được |
| 24 | — | **Hồi quy F11:** 2 lịch showroom cùng ngày Y cho `Staff` lúc 14:00 và 14:30 | Xác nhận lịch thứ 2 | Báo trùng như trước (±60 phút); 15:30 thì được; đổi giờ lịch đã xác nhận sang 14:20 báo *…gần giờ mới*; đổi giờ sang 16:00 được; hủy / hoàn tất lịch vẫn chạy |
| 25 | Staff | chi tiết P12 (hẹn hôm nay) | Bắt đầu xử lý | *Đang xử lý*; yêu cầu hẹn giờ tương lai (kể cả hôm nay): nút Bắt đầu và Hoàn tất khóa + dòng giải thích, POST thẳng `start` / `complete` báo *Chưa tới giờ hẹn.*; đặt hẹn = bây giờ trừ vài phút thì Bắt đầu → Hoàn tất thành công |
| 26 | Staff | chi tiết P0 (sau khi bắt đầu) | Hoàn tất bỏ trống phí; rồi nhập 350000 | *Vui lòng nhập phí (0 nếu miễn phí).*; rồi *Hoàn tất*, phí 350.000 ₫ |
| 27 | Staff | chi tiết P12 | Hoàn tất (không ô phí) | *Hoàn tất*, phí 0 |
| 28 | Staff | yêu cầu mẫu `BH20261210-0001` (NEW) | Từ chối không lý do → lỗi; lý do có `<b>x</b>` | *Từ chối*; trang khách hiện lý do nguyên chữ; email *bị từ chối* |
| 29 | User | `POST /account/warranty/cancel` cho `BH20261205-0001` (ASSIGNED) | `request.post` | *Chỉ hủy được yêu cầu chưa được phân công.* |
| 30 | Admin | `/admin/products` | Đổi P12 thành 0 tháng; User mở form món P12 của A | Vẫn *Còn bảo hành đến …* (đã chụp) |
| 31 | — | SSMS | **Cần người dùng thử:** `UPDATE orders SET delivered_at = DATEADD(MONTH, -40, delivered_at) WHERE code = '{A}'`, mở form món P12 | *Đã hết hạn bảo hành (…)*; gửi xong có *Có tính phí* |
| 32 | User / Admin | đơn C 1 món: giao → User yêu cầu trả → Admin nhận hàng trả | Mở chi tiết C; gõ `/account/warranty/new?item={món C}` | Không có link; URL báo *Đơn đã trả hàng…* |
| 33 | User | `POST /account/warranty/new` không `_csrf` | `request.post` | Bị `CsrfFilter` chặn |
| 34 | Khách | `/account/warranty` | Chưa đăng nhập | Chuyển `/login` |
| 35 | Tất cả | các trang trên | Bấm EN | Không có `???…???` |
| 36 | — | SSMS | **Cần người dùng thử:** `SELECT code, type, is_paid, fee, status, images FROM warranty_claims`; `SELECT TOP 5 sku, warranty_months FROM order_items ORDER BY id DESC` | `images` JSON hoặc `NULL`; `fee = 0` khi `is_paid = 0`; `warranty_months` có giá trị ở đơn mới và đơn mẫu |

## 9. Câu hỏi cần chốt — ĐÃ CHỐT 12/12/2026 (Huy)

1. **Thêm `order_items.warranty_months`?** → **CÓ.** `INT NOT NULL`, **không DEFAULT**. Sửa 1 dòng trong `OrderService.newItem` (gọi từ `placeOrder`; file Nhật, khối EDIT @vy). Đơn mẫu F10 trong `SeedData.sql` cũng chèn cột này (mục 3, bước 2). F9 `createFromQuote` phải chụp cột này.
2. **`ASSEMBLY`, `MAINTENANCE` tính phí cùng quy tắc?** → **Có, theo đề xuất**: mọi loại cùng quy tắc hạn bảo hành.
3. **Khách hủy `NEW`?** → **Thêm `CANCELLED`** vào `ck_wc_status` (và `ck_wc_assign`); hủy là đổi trạng thái, **không xóa**, giữ ảnh. Tab *Đã hủy* ở quản trị. `ux_wc_open` chỉ tính `NEW`/`ASSIGNED`/`IN_PROGRESS`.
4. **Kiểm trùng lịch chéo F11?** → **CÓ, 2 chiều.** Hàm dùng chung `util/StaffSchedule.isBusy` đọc cả `appointments` và `warranty_claims`; `AppointmentService` và `WarrantyService` cùng gọi, không EJB nào gọi EJB kia. 2 hằng `APPT_GAP_MINUTES = 60`, `WARRANTY_GAP_MINUTES = 120` đặt cạnh nhau trong `StaffSchedule`.
5. **Nhân viên bật / tắt "Có tính phí"?** → **Không** (theo đề xuất).
6. **Phí nhập lúc nào?** → Phí dự kiến không bắt buộc lúc phân công, phí chốt bắt buộc lúc hoàn tất (theo đề xuất).
7. **Bắt đầu chờ tới ngày hẹn?** → **Có**, từ giờ hẹn trở đi (sửa 13/12: kiểm tới phút, áp dụng cả hoàn tất) (theo đề xuất).
8. **Email ở bước nào?** → Phân công, đổi lịch, hoàn tất, từ chối (theo đề xuất).
9. **`RETURN_REQUESTED` được gửi?** → **Có**; `RETURNED` không (theo đề xuất).
10. **Nhiều yêu cầu mỗi món?** → **Có**, tối đa 1 yêu cầu đang mở (theo đề xuất).
11. **(Bổ sung)** Thêm yêu cầu bảo hành mẫu vào `SeedData.sql` → **Có**, 4 dòng NEW / ASSIGNED / DONE / CANCELLED trên đơn mẫu F10 (mục 3).
12. **(Bổ sung)** Thời điểm tạo lại CSDL → ~~Cả nhóm tạo lại 1 lần sau khi #6 F9 xong~~ **Đổi 12/12/2026:** gom vào PR CSDL `huy/db-f12-f9-f13` (`docs/plans/db-f12-f9-f13.md`), làm ngay sau #3 F10; merge xong cả nhóm tạo lại CSDL 1 lần, trước khi code F12.
13a. **(Bổ sung 12/12)** Đổi `full_name` tài khoản mẫu `User` trong `SeedData.sql` thành `Nguyễn Văn An` (bước 2) để tên che F10 hiện đẹp; kiểm lại trang sản phẩm có đánh giá mẫu hiện `Nguyễn V. A.`.

**Câu hỏi mới (chưa chốt, coder làm theo mặc định):**
- 13. Khoảng chặn khi so lịch hẹn F11 với việc bảo hành dùng **khoảng lớn hơn** (120 phút) ở cả 2 chiều — tức xác nhận lịch showroom cách việc bảo hành 90 phút sẽ bị chặn, dù 2 lịch showroom cách 90 phút thì không. Mặc định: **giữ như vậy** (việc bảo hành kéo dài hơn).

## Việc phụ ghi lại cho 0.1.2

- Hiện yêu cầu bảo hành của đơn ở `/admin/orders/view` và nhãn *Đang bảo hành* cạnh món ở `account/order-view.jsp`.
- Trang *Việc của tôi* cho kỹ thuật viên (lọc sẵn mình, sắp theo giờ) + lịch tuần gộp lịch hẹn F11 và việc F12.
- Email cho khách theo ngôn ngữ của khách (chung với F11).
- Dashboard: số yêu cầu bảo hành mới / quá hạn xử lý.
