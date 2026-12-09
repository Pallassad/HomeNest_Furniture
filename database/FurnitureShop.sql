/* =====================================================================
   HOMENEST – CSDL SQL Server (2019 / 2022 / 2025)
   Đồ án Java EE – Nhóm 6 – CUSC Mekong Delta Aptech
   41 bảng + ràng buộc + 3 tài khoản mẫu
   Cập nhật 30/11/2026:
     - addresses bỏ cột district (địa chỉ 2 cấp Tỉnh/Thành -> Phường/Xã)
     - Thêm chức năng 11: Đặt lịch Showroom & khảo sát tại nhà
       (bảng showrooms, appointments)
     - Thêm chức năng 12: Bảo hành & lắp đặt
       (bảng warranty_claims, cột products.warranty_months)
   Cập nhật 04/12/2026:
     - product_variants: cột dimensions (chữ) tách thành length_cm,
       width_cm, height_cm (số nguyên, cm) cho không gian 3D.
       CSDL cũ: chạy Patch_0412_KichThuoc.sql để chuyển dữ liệu.
   Cập nhật 07/12/2026:
     - Thêm sự kiện vòng quay may mắn (events, event_prizes,
       event_spins). CSDL cũ: chạy Patch_0712_SuKien.sql (có cả
       mã giảm giá + sự kiện mẫu để thử).
   Cập nhật 08/12/2026 (F5, F6, F7 + cho thuê nội thất):
     - coupons.user_id (mã cá nhân), orders.return_reason, shipped_at,
       tracking_code; 4 vùng giao hàng mẫu phủ 34 tỉnh.
     - Thêm cho thuê nội thất (rental_variants, rentals, rental_items).
       CSDL cũ: chạy Patch_0812_MuaHang_ThueNoiThat.sql.
   ---------------------------------------------------------------------
   Cách chạy: mở bằng SSMS / Azure Data Studio, bấm Execute (F5).
   Quy ước:
     - Chuỗi tiếng Việt dùng NVARCHAR, tiền dùng DECIMAL(18,0) (VNĐ)
     - Thời gian dùng DATETIME2, mặc định SYSDATETIME() (giờ máy chủ)
     - Xóa dây chuyền (CASCADE) CHỈ cho 6 bảng con thuần túy:
       product_images, stock_receipt_items, post_products,
       combo_items, ai_messages, quote_items
     - Dữ liệu đã có đơn hàng thì xóa mềm (status = 'HIDDEN' / 'LOCKED')
     - updated_at do JPA cập nhật (@PreUpdate), không dùng trigger
   ===================================================================== */

IF DB_ID(N'FurnitureShop') IS NULL
    CREATE DATABASE FurnitureShop COLLATE Vietnamese_100_CI_AS;
GO
USE FurnitureShop;
GO

/* =====================================================================
   TV1 – TÀI KHOẢN & HỆ THỐNG
   ===================================================================== */

-- 1. users
CREATE TABLE users (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    username       VARCHAR(50)    NOT NULL,
    email          VARCHAR(255)   NOT NULL,
    password_hash  CHAR(60)       NOT NULL,              -- BCrypt
    full_name      NVARCHAR(100)  NOT NULL,
    phone          VARCHAR(15)    NULL,
    role           VARCHAR(10)    NOT NULL DEFAULT 'CUSTOMER',
    status         VARCHAR(10)    NOT NULL DEFAULT 'ACTIVE',
    last_login_at  DATETIME2      NULL,
    created_at     DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    updated_at     DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email    UNIQUE (email),
    CONSTRAINT ck_users_role     CHECK (role IN ('ADMIN','STAFF','CUSTOMER')),
    CONSTRAINT ck_users_status   CHECK (status IN ('ACTIVE','LOCKED')),
    CONSTRAINT ck_users_username CHECK (LEN(username) >= 3 AND username NOT LIKE '% %'),
    CONSTRAINT ck_users_email    CHECK (email LIKE '_%@_%._%')
);
GO

-- 2. addresses (địa chỉ 2 cấp: province -> ward)
CREATE TABLE addresses (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id     BIGINT         NOT NULL,
    receiver    NVARCHAR(100)  NOT NULL,
    phone       VARCHAR(15)    NOT NULL,
    province    NVARCHAR(100)  NOT NULL,
    ward        NVARCHAR(100)  NOT NULL,
    detail      NVARCHAR(255)  NOT NULL,
    is_default  BIT            NOT NULL DEFAULT 0,
    created_at  DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    updated_at  DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users(id)
);
GO
-- Mỗi người chỉ có 1 địa chỉ mặc định
CREATE UNIQUE INDEX ux_addresses_default ON addresses(user_id) WHERE is_default = 1;
GO

-- 3. password_reset_tokens
CREATE TABLE password_reset_tokens (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id     BIGINT     NOT NULL,
    token_hash  CHAR(64)   NOT NULL,                    -- SHA-256 của token, không lưu token gốc
    expires_at  DATETIME2  NOT NULL,
    used        BIT        NOT NULL DEFAULT 0,
    created_at  DATETIME2  NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_prt_token  UNIQUE (token_hash),
    CONSTRAINT fk_prt_user   FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT ck_prt_expiry CHECK (expires_at > created_at)
);
GO

-- 4. banners
CREATE TABLE banners (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    title       NVARCHAR(200)  NOT NULL,
    image_url   VARCHAR(500)   NOT NULL,
    link_url    VARCHAR(500)   NULL,
    sort_order  INT            NOT NULL DEFAULT 0,
    start_at    DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    end_at      DATETIME2      NULL,                    -- NULL = không hết hạn
    is_active   BIT            NOT NULL DEFAULT 1,
    created_at  DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    updated_at  DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT ck_banners_time  CHECK (end_at IS NULL OR end_at > start_at),
    CONSTRAINT ck_banners_order CHECK (sort_order >= 0)
);
GO

/* =====================================================================
   TV2 – SẢN PHẨM & KHO
   ===================================================================== */

-- 5. categories (tối đa 2 cấp, EJB kiểm tra cha không có cha)
CREATE TABLE categories (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    name        NVARCHAR(100)  NOT NULL,
    slug        VARCHAR(120)   NOT NULL,
    parent_id   BIGINT         NULL,
    sort_order  INT            NOT NULL DEFAULT 0,
    status      VARCHAR(10)    NOT NULL DEFAULT 'ACTIVE',
    created_at  DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    updated_at  DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_categories_slug   UNIQUE (slug),
    CONSTRAINT fk_categories_parent FOREIGN KEY (parent_id) REFERENCES categories(id),
    CONSTRAINT ck_categories_self   CHECK (parent_id IS NULL OR parent_id <> id),
    CONSTRAINT ck_categories_status CHECK (status IN ('ACTIVE','HIDDEN'))
);
GO

-- 6. spaces (không gian: phòng khách, văn phòng, nhà hàng...)
CREATE TABLE spaces (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    name         NVARCHAR(100)  NOT NULL,
    slug         VARCHAR(120)   NOT NULL,
    space_group  VARCHAR(12)    NOT NULL,
    image_url    VARCHAR(500)   NULL,
    created_at   DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    updated_at   DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_spaces_slug  UNIQUE (slug),
    CONSTRAINT ck_spaces_group CHECK (space_group IN ('HOME','OFFICE','RESTAURANT'))
);
GO

