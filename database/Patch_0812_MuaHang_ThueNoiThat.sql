/* =====================================================================
   Patch 08/12/2026 – F5 Mã giảm giá · F6 Đơn hàng · F7 Vận chuyển
                      + Cho thuê nội thất (3 bảng mới, tổng 41)
   Chạy trên CSDL FurnitureShop ĐÃ CÓ. Chạy lại nhiều lần không sao:
   cột / bảng / dữ liệu đã có thì bỏ qua.
   CSDL tạo mới: chạy FurnitureShop.sql -> SeedData_F2_F4.sql ->
   SanPhamMau_2.sql -> file này (chỉ để thêm giá thuê mẫu ở bước 6).
     1. coupons.user_id        : mã cá nhân (NULL = mã dùng chung).
                                 Dùng cho CouponService.issuePersonal
                                 (phát mã riêng cho người trúng vòng quay).
     2. orders.return_reason   : lý do khách yêu cầu trả hàng.
     3. orders.shipped_at, tracking_code : F7 ghi lúc bắt đầu giao
                                 và mã vận đơn.
     4. 4 vùng giao hàng mẫu, phủ đủ 34 tỉnh (tên tỉnh khớp vn-admin.txt).
        Chưa có dữ liệu này thì ShippingService.quote không tính được phí.
     5. Cho thuê nội thất: rental_variants, rentals, rental_items.
     6. Giá thuê mẫu cho 5 biến thể đang bán (nếu chưa có).
   Thêm cột đều cho phép NULL nên entity cũ vẫn chạy, chưa cần sửa Java.
   ===================================================================== */
USE FurnitureShop;
GO

-- 1. Mã giảm giá cá nhân
IF COL_LENGTH('dbo.coupons', 'user_id') IS NULL
    ALTER TABLE coupons ADD user_id BIGINT NULL;
GO
IF OBJECT_ID(N'dbo.fk_coupons_user', N'F') IS NULL
    ALTER TABLE coupons ADD CONSTRAINT fk_coupons_user
        FOREIGN KEY (user_id) REFERENCES users(id);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ix_coupons_user')
    CREATE INDEX ix_coupons_user ON coupons(user_id) WHERE user_id IS NOT NULL;
GO

-- 2, 3. Đơn hàng: lý do trả hàng, thông tin giao hàng
IF COL_LENGTH('dbo.orders', 'return_reason') IS NULL
    ALTER TABLE orders ADD return_reason NVARCHAR(500) NULL;
IF COL_LENGTH('dbo.orders', 'shipped_at') IS NULL
    ALTER TABLE orders ADD shipped_at DATETIME2 NULL;
IF COL_LENGTH('dbo.orders', 'tracking_code') IS NULL
    ALTER TABLE orders ADD tracking_code VARCHAR(50) NULL;
GO
-- WITH NOCHECK: không kiểm lại đơn cũ (nếu có đơn thử), chỉ áp cho dữ liệu mới
IF OBJECT_ID(N'dbo.ck_orders_return', N'C') IS NULL
    ALTER TABLE orders WITH NOCHECK ADD CONSTRAINT ck_orders_return
        CHECK (status NOT IN ('RETURN_REQUESTED','RETURNED')
               OR return_reason IS NOT NULL);
IF OBJECT_ID(N'dbo.ck_orders_ship', N'C') IS NULL
    ALTER TABLE orders WITH NOCHECK ADD CONSTRAINT ck_orders_ship
        CHECK (status NOT IN ('SHIPPING','DELIVERED','RETURN_REQUESTED','RETURNED')
               OR shipped_at IS NOT NULL);
GO

-- 4. Vùng giao hàng mẫu (kho đặt tại Cần Thơ)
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

/* 5. CHO THUÊ NỘI THẤT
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
IF OBJECT_ID(N'dbo.rental_variants', N'U') IS NULL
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
IF OBJECT_ID(N'dbo.rentals', N'U') IS NULL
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
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ix_rentals_user')
    CREATE INDEX ix_rentals_user ON rentals(user_id, created_at DESC);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ix_rentals_status')
    CREATE INDEX ix_rentals_status ON rentals(status, end_date);
GO

-- 41. rental_items (chụp tên, sku, giá thuê và cọc lúc thuê)
IF OBJECT_ID(N'dbo.rental_items', N'U') IS NULL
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

-- 6. Giá thuê mẫu: 5 biến thể đang bán đầu tiên chưa cho thuê.
--    Thuê / tháng = 5% giá bán, cọc = 30% giá bán (làm tròn nghìn), 3 món mỗi loại.
INSERT INTO rental_variants (variant_id, monthly_price, deposit, min_months,
                             total_qty, available_qty)
SELECT TOP 5 v.id,
       ROUND(v.price * 0.05, -3), ROUND(v.price * 0.30, -3), 3, 3, 3
FROM product_variants v
WHERE v.status = 'ACTIVE' AND v.price >= 100000
  AND NOT EXISTS (SELECT 1 FROM rental_variants r WHERE r.variant_id = v.id)
  AND NOT EXISTS (SELECT 1 FROM rental_variants)
ORDER BY v.id;
GO

-- Kiểm tra nhanh
SELECT z.name, z.fee, z.free_ship_min, COUNT(p.id) AS so_tinh
FROM shipping_zones z LEFT JOIN shipping_zone_provinces p ON p.zone_id = z.id
GROUP BY z.name, z.fee, z.free_ship_min;                        -- tổng 34 tỉnh
SELECT COUNT(*) AS so_bang FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_TYPE = 'BASE TABLE';                                -- kỳ vọng 41
GO
