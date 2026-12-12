# Kế hoạch: Sửa trang Không gian, mở rộng tải ảnh, menu Không gian, trình soạn bài viết Quill

> Người lập: homenest-architect · Ngày: 10/12/2026 · Yêu cầu trực tiếp của trưởng nhóm (Huy).
> Việc này gồm 1 lỗi giao diện F2 + 1 việc ở mục 0.1.2 (nút tải ảnh trong ô soạn bài). Trưởng nhóm đã yêu cầu rõ nên làm ngay, không cần hỏi lại quy tắc 0.1.
>
> **Quy ước header:**
> - File F10 / tải ảnh (`UploadService(Local)`, `HtmlUtil`, `AdminPostServlet`, `admin/posts/form.jsp`, `post-editor.js`, `post-editor.css`): file mới ghi `Author : Nguyen Ngoc Tuong Vy`; file có sẵn thêm khối `EDITn` (Editor `Nguyen Ngoc Tuong Vy`, `ChangedSign : @vy`).
> - **File của Đăng** (`AdminCategoryServlet`, `CategoryService`, `CategoryServiceLocal`, `admin/spaces/list.jsp`, `home.jsp`, `common/site-header.jspf`): Java thêm khối `EDITn` (Editor `Pham Nhut Gia Huy`, `ChangedSign : @huy`); JSP thêm 1 dòng vào chú thích đầu file kiểu `10/12 (@huy): ...` (như các dòng 03/12, 04/12 đã có). Mọi chỗ sửa đánh dấu `@huy`.

## 1. Mục tiêu & phạm vi

**Làm:**
1. `/admin/spaces`: lưu xong thấy ngay dòng vừa lưu (redirect `?saved=<id>#space-<id>`, tô sáng + cuộn tới). Sửa nhãn ô ảnh dùng nhầm khóa `showroom.form.imageUrl`. Thêm ô tải ảnh từ máy (giữ ô dán link). Xóa không gian thì xóa luôn file ảnh đã tải lên.
2. `UploadService`: nhận thêm **AVIF**, **BMP** (nhận theo byte đầu file). Từ chối **SVG** và **HEIC/HEIF** với câu báo riêng.
3. Trang khách: nút *Không gian* (header máy tính + điện thoại) thành menu xổ các không gian theo 3 nhóm, link `/products?spaceId=`; chỉ hiện không gian có sản phẩm khách thấy được. Ô lớn *Không gian văn phòng* ở trang chủ thành link thật.
4. Form `/admin/posts`: ô *Nội dung (HTML)* thành trình soạn **Quill 2 tự host**; nút ảnh tải lên qua `POST /admin/posts/upload-image`; gửi form bằng `getSemanticHTML()`; server vẫn lọc bằng `HtmlUtil.clean`.

**KHÔNG làm:** tải ảnh cho thương hiệu (`/admin/brands`), tô sáng dòng vừa lưu ở `/admin/categories`, `/admin/brands`; dọn ảnh "mồ côi" trong nội dung bài (mục 9 câu 5); bảng (`<table>`) trong trình soạn; lọc sản phẩm theo *nhóm* không gian (`spaceGroup`).

**Vai trò:** Khách / guest (menu Không gian). STAFF + ADMIN (`/admin/spaces`, `/admin/posts`, `/admin/posts/upload-image`). Xóa không gian vẫn chỉ ADMIN như cũ.

**Giả định:**
1. Không đổi CSDL. `spaces.image_url VARCHAR(500) NULL` đủ chứa `/uploads/spaces/<32 hex>.<ext>`.
2. Context root là `/furniture` (`furniture-ear/pom.xml`) nên `${ctx}` **không rỗng**: ảnh trong trình soạn phải đổi qua lại giữa `/uploads/...` (lưu CSDL) và `/furniture/uploads/...` (hiển thị). Xem mục 5.4.
3. Lọc sản phẩm theo không gian: tham số `spaceId` (đã có ở `ProductServlet.list` + `ProductFilter.spaceId` + `ProductService.browse`: `:space MEMBER OF p.spaces`).
4. "Sản phẩm khách thấy được" = điều kiện `ProductService.PUBLIC` (package-private, `ProductCatalog.findVisible` đã dùng chung).

### Kết quả rà "lỗi lưu thật" ở `/admin/spaces` (mục 1a)
Đọc `CategoryService.saveSpace` → `persist` (`em.persist` + `em.flush`), bảng `spaces` (`uq_spaces_slug`, `ck_spaces_group`), entity `Space` (`@PrePersist` gán `created_at/updated_at`): **không thấy lỗi lưu**. Có lỗi CSDL thì `flush()` ném ngoại lệ → trang 500, không thể ra flash thành công; lỗi nghiệp vụ thì form hiện lại kèm lỗi. Nguyên nhân "không thấy" là `listSpaces()` xếp `ORDER BY s.spaceGroup, s.name` nên dòng mới chen giữa bảng, còn trang mở ở đầu. Coder vẫn xác nhận bằng SELECT ở kịch bản kiểm thử số 1.

## 2. Danh sách chức năng (user story)

| # | Ai | Muốn làm gì | Tiêu chí hoàn thành |
|---|----|-------------|---------------------|
| 1 | Staff/Admin | Thêm / sửa không gian và thấy ngay | Sau khi lưu, trang cuộn tới dòng vừa lưu, dòng được tô sáng ~2 giây; URL có `?saved=<id>#space-<id>`; flash "Đã lưu ..." vẫn hiện |
| 2 | Staff/Admin | Gắn ảnh cho không gian | Ô *Tải ảnh từ máy* (`accept="image/*"`) + ô *Link ảnh*; có file thì dùng file, không thì dùng link; ảnh sai kiểu báo lỗi đúng dưới ô file, form giữ dữ liệu; sửa mà tải ảnh mới thì file cũ bị xóa |
| 3 | Staff/Admin | Tải ảnh AVIF / BMP | Lưu được, hiển thị được qua `/uploads/...` |
| 4 | Staff/Admin | Lỡ chọn SVG / HEIC | Bị chặn, câu báo riêng: SVG (lý do an toàn), HEIC (gợi ý đổi sang JPG/PNG) |
| 5 | Khách | Mở menu *Không gian* | Máy tính: bấm nút → menu xổ chia 3 nhóm (Nhà ở / Văn phòng / Nhà hàng), nhóm trống không hiện; dòng cuối "Xem tất cả sản phẩm". Điện thoại: mục gập/mở trong menu. Bấm 1 không gian → `/products?spaceId=<id>` ra đúng sản phẩm |
| 6 | Khách | Bấm ô *Không gian văn phòng* trang chủ | Mở `/products?spaceId=<không gian văn phòng đầu tiên có hàng>`; không có thì `/products` |
| 7 | Staff/Admin | Soạn bài bằng thanh công cụ | Có H2, H3, đậm, nghiêng, gạch chân, danh sách chấm / số, trích dẫn, link, ảnh, xóa định dạng; di chuột thấy chú thích theo ngôn ngữ đang chọn |
| 8 | Staff/Admin | Chèn ảnh vào bài | Bấm nút ảnh → chọn file → ảnh tải lên `/uploads/posts/...` và hiện ngay trong ô soạn; lỗi thì báo dưới ô |
| 9 | Staff/Admin | Sửa bài cũ | Nội dung cũ nạp vào ô soạn đúng định dạng; lưu lại không đổi gì ngoài chỗ đã sửa |
| 10 | Staff/Admin | Trình duyệt tắt JS | Vẫn thấy `<textarea name="content">` thường và lưu được |