-- 7. brands
CREATE TABLE brands (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    name         NVARCHAR(100)  NOT NULL,
    logo_url     VARCHAR(500)   NULL,
    description  NVARCHAR(1000) NULL,
    created_at   DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    updated_at   DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_brands_name UNIQUE (name)
);
GO

-- 8. suppliers
CREATE TABLE suppliers (
    id            BIGINT IDENTITY(1,1) PRIMARY KEY,
    name          NVARCHAR(150)  NOT NULL,
    contact_name  NVARCHAR(100)  NULL,
    phone         VARCHAR(15)    NULL,
    email         VARCHAR(255)   NULL,
    address       NVARCHAR(255)  NULL,
    status        VARCHAR(10)    NOT NULL DEFAULT 'ACTIVE',
    created_at    DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    updated_at    DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_suppliers_name   UNIQUE (name),
    CONSTRAINT ck_suppliers_status CHECK (status IN ('ACTIVE','HIDDEN'))
);
GO

-- 9. products (giá bán nằm ở product_variants)
CREATE TABLE products (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    category_id  BIGINT          NOT NULL,
    brand_id     BIGINT          NULL,
    name         NVARCHAR(200)   NOT NULL,
    slug         VARCHAR(220)    NOT NULL,
    description  NVARCHAR(MAX)   NULL,
    style        NVARCHAR(50)    NULL,                  -- Bắc Âu, Indochine, Hiện đại...
    warranty_months INT          NOT NULL DEFAULT 12,   -- thời hạn bảo hành (tháng), 0 = không bảo hành
    status       VARCHAR(10)     NOT NULL DEFAULT 'ACTIVE',
    created_at   DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at   DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_products_slug     UNIQUE (slug),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT fk_products_brand    FOREIGN KEY (brand_id)    REFERENCES brands(id),
    CONSTRAINT ck_products_status   CHECK (status IN ('ACTIVE','HIDDEN')),
    CONSTRAINT ck_products_warranty CHECK (warranty_months BETWEEN 0 AND 120)
);
GO

-- 10. product_spaces (N-N)
CREATE TABLE product_spaces (
    product_id  BIGINT NOT NULL,
    space_id    BIGINT NOT NULL,
    CONSTRAINT pk_product_spaces PRIMARY KEY (product_id, space_id),
    CONSTRAINT fk_ps_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_ps_space   FOREIGN KEY (space_id)   REFERENCES spaces(id)
);
GO

-- 11. product_variants
CREATE TABLE product_variants (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    product_id  BIGINT          NOT NULL,
    sku         VARCHAR(50)     NOT NULL,
    color       NVARCHAR(50)    NULL,
    material    NVARCHAR(100)   NULL,
    length_cm   INT             NULL,                   -- chiều dài (cạnh trước, trái-phải), VD 200
    width_cm    INT             NULL,                   -- chiều ngang (sâu), VD 90
    height_cm   INT             NULL,                   -- chiều cao, VD 85 (3 cột dùng cho không gian 3D)
    price       DECIMAL(18,0)   NOT NULL,
    stock       INT             NOT NULL DEFAULT 0,
    status      VARCHAR(10)     NOT NULL DEFAULT 'ACTIVE',
    version     INT             NOT NULL DEFAULT 0,     -- @Version (khóa lạc quan)
    created_at  DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at  DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_variants_sku     UNIQUE (sku),
    CONSTRAINT fk_variants_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT ck_variants_price   CHECK (price > 0),
    CONSTRAINT ck_variants_stock   CHECK (stock >= 0),
    CONSTRAINT ck_variants_status  CHECK (status IN ('ACTIVE','HIDDEN')),
    CONSTRAINT ck_variants_size    CHECK (length_cm BETWEEN 1 AND 10000
                                      AND width_cm  BETWEEN 1 AND 10000
                                      AND height_cm BETWEEN 1 AND 10000)
);
GO

-- 12. product_images
CREATE TABLE product_images (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    product_id  BIGINT        NOT NULL,
    url         VARCHAR(500)  NOT NULL,
    sort_order  INT           NOT NULL DEFAULT 0,
    is_primary  BIT           NOT NULL DEFAULT 0,
    created_at  DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_images_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);
GO
-- Mỗi sản phẩm chỉ 1 ảnh đại diện
CREATE UNIQUE INDEX ux_images_primary ON product_images(product_id) WHERE is_primary = 1;
GO

-- 13. stock_receipts (phiếu nhập)
CREATE TABLE stock_receipts (
    id            BIGINT IDENTITY(1,1) PRIMARY KEY,
    code          VARCHAR(20)     NOT NULL,
    supplier_id   BIGINT          NOT NULL,
    created_by    BIGINT          NOT NULL,
    status        VARCHAR(10)     NOT NULL DEFAULT 'DRAFT',
    note          NVARCHAR(500)   NULL,
    confirmed_at  DATETIME2       NULL,
    created_at    DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at    DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_receipts_code     UNIQUE (code),
    CONSTRAINT fk_receipts_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    CONSTRAINT fk_receipts_user     FOREIGN KEY (created_by)  REFERENCES users(id),
    CONSTRAINT ck_receipts_status   CHECK (status IN ('DRAFT','CONFIRMED','CANCELLED')),
    -- Đã xác nhận thì bắt buộc có thời điểm xác nhận
    CONSTRAINT ck_receipts_confirm  CHECK (status <> 'CONFIRMED' OR confirmed_at IS NOT NULL)
);
GO

-- 14. stock_receipt_items
CREATE TABLE stock_receipt_items (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    receipt_id  BIGINT         NOT NULL,
    variant_id  BIGINT         NOT NULL,
    qty         INT            NOT NULL,
    unit_cost   DECIMAL(18,0)  NOT NULL,
    CONSTRAINT uq_sri_line    UNIQUE (receipt_id, variant_id),
    CONSTRAINT fk_sri_receipt FOREIGN KEY (receipt_id) REFERENCES stock_receipts(id) ON DELETE CASCADE,
    CONSTRAINT fk_sri_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id),
    CONSTRAINT ck_sri_qty     CHECK (qty > 0),
    CONSTRAINT ck_sri_cost    CHECK (unit_cost >= 0)
);
GO

/* =====================================================================
   TV3 – TRẢI NGHIỆM MUA SẮM
   ===================================================================== */

-- 15. cart_items (không lưu giá – luôn lấy giá mới nhất khi checkout)
CREATE TABLE cart_items (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id     BIGINT     NOT NULL,
    variant_id  BIGINT     NOT NULL,
    qty         INT        NOT NULL,
    created_at  DATETIME2  NOT NULL DEFAULT SYSDATETIME(),
    updated_at  DATETIME2  NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_cart_line    UNIQUE (user_id, variant_id),
    CONSTRAINT fk_cart_user    FOREIGN KEY (user_id)    REFERENCES users(id),
    CONSTRAINT fk_cart_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id),
    CONSTRAINT ck_cart_qty     CHECK (qty BETWEEN 1 AND 99)
);
GO

