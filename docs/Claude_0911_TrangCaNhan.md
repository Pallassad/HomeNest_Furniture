# Đặc tả Trang cá nhân + Sổ địa chỉ (bản 09/11/2026)

> Trích từ `claude/Claude.md` trong Project "Dự án projects Web bán nội thất Java EE(EJB)".
> Code của phần này đã bị mất, file này dùng làm đặc tả để làm lại **Giai đoạn 2 (F1)**.

---

## A. Nhật ký 09/11/2026 – Trang cá nhân + Sổ địa chỉ

- **CSDL:** `addresses.district` cho nhận NULL, vì từ 01/07/2025 không còn cấp quận/huyện.
  - Chạy `scripts/sql/2026-11-09_address-2-cap.sql` **sau** `furniture_db.sql`.
  - (Ghi chú 02/12: `database/FurnitureShop.sql` hiện tại đã bỏ hẳn cột `district`, nên không cần script này nữa.)
- **Dữ liệu hành chính:** `furniture-ejb/src/main/resources/vn-admin.txt` gồm 34 tỉnh/thành và 3.321 phường/xã/đặc khu.
  - Nguồn: gói npm `vietnam-address-database`, theo Nghị quyết 202/2025/QH15.
  - Đọc bằng `com.furniture.util.VnAdmin`.
  - Server dùng file này để kiểm tra dữ liệu. Trình duyệt nhận cùng dữ liệu qua `GET /data/vn-admin.json`, nên 2 bên luôn khớp nhau.
- **EJB:**
  - `UserService.updateProfile()` và `changePassword()`.
  - `AddressService` + `AddressServiceLocal`, `AddressForm`.
  - `Address` thêm 4 named query và hàm `getFullText()`.
- **Web:**
  - `AccountServlet` (`/account/*`) và `VnAdminDataServlet` (`/data/vn-admin.json`).
  - `AuthFilter` chặn thêm `/account/*`: chỉ cần đăng nhập, mọi vai trò đều vào được.
- **Giao diện:** `WEB-INF/views/account/` gồm `_nav.jspf`, `profile.jsp`, `password.jsp`, `addresses.jsp`, `address-form.jsp`. CSS nằm trong `home.css`, mục "Trang cá nhân".
- **Bản đồ:**
  - Leaflet 1.9.4 tự host ở `assets/vendor/leaflet/`.
  - Script dùng chung: `assets/js/address-map.js`.
- **Sửa thêm:**
  - Header: "Hồ sơ cá nhân" đổi thành link thật, thêm mục "Sổ địa chỉ".
  - Sidebar admin: bấm vào tên để mở trang cá nhân.
  - `home.js`: nút có `data-confirm` sẽ hỏi lại trước khi gửi.
  - Câu cuối trang đăng nhập đổi thành "Đăng nhập để đặt hàng…", vì `orders.user_id` NOT NULL nên bắt buộc đăng nhập.
  - Tên dài trên header điện thoại được cắt kèm "…".
- **i18n:** khoảng 65 khóa (`account.*`, `flash.profile/password/address.*`, `error.address/receiver/province/ward/detail/password.*`, `js.map.*`).

---

## B. Trang cá nhân & Sổ địa chỉ – cách dùng

### Đường dẫn

| URL | Việc |
| --- | --- |
| `GET /account` · `POST /account/profile` | Xem / sửa họ tên, email, SĐT. Tên đăng nhập và vai trò chỉ xem. |
| `GET/POST /account/password` | Đổi mật khẩu: **bắt buộc đúng mật khẩu hiện tại**, mật khẩu mới phải khác mật khẩu cũ. Đổi xong thì tạo mới session id và token CSRF. |
| `GET /account/addresses` | Danh sách địa chỉ: mặc định đứng đầu, tối đa **10** địa chỉ. |
| `GET /account/addresses/new?next=/checkout` | Form thêm địa chỉ. Lưu xong quay về `next` (chỉ nhận đường dẫn nội bộ). |
| `GET /account/addresses/edit?id=` | Form sửa. |
| `POST /account/addresses/create · update · delete · default` | Lưu / xóa / đặt mặc định. |

### Quy tắc nghiệp vụ (trong `AddressService`)

