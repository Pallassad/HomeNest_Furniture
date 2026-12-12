# Kế hoạch: F10 – Gắn không gian và sản phẩm liên quan vào bài viết

> Người lập: homenest-architect · Ngày: 09/12/2026 · Thuộc mục 0.1.1 số 2 trong `CLAUDE.md`.
> File mới ghi `Author : Nguyen Ngoc Tuong Vy`. Sửa file có sẵn thì thêm khối `EDIT1` (đã có EDIT1 thì thêm `EDIT2`), `ChangedSign : @vy`.

## 1. Mục tiêu & phạm vi

**Làm:**
- Form `/admin/posts` (thêm / sửa): chọn **1 không gian** (được để trống) và **tối đa 8 sản phẩm** bằng ô tìm sản phẩm (gõ tên → danh sách gợi ý → bấm để thêm thành "thẻ", có nút bỏ).
- Trang `/posts/{slug}`: khối **"Sản phẩm trong bài"** dùng lại thẻ sản phẩm `product/_card.jspf`; chỉ hiện sản phẩm khách đang xem được. Kèm nhãn không gian của bài (link lọc).
- Trang `/posts`: hàng nút lọc theo không gian (`/posts?spaceId=`), phân trang giữ bộ lọc.
- Sản phẩm bị ẩn / hết biến thể đang bán / danh mục bị ẩn sau khi gắn: trang khách **tự bỏ qua**, không lỗi.

**Không làm (ghi 0.1.2 nếu cần):** khối "Bài viết liên quan" ở trang chi tiết sản phẩm; sắp thứ tự sản phẩm trong bài bằng kéo thả; lọc theo không gian ở trang quản trị `/admin/posts`; nút tải ảnh trong ô soạn bài.

**Vai trò:** STAFF + ADMIN soạn bài (AuthFilter đã chặn `/admin/posts/*` cho 2 vai trò này). Khách / guest đọc bài.

**Giả định:**
1. Không đổi CSDL: cột `posts.space_id` (NULL được, FK `fk_posts_space`) và bảng `post_products (post_id, product_id)` (PK kép, FK `fk_pp_post ON DELETE CASCADE`, `fk_pp_product` không cascade) đã có. Entity `Post` đã ánh xạ sẵn `space` (`@ManyToOne LAZY`) và `products` (`@ManyToMany` qua `post_products`).
2. "Không truy vấn thẳng bảng F2" được hiểu là: code F10 **không viết JPQL có điều kiện trên cột của `products` / `spaces` / `product_variants` / `categories`**. Ghi `post_products`, `posts.space_id` (bảng F10) bằng `em.getReference(...)` và đọc `post.space.name` qua quan hệ có sẵn của entity `Post` là được phép. Mọi việc *lọc / kiểm tra* sản phẩm, không gian đi qua hàm của Đăng.
3. Thứ tự sản phẩm trong khối = theo tên A–Z (bảng `post_products` không có cột thứ tự).

## 2. Danh sách chức năng (user story)

| # | Ai | Muốn làm gì | Tiêu chí hoàn thành |
|---|----|-------------|---------------------|
| 1 | Staff/Admin | Chọn không gian cho bài | Ô chọn có dòng "Không gắn không gian" + mọi không gian nhóm theo Nhà ở / Văn phòng / Nhà hàng; lưu xong mở lại form thấy đúng giá trị |
| 2 | Staff/Admin | Tìm và gắn sản phẩm | Gõ ≥ 1 ký tự (chờ 300 ms) ra tối đa 10 sản phẩm đang bán; bấm 1 dòng thì thành thẻ; đủ 8 thì không thêm được và báo; bấm × bỏ thẻ; trùng thì không thêm lần 2 |
| 3 | Staff/Admin | Lưu lỗi ô khác vẫn giữ lựa chọn | Lỗi tiêu đề → form hiện lại vẫn còn không gian + các thẻ sản phẩm đã chọn |
| 4 | Staff/Admin | Thấy sản phẩm đã gắn nhưng nay bị ẩn | Khi sửa bài, thẻ đó có nhãn "Đang ẩn với khách", lưu lại không bị lỗi và vẫn giữ liên kết |
| 5 | Khách | Xem sản phẩm trong bài | Cuối bài có khối "Sản phẩm trong bài" dạng lưới thẻ sản phẩm, bấm vào ra `/products/{slug}`; bài không gắn / mọi sản phẩm đều ẩn thì không hiện khối |
| 6 | Khách | Lọc bài theo không gian | `/posts` có nút "Tất cả" + các không gian đang có bài đã đăng; bấm lọc đúng; trang 2 vẫn giữ `spaceId` |
| 7 | Khách | Biết bài thuộc không gian nào | Trang đọc bài hiện nhãn không gian, bấm về `/posts?spaceId=` |