-- 16. wishlists
CREATE TABLE wishlists (
    user_id     BIGINT     NOT NULL,
    product_id  BIGINT     NOT NULL,
    created_at  DATETIME2  NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT pk_wishlists         PRIMARY KEY (user_id, product_id),
    CONSTRAINT fk_wishlists_user    FOREIGN KEY (user_id)    REFERENCES users(id),
    CONSTRAINT fk_wishlists_product FOREIGN KEY (product_id) REFERENCES products(id)
);
GO

-- 17. coupons
CREATE TABLE coupons (
    id            BIGINT IDENTITY(1,1) PRIMARY KEY,
    code          VARCHAR(30)     NOT NULL,             -- lưu chữ HOA
    description   NVARCHAR(255)   NULL,
    type          VARCHAR(10)     NOT NULL,
    value         DECIMAL(18,0)   NOT NULL,
    max_discount  DECIMAL(18,0)   NULL,                 -- trần giảm cho loại PERCENT
    min_order     DECIMAL(18,0)   NOT NULL DEFAULT 0,
    start_at      DATETIME2       NOT NULL,
    end_at        DATETIME2       NOT NULL,
    usage_limit   INT             NOT NULL,
    used_count    INT             NOT NULL DEFAULT 0,
    is_active     BIT             NOT NULL DEFAULT 1,
    user_id       BIGINT          NULL,                 -- mã cá nhân; NULL = dùng chung
    version       INT             NOT NULL DEFAULT 0,
    created_at    DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at    DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_coupons_code    UNIQUE (code),
    CONSTRAINT fk_coupons_user    FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT ck_coupons_type    CHECK (type IN ('PERCENT','AMOUNT')),
    CONSTRAINT ck_coupons_value   CHECK (value > 0 AND (type <> 'PERCENT' OR value <= 100)),
    CONSTRAINT ck_coupons_max     CHECK (max_discount IS NULL OR max_discount > 0),
    CONSTRAINT ck_coupons_min     CHECK (min_order >= 0),
    CONSTRAINT ck_coupons_time    CHECK (end_at > start_at),
    CONSTRAINT ck_coupons_usage   CHECK (usage_limit > 0 AND used_count >= 0 AND used_count <= usage_limit)
);
GO
CREATE INDEX ix_coupons_user ON coupons(user_id) WHERE user_id IS NOT NULL;
GO

-- 18. posts (bài viết cảm hứng nội thất)
CREATE TABLE posts (
    id            BIGINT IDENTITY(1,1) PRIMARY KEY,
    author_id     BIGINT          NOT NULL,
    title         NVARCHAR(200)   NOT NULL,
    slug          VARCHAR(220)    NOT NULL,
    thumbnail     VARCHAR(500)    NULL,
    summary       NVARCHAR(500)   NULL,
    content       NVARCHAR(MAX)   NOT NULL,
    space_id      BIGINT          NULL,
    status        VARCHAR(10)     NOT NULL DEFAULT 'DRAFT',
    published_at  DATETIME2       NULL,
    view_count    INT             NOT NULL DEFAULT 0,
    created_at    DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at    DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_posts_slug    UNIQUE (slug),
    CONSTRAINT fk_posts_author  FOREIGN KEY (author_id) REFERENCES users(id),
    CONSTRAINT fk_posts_space   FOREIGN KEY (space_id)  REFERENCES spaces(id),
    CONSTRAINT ck_posts_status  CHECK (status IN ('DRAFT','PUBLISHED','HIDDEN')),
    CONSTRAINT ck_posts_publish CHECK (status <> 'PUBLISHED' OR published_at IS NOT NULL),
    CONSTRAINT ck_posts_views   CHECK (view_count >= 0)
);
GO

-- 19. post_products (N-N)
CREATE TABLE post_products (
    post_id     BIGINT NOT NULL,
    product_id  BIGINT NOT NULL,
    CONSTRAINT pk_post_products PRIMARY KEY (post_id, product_id),
    CONSTRAINT fk_pp_post    FOREIGN KEY (post_id)    REFERENCES posts(id) ON DELETE CASCADE,
    CONSTRAINT fk_pp_product FOREIGN KEY (product_id) REFERENCES products(id)
);
GO

/* =====================================================================
   TV4 – ĐƠN HÀNG, THANH TOÁN & GIAO HÀNG
   ===================================================================== */

-- 20. shipping_zones
CREATE TABLE shipping_zones (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    name           NVARCHAR(100)  NOT NULL,
    fee            DECIMAL(18,0)  NOT NULL,
    free_ship_min  DECIMAL(18,0)  NULL,                 -- đơn từ mức này được miễn ship
    created_at     DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    updated_at     DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT ck_zones_fee  CHECK (fee >= 0),
    CONSTRAINT ck_zones_free CHECK (free_ship_min IS NULL OR free_ship_min > 0)
);
GO
CREATE UNIQUE INDEX ux_zones_name ON shipping_zones(name);
GO

-- 21. shipping_zone_provinces (mỗi tỉnh thuộc đúng 1 vùng)
CREATE TABLE shipping_zone_provinces (
    id        BIGINT IDENTITY(1,1) PRIMARY KEY,
    zone_id   BIGINT         NOT NULL,
    province  NVARCHAR(100)  NOT NULL,
    CONSTRAINT uq_szp_province UNIQUE (province),
    CONSTRAINT fk_szp_zone     FOREIGN KEY (zone_id) REFERENCES shipping_zones(id)
);
GO

-- 22. orders
CREATE TABLE orders (
    id                BIGINT IDENTITY(1,1) PRIMARY KEY,
    code              VARCHAR(20)     NOT NULL,         -- VD: OD20261102-0001
    user_id           BIGINT          NOT NULL,
    status            VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    payment_method    VARCHAR(10)     NOT NULL,
    -- Ảnh chụp địa chỉ lúc đặt (không FK tới addresses vì địa chỉ có thể bị sửa)
    receiver_name     NVARCHAR(100)   NOT NULL,
    receiver_phone    VARCHAR(15)     NOT NULL,
    province          NVARCHAR(100)   NOT NULL,
    shipping_address  NVARCHAR(500)   NOT NULL,
    shipping_zone_id  BIGINT          NULL,
    coupon_id         BIGINT          NULL,
    subtotal          DECIMAL(18,0)   NOT NULL,
    discount          DECIMAL(18,0)   NOT NULL DEFAULT 0,
    shipping_fee      DECIMAL(18,0)   NOT NULL DEFAULT 0,
    total             DECIMAL(18,0)   NOT NULL,
    note              NVARCHAR(500)   NULL,
    cancel_reason     NVARCHAR(500)   NULL,
    return_reason     NVARCHAR(500)   NULL,             -- lý do khách yêu cầu trả hàng
    shipped_at        DATETIME2       NULL,             -- F7: lúc chuyển sang SHIPPING
    tracking_code     VARCHAR(50)     NULL,             -- F7: mã vận đơn
    delivered_at      DATETIME2       NULL,             -- dùng tính hạn trả hàng 7 ngày
    version           INT             NOT NULL DEFAULT 0,
    created_at        DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at        DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_orders_code     UNIQUE (code),
    CONSTRAINT fk_orders_user     FOREIGN KEY (user_id)          REFERENCES users(id),
    CONSTRAINT fk_orders_zone     FOREIGN KEY (shipping_zone_id) REFERENCES shipping_zones(id),
    CONSTRAINT fk_orders_coupon   FOREIGN KEY (coupon_id)        REFERENCES coupons(id),
    CONSTRAINT ck_orders_status   CHECK (status IN ('PENDING','CONFIRMED','SHIPPING','DELIVERED',
                                                    'CANCELLED','RETURN_REQUESTED','RETURNED')),
    CONSTRAINT ck_orders_method   CHECK (payment_method IN ('COD','VNPAY')),
    CONSTRAINT ck_orders_money    CHECK (subtotal >= 0 AND discount >= 0 AND shipping_fee >= 0),
    CONSTRAINT ck_orders_discount CHECK (discount <= subtotal),
    CONSTRAINT ck_orders_total    CHECK (total = subtotal - discount + shipping_fee),
    CONSTRAINT ck_orders_cancel   CHECK (status <> 'CANCELLED' OR cancel_reason IS NOT NULL),
    CONSTRAINT ck_orders_return   CHECK (status NOT IN ('RETURN_REQUESTED','RETURNED')
                                         OR return_reason IS NOT NULL),
    CONSTRAINT ck_orders_ship     CHECK (status NOT IN ('SHIPPING','DELIVERED','RETURN_REQUESTED','RETURNED')
                                         OR shipped_at IS NOT NULL),
    CONSTRAINT ck_orders_deliver  CHECK (status NOT IN ('DELIVERED','RETURN_REQUESTED','RETURNED')
                                         OR delivered_at IS NOT NULL)
);
GO
CREATE INDEX ix_orders_user   ON orders(user_id, created_at DESC);
CREATE INDEX ix_orders_status ON orders(status, created_at DESC);
GO