## 3. CSDL

- **Không thêm bảng / cột, không cần patch.**
- Dùng lại: `spaces.image_url` (`VARCHAR(500) NULL`), `posts.content` (HTML đã lọc).
- Ràng buộc liên quan: `uq_spaces_slug` (đã xử lý bằng `CatalogUtil.uniqueSlug`), `ck_spaces_group`, FK `fk_posts_space` / `fk_ps_space` (xóa không gian đang dùng đã bị chặn bởi `deleteSpace` → `error.catalog.inUse`).
- SELECT để kiểm tra (chỉ đọc):
  ```sql
  SELECT TOP 5 id, name, slug, space_group, image_url FROM spaces ORDER BY id DESC;
  ```

## 4. Luồng dữ liệu

**a) Lưu không gian**
```
Trình duyệt (form multipart, action .../admin/spaces/save?_csrf=TOKEN)
 → LocaleFilter → CsrfFilter (đọc _csrf trên URL) → AuthFilter (/admin/*: STAFF, ADMIN)
 → AdminCategoryServlet.doPost "/save" → saveSpaceWithImage(req, id)
     → Uploads.save(req, uploadService, "imageFile", "spaces", old, url -> categoryService.saveSpace(...))
         → UploadService.save("spaces", in) → file {upload-dir}/spaces/<uuid>.<ext>
         → CategoryService.saveSpace → em.persist/flush → spaces
 → redirect /admin/spaces?saved=<id>#space-<id> → GET → admin/spaces/list.jsp (tr.is-saved)
```

**b) Menu Không gian (mọi trang khách)**
```
GET bất kỳ (trừ /admin, /assets, /uploads) → ShopNavFilter (mới, cache 60 s)
 → CategoryServiceLocal.listShopSpaces() → JPQL Space EXISTS Product PUBLIC
 → request attr "navSpaces" (Map<String nhóm, List<Space>>) → site-header.jspf, home.jsp
Bấm link → GET /products?spaceId=<id> → ProductServlet.list (có sẵn)
```

**c) Ảnh trong bài viết**
```
Quill (nút ảnh / dán / kéo thả file) → fetch POST /furniture/admin/posts/upload-image?_csrf=TOKEN (FormData "image")
 → CsrfFilter → AuthFilter → AdminPostServlet.doPost "/upload-image" → uploadImage()
 → UploadService.save("posts", in) → JSON {"url":"/uploads/posts/..."}  |  400 {"error":"<câu đã dịch>"}
 → JS chèn <img src="/furniture/uploads/posts/..."> vào ô soạn
Gửi form: JS chép getSemanticHTML() (bỏ tiền tố ctx) vào textarea "content"
 → AdminPostServlet /create|/update (như cũ) → PostService → HtmlUtil.clean → posts.content
```

| Method | URL | Quyền | Việc |
|---|---|---|---|
| GET | `/admin/spaces` | STAFF, ADMIN | Danh sách + form; `?saved=<id>` tô sáng dòng |
| POST | `/admin/spaces/save?_csrf=` | STAFF, ADMIN | Thêm / sửa (multipart, ô `imageFile` + `imageUrl`) |
| POST | `/admin/spaces/delete` | ADMIN | Xóa + xóa file ảnh đã tải |
| POST | `/admin/posts/upload-image?_csrf=` | STAFF, ADMIN | Nhận 1 ảnh (ô `image`), trả JSON |
| POST | `/admin/posts/create`, `/update` | STAFF, ADMIN | Như cũ (textarea `content` do JS điền) |
| GET | `/products?spaceId=` | Mọi người | Có sẵn |

## 5. Logic nghiệp vụ

### 5.1 `/admin/spaces`
- `AdminCategoryServlet`:
  - Thêm `@MultipartConfig` (không đặt giới hạn, giống `AdminPostServlet`; form danh mục / thương hiệu không multipart vẫn đọc tham số bình thường).
  - `@EJB UploadServiceLocal uploadService`.
  - `save(...)`: nhánh `"space"` gọi hàm mới `saveSpaceWithImage(req, id)` trả `Space`; đường redirect = `req.getServletPath() + "?saved=" + s.getId() + "#space-" + s.getId()`; nhánh category / brand giữ `req.getServletPath()`. Viết gọn: biến `String back` khởi tạo bằng `getServletPath()`, nhánh space nối thêm.
  - `saveSpaceWithImage`:
    ```java
    Space old = id == null ? null : categoryService.find(Space.class, id);
    String oldUrl = old == null ? null : old.getImageUrl();
    Space s = Uploads.save(req, uploadService, "imageFile", "spaces", null,
            url -> categoryService.saveSpace(id, req.getParameter("name"),
                    req.getParameter("spaceGroup"),
                    url != null ? url : req.getParameter("imageUrl")));
    if (!Objects.equals(oldUrl, s.getImageUrl())) {
        uploadService.delete(oldUrl);   // bỏ qua link ngoài / null
    }
    return s;
    ```
    (Truyền `oldUrl = null` cho `Uploads.save` và tự xóa sau, để cả trường hợp xóa trắng ô link / đổi link cũng dọn file cũ.)
  - `save` đổi `throws` để nhận thêm `IOException, ServletException` từ `Uploads.save` (đã có sẵn trong chữ ký).
  - Lỗi: `catch (BusinessException e)` như cũ; lỗi ảnh nằm ở ô `imageFile` (`Uploads.save` gói `BusinessException.field`).
  - `delete(...)` nhánh `"space"`: lấy `imageUrl` trước, `deleteSpace(id)` thành công rồi mới `uploadService.delete(img)`.
