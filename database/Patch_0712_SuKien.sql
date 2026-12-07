/* =====================================================================
   Patch 07/12/2026 – Sự kiện vòng quay may mắn
   Chạy trên CSDL FurnitureShop ĐÃ CÓ (tạo trước 07/12). Chạy lại nhiều
   lần không sao: bảng / mã / sự kiện đã có thì bỏ qua.
     1. Tạo 3 bảng events, event_prizes, event_spins
     2. Thêm 5 mã giảm giá mẫu LUCKY... (hạn 90 ngày từ lúc chạy)
     3. Thêm 1 sự kiện mẫu đang chạy (tới 31/01/2027) gồm 6 ô quà
   Thử: đăng nhập User / User123 -> vào /events -> Quay ngay.
   Muốn quay lại từ đầu: DELETE FROM event_spins;
   ===================================================================== */
USE FurnitureShop;
GO

-- 36. events
IF OBJECT_ID(N'dbo.events', N'U') IS NULL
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
IF OBJECT_ID(N'dbo.event_prizes', N'U') IS NULL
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
IF OBJECT_ID(N'dbo.event_spins', N'U') IS NULL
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

-- Mã giảm giá mẫu (type PERCENT: value là %, có trần max_discount)
DECLARE @now DATETIME2 = SYSDATETIME();
DECLARE @end DATETIME2 = DATEADD(DAY, 90, @now);
INSERT INTO coupons (code, description, type, value, max_discount, min_order,
                     start_at, end_at, usage_limit)
SELECT v.code, v.description, v.type, v.value, v.max_discount, v.min_order,
       @now, @end, v.usage_limit
FROM (VALUES
  ('LUCKY5',    N'Giảm 5% tối đa 300.000đ cho đơn từ 1.000.000đ',   'PERCENT', 5,       300000,  1000000,  500),
  ('LUCKY10',   N'Giảm 10% tối đa 1.000.000đ cho đơn từ 3.000.000đ', 'PERCENT', 10,      1000000, 3000000,  200),
  ('LUCKY200K', N'Giảm 200.000đ cho đơn từ 2.000.000đ',             'AMOUNT',  200000,  NULL,    2000000,  300),
  ('LUCKY500K', N'Giảm 500.000đ cho đơn từ 8.000.000đ',             'AMOUNT',  500000,  NULL,    8000000,  100),
  ('LUCKY1TR',  N'Giảm 1.000.000đ cho đơn từ 20.000.000đ',          'AMOUNT',  1000000, NULL,    20000000, 20)
) AS v (code, description, type, value, max_discount, min_order, usage_limit)
WHERE NOT EXISTS (SELECT 1 FROM coupons c WHERE c.code = v.code);
GO

-- Sự kiện mẫu: tổng weight = 100 nên weight chính là % trúng
IF NOT EXISTS (SELECT 1 FROM events WHERE title = N'Vòng quay may mắn mùa lễ 2026')
BEGIN
    DECLARE @ev BIGINT;
    INSERT INTO events (title, description, start_at, end_at)
    VALUES (N'Vòng quay may mắn mùa lễ 2026',
            N'Quay 1 lần, nhận ngay mã giảm giá cho đơn nội thất mùa Giáng sinh và Tết.',
            DATEADD(MINUTE, -1, SYSDATETIME()), '2027-01-31T23:59:00');
    SET @ev = SCOPE_IDENTITY();

    INSERT INTO event_prizes (event_id, coupon_id, label, weight)
    SELECT @ev, c.id, v.label, v.weight
    FROM (VALUES
      (1, 'LUCKY5',    N'Giảm 5%',              30),
      (2, 'LUCKY200K', N'Giảm 200K',            20),
      (3, NULL,        N'Chúc may mắn',         25),
      (4, 'LUCKY10',   N'Giảm 10%',             15),
      (5, 'LUCKY500K', N'Giảm 500K',             8),
      (6, 'LUCKY1TR',  N'Giảm 1 triệu',          2)
    ) AS v (pos, code, label, weight)
    LEFT JOIN coupons c ON c.code = v.code
    ORDER BY v.pos;
END
GO

-- Kiểm tra nhanh
SELECT e.id, e.title, e.start_at, e.end_at, p.label, p.weight, c.code
FROM events e
JOIN event_prizes p ON p.event_id = e.id
LEFT JOIN coupons c ON c.id = p.coupon_id
ORDER BY e.id, p.id;
GO