-- 23. order_items (chụp lại tên, phân loại, giá lúc mua)
CREATE TABLE order_items (
    id            BIGINT IDENTITY(1,1) PRIMARY KEY,
    order_id      BIGINT          NOT NULL,
    variant_id    BIGINT          NOT NULL,
    product_name  NVARCHAR(200)   NOT NULL,
    variant_desc  NVARCHAR(200)   NULL,                 -- VD: Xám / Vải nỉ / 200x90cm
    sku           VARCHAR(50)     NOT NULL,
    unit_price    DECIMAL(18,0)   NOT NULL,
    qty           INT             NOT NULL,
    line_total    AS (unit_price * qty) PERSISTED,
    CONSTRAINT uq_oi_line    UNIQUE (order_id, variant_id),
    CONSTRAINT fk_oi_order   FOREIGN KEY (order_id)   REFERENCES orders(id),
    CONSTRAINT fk_oi_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id),
    CONSTRAINT ck_oi_price   CHECK (unit_price > 0),
    CONSTRAINT ck_oi_qty     CHECK (qty > 0)
);
GO

-- 24. coupon_usages (TV3 sở hữu, đặt ở đây vì cần bảng orders)
CREATE TABLE coupon_usages (
    id         BIGINT IDENTITY(1,1) PRIMARY KEY,
    coupon_id  BIGINT     NOT NULL,
    user_id    BIGINT     NOT NULL,
    order_id   BIGINT     NOT NULL,
    used_at    DATETIME2  NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_cu_order       UNIQUE (order_id),            -- 1 đơn dùng tối đa 1 mã
    CONSTRAINT uq_cu_coupon_user UNIQUE (coupon_id, user_id),  -- mỗi người dùng 1 mã 1 lần
    CONSTRAINT fk_cu_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id),
    CONSTRAINT fk_cu_user   FOREIGN KEY (user_id)   REFERENCES users(id),
    CONSTRAINT fk_cu_order  FOREIGN KEY (order_id)  REFERENCES orders(id)
);
GO

-- 25. payments (1 đơn có thể có nhiều lần thử VNPay, chỉ 1 lần SUCCESS)
CREATE TABLE payments (
    id            BIGINT IDENTITY(1,1) PRIMARY KEY,
    order_id      BIGINT          NOT NULL,
    method        VARCHAR(10)     NOT NULL,
    amount        DECIMAL(18,0)   NOT NULL,
    status        VARCHAR(10)     NOT NULL DEFAULT 'PENDING',
    txn_ref       VARCHAR(100)    NULL,                 -- mã giao dịch gửi VNPay (COD = NULL)
    bank_code     VARCHAR(20)     NULL,
    raw_response  NVARCHAR(MAX)   NULL,
    paid_at       DATETIME2       NULL,
    created_at    DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at    DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_payments_order  FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT ck_payments_method CHECK (method IN ('COD','VNPAY')),
    CONSTRAINT ck_payments_status CHECK (status IN ('PENDING','SUCCESS','FAILED','REFUNDED')),
    CONSTRAINT ck_payments_amount CHECK (amount > 0),
    CONSTRAINT ck_payments_paid   CHECK (status <> 'SUCCESS' OR paid_at IS NOT NULL),
    CONSTRAINT ck_payments_vnpay  CHECK (method <> 'VNPAY' OR txn_ref IS NOT NULL)
);
GO
CREATE UNIQUE INDEX ux_payments_txn     ON payments(txn_ref)  WHERE txn_ref IS NOT NULL;
CREATE UNIQUE INDEX ux_payments_success ON payments(order_id) WHERE status = 'SUCCESS';
GO

-- 26. reviews (TV3 sở hữu, cần order_items) – sản phẩm suy ra từ order_item
CREATE TABLE reviews (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id        BIGINT          NOT NULL,
    order_item_id  BIGINT          NOT NULL,
    rating         TINYINT         NOT NULL,
    content        NVARCHAR(2000)  NULL,
    images         NVARCHAR(MAX)   NULL,                -- mảng JSON các URL ảnh
    status         VARCHAR(10)     NOT NULL DEFAULT 'VISIBLE',
    created_at     DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at     DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_reviews_item   UNIQUE (order_item_id),
    CONSTRAINT fk_reviews_user   FOREIGN KEY (user_id)       REFERENCES users(id),
    CONSTRAINT fk_reviews_item   FOREIGN KEY (order_item_id) REFERENCES order_items(id),
    CONSTRAINT ck_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT ck_reviews_images CHECK (images IS NULL OR ISJSON(images) = 1),
    CONSTRAINT ck_reviews_status CHECK (status IN ('VISIBLE','HIDDEN'))
);
GO

/* =====================================================================
   TV5 – AI & DOANH NGHIỆP
   ===================================================================== */

-- 27. combos
CREATE TABLE combos (
    id                BIGINT IDENTITY(1,1) PRIMARY KEY,
    name              NVARCHAR(200)   NOT NULL,
    slug              VARCHAR(220)    NOT NULL,
    space_id          BIGINT          NOT NULL,
    area_m2           DECIMAL(6,1)    NULL,
    seats             INT             NULL,             -- số người / số chỗ ngồi
    description       NVARCHAR(MAX)   NULL,
    image_url         VARCHAR(500)    NULL,
    discount_percent  DECIMAL(5,2)    NOT NULL DEFAULT 0,
    status            VARCHAR(10)     NOT NULL DEFAULT 'ACTIVE',
    created_at        DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at        DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_combos_slug     UNIQUE (slug),
    CONSTRAINT fk_combos_space    FOREIGN KEY (space_id) REFERENCES spaces(id),
    CONSTRAINT ck_combos_area     CHECK (area_m2 IS NULL OR area_m2 > 0),
    CONSTRAINT ck_combos_seats    CHECK (seats IS NULL OR seats > 0),
    CONSTRAINT ck_combos_discount CHECK (discount_percent BETWEEN 0 AND 50),
    CONSTRAINT ck_combos_status   CHECK (status IN ('ACTIVE','HIDDEN'))
);
GO