- `admin/spaces/list.jsp`:
  - `<tr id="space-${s.id}" class="${param.saved == s.id ? 'is-saved' : ''}">`.
  - Form: `action="${ctx}${basePath}/save?_csrf=${sessionScope.csrfToken}"`, `enctype="multipart/form-data"` (giữ ô hidden `_csrf`).
  - Ô ảnh: nhãn `catalog.space.image`; ảnh xem trước `img.img-preview` khi `fv.imageUrl` có giá trị; ô `<input type="file" id="sFile" name="imageFile" accept="image/*">` nhãn `catalog.space.upload`, lỗi `fe.imageFile`, gợi ý `upload.hint`; ô link giữ `name="imageUrl"`, placeholder `catalog.space.imagePlaceholder`.
- CSS (thêm cuối `admin.css`, dùng chung được cho bảng khác): `.tbl tr.is-saved td{animation:rowSaved 2.4s ease-out}` + `@keyframes rowSaved{from{background:#fff4c2}to{background:transparent}}` và `.tbl tr[id]{scroll-margin-top:80px}` (không bị topbar che). Cuộn do trình duyệt tự làm theo `#space-<id>`, không cần JS.

### 5.2 `UploadService` (nhận dạng theo byte đầu)
- `HEADER` 12 → **32** byte. Điều kiện tối thiểu giữ `h.length < 12 → null` (ảnh GIF rất nhỏ vẫn qua); các phép so ở offset ≥ 12 phải kiểm `h.length` trước (sửa `ascii(...)` trả `false` nếu `offset + t.length > h.length`).
- Thứ tự kiểm (`detect` trả đuôi file; gặp SVG / HEIC thì **ném** `BusinessException` luôn):

| Kiểu | Điều kiện | Kết quả |
|---|---|---|
| JPG, PNG, GIF, WEBP | như hiện tại | `jpg` / `png` / `gif` / `webp` |
| BMP | `ascii(h,0,"BM")` và byte 6–9 đều `0` (vùng reserved) | `bmp` |
| AVIF | `ascii(h,4,"ftyp")` và trong vùng brand (byte 8–11 và 16–31, bước 4) có `avif` hoặc `avis` | `avif` |
| HEIC/HEIF | `ftyp` và brand là một trong `heic heix hevc hevx heim heis mif1 msf1` (đã loại AVIF ở trên) | ném `error.upload.heic` |
| SVG | bỏ BOM `EF BB BF` + khoảng trắng đầu, chuỗi ASCII chữ thường bắt đầu `<svg` hoặc `<?xml` | ném `error.upload.svg` |
| Khác | | `null` → `error.upload.type` |

  Thứ tự quan trọng: AVIF trước HEIC (file AVIF hay có major brand `mif1` + compatible `avif`).
- `NAME` regex: `^[a-z]{2,20}/[0-9a-f]{32}\.(jpg|png|gif|webp|avif|bmp)$`.
- Javadoc `UploadServiceLocal.save` + Javadoc class / `detect`: cập nhật danh sách kiểu.
- `web.xml`: thêm `mime-mapping` `avif → image/avif`, `bmp → image/bmp` (cạnh `webp`), để `UploadServlet` trả đúng `Content-Type` (đang có `nosniff`, sai kiểu là trình duyệt không hiện ảnh).
- i18n: sửa `upload.hint`, `error.upload.type` thêm AVIF, BMP; thêm `error.upload.svg`, `error.upload.heic`.
- `accept`: ô file mới ở `/admin/spaces` và ô ảnh nút Quill dùng `image/*`. Ô ảnh đại diện bài viết (`posts/form.jsp`) và banner (`banners/form.jsp`, file F10) đổi sang `image/*` cho khớp. `admin/products/form.jsp` (Đăng) **không sửa** – xem câu hỏi 7.

### 5.3 Menu Không gian
- `CategoryServiceLocal` + `CategoryService`: thêm
  ```java
  List<Space> listShopSpaces();
  // "SELECT s FROM Space s WHERE EXISTS (SELECT p FROM Product p"
  //   + ProductService.PUBLIC + ") AND s MEMBER OF p.spaces)"
  //   + " ORDER BY s.spaceGroup, s.name"
  ```
  Không dùng `browse(...)` từng không gian (2 câu truy vấn × số không gian cho mỗi trang).
- Filter mới `furniture-web/.../web/filter/ShopNavFilter.java` (`@WebFilter(filterName = "ShopNavFilter", urlPatterns = "/*")`, mẫu `CartCountFilter`):
  - Chỉ chạy với `GET` và `servletPath` không bắt đầu bằng `/admin`, `/assets/`, `/uploads/`.
  - Hằng `ATTR = "navSpaces"`, `TTL_MS = 60_000`. Cache trong 2 trường `volatile` (`Map<String, List<Space>> cache`, `long loadedAt`); hết hạn thì đọc lại `listShopSpaces()` và gom nhóm: `Collectors.groupingBy(Space::getSpaceGroup, LinkedHashMap::new, Collectors.toList())` (thứ tự HOME, OFFICE, RESTAURANT nhờ ORDER BY). Hai luồng cùng nạp lại một lúc thì vô hại.
  - `req.setAttribute(ATTR, map)` rồi `chain.doFilter`.
- `site-header.jspf`:
  - Dòng 12 (máy tính): thay `<button class="js-coming-soon"...>` bằng
    ```jsp
    <div class="dd nav-dd" data-dd>
      <button type="button" aria-haspopup="true" aria-expanded="false" data-dd-toggle><fmt:message key="common.spaces"/> ▾</button>
      <div class="dd-menu dd-left">
        <c:forEach var="g" items="${navSpaces}">
          <span class="dd-group"><fmt:message key="catalog.group.${g.key}"/></span>
          <c:forEach var="sp" items="${g.value}"><a href="${ctx}/products?spaceId=${sp.id}"><c:out value="${sp.name}"/></a></c:forEach>
        </c:forEach>
        <c:if test="${not empty navSpaces}"><hr></c:if>
        <a href="${ctx}/products"><fmt:message key="header.spacesAll"/></a>
      </div>
    </div>
    ```
    JS bật / tắt đã có sẵn trong `home.js` (`[data-dd]`, `[data-dd-toggle]`, Escape, bấm ngoài).
  - Dòng 66 (điện thoại): `<details class="mnav-sub"><summary><fmt:message key="common.spaces"/></summary>` + cùng nội dung (nhóm + link + "Xem tất cả") `</details>`. Không cần JS.