## 3. CSDL

- **Dùng lại:** `posts.space_id`, `post_products`. **Không thêm bảng / cột, không cần patch.**
- Ràng buộc cần biết:
  - `fk_posts_space` **không** `ON DELETE`: xóa không gian đang được bài dùng sẽ lỗi FK → phải chặn (mục 5.4).
  - `fk_pp_product` không cascade: an toàn vì chỉ gắn được sản phẩm khách đang thấy (luôn có biến thể), mà `ProductService.delete` chỉ xóa hẳn sản phẩm **chưa có biến thể** → sản phẩm đã gắn không bao giờ bị xóa hẳn (chỉ ẩn).
  - `fk_pp_post ON DELETE CASCADE`: xóa bài tự xóa liên kết.
- Index: không cần (dữ liệu đồ án nhỏ, PK `post_products` đã bắt đầu bằng `post_id`).
- Dữ liệu mẫu: không bắt buộc; khi test tự gắn qua form.
- Ghi nhận: thư mục `database/` của bản đang mở chỉ còn `FurnitureShop.sql` (không thấy các file `Patch_*.sql`, `SeedData_*.sql` mà `CLAUDE.md` nhắc). Không ảnh hưởng kế hoạch này, nhưng nên kiểm tra lại bản sao project.

## 4. Luồng dữ liệu

```
Soạn bài:
Trình duyệt (form multipart, post-form.js)
  ├─ GET /admin/posts/products?q=sofa ─► LocaleFilter ► CsrfFilter ► AuthFilter(STAFF/ADMIN)
  │     ► AdminPostServlet.searchProducts ► ProductServiceLocal.browse(filter{keyword}, 1, 10)
  │     ◄ JSON {items:[{id,name,img,price}]}
  └─ POST /admin/posts/create|update (title..., spaceId, productIds×n)
        ► AdminPostServlet.save ► readForm ► PostServiceLocal.create/update(form)
            ► PostService.apply: kiểm tra
                 - CategoryServiceLocal.find(Space.class, spaceId)
                 - ProductCatalogLocal.findVisible(idMới)       [HÀM MỚI của Đăng]
              ► p.setSpace(...), p.getProducts() = getReference(Product, id)  ► posts, post_products
        ► redirect /admin/posts (PRG) + flash

Đọc bài:
GET /posts/{slug} ► PostServlet ► PostService.findPublished(slug)
                  ► PostService.visibleProducts(postId)
                        = productIds(postId) [JPQL trên Post] ► ProductCatalogLocal.findVisible(ids)
                  ► post/view.jsp (+ product/_card.jspf)
GET /posts?spaceId=&page= ► PostService.listPublished(spaceId, page, 9)
                          ► PostService.listPublishedSpaces() ► post/list.jsp
```

| Method | URL | Quyền | Việc |
|--------|-----|-------|------|
| GET | `/admin/posts/new`, `/admin/posts/edit?id=` | STAFF, ADMIN | Form có thêm ô không gian + chọn sản phẩm |
| GET | `/admin/posts/products?q=` | STAFF, ADMIN | **Mới.** JSON tối đa 10 sản phẩm khách đang thấy |
| POST | `/admin/posts/create`, `/admin/posts/update` | STAFF, ADMIN (+CSRF trên URL như cũ) | Lưu thêm `spaceId`, `productIds` |
| GET | `/posts?spaceId=&page=` | Mọi người | Lọc theo không gian |
| GET | `/posts/{slug}` | Mọi người | Thêm nhãn không gian + khối sản phẩm |