-- 28. combo_items
CREATE TABLE combo_items (
    combo_id    BIGINT NOT NULL,
    variant_id  BIGINT NOT NULL,
    qty         INT    NOT NULL,
    CONSTRAINT pk_combo_items PRIMARY KEY (combo_id, variant_id),
    CONSTRAINT fk_ci_combo    FOREIGN KEY (combo_id)   REFERENCES combos(id) ON DELETE CASCADE,
    CONSTRAINT fk_ci_variant  FOREIGN KEY (variant_id) REFERENCES product_variants(id),
    CONSTRAINT ck_ci_qty      CHECK (qty > 0)
);
GO

-- 29. ai_sessions
CREATE TABLE ai_sessions (
    id            BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id       BIGINT          NOT NULL,
    title         NVARCHAR(200)   NOT NULL DEFAULT N'Phiên tư vấn mới',
    space_group   VARCHAR(12)     NOT NULL,
    area_m2       DECIMAL(6,1)    NULL,
    budget        DECIMAL(18,0)   NULL,
    style         NVARCHAR(50)    NULL,
    people_count  INT             NULL,
    created_at    DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at    DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_ais_user   FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT ck_ais_group  CHECK (space_group IN ('HOME','OFFICE','RESTAURANT')),
    CONSTRAINT ck_ais_area   CHECK (area_m2 IS NULL OR area_m2 > 0),
    CONSTRAINT ck_ais_budget CHECK (budget IS NULL OR budget > 0),
    CONSTRAINT ck_ais_people CHECK (people_count IS NULL OR people_count > 0)
);
GO

-- 30. ai_messages
CREATE TABLE ai_messages (
    id                  BIGINT IDENTITY(1,1) PRIMARY KEY,
    session_id          BIGINT          NOT NULL,
    role                VARCHAR(10)     NOT NULL,
    content             NVARCHAR(MAX)   NOT NULL,
    suggested_products  NVARCHAR(MAX)   NULL,           -- JSON [{productId, variantId, qty, reason}]
    created_at          DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_aim_session FOREIGN KEY (session_id) REFERENCES ai_sessions(id) ON DELETE CASCADE,
    CONSTRAINT ck_aim_role    CHECK (role IN ('USER','ASSISTANT')),
    CONSTRAINT ck_aim_json    CHECK (suggested_products IS NULL OR ISJSON(suggested_products) = 1)
);
GO
CREATE INDEX ix_aim_session ON ai_messages(session_id, created_at);
GO

-- 31. quote_requests (báo giá B2B)
CREATE TABLE quote_requests (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    code           VARCHAR(20)     NOT NULL,
    user_id        BIGINT          NULL,                -- khách vãng lai được phép gửi
    company_name   NVARCHAR(200)   NOT NULL,
    contact_name   NVARCHAR(100)   NOT NULL,
    phone          VARCHAR(15)     NOT NULL,
    email          VARCHAR(255)    NOT NULL,
    space_group    VARCHAR(12)     NOT NULL,
    area_m2        DECIMAL(8,1)    NULL,
    budget         DECIMAL(18,0)   NULL,
    requirement    NVARCHAR(MAX)   NOT NULL,
    status         VARCHAR(10)     NOT NULL DEFAULT 'NEW',
    staff_id       BIGINT          NULL,
    quoted_total   DECIMAL(18,0)   NULL,
    valid_until    DATE            NULL,
    order_id       BIGINT          NULL,
    created_at     DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at     DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_qr_code     UNIQUE (code),
    CONSTRAINT fk_qr_user     FOREIGN KEY (user_id)  REFERENCES users(id),
    CONSTRAINT fk_qr_staff    FOREIGN KEY (staff_id) REFERENCES users(id),
    CONSTRAINT fk_qr_order    FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT ck_qr_group    CHECK (space_group IN ('HOME','OFFICE','RESTAURANT')),
    CONSTRAINT ck_qr_status   CHECK (status IN ('NEW','QUOTED','ACCEPTED','CONVERTED','REJECTED','EXPIRED')),
    CONSTRAINT ck_qr_area     CHECK (area_m2 IS NULL OR area_m2 > 0),
    CONSTRAINT ck_qr_budget   CHECK (budget IS NULL OR budget > 0),
    -- Đã báo giá thì phải có người báo giá, tổng tiền và hạn
    CONSTRAINT ck_qr_quoted   CHECK (status IN ('NEW','REJECTED')
                                     OR (staff_id IS NOT NULL AND quoted_total IS NOT NULL AND valid_until IS NOT NULL)),
    -- Chỉ trạng thái CONVERTED mới có order_id
    CONSTRAINT ck_qr_convert  CHECK ((status = 'CONVERTED' AND order_id IS NOT NULL)
                                     OR (status <> 'CONVERTED' AND order_id IS NULL))
);
GO
-- 1 báo giá chỉ chuyển thành 1 đơn
CREATE UNIQUE INDEX ux_qr_order ON quote_requests(order_id) WHERE order_id IS NOT NULL;
GO

-- 32. quote_items
CREATE TABLE quote_items (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    quote_id    BIGINT         NOT NULL,
    variant_id  BIGINT         NOT NULL,
    qty         INT            NOT NULL,
    unit_price  DECIMAL(18,0)  NOT NULL,                -- giá báo cho khách (có thể thấp hơn giá lẻ)
    CONSTRAINT uq_qi_line    UNIQUE (quote_id, variant_id),
    CONSTRAINT fk_qi_quote   FOREIGN KEY (quote_id)   REFERENCES quote_requests(id) ON DELETE CASCADE,
    CONSTRAINT fk_qi_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id),
    CONSTRAINT ck_qi_qty     CHECK (qty > 0),
    CONSTRAINT ck_qi_price   CHECK (unit_price > 0)
);
GO

/* =====================================================================
   CHỨC NĂNG 11 – ĐẶT LỊCH SHOWROOM & KHẢO SÁT TẠI NHÀ
   ===================================================================== */

-- 33. showrooms
CREATE TABLE showrooms (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    name        NVARCHAR(150)   NOT NULL,
    province    NVARCHAR(100)   NOT NULL,
    address     NVARCHAR(255)   NOT NULL,
    phone       VARCHAR(15)     NOT NULL,
    open_time   TIME(0)         NOT NULL DEFAULT '08:30',
    close_time  TIME(0)         NOT NULL DEFAULT '21:00',
    map_url     VARCHAR(500)    NULL,                   -- link Google Maps
    image_url   VARCHAR(500)    NULL,
    status      VARCHAR(10)     NOT NULL DEFAULT 'ACTIVE',
    created_at  DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at  DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_showrooms_name   UNIQUE (name),
    CONSTRAINT ck_showrooms_hours  CHECK (close_time > open_time),
    CONSTRAINT ck_showrooms_status CHECK (status IN ('ACTIVE','HIDDEN'))
);
GO