- `home.css` (CSS chung trang khách, không phải file của Đăng): `.dd-menu.dd-left{left:0;right:auto}`, `.dd-group{display:block;padding:8px 12px 2px;font-size:12px;color:var(--grey);text-transform:uppercase}`, `.mnav-sub summary{padding:12px 0;border-bottom:1px solid var(--line);font-size:16px;cursor:pointer}`, `.mnav-sub a{padding-left:16px}`. Kiểm `.nav` (flex, gap) vẫn thẳng hàng khi có `div.dd`.
- `home.jsp` dòng 103: bỏ `js-coming-soon`, `data-feature`, `href="#"`:
  ```jsp
  <c:set var="officeSp" value="${navSpaces['OFFICE']}"/>
  <a class="tile" href="${ctx}/products${empty officeSp ? '' : '?spaceId='.concat(officeSp[0].id)}">
  ```
  (hoặc `<c:url>`; coder chọn cách EL chạy được trên GlassFish 7 – EL 5 hỗ trợ `+=` nối chuỗi: `'?spaceId=' += officeSp[0].id`).
- i18n: `header.spacesAll`.

### 5.4 Trình soạn Quill cho bài viết

**Lấy thư viện (tự host, không CDN)**
- Phiên bản đề xuất: **Quill 2.0.2** (giấy phép **BSD-3-Clause**). Lý do không lấy 2.0.3 (bản mới nhất trên npm): advisory **GHSA-v3m3-f69x-jf25 / CVE-2025-15056** (XSS ở phần xuất HTML) ghi ảnh hưởng đúng bản `= 2.0.3`, chưa có bản vá; 2.0.3 còn thay đổi xử lý khoảng trắng khi sao chép (#4502). Cách dùng của ta vẫn an toàn với cả 2 bản (HTML xuất ra không bao giờ chèn lại vào DOM, server lọc bằng jsoup) – chốt ở câu hỏi 2.
- Nguồn chính thức: npm `quill@2.0.2`, tarball `https://registry.npmjs.org/quill/-/quill-2.0.2.tgz`, `shasum` (SHA-1) `5b26bc10a74e9f7fdcfdb5156b3133a3ebf0a814`. (Nếu chốt 2.0.3: `https://registry.npmjs.org/quill/-/quill-2.0.3.tgz`, SHA-1 `752765a31d5a535cdc5717dc49d4e50099365eb1`.)
- Chép vào `furniture-web/src/main/webapp/assets/vendor/quill/` đúng 4 file (giống cách để `vendor/leaflet/`):
  - `package/dist/quill.js` (bản UMD đã nén, ~209 kB, gắn `window.Quill`)
  - `package/dist/quill.snow.css`
  - `package/dist/quill.js.LICENSE.txt` (ghi chú bản quyền thư viện con được đóng gói)
  - `package/LICENSE` → `LICENSE`
  Không chép file `.map`, `quill.core.*`, `quill.bubble.css`.
- Cách lấy (Git Bash):
  - Có npm: `npm pack quill@2.0.2` (thư mục tạm) → `tar -xzf quill-2.0.2.tgz`.
  - Không có npm, có mạng: `curl -fLO https://registry.npmjs.org/quill/-/quill-2.0.2.tgz` → `sha1sum quill-2.0.2.tgz` phải ra đúng shasum ở trên → `tar -xzf quill-2.0.2.tgz` (Windows 10+ có sẵn `tar`).
  - Không có mạng: nhờ trưởng nhóm tải tarball trên máy khác (link trên), kiểm SHA-1, chép 4 file vào đúng thư mục. **Coder không tự viết / chép tay nội dung `quill.js`.** Chưa có file thì dừng bước 11–13 và báo lại.
  - Giải nén ở thư mục tạm (scratchpad), không giải nén trong repo; chỉ chép 4 file trên vào `assets/vendor/quill/`.

**JSP `admin/posts/form.jsp`**
- `<head>`: `<link href="${ctx}/assets/vendor/quill/quill.snow.css" rel="stylesheet">` + `<link href="${ctx}/assets/css/post-editor.css" rel="stylesheet">`.
- Ô nội dung:
  ```jsp
  <label for="content"><fmt:message key="posts.form.body"/></label>
  <div id="postEditor" class="post-editor ${not empty errors.content ? 'is-invalid' : ''}" hidden
       data-ctx="${ctx}" data-upload="${ctx}/admin/posts/upload-image?_csrf=${sessionScope.csrfToken}"
       data-t-h2="<fmt:message key='posts.editor.h2'/>" ... (mỗi khóa posts.editor.* 1 thuộc tính data-t-*)></div>
  <textarea id="content" name="content" rows="18" class="inp mono post-body ...">…(giữ nguyên)…</textarea>
  <span class="invalid-feedback"><c:out value="${errors.content}"/></span>
  <span class="hint" id="editorStatus" aria-live="polite"></span>
  ```
  **Xóa** dòng `<span class="hint"><fmt:message key="posts.form.bodyHint"/></span>`.
- Cuối trang: `<script src="${ctx}/assets/vendor/quill/quill.js"></script>` rồi `<script src="${ctx}/assets/js/post-editor.js"></script>` (giữ `post-form.js`).
- Tắt JS: `div#postEditor` còn `hidden`, textarea hiện như cũ → lưu được.

**`assets/js/post-editor.js`** (mới, ES5 như `post-form.js`, bọc IIFE)
1. Không có `window.Quill` hoặc `#postEditor` → thoát (textarea vẫn dùng được).
2. Nội dung ban đầu có `<table` → **không** bật Quill, hiện `posts.editor.legacyTable` ở `#editorStatus`, giữ textarea (Quill không có bảng, mở ra sẽ mất bảng – câu hỏi 4).
3. Hiện `div`, ẩn textarea (`textarea.hidden = true`), tạo Quill:
   ```js
   var quill = new Quill(box, { theme: 'snow', placeholder: t('placeholder'),
     modules: {
       toolbar: { container: [[{ header: 2 }, { header: 3 }],
         ['bold', 'italic', 'underline'],
         [{ list: 'bullet' }, { list: 'ordered' }], ['blockquote', 'link', 'image'], ['clean']],
         handlers: { image: pickImage } },
       uploader: { handler: function (range, files) { files.forEach(upload); } } } });
   ```
   (Không có nút căn lề nếu câu hỏi 1 chốt phương án B.)
4. Nạp nội dung cũ: `quill.setContents(quill.clipboard.convert({ html: withCtx(textarea.value) }), 'silent')` – `withCtx` đổi `src="/` / `href="/` thành `src="${ctx}/` (giống `PostServlet.withContext`), để ảnh `/uploads/...` hiện được trong ô soạn.
5. Chú thích nút: sau khi tạo, duyệt `toolbar.container` gán `title` + `aria-label` theo bảng class → khóa: `.ql-header[value="2"]→h2`, `[value="3"]→h3`, `.ql-bold→bold`, `.ql-italic→italic`, `.ql-underline→underline`, `.ql-list[value="bullet"]→bullet`, `[value="ordered"]→ordered`, `.ql-blockquote→quote`, `.ql-link→link`, `.ql-image→image`, `.ql-clean→clean`. Chữ trong ô nhập link (Snow viết cứng bằng CSS tiếng Anh): gán `data-*` lên `quill.theme.tooltip.root` (`linkEnter`, `linkVisit`, `linkSave`, `linkEdit`, `linkRemove`), `post-editor.css` đè `content: attr(data-...)`; placeholder ô link: `tooltip.textbox.setAttribute('data-link', 'https://')`.
6. `pickImage`: tạo `<input type=file accept="image/*">`, chọn xong gọi `upload(file)`.
7. `upload(file)`: hiện `posts.editor.uploading`; `fetch(box.dataset.upload, {method:'POST', body: fd, credentials:'same-origin', headers:{Accept:'application/json'}})` với `fd.append('image', file)`. Đọc JSON chỉ khi `Content-Type` là JSON (bị chuyển về `/login` hay 403 trả HTML → báo `posts.editor.uploadFailed`). OK → `quill.insertEmbed(index, 'image', ctx + data.url, 'user')`, đặt con trỏ sau ảnh. Lỗi 400 → hiện `data.error`.
8. Dán ảnh / nội dung từ Word: thêm matcher `quill.clipboard.addMatcher('IMG', ...)` – `src` không bắt đầu bằng `/` hoặc `https://` (VD `data:`, `file:///` của Word) thì trả `new Delta()` (lấy bằng `Quill.import('delta')`) và hiện `posts.editor.imageSkipped`. Ảnh dán dạng file (chụp màn hình) đi qua `uploader` ở bước 3 → tải lên như nút ảnh.
9. `form.addEventListener('submit', …)`: `var html = quill.getSemanticHTML()` → bỏ tiền tố ctx (`src="${ctx}/` → `src="/`, `href="${ctx}/` → `href="/`) → `.replace(/&nbsp;/g, ' ')` (phòng xa, nếu dùng 2.0.3) → `textarea.value = quill.getText().trim() || quill.root.querySelector('img') ? html : ''`. **Không dùng `quill.root.innerHTML`** (Quill 2 xuất `<ol><li data-list="bullet">`, sau `HtmlUtil.clean` mất `data-list` → danh sách chấm thành danh sách số).
10. Biến chữ: hàm `t(key)` đọc `box.dataset['t' + Key]`.

**`assets/css/post-editor.css`** (mới, chỉ nạp ở form bài viết): chiều cao `.post-editor .ql-editor{min-height:320px;font-size:15px;line-height:1.6}`, viền đỏ `.post-editor.is-invalid .ql-toolbar, .post-editor.is-invalid .ql-container{border-color:var(--critical)}`, ảnh `.ql-editor img{max-width:100%;height:auto}`, đè chữ tooltip (bước 5) và font cho khớp `admin.css`.

**Server**
- `AdminPostServlet`:
  - `doPost`: thêm `case "/upload-image" -> uploadImage(req, resp);`.
  - `uploadImage`: `Part part = req.getPart("image")`; `InputStream in = part == null || part.getSize() == 0 ? null : part.getInputStream()` (try-with-resources); `String url = uploadService.save("posts", in)` (in null → `error.upload.failed`). Thành công: `{"url": url}`. `BusinessException`: `resp.setStatus(400)`, `{"error": I18n.message(req, e)}`.
  - Tách `writeJson(HttpServletResponse resp, JsonObject body)` (content type `application/json`, UTF-8, `X-Content-Type-Options: nosniff`) và cho `searchProducts` dùng chung (đang chép 4 dòng này).
  - Javadoc class: thêm dòng `POST /admin/posts/upload-image`.
- `HtmlUtil.clean`: sau `Jsoup.clean`, bỏ `img` không còn `src` (ảnh `data:` / `file:` bị jsoup gỡ `src` nhưng để lại thẻ `<img>` rỗng):
  ```java
  Document doc = Jsoup.parseBodyFragment(Jsoup.clean(html, BASE, SAFE, out));
  doc.outputSettings(out);
  doc.select("img:not([src])").remove();
  return doc.body().html().trim();
  ```
  Nếu câu hỏi 1 chốt **phương án A** (giữ căn lề): thêm `.addAttributes("p", "class")`, `("h2","class")`, `("h3","class")`, `("li","class")` vào `SAFE`, rồi sau khi parse: `doc.select("[class]").forEach(e -> { if (!e.className().matches("ql-align-(center|right|justify)")) e.removeAttr("class"); })`; `home.css` thêm `.article-body .ql-align-center{text-align:center}` (right, justify tương tự); toolbar thêm `[{ align: [] }]` + khóa `posts.editor.align`.
- `PostService` không đổi (vẫn `HtmlUtil.clean` + `hasContent`).

**i18n mới / sửa (cả 2 file, cùng tên khóa)**

| Khóa | VI | EN |
|---|---|---|
| `catalog.space.image` | Ảnh không gian | Space image |
| `catalog.space.upload` | Tải ảnh từ máy | Upload from computer |
| `catalog.space.imagePlaceholder` | https://... hoặc /uploads/... | https://... or /uploads/... |
| `upload.hint` (sửa) | JPG, PNG, WEBP, GIF, AVIF hoặc BMP, tối đa 5 MB. | JPG, PNG, WEBP, GIF, AVIF or BMP, up to 5 MB. |
| `error.upload.type` (sửa) | File không phải ảnh JPG, PNG, WEBP, GIF, AVIF hoặc BMP. | The file is not a JPG, PNG, WEBP, GIF, AVIF or BMP image. |
| `error.upload.svg` | Không nhận ảnh SVG vì có thể chứa mã độc. Hãy lưu sang PNG hoặc JPG. | SVG images are not accepted because they can contain scripts. Please save as PNG or JPG. |
| `error.upload.heic` | Ảnh HEIC (iPhone) chưa được hỗ trợ. Hãy đổi sang JPG (Cài đặt › Camera › Định dạng › Tương thích nhất) hoặc chụp màn hình rồi tải lại. | HEIC photos (iPhone) are not supported. Please convert to JPG (Settings › Camera › Formats › Most Compatible) and upload again. |
| `header.spacesAll` | Xem tất cả sản phẩm | View all products |
| `posts.form.body` (sửa) | Nội dung | Content |
| `posts.form.bodyHint` | **xóa** ở cả 2 file (chỉ dùng ở form bài viết) | |
| `posts.editor.placeholder` | Viết nội dung bài... | Write the article... |
| `posts.editor.h2` / `h3` | Tiêu đề lớn (H2) / Tiêu đề nhỏ (H3) | Heading (H2) / Subheading (H3) |
| `posts.editor.bold` / `italic` / `underline` | Đậm / Nghiêng / Gạch chân | Bold / Italic / Underline |
| `posts.editor.bullet` / `ordered` | Danh sách chấm / Danh sách số | Bulleted list / Numbered list |
| `posts.editor.quote` | Trích dẫn | Quote |
| `posts.editor.link` / `image` / `clean` | Chèn link / Chèn ảnh / Xóa định dạng | Insert link / Insert image / Clear formatting |
| `posts.editor.linkEnter` / `linkVisit` | Nhập link: / Mở link: | Enter link: / Visit link: |
| `posts.editor.linkSave` / `linkEdit` / `linkRemove` | Lưu / Sửa / Bỏ link | Save / Edit / Remove |
| `posts.editor.uploading` | Đang tải ảnh lên... | Uploading image... |
| `posts.editor.uploadFailed` | Không tải được ảnh, vui lòng thử lại. | Could not upload the image, please try again. |
| `posts.editor.imageSkipped` | Đã bỏ ảnh dán kèm (ảnh nằm trong file Word). Hãy chèn lại bằng nút Chèn ảnh. | Pasted images were skipped (they live inside the Word file). Please insert them with the Insert image button. |
| `posts.editor.legacyTable` | Bài có bảng nên đang mở ở chế độ HTML để không mất bảng. | This article has a table, so it opens in HTML mode to keep the table. |

Ghi chú i18n: không dùng `"` và `'` trong câu (in vào `data-*`); `›` là ký tự thường, không cần thoát. Sau khi thêm, 2 file vẫn phải khớp số khóa (hiện 1646 mỗi file; +3 `catalog.space.*`, +2 `error.upload.*`, +1 `header.*`, +21 `posts.editor.*`, −1 `bodyHint` → **1672**, cộng thêm nếu chốt căn lề).

### 5.5 Trường hợp biên
- Không gian: chọn file + dán link cùng lúc → dùng file. File lỗi → không lưu gì, form giữ chữ đã nhập (ô file trống lại – trình duyệt không cho điền lại). Lưu thất bại sau khi đã ghi file → `Uploads.save` xóa file vừa ghi.
- `?saved=abc` hoặc id không có trong bảng → không dòng nào tô sáng, không lỗi (EL so sánh chuỗi với Long; chuỗi không phải số làm EL ném lỗi chuyển kiểu → dùng `param.saved == s.id.toString()` cho an toàn).
- Menu Không gian khi chưa có sản phẩm nào gắn không gian → chỉ còn "Xem tất cả sản phẩm". Không gian mới / sản phẩm mới hiện trên menu chậm tối đa 60 giây (cache).
- Upload ảnh trong bài khi phiên hết hạn → AuthFilter chuyển về `/login` (HTML) → JS báo `uploadFailed` (không vỡ trang). Hết token CSRF → 403 HTML → như trên.
- Bài rỗng (chỉ `<p></p>`) → textarea rỗng → `PostService` báo lỗi ô `content` như cũ; Quill nạp lại nội dung đã gõ.
- Lỗi ô khác (tiêu đề trống) → form hiện lại, textarea chứa HTML vừa gửi → Quill nạp lại, không mất nội dung.
- Giao dịch: `saveSpace`, `create/update` bài viết vẫn 1 transaction `REQUIRED` như cũ; ghi file ngoài transaction (đã có quy tắc dọn file trong `Uploads.save`). `listShopSpaces` chỉ đọc.

## 6. Bảo mật & rủi ro

- **XSS nội dung bài:** server là chốt chặn duy nhất – `HtmlUtil.clean` (jsoup `Safelist.relaxed`) vẫn chạy cho mọi nội dung, kể cả khi ai đó sửa DOM / gửi thẳng POST có `<script>`, `onerror=`, `href="javascript:"`. Không dùng HTML xuất từ Quill để gán vào DOM ở client (né CVE-2025-15056). `getSemanticHTML` chỉ đi vào textarea rồi lên server.
- **SVG** bị chặn tại `UploadService` (SVG chứa script, phục vụ cùng origin là XSS lưu trữ). `UploadServlet` đã có `nosniff`; thêm mime `avif`, `bmp` để không bị `application/octet-stream`.
- **CSRF:** `POST /admin/posts/upload-image` và form không gian multipart → token đặt trên URL (`?_csrf=`), như form bài viết hiện tại (CsrfFilter đọc tham số trước khi servlet tách multipart). Token lộ trên URL chỉ trong khu quản trị, cùng mức rủi ro đã chấp nhận ở form bài viết / banner.
- **Phân quyền:** `/admin/posts/upload-image` và `/admin/spaces/*` nằm dưới `/admin/*` (web.xml map AuthFilter) → chưa đăng nhập về `/login`, CUSTOMER 403, STAFF + ADMIN qua (không thuộc `adminOnly`). Xóa không gian vẫn `denyUnlessAdmin`. Không cần sửa `AuthFilter`, `CsrfFilter`.
- **IDOR:** không có dữ liệu theo người dùng ở việc này.
- **Đường dẫn file:** tên file do `UUID` sinh, thư mục do code cố định (`spaces`, `posts`), `resolve` lọc bằng regex `NAME` → không có path traversal.
- **Lạm dụng tải ảnh:** STAFF có thể tải nhiều ảnh không gắn vào bài (file mồ côi, ≤ 5 MB mỗi file). Chấp nhận cho đồ án, ghi câu hỏi 5.
- **Ảnh hưởng module khác:**
  - `UploadService` dùng chung F2 (ảnh sản phẩm), F10 (banner, bài) → nhận thêm kiểu là mở rộng, không phá. Sửa `ascii()` phải giữ đúng kết quả cũ cho JPG/PNG/GIF/WEBP.
  - `CategoryService`, `AdminCategoryServlet` dùng chung 3 trang `/admin/categories|brands|spaces`: `@MultipartConfig` không ảnh hưởng form thường; chạy lại thêm/sửa danh mục, thương hiệu.
  - `site-header.jspf` có ở 22 trang khách → chạy thử ít nhất trang chủ, `/products`, `/posts/{slug}`, `/cart`, trang lỗi 404.
  - Filter mới `ShopNavFilter` chạy trên `/*` → bỏ qua `/admin`, `/assets/`, `/uploads/`, request không phải GET.

## 7. Danh sách việc cho homenest-coder

| # | File (tạo mới / sửa) | Việc cần làm | Phụ thuộc |
|---|---|---|---|
| 1 | `furniture-ejb/.../service/UploadService.java` (sửa, EDIT1 @vy) | `HEADER=32`, `ascii` kiểm độ dài, `detect` thêm BMP, AVIF, chặn HEIC/SVG (mục 5.2), regex `NAME`, Javadoc | – |
| 2 | `furniture-ejb/.../service/UploadServiceLocal.java` (sửa, EDIT1 @vy) | Javadoc `save`: danh sách kiểu mới | 1 |
| 3 | `furniture-web/src/main/webapp/WEB-INF/web.xml` (sửa) | `mime-mapping` `avif`, `bmp` | – |
| 4 | `messages_vi.properties`, `messages_en.properties` (sửa) | Toàn bộ khóa bảng 5.4 (kể cả xóa `posts.form.bodyHint`); kiểm 2 file khớp số khóa | – |
| 5 | `CategoryServiceLocal.java`, `CategoryService.java` (Đăng, EDIT2/EDIT3 @huy) | `listShopSpaces()` (mục 5.3) | – |
| 6 | `AdminCategoryServlet.java` (Đăng, EDIT2 @huy) | `@MultipartConfig`, `@EJB UploadServiceLocal`, `saveSpaceWithImage`, redirect `?saved=#space-`, xóa ảnh khi xóa không gian | 1, 4 |
| 7 | `admin/spaces/list.jsp` (Đăng, dòng chú thích @huy) | `tr id/class`, form multipart + `?_csrf=`, ô file, nhãn `catalog.space.*`, ảnh xem trước | 4, 6 |
| 8 | `assets/css/admin.css` (sửa) | `.tbl tr.is-saved`, `@keyframes rowSaved`, `scroll-margin-top` | 7 |
| 9 | `furniture-web/.../web/filter/ShopNavFilter.java` (mới, Author theo câu hỏi 6) | Mục 5.3, cache 60 s | 5 |
| 10 | `common/site-header.jspf`, `home.jsp` (Đăng, dòng chú thích @huy) + `assets/css/home.css` | Menu xổ máy tính, `<details>` điện thoại, ô văn phòng trang chủ, CSS | 4, 9 |
| 11 | `assets/vendor/quill/` (mới: `quill.js`, `quill.snow.css`, `quill.js.LICENSE.txt`, `LICENSE`) | Tải theo mục 5.4, kiểm SHA-1 | – |
| 12 | `HtmlUtil.java` (sửa, EDIT1 @vy) | Bỏ `img` không `src`; (nếu chốt A) giữ `ql-align-*` | – |
| 13 | `AdminPostServlet.java` (sửa, EDIT2 @vy) | `/upload-image`, `uploadImage`, `writeJson` dùng chung, Javadoc | 1, 4 |
| 14 | `assets/js/post-editor.js`, `assets/css/post-editor.css` (mới, Author Vy) | Mục 5.4 bước 1–10 | 11, 13 |
| 15 | `admin/posts/form.jsp` (sửa, chú thích @vy) | `<link>` Quill + CSS, `div#postEditor` + `data-*`, `#editorStatus`, bỏ dòng `bodyHint`, script; ô ảnh đại diện `accept="image/*"` | 4, 14 |
| 16 | `admin/banners/form.jsp` (sửa, chú thích @vy) | `accept="image/*"` | 1 |
| 17 | `home.css` (nếu chốt A) | `.article-body .ql-align-*` | 12 |
| 18 | Kiểm tra cuối | Đối chiếu mọi khóa mới có ở 2 file; `node --check` 2 file JS; dòng Java ≤ 80 ký tự, Tab; biên dịch; nhờ người dùng Clean and Build + Run EAR | tất cả |

**Việc của reporter sau khi xong (không phải coder):**
- `CLAUDE.md` mục **0.1.2**: xóa dòng "Nút tải ảnh ngay trong ô soạn bài viết | Cải tiến F10 | Hiện chỉ chèn ảnh bằng link".
- `CLAUDE.md` mục **5.3**: xóa / sửa ghi chú "Ảnh trong nội dung bài chỉ chèn được bằng link"; thêm ghi chú Quill (phiên bản, bảng không hỗ trợ, ảnh mồ côi).
- `CLAUDE.md` mục **2**: nhật ký 10/12 (file sửa, file mới, số khóa i18n mới), ghi rõ danh sách file của Đăng đã sửa để trưởng nhóm báo Đăng.
- `README.md` (nếu có mục thư viện bên ngoài): thêm Quill 2.0.x, BSD-3-Clause.

## 8. Kịch bản kiểm thử cho homenest-coder

| # | Bước | Kết quả mong đợi |
|---|---|---|
| 1 | Staff: `/admin/spaces` → thêm "Phòng làm việc tại nhà", nhóm Nhà ở, không ảnh → Lưu | Flash "Đã lưu ..."; URL `?saved=<id>#space-<id>`; trang tự cuộn tới dòng mới, dòng sáng vàng rồi nhạt dần. SQL `SELECT TOP 5 ... ORDER BY id DESC` thấy bản ghi |
| 2 | Sửa không gian vừa thêm, đổi tên | Như bước 1, đúng dòng đó được tô |
| 3 | Thêm không gian kèm file JPG | Lưu được, cột Tên có ảnh thu nhỏ; file nằm ở `{upload-dir}/spaces/` |
| 4 | Sửa, chọn ảnh AVIF; rồi lần nữa chọn BMP | Mỗi lần lưu được, ảnh hiện đúng; file ảnh cũ bị xóa khỏi thư mục |
| 5 | Chọn file `.svg` | Không lưu, lỗi dưới ô file đúng câu `error.upload.svg`; các ô khác giữ chữ đã nhập |
| 6 | Chọn ảnh `.heic` của iPhone | Lỗi `error.upload.heic` |
| 7 | Đổi đuôi `virus.txt` thành `.jpg` rồi tải | Lỗi `error.upload.type` |
| 8 | Xóa ô link ảnh (không chọn file) → Lưu | Không gian không còn ảnh; file ảnh đã tải trước đó bị xóa |
| 9 | Admin xóa không gian chưa dùng có ảnh tải lên | Xóa được, file ảnh biến mất. Không gian đang dùng → báo `error.catalog.inUse`, file còn nguyên |
| 10 | `/admin/categories`, `/admin/brands`: thêm / sửa / xóa 1 bản ghi | Vẫn chạy như cũ (không lỗi multipart / CSRF) |
| 11 | Banner, ảnh sản phẩm: tải 1 ảnh PNG như cũ | Vẫn chạy |
| 12 | Khách (chưa đăng nhập) ở trang chủ, bấm *Không gian* trên header | Menu xổ 3 nhóm; chỉ có không gian đang có sản phẩm hiện với khách (VD Góc đọc sách, Phòng khách gia đình...); không gian mới ở bước 1 (chưa gắn sản phẩm) **không** có |
| 13 | Bấm "Phòng ngủ" | `/products?spaceId=24`, danh sách đúng sản phẩm của không gian đó (so với ô lọc Không gian ở trang `/products`) |
| 14 | Bấm ô *Không gian văn phòng* ở trang chủ | Mở `/products?spaceId=<id văn phòng>`, đúng sản phẩm; không còn báo "đang phát triển" |
| 15 | Thu nhỏ trình duyệt < 1000px, mở menu điện thoại → *Không gian* | Mục mở ra danh sách theo nhóm, bấm được |
| 16 | Đổi EN | Tên nhóm và "View all products" bằng tiếng Anh (tên không gian giữ nguyên dữ liệu) |
| 17 | Staff: `/admin/posts/new`, di chuột từng nút thanh công cụ (VI rồi EN) | Đủ 11 nút; chú thích đúng ngôn ngữ; không có nút căn lề (nếu chốt B) |
| 18 | Gõ tiêu đề; nội dung có 1 H2, 1 đoạn đậm/nghiêng, danh sách chấm 3 dòng, danh sách số 2 dòng, 1 trích dẫn, 1 link `https://...`; bấm nút ảnh chọn JPG → Lưu, Đăng | Ảnh hiện ngay trong ô soạn trước khi lưu. `/posts/{slug}` hiển thị đúng: danh sách **chấm** vẫn là chấm (không thành số), ảnh hiện (src `/furniture/uploads/posts/...`), link có `rel="nofollow noopener"` |
| 19 | Nút ảnh chọn file SVG | `#editorStatus` báo `error.upload.svg`; không chèn gì |
| 20 | Mở lại bài ở bước 18 để sửa | Nội dung nạp đúng định dạng, ảnh hiện; sửa 1 chữ → Lưu → trang khách chỉ đổi chữ đó |
| 21 | Copy 1 đoạn trong Word có tiêu đề, đậm, danh sách chấm, 1 ảnh → dán vào ô soạn → Lưu | Định dạng chính giữ được; ảnh trong Word bị bỏ kèm báo `imageSkipped`; không có thẻ `<img>` rỗng trong `posts.content` |
| 22 | Dán ảnh chụp màn hình (Ctrl+V) | Ảnh được tải lên `/uploads/posts/` rồi chèn |
| 23 | DevTools: trước khi bấm Lưu, sửa giá trị textarea `content` (hoặc chặn submit, gửi POST tay) thành `<p>a</p><script>alert(1)</script><img src=x onerror=alert(2)><a href="javascript:alert(3)">x</a>` | Lưu xong trang khách không bật alert nào; `SELECT content FROM posts WHERE id=..` không còn `script`, `onerror`, `javascript:` |
| 24 | Để trống nội dung, bấm Lưu | Lỗi dưới ô nội dung, viền đỏ quanh trình soạn; tiêu đề vẫn giữ |
| 25 | Tắt JavaScript (DevTools › Disable JavaScript), mở form sửa bài | Thấy textarea HTML thường, lưu được |
| 26 | Đăng xuất ở tab khác rồi bấm nút ảnh | Báo `uploadFailed`, trang không vỡ |
| 27 | Customer gọi `POST /furniture/admin/posts/upload-image?_csrf=...` | 403 |
| 28 | Gọi không có `_csrf` | 403 CSRF |
| 29 | Bài cũ có `<table>` (tạo bằng cách tắt JS, gõ HTML bảng) → mở lại có JS | Không bật Quill, hiện câu `legacyTable`, bảng còn nguyên sau khi lưu |

## 9. Câu hỏi cần chốt

1. **Căn lề trong bài viết:** (A) cho phép `class="ql-align-center|right|justify"` trong `HtmlUtil` (lọc giá trị sau jsoup) + CSS ở trang bài + thêm nút căn lề; hay (B) **bỏ nút căn lề** (không đổi danh sách thẻ an toàn). Đề xuất: **B** – ít code, bài blog nội thất hiếm khi cần căn giữa; ảnh đã tự chiếm hết chiều ngang.
2. **Phiên bản Quill:** 2.0.2 hay 2.0.3? npm hiện mới nhất là 2.0.3 nhưng advisory GHSA-v3m3-f69x-jf25 (CVE-2025-15056, XSS ở phần xuất HTML, mức thấp) ghi ảnh hưởng đúng 2.0.3, chưa có bản vá. Đề xuất: **2.0.2** (cùng API, không dính advisory). Cách dùng của ta an toàn với cả 2 vì server luôn lọc bằng jsoup.
3. **Ô *Không gian văn phòng* ở trang chủ:** không có tham số lọc theo *nhóm* không gian. Đề xuất: link tới không gian văn phòng **đầu tiên có hàng** (`/products?spaceId=`). Muốn lọc cả nhóm Văn phòng thì phải thêm `spaceGroup` vào `ProductFilter` + `ProductService.browse` (sửa thêm 2 file của Đăng) – có làm không?
4. **Bài cũ có bảng `<table>`:** Quill không hỗ trợ bảng, mở bằng Quill rồi lưu sẽ mất bảng. Đề xuất: bài có `<table>` thì giữ ô HTML thường (kèm câu giải thích). Hay chấp nhận bỏ bảng?
5. **Ảnh mồ côi trong nội dung bài:** ảnh đã tải lên nhưng sau đó xóa khỏi bài / không lưu bài / xóa bài thì file vẫn nằm trên đĩa. Đề xuất: chấp nhận cho đồ án, ghi vào mục 0.1.2 việc "dọn ảnh không còn bài nào dùng". Đồng ý?
6. **Tên tác giả `ShopNavFilter.java` (file mới, phục vụ menu F2):** ghi `Pham Nhut Gia Huy` (người làm) hay `Nguyen Van Dang` (chủ F2)? Đề xuất: Huy.
7. **`accept` ô ảnh sản phẩm** (`admin/products/form.jsp`, file của Đăng) đang chỉ liệt kê JPG/PNG/WEBP/GIF nên khó chọn AVIF/BMP dù server đã nhận. Sửa luôn thành `image/*` (thêm 1 file Đăng vào danh sách báo) hay để Đăng tự sửa?
8. **Menu Không gian cache 60 giây:** thêm sản phẩm / không gian mới sẽ hiện trên menu chậm tối đa 1 phút. Chấp nhận? (Bỏ cache thì mỗi trang khách thêm 1 câu truy vấn.)
9. **Tô sáng dòng vừa lưu** có làm luôn cho `/admin/categories`, `/admin/brands` không? Đề xuất: chưa, chỉ `/admin/spaces` theo yêu cầu.
