/* =====================================================================
   Patch_0212.sql – Cập nhật CSDL tạo từ FurnitureShop.sql bản cũ
   (trước 02/12/2026) lên bản hiện tại, KHÔNG mất dữ liệu.

   Thêm nếu còn thiếu:
     - cột products.warranty_months (mặc định 12 tháng) + ràng buộc 0–120
     - bảng showrooms, appointments (F11), warranty_claims (F12)
   Chạy được nhiều lần: phần nào đã có thì bỏ qua.
   Lỗi "Invalid column name 'warranty_months'" khi chạy
   SeedData_F2_F4.sql nghĩa là cần chạy file này trước.
   ===================================================================== */
USE FurnitureShop;
GO

IF COL_LENGTH('dbo.products', 'warranty_months') IS NULL
BEGIN
    ALTER TABLE products ADD warranty_months INT NOT NULL
        CONSTRAINT df_products_warranty DEFAULT 12;
    PRINT N'Đã thêm cột products.warranty_months.';
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints
               WHERE name = 'ck_products_warranty')
    ALTER TABLE products ADD CONSTRAINT ck_products_warranty
        CHECK (warranty_months BETWEEN 0 AND 120);
GO

IF OBJECT_ID('dbo.showrooms', 'U') IS NULL
BEGIN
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
    PRINT N'Đã tạo bảng showrooms.';
END
GO

IF OBJECT_ID('dbo.appointments', 'U') IS NULL
BEGIN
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
    CREATE UNIQUE INDEX ux_appt_staff_time ON appointments(staff_id, scheduled_at)
        WHERE status = 'CONFIRMED';
    CREATE INDEX ix_appt_time ON appointments(scheduled_at, status);
    PRINT N'Đã tạo bảng appointments.';
END
GO

IF OBJECT_ID('dbo.warranty_claims', 'U') IS NULL
BEGIN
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
    CREATE INDEX ix_wc_status ON warranty_claims(status, created_at DESC);
    CREATE INDEX ix_wc_tech   ON warranty_claims(technician_id, scheduled_at);
    PRINT N'Đã tạo bảng warranty_claims.';
END
GO

PRINT N'Patch_0212 xong.';
GO