-- 34. appointments (lịch hẹn: xem tại showroom hoặc khảo sát tại nhà)
-- Giới hạn số khách mỗi khung giờ do EJB kiểm tra.
CREATE TABLE appointments (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    code           VARCHAR(20)     NOT NULL,
    user_id        BIGINT          NULL,                -- khách vãng lai được phép đặt
    type           VARCHAR(10)     NOT NULL,            -- SHOWROOM | HOME_VISIT
    showroom_id    BIGINT          NULL,                -- bắt buộc khi SHOWROOM
    visit_address  NVARCHAR(500)   NULL,                -- bắt buộc khi HOME_VISIT
    contact_name   NVARCHAR(100)   NOT NULL,
    phone          VARCHAR(15)     NOT NULL,
    space_group    VARCHAR(12)     NULL,                -- nhu cầu: HOME | OFFICE | RESTAURANT
    scheduled_at   DATETIME2(0)    NOT NULL,
    note           NVARCHAR(1000)  NULL,
    staff_id       BIGINT          NULL,                -- nhân viên phụ trách
    status         VARCHAR(10)     NOT NULL DEFAULT 'PENDING',
    cancel_reason  NVARCHAR(500)   NULL,
    created_at     DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at     DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_appt_code     UNIQUE (code),
    CONSTRAINT fk_appt_user     FOREIGN KEY (user_id)     REFERENCES users(id),
    CONSTRAINT fk_appt_showroom FOREIGN KEY (showroom_id) REFERENCES showrooms(id),
    CONSTRAINT fk_appt_staff    FOREIGN KEY (staff_id)    REFERENCES users(id),
    CONSTRAINT ck_appt_type     CHECK (type IN ('SHOWROOM','HOME_VISIT')),
    -- SHOWROOM phải chọn showroom; HOME_VISIT phải có địa chỉ
    CONSTRAINT ck_appt_place    CHECK ((type = 'SHOWROOM'   AND showroom_id IS NOT NULL)
                                    OR (type = 'HOME_VISIT' AND visit_address IS NOT NULL)),
    CONSTRAINT ck_appt_group    CHECK (space_group IS NULL OR space_group IN ('HOME','OFFICE','RESTAURANT')),
    CONSTRAINT ck_appt_status   CHECK (status IN ('PENDING','CONFIRMED','COMPLETED','CANCELLED')),
    -- Đã xác nhận / hoàn thành thì phải có nhân viên phụ trách
    CONSTRAINT ck_appt_staff    CHECK (status IN ('PENDING','CANCELLED') OR staff_id IS NOT NULL),
    CONSTRAINT ck_appt_cancel   CHECK (status <> 'CANCELLED' OR cancel_reason IS NOT NULL)
);
GO
-- 1 nhân viên không nhận 2 lịch đã xác nhận cùng giờ
CREATE UNIQUE INDEX ux_appt_staff_time ON appointments(staff_id, scheduled_at)
    WHERE status = 'CONFIRMED';
CREATE INDEX ix_appt_time ON appointments(scheduled_at, status);
GO

/* =====================================================================
   CHỨC NĂNG 12 – BẢO HÀNH & LẮP ĐẶT
   Hạn bảo hành = ngày giao (orders.delivered_at) + products.warranty_months
   ===================================================================== */

-- 35. warranty_claims (yêu cầu sửa chữa / bảo trì / lắp đặt cho 1 món đã mua)
CREATE TABLE warranty_claims (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    code            VARCHAR(20)     NOT NULL,
    order_item_id   BIGINT          NOT NULL,
    user_id         BIGINT          NOT NULL,
    type            VARCHAR(12)     NOT NULL,           -- REPAIR | MAINTENANCE | ASSEMBLY
    description     NVARCHAR(2000)  NOT NULL,
    images          NVARCHAR(MAX)   NULL,               -- JSON ["url1","url2"]
    service_address NVARCHAR(500)   NOT NULL,
    preferred_date  DATE            NULL,               -- ngày khách mong muốn
    technician_id   BIGINT          NULL,               -- kỹ thuật viên (users role STAFF)
    scheduled_at    DATETIME2(0)    NULL,               -- lịch hẹn kỹ thuật viên
    is_paid         BIT             NOT NULL DEFAULT 0, -- 1 = hết hạn bảo hành, sửa có phí
    fee             DECIMAL(18,0)   NOT NULL DEFAULT 0,
    status          VARCHAR(12)     NOT NULL DEFAULT 'NEW',
    result_note     NVARCHAR(1000)  NULL,               -- kết quả xử lý / lý do từ chối
    completed_at    DATETIME2       NULL,
    created_at      DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at      DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_wc_code     UNIQUE (code),
    CONSTRAINT fk_wc_item     FOREIGN KEY (order_item_id) REFERENCES order_items(id),
    CONSTRAINT fk_wc_user     FOREIGN KEY (user_id)       REFERENCES users(id),
    CONSTRAINT fk_wc_tech     FOREIGN KEY (technician_id) REFERENCES users(id),
    CONSTRAINT ck_wc_type     CHECK (type IN ('REPAIR','MAINTENANCE','ASSEMBLY')),
    CONSTRAINT ck_wc_status   CHECK (status IN ('NEW','ASSIGNED','IN_PROGRESS','DONE','REJECTED')),
    CONSTRAINT ck_wc_images   CHECK (images IS NULL OR ISJSON(images) = 1),
    -- Trong bảo hành thì miễn phí; chỉ yêu cầu có phí mới được ghi phí
    CONSTRAINT ck_wc_fee      CHECK (fee >= 0 AND (is_paid = 1 OR fee = 0)),
    -- Đã phân công trở đi phải có kỹ thuật viên và lịch hẹn
    CONSTRAINT ck_wc_assign   CHECK (status IN ('NEW','REJECTED')
                                     OR (technician_id IS NOT NULL AND scheduled_at IS NOT NULL)),
    CONSTRAINT ck_wc_done     CHECK (status <> 'DONE' OR completed_at IS NOT NULL),
    CONSTRAINT ck_wc_reject   CHECK (status <> 'REJECTED' OR result_note IS NOT NULL)
);
GO
CREATE INDEX ix_wc_status ON warranty_claims(status, created_at DESC);
CREATE INDEX ix_wc_tech   ON warranty_claims(technician_id, scheduled_at);
GO

/* =====================================================================
   INDEX HỖ TRỢ TRA CỨU THƯỜNG DÙNG
   ===================================================================== */
CREATE INDEX ix_products_category ON products(category_id, status);
CREATE INDEX ix_variants_product  ON product_variants(product_id, status);
CREATE INDEX ix_ps_space          ON product_spaces(space_id);
CREATE INDEX ix_order_items_order ON order_items(order_id);
CREATE INDEX ix_posts_status      ON posts(status, published_at DESC);
GO

/* =====================================================================
   SỰ KIỆN – VÒNG QUAY MAY MẮN (thêm 07/12/2026)
   Admin tạo sự kiện gồm 2–8 ô quà; mỗi ô gắn 1 mã giảm giá có sẵn
   (coupon_id) hoặc để NULL = ô "Chúc may mắn lần sau".
   Khách đã đăng nhập quay 1 lần / sự kiện (uq_es_event_user).
   ===================================================================== */