## 5. Logic nghiệp vụ

### 5.1 Hằng số
- `PostServiceLocal.MAX_PRODUCTS = 8` (hằng trong interface, giống `EventServiceLocal.UNLIMITED_SPINS`). Servlet truyền `maxProducts` cho JSP; JS đọc `data-max`.
- `AdminPostServlet.PICK_SIZE = 10` (số gợi ý mỗi lần tìm).

### 5.2 Kiểm tra trong `PostService.apply(p, form, excludeId)` (thêm vào cuối, trước `if (!errors.isEmpty())`)

| Ô | Điều kiện | Khóa lỗi (`errors.put`) |
|---|-----------|-------------------------|
| `spaceId` | khác null và `categoryService.find(Space.class, id) == null` | `spaceId` → `error.post.spaceInvalid` |
| `productIds` | sau khi bỏ null + bỏ trùng (`LinkedHashSet`) mà > `MAX_PRODUCTS` | `productIds` → `error.post.tooManyProducts` |
| `productIds` | id **mới** (chưa gắn với bài này) không nằm trong `productCatalog.findVisible(idMới)` | `productIds` → `error.post.productInvalid` |

- "Id cũ" = `productIds(p.getId())` khi sửa (khi thêm mới là rỗng). Id cũ dù nay bị ẩn **vẫn giữ** (không báo lỗi) – đáp ứng yêu cầu "ẩn sau khi gắn thì tự bỏ qua".
- Hợp lệ thì: `p.setSpace(spaceId == null ? null : em.getReference(Space.class, spaceId))`; `p.getProducts().clear()` rồi `add(em.getReference(Product.class, id))` cho từng id. Không cần `flush()` thêm (create/update đã `flush()` sẵn).
- Id không phải số: `WebUtils.parseLong` trả null → bỏ qua ở servlet.

### 5.3 Đọc cho trang khách
- `visibleProducts(postId)`: `ids = productIds(postId)`; rỗng → `List.of()` (không gọi Đăng); có → `productCatalog.findVisible(ids)`. Sản phẩm ẩn / danh mục ẩn / hết biến thể đang bán bị lọc ở phía Đăng → không lỗi, không hiện.
- `listPublished(spaceId, page, size)`: câu động giống `search()`: `" WHERE p.status = 'PUBLISHED'"` + (`spaceId != null` ? `" AND p.space.id = :space"`). Chỉ `setParameter` khi có điều kiện (bẫy EclipseLink mục 5.3 `CLAUDE.md`). `p.space.id` dùng thẳng cột FK của `posts`, không join bảng `spaces`.
- `listPublishedSpaces()`: `SELECT DISTINCT p.space.id FROM Post p WHERE p.status = 'PUBLISHED' AND p.space IS NOT NULL` → lọc `categoryService.listSpaces()` theo tập id đó (giữ thứ tự của Đăng: nhóm rồi tên).
- `spaceId` trên URL không phải số → bỏ lọc; là số nhưng không có bài → danh sách rỗng, hiện `posts.emptySpace`.

### 5.4 Xóa không gian đang được bài dùng
- Hiện `CategoryService.deleteSpace` chỉ kiểm sản phẩm / combo → bài viết đang dùng không gian đó sẽ làm lỗi FK (trang 500).
- Đề xuất (chờ chốt, câu hỏi 4): thêm `long countBySpace(Long spaceId)` vào `PostServiceLocal`; `AdminCategoryServlet` (của Đăng, sửa có EDIT1 @vy) gọi trước `deleteSpace`, > 0 thì flash `error.catalog.inUse` (khóa đã có) và không xóa. Đặt ở servlet để tránh EJB của F2 phụ thuộc ngược vào F10.