1. **Chống IDOR:** mọi truy vấn đều có `AND a.user.id = :uid`, với `uid` lấy từ session, **không lấy từ form**. Đổi `id` trên URL thành địa chỉ của người khác chỉ nhận được thông báo "Không tìm thấy địa chỉ".
2. **Địa chỉ đầu tiên tự thành mặc định.** Xóa địa chỉ mặc định thì địa chỉ mới nhất còn lại thành mặc định. Không bỏ tích "mặc định" được, vì luôn phải có 1 địa chỉ mặc định.
3. **Đổi mặc định:** tắt địa chỉ cũ, gọi `em.flush()`, rồi mới bật địa chỉ mới. Làm ngược thứ tự thì index `ux_addresses_default` báo trùng.
4. **Kiểm tra tỉnh/phường bằng `VnAdmin`:** tỉnh phải nằm trong 34 tỉnh, và phường phải **thuộc đúng tỉnh đó**. Ví dụ không lưu được "Phường Hoàn Kiếm, TP.HCM".
5. **Số điện thoại:** 10 số, bắt đầu bằng 0. Khoảng trắng, dấu chấm, dấu gạch được tự bỏ (dùng `PhoneUtil` đã có).

### Dành cho người làm module Đặt hàng (nhóm 3)

```java
@EJB private AddressServiceLocal addressService;

Address a = addressService.getDefault(me.getId());
if (a == null) {                       // chưa có địa chỉ -> sang trang thêm, lưu xong tự quay lại
    resp.sendRedirect(ctx + "/account/addresses/new?next=/checkout");
    return;
}
List<Address> all = addressService.listByUser(me.getId());   // cho ô "Đổi địa chỉ"

// Khi tạo đơn: CHÉP địa chỉ vào đơn (không lưu address_id, vì địa chỉ có thể bị sửa sau này)
order.setReceiverName(a.getReceiver());
order.setReceiverPhone(a.getPhone());
order.setProvince(a.getProvince());          // dùng để tra shipping_zone_provinces -> phí ship
order.setShippingAddress(a.getFullText());   // "12 Lý Thái Tổ, Phường Hoàn Kiếm, Thành phố Hà Nội"
```

Khi chọn địa chỉ có `id` gửi từ form, phải dùng `addressService.findOwned(id, me.getId())`, **không dùng `find(id)`**.

`shipping_zone_provinces.province` phải lưu đúng tên tỉnh như trong `VnAdmin.provinces()`, ví dụ `Thành phố Hà Nội`, `An Giang`. Trang admin Vận chuyển nên dùng ô chọn lấy từ `VnAdmin.provinces()`, không cho gõ tay.

### Bản đồ minh họa (`assets/js/address-map.js`)

- Chỉ để **minh họa**. Không lưu tọa độ, không sửa CSDL. Người giao hàng xem địa chỉ chữ và dùng nút **"Mở trong Google Maps"** để dẫn đường.
- Tìm vị trí bằng **Nominatim** (OpenStreetMap) với `countrycodes=vn`:
  - Thử lần lượt "số nhà, phường, tỉnh", rồi "phường, tỉnh", rồi "tỉnh".
  - Số nhà ở Việt Nam thường chưa có trên OpenStreetMap, nên hay ra **vị trí gần đúng theo phường**, và trang ghi rõ điều đó.
  - Chờ khách gõ xong 1 giây mới tìm, mỗi lần gọi cách nhau ít nhất 1,1 giây, có lưu tạm kết quả (giới hạn Nominatim ~1 yêu cầu/giây).
- **Mất mạng hoặc không tìm thấy vị trí:** bản đồ tự ẩn, form vẫn lưu bình thường.
- Ảnh nền bản đồ lấy từ `tile.openstreetmap.org`, bắt buộc giữ dòng "© OpenStreetMap" ở góc.

**Dùng lại ở trang khác** (trang thanh toán, chi tiết đơn hàng):

```jsp
<%-- trong <head> --%>
<link href="${ctx}/assets/vendor/leaflet/leaflet.css" rel="stylesheet">

<%-- chỗ cần bản đồ --%>
<div class="addr-map-box">
    <div class="addr-map" data-address-map data-address="<c:out value='${order.shippingAddress}'/>"></div>
    <p class="hint" data-map-note></p>
</div>

<%-- cuối <body>, SAU scripts.jspf --%>
<script src="${ctx}/assets/vendor/leaflet/leaflet.js"></script>
<script src="${ctx}/assets/js/address-map.js"></script>
```

Trang admin muốn dùng thì thêm CSS `.addr-map { height: 240px; border-radius: 8px; }` vào `admin.css`.

---

## C. Kiểm tra đã chạy lúc trước (để làm lại cho đúng)

- `VnAdmin`: đủ 34 tỉnh và 3.321 phường/xã, xếp đúng ABC tiếng Việt ("Ba Đình" đứng trước "Bạch Mai"), kiểm tra được phường có thuộc tỉnh không.
- Đổi tỉnh thì nạp đúng danh sách phường (TP.HCM: 168).
- Bản đồ cắm ghim, ghi chú "vị trí gần đúng" khi chỉ tìm được tới mức phường; không tìm thấy thì ẩn bản đồ.
- Bấm Xóa thì hỏi lại.
- Không lỗi JS, không tràn ngang trên điện thoại, cả bản VI lẫn EN.