-- 36. events
CREATE TABLE events (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    title        NVARCHAR(200)   NOT NULL,
    description  NVARCHAR(1000)  NULL,
    start_at     DATETIME2       NOT NULL,
    end_at       DATETIME2       NOT NULL,
    is_active    BIT             NOT NULL DEFAULT 1,
    created_at   DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at   DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT ck_events_time CHECK (end_at > start_at)
);
GO

-- 37. event_prizes (ô quà trên vòng quay; weight = tỉ lệ trúng tương đối)
CREATE TABLE event_prizes (
    id         BIGINT IDENTITY(1,1) PRIMARY KEY,
    event_id   BIGINT         NOT NULL,
    coupon_id  BIGINT         NULL,                     -- NULL = không trúng
    label      NVARCHAR(100)  NOT NULL,
    weight     INT            NOT NULL DEFAULT 10,
    CONSTRAINT fk_ep_event  FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    CONSTRAINT fk_ep_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id),
    CONSTRAINT ck_ep_weight CHECK (weight BETWEEN 1 AND 1000)
);
GO

-- 38. event_spins (lượt quay; chép nhãn ô quà để admin sửa ô quà không mất lịch sử)
CREATE TABLE event_spins (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    event_id     BIGINT         NOT NULL,
    user_id      BIGINT         NOT NULL,
    coupon_id    BIGINT         NULL,                   -- NULL = không trúng
    prize_label  NVARCHAR(100)  NOT NULL,
    spun_at      DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_es_event_user UNIQUE (event_id, user_id),
    CONSTRAINT fk_es_event  FOREIGN KEY (event_id)  REFERENCES events(id),
    CONSTRAINT fk_es_user   FOREIGN KEY (user_id)   REFERENCES users(id),
    CONSTRAINT fk_es_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id)
);
GO

/* =====================================================================
   CHO THUÊ NỘI THẤT (thêm 08/12/2026)
   - Kho cho thuê tách riêng kho bán (đồ thuê về là đồ đã dùng):
     rental_variants.available_qty giảm khi xác nhận hợp đồng (giữ đồ),
     tăng lại khi hủy hợp đồng đã giữ hoặc khi nhận đồ về.
   - Hợp đồng thuê tính theo tháng: end_date = start_date + months.
   - Khách trả tiền thuê + tiền cọc + phí giao khi nhận đồ (COD);
     khi trả đồ, staff trừ phí hư hỏng vào cọc rồi hoàn phần còn lại.
   Vòng đời: PENDING -> CONFIRMED -> RENTING (đã giao, ghi delivered_at)
             -> RETURNING (khách báo trả / hết hạn) -> RETURNED
             PENDING | CONFIRMED -> CANCELLED (ghi cancel_reason)       */

-- 39. rental_variants (biến thể nào cho thuê, giá thuê, kho thuê)
CREATE TABLE rental_variants (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    variant_id     BIGINT          NOT NULL,
    monthly_price  DECIMAL(18,0)   NOT NULL,            -- giá thuê / tháng / 1 món
    deposit        DECIMAL(18,0)   NOT NULL DEFAULT 0,  -- tiền cọc / 1 món
    min_months     INT             NOT NULL DEFAULT 1,  -- thuê tối thiểu
    total_qty      INT             NOT NULL DEFAULT 0,  -- số món dành cho thuê
    available_qty  INT             NOT NULL DEFAULT 0,  -- đang ở kho, thuê được
    status         VARCHAR(10)     NOT NULL DEFAULT 'ACTIVE',
    version        INT             NOT NULL DEFAULT 0,
    created_at     DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at     DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_rv_variant  UNIQUE (variant_id),
    CONSTRAINT fk_rv_variant  FOREIGN KEY (variant_id) REFERENCES product_variants(id),
    CONSTRAINT ck_rv_price    CHECK (monthly_price > 0 AND deposit >= 0),
    CONSTRAINT ck_rv_months   CHECK (min_months BETWEEN 1 AND 36),
    CONSTRAINT ck_rv_qty      CHECK (total_qty >= 0 AND available_qty BETWEEN 0 AND total_qty),
    CONSTRAINT ck_rv_status   CHECK (status IN ('ACTIVE','HIDDEN'))
);
GO

-- 40. rentals (hợp đồng thuê; chụp địa chỉ như orders)
CREATE TABLE rentals (
    id                BIGINT IDENTITY(1,1) PRIMARY KEY,
    code              VARCHAR(20)     NOT NULL,         -- VD: RT20261208-0001
    user_id           BIGINT          NOT NULL,
    status            VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    receiver_name     NVARCHAR(100)   NOT NULL,
    receiver_phone    VARCHAR(15)     NOT NULL,
    province          NVARCHAR(100)   NOT NULL,
    shipping_address  NVARCHAR(500)   NOT NULL,
    shipping_zone_id  BIGINT          NULL,
    start_date        DATE            NOT NULL,
    months            INT             NOT NULL,
    end_date          DATE            NOT NULL,
    rent_total        DECIMAL(18,0)   NOT NULL,         -- tổng tiền thuê cả kỳ
    deposit_total     DECIMAL(18,0)   NOT NULL DEFAULT 0,
    shipping_fee      DECIMAL(18,0)   NOT NULL DEFAULT 0,
    total             DECIMAL(18,0)   NOT NULL,         -- khách trả khi nhận đồ
    damage_fee        DECIMAL(18,0)   NOT NULL DEFAULT 0,
    deposit_refund    DECIMAL(18,0)   NULL,             -- cọc hoàn lại khi trả đồ
    note              NVARCHAR(500)   NULL,
    cancel_reason     NVARCHAR(500)   NULL,
    paid_at           DATETIME2       NULL,
    delivered_at      DATETIME2       NULL,
    returned_at       DATETIME2       NULL,
    version           INT             NOT NULL DEFAULT 0,
    created_at        DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    updated_at        DATETIME2       NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_rentals_code     UNIQUE (code),
    CONSTRAINT fk_rentals_user     FOREIGN KEY (user_id)          REFERENCES users(id),
    CONSTRAINT fk_rentals_zone     FOREIGN KEY (shipping_zone_id) REFERENCES shipping_zones(id),
    CONSTRAINT ck_rentals_status   CHECK (status IN ('PENDING','CONFIRMED','RENTING',
                                                     'RETURNING','RETURNED','CANCELLED')),
    CONSTRAINT ck_rentals_months   CHECK (months BETWEEN 1 AND 36),
    CONSTRAINT ck_rentals_end      CHECK (end_date = DATEADD(MONTH, months, start_date)),
    CONSTRAINT ck_rentals_money    CHECK (rent_total > 0 AND deposit_total >= 0
                                          AND shipping_fee >= 0 AND damage_fee >= 0),
    CONSTRAINT ck_rentals_total    CHECK (total = rent_total + deposit_total + shipping_fee),
    CONSTRAINT ck_rentals_refund   CHECK (deposit_refund IS NULL
                                          OR deposit_refund BETWEEN 0 AND deposit_total),
    CONSTRAINT ck_rentals_cancel   CHECK (status <> 'CANCELLED' OR cancel_reason IS NOT NULL),
    CONSTRAINT ck_rentals_deliver  CHECK (status NOT IN ('RENTING','RETURNING','RETURNED')
                                          OR (delivered_at IS NOT NULL AND paid_at IS NOT NULL)),
    CONSTRAINT ck_rentals_return   CHECK (status <> 'RETURNED'
                                          OR (returned_at IS NOT NULL AND deposit_refund IS NOT NULL))
);
GO
CREATE INDEX ix_rentals_user ON rentals(user_id, created_at DESC);
CREATE INDEX ix_rentals_status ON rentals(status, end_date);
GO