### 5.5 Giao dịch / đồng thời
- `create/update` giữ `REQUIRED` như cũ. `findVisible`, `find`, `browse` chỉ đọc, không ném `BusinessException` → không làm hỏng transaction (bẫy `rollback = true`).
- 2 người cùng sửa 1 bài: người lưu sau thắng (bảng `posts` không có `version`) – chấp nhận như hiện tại.
- Sản phẩm bị ẩn đúng lúc đang lưu: id mới bị báo `error.post.productInvalid`, người soạn bỏ thẻ rồi lưu lại.

## 6. Bảo mật & rủi ro

- **Phân quyền:** `/admin/posts/products` nằm dưới `/admin/posts/*` nên AuthFilter đã chặn khách. JSON chỉ trả sản phẩm khách đang thấy (qua `browse`), không lộ sản phẩm ẩn / giá nhập.
- **CSRF:** form vẫn gửi `?_csrf=` trên URL (multipart). Endpoint tìm là GET, chỉ đọc.
- **XSS:**
  - JS dựng thẻ / dòng gợi ý bằng `textContent` / `createElement`, **không** `innerHTML` với tên sản phẩm. JSON dựng bằng `jakarta.json` (như `RoomPlannerServlet`), header `nosniff`.
  - JSP: tên sản phẩm, tên không gian luôn `<c:out>`. Khóa có `{0}` chứa dữ liệu người nhập thì đưa `<c:out>` vào **thân** `<fmt:param>` (vì `fmt:message` không tự thoát): `<fmt:param><c:out value="${post.space.name}"/></fmt:param>`. Không đặt tên sản phẩm vào khóa dùng trong thuộc tính HTML.
- **IDOR:** không áp dụng (bài viết không thuộc riêng người dùng; STAFF sửa được mọi bài như hiện tại).
- **Giả mạo id:** gửi tay `productIds` của sản phẩm ẩn → bị chặn bởi `findVisible`; gửi > 8 id → `error.post.tooManyProducts`; gửi `spaceId` lạ → `error.post.spaceInvalid`.
- **Ảnh hưởng module khác:**
  - Sửa file của Đăng: `ProductCatalogLocal`, `ProductCatalog`, `ProductService` (đổi `PUBLIC` từ `private` sang package-private), `AdminCategoryServlet`. Phải báo Đăng trước khi ghép.
  - `PostServiceLocal.listPublished` đổi chữ ký (chỉ `PostServlet` gọi – đã kiểm bằng grep). `HomeServlet` dùng `latestPublished` không đổi.
  - Trong `post/view.jsp` biến vòng lặp `p` dùng cho cả thẻ sản phẩm và thẻ bài: 2 vòng `c:forEach` tách nhau nên không đụng, nhưng khối sản phẩm phải nằm **ngoài** vòng bài liên quan.
- **Lazy load ở JSP:** thẻ sản phẩm đọc `p.category`, `variants`, ảnh sau khi EJB trả về – giống hệt trang `/products` đang chạy, không phát sinh lỗi mới.

## 7. Danh sách việc cho homenest-coder (theo thứ tự)

| # | File (tạo mới / sửa) | Việc cần làm | Phụ thuộc |
|---|----------------------|--------------|-----------|
| 1 | Sửa `furniture-ejb/.../service/ProductService.java` (Đăng, EDIT @vy) | Đổi `private static final String PUBLIC` thành `static final String PUBLIC` (package-private) để `ProductCatalog` dùng chung, không chép điều kiện. | Đăng đồng ý (câu 2) |
| 2 | Sửa `service/ProductCatalogLocal.java` + `ProductCatalog.java` (Đăng, EDIT @vy) | Thêm `List<Product> findVisible(Collection<Long> productIds);` Javadoc: "Sản phẩm khách đang xem được trong các id cho trước (cùng điều kiện trang /products); id không có / đang ẩn bị bỏ qua; xếp theo tên. Nhóm 4 (F10) gọi." Thân: `null`/rỗng → `List.of()`; còn lại `em.createQuery("SELECT p FROM Product p" + ProductService.PUBLIC + ") AND p.id IN :ids ORDER BY p.name", Product.class)`. | 1 |
| 3 | Sửa `dto/PostForm.java` (EDIT @vy) | Thêm `Long spaceId`, `List<Long> productIds = new ArrayList<>()` + getter/setter. `from(p)`: `spaceId = p.getSpace() == null ? null : p.getSpace().getId()` (productIds do servlet điền). | – |
| 4 | Sửa `service/PostServiceLocal.java` (EDIT @vy) | Thêm hằng `int MAX_PRODUCTS = 8;`. Đổi `listPublished(int, int)` → `listPublished(Long spaceId, int page, int size)`. Thêm `List<Long> productIds(Long postId)`, `List<Product> visibleProducts(Long postId)`, `List<Space> listPublishedSpaces()`, `long countBySpace(Long spaceId)`. Javadoc đủ `@param/@return`. | 2 |
| 5 | Sửa `entity/Post.java` (thêm EDIT2 @vy) | Named query: `Post.productIds` = `SELECT pr.id FROM Post p JOIN p.products pr WHERE p.id = :id`; `Post.publishedSpaceIds` = câu ở 5.3; `Post.countBySpace` = `SELECT COUNT(p) FROM Post p WHERE p.space.id = :space`. Xóa `Post.countPublished` nếu không còn dùng. | – |
| 6 | Sửa `service/PostService.java` (EDIT @vy) | `@EJB ProductCatalogLocal productCatalog; @EJB CategoryServiceLocal categoryService;`. Viết `listPublished` động (5.3), `productIds`, `visibleProducts`, `listPublishedSpaces`, `countBySpace`. Trong `apply()` thêm hàm riêng `applyLinks(Post p, PostForm form, Map<String,String> errors)` theo 5.2 (kiểm trước, gán sau khi `errors` rỗng – tách thành 2 bước hoặc trả về tập id đã chuẩn hóa). Dòng ≤ 80 ký tự. | 4, 5 |
| 7 | Sửa `web/controller/admin/AdminPostServlet.java` (EDIT @vy) | `@EJB CategoryServiceLocal`, `ProductServiceLocal`, `ProductCatalogLocal`. `doGet` thêm `case "/products" -> searchProducts(req, resp)` (JSON như `RoomPlannerServlet.products`: `id`, `name`, `img` (thêm context path nếu bắt đầu `/`, null được), `price` = `getMinPrice()`), `PICK_SIZE = 10`. `/edit`: `form.setProductIds(postService.productIds(id))`. `readForm`: `spaceId = parseLong(...)`, `productIds` từ `getParameterValues("productIds")` (bỏ null). `showForm` thêm attr `spaces` (`categoryService.listSpaces()`), `maxProducts`, `picked` (List<Product> từ `productService.findById` theo từng id của form, bỏ null) và `visibleIds` (Set<Long> id của `productCatalog.findVisible(form.getProductIds())`). Cập nhật Javadoc đầu class (thêm dòng GET `/admin/posts/products?q=`). | 6 |
| 8 | Sửa `views/admin/posts/form.jsp` | Thêm `<section class="set">` mới giữa "Ảnh đại diện" và "Đăng bài": tiêu đề `posts.form.links`, ghi chú `posts.form.linksNote`. (a) `<select id="spaceId" name="spaceId">` dòng đầu `posts.form.noSpace`, `<optgroup label="<fmt:message key='catalog.group.${g}'/>">` theo `s.spaceGroup`; lỗi `errors.spaceId`. (b) Khối `<div id="postProducts" data-max="${maxProducts}" data-url="${ctx}/admin/posts/products" data-limit="<fmt:message key='posts.form.productLimit'><fmt:param value='${maxProducts}'/></fmt:message>" data-empty="..." data-remove="...">`: ô `<input type="search" id="productSearch" autocomplete="off">` (KHÔNG có `name`), `<ul class="pick-results">`, `<ul class="pick-list">` có sẵn các thẻ từ `picked` (mỗi thẻ: `<input type="hidden" name="productIds" value="${pr.id}">`, `<c:out>` tên, nhãn `posts.form.productHidden` nếu `!visibleIds.contains(pr.id)`, nút × `aria-label` = `posts.form.productRemove`), hint `posts.form.productHint` (param `maxProducts`), lỗi `errors.productIds`. Thêm `<script src="${ctx}/assets/js/post-form.js"></script>` sau `_scripts.jspf`. | 7 |
| 9 | Tạo `webapp/assets/js/post-form.js` | IIFE, không thư viện. Gõ → chờ 300 ms → `fetch(url + '?q=' + encodeURIComponent(q))` → vẽ tối đa 10 dòng (ảnh nhỏ, tên, giá) bằng `createElement`/`textContent`; đã chọn thì mờ. Bấm / Enter trên dòng → thêm thẻ + hidden input; Enter trong ô tìm **không submit form** (`preventDefault`). Đủ `data-max` → hiện `data-limit`. Nút × xóa thẻ. Esc / bấm ra ngoài đóng danh sách. Lỗi mạng → im lặng. Kiểm bằng `node --check`. | 8 |
| 10 | Sửa `webapp/assets/css/admin.css` | Thêm cuối file khối `/* F10: chọn sản phẩm cho bài viết */`: `.pick-results` (danh sách nổi dưới ô), `.pick-results li[aria-selected]`, `.pick-list` (flex wrap), `.pick-chip` (ảnh 32px + tên + nút ×), `.pick-chip.is-hidden` (viền vàng). | 8 |
| 11 | Sửa `web/controller/PostServlet.java` (EDIT @vy) | Danh sách: `Long spaceId = WebUtils.parseLong(req.getParameter("spaceId"))`; attr `spaces` = `postService.listPublishedSpaces()`, `spaceId`; `result = listPublished(spaceId, page, PAGE_SIZE)`. Đọc bài: attr `products` = `postService.visibleProducts(post.getId())`. Cập nhật Javadoc đầu class. | 6 |
| 12 | Sửa `views/post/list.jsp` | Dưới `acc-head`: `<nav class="post-spaces" aria-label="<fmt:message key='posts.filterSpace'/>">` nếu `spaces` không rỗng: link "Tất cả" (`posts.allSpaces`) + mỗi không gian `<a ... aria-current="${spaceId == s.id ? 'page' : ''}">` `<c:out>` tên. Rỗng + có `spaceId` → `posts.emptySpace`. Link phân trang dùng `<c:url value="/posts"><c:param name="page" .../><c:if>spaceId</c:if></c:url>`. | 11 |
| 13 | Sửa `views/post/view.jsp` | Thêm `<link href="${ctx}/assets/css/catalog.css" rel="stylesheet">` trong head. Dưới `article-meta`: nếu `post.space` khác null → `<a class="post-space" href="${ctx}/posts?spaceId=${post.space.id}"><c:out value="${post.space.name}"/></a>`. Sau `</article>`, trước khối bài khác: `<c:if test="${not empty products}"><section class="sec"><div class="sec-head"><h2>posts.products</h2>` + (nếu có không gian) link `posts.spaceShop` tới `/products?spaceId=` (tên không gian `<c:out>` trong thân `fmt:param`) `</div><div class="products"><c:forEach var="p" items="${products}"><%@ include file="/WEB-INF/views/product/_card.jspf" %></c:forEach></div></section></c:if>`. | 11 |
| 14 | Sửa `webapp/assets/css/home.css` | Thêm `.post-spaces` (flex wrap, gap 8px, nút viền mảnh nền sáng, `[aria-current="page"]` nền đậm) và `.post-space` (nhãn nhỏ). Không dùng lại `.chip` (đang là kiểu chữ trắng cho hero). | 12, 13 |
| 15 | Sửa `messages_vi.properties` + `messages_en.properties` | Thêm khóa ở mục 7.1, đặt cạnh nhóm `posts.*` / `error.post.*`. Hai file khớp. | 8, 12, 13 |
| 16 | Sửa `web/controller/admin/AdminCategoryServlet.java` (Đăng, EDIT @vy) | Trước khi gọi `categoryService.deleteSpace(id)`: `if (postService.countBySpace(id) > 0)` → flash danger `I18n.t(req, "error.catalog.inUse")`, không xóa. | 4, 6; câu 4 |
| 17 | Sửa `CLAUDE.md` | Đánh ✅ mục 0.1.1 số 2, ghi nhật ký mục 2; bỏ dòng "F10 bài viết chưa gắn không gian và sản phẩm" ở mục 5.3; thêm `findVisible` vào ghi chú hàm F2. | sau test |