-- 41. rental_items (chụp tên, sku, giá thuê và cọc lúc thuê)
CREATE TABLE rental_items (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    rental_id      BIGINT          NOT NULL,
    variant_id     BIGINT          NOT NULL,
    product_name   NVARCHAR(200)   NOT NULL,
    variant_desc   NVARCHAR(200)   NULL,
    sku            VARCHAR(50)     NOT NULL,
    monthly_price  DECIMAL(18,0)   NOT NULL,
    deposit        DECIMAL(18,0)   NOT NULL DEFAULT 0,
    qty            INT             NOT NULL,
    line_monthly   AS (monthly_price * qty) PERSISTED,  -- tiền thuê 1 tháng của dòng
    CONSTRAINT uq_ri_line    UNIQUE (rental_id, variant_id),
    CONSTRAINT fk_ri_rental  FOREIGN KEY (rental_id)  REFERENCES rentals(id),
    CONSTRAINT fk_ri_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id),
    CONSTRAINT ck_ri_price   CHECK (monthly_price > 0 AND deposit >= 0),
    CONSTRAINT ck_ri_qty     CHECK (qty BETWEEN 1 AND 99)
);
GO

-- Vùng giao hàng mẫu (F7) (kho đặt tại Cần Thơ)
INSERT INTO shipping_zones (name, fee, free_ship_min)
SELECT v.name, v.fee, v.free_ship_min
FROM (VALUES
  (N'Cần Thơ và lân cận',      150000, 5000000),
  (N'Miền Nam',                300000, 10000000),
  (N'Miền Trung – Tây Nguyên', 500000, 20000000),
  (N'Miền Bắc',                700000, 30000000)
) AS v (name, fee, free_ship_min)
WHERE NOT EXISTS (SELECT 1 FROM shipping_zones z WHERE z.name = v.name);
GO
INSERT INTO shipping_zone_provinces (zone_id, province)
SELECT z.id, v.province
FROM (VALUES
  (N'Cần Thơ và lân cận', N'Thành phố Cần Thơ'),
  (N'Cần Thơ và lân cận', N'Vĩnh Long'),
  (N'Cần Thơ và lân cận', N'An Giang'),
  (N'Cần Thơ và lân cận', N'Đồng Tháp'),
  (N'Cần Thơ và lân cận', N'Cà Mau'),
  (N'Miền Nam', N'Thành phố Hồ Chí Minh'),
  (N'Miền Nam', N'Đồng Nai'),
  (N'Miền Nam', N'Tây Ninh'),
  (N'Miền Nam', N'Lâm Đồng'),
  (N'Miền Trung – Tây Nguyên', N'Thanh Hóa'),
  (N'Miền Trung – Tây Nguyên', N'Nghệ An'),
  (N'Miền Trung – Tây Nguyên', N'Hà Tĩnh'),
  (N'Miền Trung – Tây Nguyên', N'Quảng Trị'),
  (N'Miền Trung – Tây Nguyên', N'Thành phố Huế'),
  (N'Miền Trung – Tây Nguyên', N'Thành phố Đà Nẵng'),
  (N'Miền Trung – Tây Nguyên', N'Quảng Ngãi'),
  (N'Miền Trung – Tây Nguyên', N'Gia Lai'),
  (N'Miền Trung – Tây Nguyên', N'Khánh Hòa'),
  (N'Miền Trung – Tây Nguyên', N'Đắk Lắk'),
  (N'Miền Bắc', N'Thành phố Hà Nội'),
  (N'Miền Bắc', N'Thành phố Hải Phòng'),
  (N'Miền Bắc', N'Cao Bằng'),
  (N'Miền Bắc', N'Tuyên Quang'),
  (N'Miền Bắc', N'Điện Biên'),
  (N'Miền Bắc', N'Lai Châu'),
  (N'Miền Bắc', N'Sơn La'),
  (N'Miền Bắc', N'Lào Cai'),
  (N'Miền Bắc', N'Thái Nguyên'),
  (N'Miền Bắc', N'Lạng Sơn'),
  (N'Miền Bắc', N'Quảng Ninh'),
  (N'Miền Bắc', N'Bắc Ninh'),
  (N'Miền Bắc', N'Phú Thọ'),
  (N'Miền Bắc', N'Hưng Yên'),
  (N'Miền Bắc', N'Ninh Bình')
) AS v (zone, province)
JOIN shipping_zones z ON z.name = v.zone
WHERE NOT EXISTS (SELECT 1 FROM shipping_zone_provinces p
                  WHERE p.province = v.province);
GO

/* =====================================================================
   DỮ LIỆU MẪU – 3 TÀI KHOẢN
   Mật khẩu đã băm BCrypt (cost 10, tiền tố $2a$ tương thích jBCrypt)
     Admin / Admin123   → vai trò ADMIN
     Staff / Staff123   → vai trò STAFF (thêm 02/12/2026, demo phân quyền)
     User  / User123    → vai trò CUSTOMER
   Cách tạo hash cho tài khoản mới (KHÔNG dùng công cụ băm trên mạng):
     gọi com.furniture.util.PasswordUtil.hash("MatKhau") trong Java,
     ví dụ chạy 1 lần bằng jshell:
       jshell --class-path furniture-ejb/target/classes;jbcrypt-0.4.jar
       > com.furniture.util.PasswordUtil.hash("Staff123")
     (trên Linux/macOS thay dấu ; bằng dấu :). Mỗi lần băm ra chuỗi
     khác nhau vì có salt ngẫu nhiên, chuỗi nào cũng đăng nhập được.
   ===================================================================== */
INSERT INTO users (username, email, password_hash, full_name, phone, role, status)
VALUES
 ('Admin', 'admin@furniture.local',
  '$2a$10$eurCKXFOcQCndOM1dhLUH.NhE3He2RpBONH.Fx6iOXLQXGX/QTET2',
  N'Quản trị viên', '0900000001', 'ADMIN', 'ACTIVE'),
 ('User', 'user@furniture.local',
  '$2a$10$8fHFU6mNDN9nJnrxEHR0G.KmIuLVg0D7ycD8qdPLL6txv8XJSms36',
  N'Khách hàng mẫu', '0900000002', 'CUSTOMER', 'ACTIVE'),
 ('Staff', 'staff@furniture.local',
  '$2a$10$7uD0kv0SeoJWK9dY/cLsduESssvGTGcML3LU1lQ7cEr3c8Q6Y0hPy',
  N'Nhân viên mẫu', '0900000003', 'STAFF', 'ACTIVE');
GO

-- Kiểm tra nhanh
SELECT id, username, email, role, status FROM users;
SELECT COUNT(*) AS so_bang FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_TYPE = 'BASE TABLE';  -- kỳ vọng 41
GO