### 7.1 Khóa i18n mới

| Khóa | VI | EN |
|------|----|----|
| `posts.form.links` | Không gian &amp; sản phẩm | Space &amp; products |
| `posts.form.linksNote` | Gắn bài vào 1 không gian để khách lọc, và các sản phẩm hiện cuối bài. | Tag the post with a space so readers can filter, and pick products shown at the end. |
| `posts.form.space` | Không gian | Space |
| `posts.form.noSpace` | Không gắn không gian | No space |
| `posts.form.products` | Sản phẩm trong bài | Products in this post |
| `posts.form.productSearch` | Tìm sản phẩm theo tên | Search products by name |
| `posts.form.productHint` | Chỉ tìm được sản phẩm đang bán. Tối đa {0} sản phẩm. | Only products on sale are listed. Up to {0} products. |
| `posts.form.productNone` | Chưa chọn sản phẩm nào. | No products selected. |
| `posts.form.productHidden` | Đang ẩn với khách | Hidden from shoppers |
| `posts.form.productRemove` | Bỏ sản phẩm | Remove product |
| `posts.form.productLimit` | Đã đủ {0} sản phẩm. | You have reached {0} products. |
| `posts.form.productEmpty` | Không tìm thấy sản phẩm phù hợp. | No matching products. |
| `posts.products` | Sản phẩm trong bài | Products in this post |
| `posts.spaceShop` | Xem sản phẩm cho {0} | Shop products for {0} |
| `posts.allSpaces` | Tất cả | All |
| `posts.filterSpace` | Lọc bài theo không gian | Filter posts by space |
| `posts.emptySpace` | Chưa có bài viết nào cho không gian này. | No posts for this space yet. |
| `error.post.spaceInvalid` | Không gian không tồn tại. | This space does not exist. |
| `error.post.tooManyProducts` | Chỉ gắn được tối đa 8 sản phẩm. | You can add up to 8 products. |
| `error.post.productInvalid` | Có sản phẩm không còn bán, vui lòng bỏ ra rồi lưu lại. | A product is no longer on sale. Remove it and save again. |

(Không dùng `'` và `"` trong nội dung; nếu đổi `MAX_PRODUCTS` thì sửa số 8 trong `error.post.tooManyProducts`.)

## 8. Kịch bản kiểm thử cho homenest-coder

| # | Bước | Kết quả mong đợi |
|---|------|------------------|
| 1 | Clean and Build, Run EAR; Staff mở `/admin/posts/new` | Có mục "Không gian & sản phẩm"; ô không gian nhóm theo 3 nhóm |
| 2 | Gõ "sofa" vào ô tìm | Sau ~0,3 s hiện ≤ 10 dòng, chỉ sản phẩm đang bán; Enter không gửi form |
| 3 | Mở thẳng `/admin/posts/products?q=sofa` khi đã đăng xuất | Bị chuyển về đăng nhập (AuthFilter) |
| 4 | Thêm 8 sản phẩm, thử thêm thứ 9; thêm trùng 1 món | Báo "Đã đủ 8 sản phẩm"; món trùng không thêm lần 2 |
| 5 | Để trống tiêu đề rồi Lưu | Báo lỗi tiêu đề; không gian + 8 thẻ vẫn còn |
| 6 | Sửa HTML (DevTools) thêm `productIds` thứ 9 rồi Lưu | Lỗi `error.post.tooManyProducts` dưới ô sản phẩm |
| 7 | Sửa HTML đổi 1 `productIds` thành id sản phẩm đang HIDDEN / `spaceId=999999` | Lỗi `error.post.productInvalid` / `error.post.spaceInvalid`, không 500 |
| 8 | Lưu bài PUBLISHED với 1 không gian + 3 sản phẩm; mở `/posts/{slug}` | Có nhãn không gian, khối "Sản phẩm trong bài" 3 thẻ đúng giá, ảnh, link |
| 9 | Admin ẩn 1 trong 3 sản phẩm (`/admin/products` → Ẩn); tải lại bài | Khối còn 2 thẻ, không lỗi |
| 10 | Mở lại form sửa bài đó | Thẻ sản phẩm ẩn có nhãn "Đang ẩn với khách"; Lưu thành công, liên kết vẫn còn; hiện lại sản phẩm thì bài lại có 3 thẻ |
| 11 | Ẩn cả 3 sản phẩm | Trang bài không còn khối sản phẩm |
| 12 | `/posts` | Có nút Tất cả + không gian vừa gắn; bấm lọc chỉ ra bài của không gian đó; tạo > 9 bài để kiểm trang 2 giữ `spaceId` |
| 13 | `/posts?spaceId=abc`, `/posts?spaceId=999999` | Lần lượt: hiện tất cả; hiện "Chưa có bài viết nào cho không gian này." |
| 14 | Tên sản phẩm / không gian chứa `<b>"x"` | Hiện nguyên chữ, không vỡ HTML (form, thẻ gợi ý JS, trang bài) |
| 15 | Admin xóa không gian đang có bài dùng ở `/admin/spaces` | Flash "đang được dùng", không 500 |
| 16 | Xóa hẳn 1 bài nháp có gắn sản phẩm | Xóa được (cascade `post_products`) |
| 17 | Đổi ngôn ngữ EN ở 3 trang trên | Không còn `???key???`; đối chiếu khóa 2 file khớp |
| 18 | `node --check post-form.js`; rà dòng ≤ 80 ký tự, Tab, header, Javadoc ở các file Java đã sửa | Không lỗi |

## 9. Quyết định đã chốt (trưởng nhóm, 09/12/2026)

Các quyết định dưới đây ghi đè phần kế hoạch phía trên nếu khác.

1. **Tối đa 8 sản phẩm / bài** (2 hàng x 4 thẻ).
2. **Coder tự viết** `List<Product> findVisible(Collection<Long> productIds)` vào `ProductCatalogLocal` + `ProductCatalog` (khối EDIT @vy, không đổi Author). Cùng điều kiện "khách được thấy" như `ProductService.browse` (dùng chung hằng `ProductService.PUBLIC`, nên hằng này đổi từ `private` sang package-private, có EDIT3 @vy). Một truy vấn `IN`, xếp theo tên; danh sách rỗng thì trả `List.of()` không chạy truy vấn. Báo Đăng.
3. **Sản phẩm đã gắn mà nay bị ẩn:** giữ liên kết, chỉ lọc khi hiển thị.
4. **Xóa không gian đang có bài dùng:** chặn xóa. KHÔNG sửa `AdminCategoryServlet`; thêm 1 điều kiện đếm `Post` có `space = :x` vào câu `if` sẵn có trong `CategoryService.deleteSpace` (khóa `error.catalog.inUse`, EDIT2 @vy). Vì vậy bỏ `PostServiceLocal.countBySpace` (việc #4 và #16 ở mục 7 không còn).
5. **Nút lọc ở `/posts`:** chỉ hiện không gian đang có bài PUBLISHED.
6. **Thứ tự sản phẩm trong khối:** A-Z theo tên, không thêm cột `sort_order`.
7. **Khối "Bài viết liên quan" ở trang sản phẩm:** chưa làm (ghi `CLAUDE.md` mục 0.1.2 sau).
