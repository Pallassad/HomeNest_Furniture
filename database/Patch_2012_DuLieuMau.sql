-- =============================================================
-- HomeNest - Patch 20/12: du lieu mau cho cac man hinh con trong
-- (Tu van AI, Bao gia doanh nghiep, Lich hen, Thu cu doi moi).
-- Chay SAU FurnitureShop.sql va SeedData.sql.
-- Chay lai nhieu lan van an toan: ma nao da co thi bo qua.
-- Khong co du lieu ca nhan that; anh thu cu de trong ([]).
-- =============================================================
USE FurnitureShop;
GO

SET XACT_ABORT ON;
BEGIN TRANSACTION;

DECLARE @uid   BIGINT = (SELECT id FROM dbo.users WHERE username = N'User');
DECLARE @staff BIGINT = (SELECT id FROM dbo.users WHERE username = N'Staff');
DECLARE @sr    BIGINT = (SELECT TOP 1 id FROM dbo.showrooms ORDER BY id);

-- ---------- Tu van AI: 2 phien cua User ----------
IF NOT EXISTS (SELECT 1 FROM dbo.ai_sessions WHERE user_id = @uid AND title = N'Phòng khách 20 m² cho gia đình 4 người')
BEGIN
    INSERT dbo.ai_sessions (user_id, title, space_group, area_m2, budget, style, people_count, created_at, updated_at)
    VALUES (@uid, N'Phòng khách 20 m² cho gia đình 4 người', 'HOME', 20.0, 30000000, N'Bắc Âu', 4, '2026-12-14T19:30:00', '2026-12-14T19:36:00');
    DECLARE @s1 BIGINT = SCOPE_IDENTITY();
    INSERT dbo.ai_messages (session_id, role, content, suggested_products, created_at) VALUES
     (@s1, 'USER', N'Mình cần sofa và bàn trà cho phòng khách 20 m², tông sáng, ngân sách khoảng 30 triệu.', NULL, '2026-12-14T19:30:00'),
     (@s1, 'ASSISTANT', N'Với phòng 20 m² bạn nên chọn sofa 3 chỗ dài khoảng 2 m đặt sát tường, bàn trà gỗ sáng màu và một kệ sách nhỏ. Tổng dự kiến nằm trong ngân sách 30 triệu.', NULL, '2026-12-14T19:31:00'),
     (@s1, 'USER', N'Có mẫu sofa nào màu be không?', NULL, '2026-12-14T19:35:00'),
     (@s1, 'ASSISTANT', N'Sofa Bắc Âu 3 chỗ Oslo có bản màu be, vải bố, hợp với phong cách Bắc Âu bạn chọn.', NULL, '2026-12-14T19:36:00');
END;

IF NOT EXISTS (SELECT 1 FROM dbo.ai_sessions WHERE user_id = @uid AND title = N'Văn phòng 6 người')
BEGIN
    INSERT dbo.ai_sessions (user_id, title, space_group, area_m2, budget, style, people_count, created_at, updated_at)
    VALUES (@uid, N'Văn phòng 6 người', 'OFFICE', 35.0, 60000000, N'Hiện đại', 6, '2026-12-16T09:00:00', '2026-12-16T09:02:00');
    DECLARE @s2 BIGINT = SCOPE_IDENTITY();
    INSERT dbo.ai_messages (session_id, role, content, suggested_products, created_at) VALUES
     (@s2, 'USER', N'Văn phòng 35 m² cho 6 nhân viên, cần bàn làm việc và ghế công thái học.', NULL, '2026-12-16T09:00:00'),
     (@s2, 'ASSISTANT', N'Bạn có thể dùng 6 ghế công thái học Ergo Pro, 6 bàn làm việc nâng hạ và một bàn họp 8 chỗ ở góc phòng.', NULL, '2026-12-16T09:02:00');
END;

-- ---------- Bao gia doanh nghiep: 3 yeu cau ----------
IF NOT EXISTS (SELECT 1 FROM dbo.quote_requests WHERE code = 'QR20261215-0001')
    INSERT dbo.quote_requests (code, user_id, company_name, contact_name, phone, email, space_group, area_m2, budget, requirement, status, created_at, updated_at)
    VALUES ('QR20261215-0001', NULL, N'Công ty TNHH Mẫu Sáng Tạo', N'Trần Thị Mẫu', '0900000021', 'lienhe@example.com', 'OFFICE', 80.0, 150000000,
            N'Cần nội thất cho văn phòng 15 người: bàn làm việc, ghế, 1 phòng họp 8 chỗ.', 'NEW', '2026-12-15T10:00:00', '2026-12-15T10:00:00');

IF NOT EXISTS (SELECT 1 FROM dbo.quote_requests WHERE code = 'QR20261216-0001')
BEGIN
    INSERT dbo.quote_requests (code, user_id, company_name, contact_name, phone, email, space_group, area_m2, budget, requirement, status, staff_id, quoted_total, valid_until, created_at, updated_at)
    VALUES ('QR20261216-0001', @uid, N'Quán cà phê Mẫu', N'Nguyễn Văn An', '0900000002', 'user@furniture.local', 'RESTAURANT', 60.0, 80000000,
            N'Quán cà phê 60 m², cần ghế ăn và kệ trang trí.', 'QUOTED', @staff, 0, '2026-12-31', '2026-12-16T14:00:00', '2026-12-17T09:00:00');
    DECLARE @q2 BIGINT = SCOPE_IDENTITY();
    INSERT dbo.quote_items (quote_id, variant_id, qty, unit_price)
    SELECT @q2, v.id, x.qty, x.price FROM (VALUES ('GA-HAGIANG-XANH', 12, 1700000), ('KS-3T-160', 2, 3000000)) x(sku, qty, price)
    JOIN dbo.product_variants v ON v.sku = x.sku;
    UPDATE dbo.quote_requests SET quoted_total = (SELECT SUM(qty * unit_price) FROM dbo.quote_items WHERE quote_id = @q2) WHERE id = @q2;
END;

IF NOT EXISTS (SELECT 1 FROM dbo.quote_requests WHERE code = 'QR20261217-0001')
    INSERT dbo.quote_requests (code, user_id, company_name, contact_name, phone, email, space_group, area_m2, budget, requirement, status, reject_reason, created_at, updated_at)
    VALUES ('QR20261217-0001', NULL, N'Nhà hàng Mẫu', N'Lê Văn Mẫu', '0900000022', NULL, 'RESTAURANT', 200.0, 20000000,
            N'Nhà hàng 200 m², cần trọn bộ bàn ghế.', 'REJECTED', N'Ngân sách quá thấp so với diện tích, mời anh liên hệ lại để tư vấn gói phù hợp.', '2026-12-17T08:00:00', '2026-12-17T16:00:00');

-- ---------- Lich hen: 3 lich ----------
IF NOT EXISTS (SELECT 1 FROM dbo.appointments WHERE code = 'AP20261218-0001')
    INSERT dbo.appointments (code, user_id, type, showroom_id, visit_address, contact_name, phone, space_group, scheduled_at, note, staff_id, status, created_at, updated_at)
    VALUES ('AP20261218-0001', @uid, 'SHOWROOM', @sr, NULL, N'Nguyễn Văn An', '0900000002', 'HOME', '2026-12-27T09:00:00', N'Muốn xem sofa và bàn trà.', NULL, 'PENDING', '2026-12-18T20:00:00', '2026-12-18T20:00:00');
IF NOT EXISTS (SELECT 1 FROM dbo.appointments WHERE code = 'AP20261218-0002')
    INSERT dbo.appointments (code, user_id, type, showroom_id, visit_address, contact_name, phone, space_group, scheduled_at, note, staff_id, status, created_at, updated_at)
    VALUES ('AP20261218-0002', @uid, 'HOME_VISIT', NULL, N'Số 1 đường mẫu, Phường Ninh Kiều, Thành phố Cần Thơ', N'Nguyễn Văn An', '0900000002', 'HOME', '2026-12-28T14:00:00', N'Đo phòng ngủ để chọn tủ quần áo.', @staff, 'CONFIRMED', '2026-12-18T21:00:00', '2026-12-19T08:00:00');
IF NOT EXISTS (SELECT 1 FROM dbo.appointments WHERE code = 'AP20261210-0001')
    INSERT dbo.appointments (code, user_id, type, showroom_id, visit_address, contact_name, phone, space_group, scheduled_at, note, staff_id, status, created_at, updated_at)
    VALUES ('AP20261210-0001', NULL, 'SHOWROOM', @sr, NULL, N'Phạm Thị Mẫu', '0900000023', 'OFFICE', '2026-12-12T10:00:00', NULL, @staff, 'COMPLETED', '2026-12-10T09:00:00', '2026-12-12T11:00:00');

-- ---------- Thu cu doi moi: 3 yeu cau + 1 mon trong kho do cu ----------
DECLARE @sofa BIGINT = (SELECT id FROM dbo.trade_in_types WHERE code = 'SOFA');
DECLARE @desk BIGINT = (SELECT id FROM dbo.trade_in_types WHERE code = 'DESK');
DECLARE @chair BIGINT = (SELECT id FROM dbo.trade_in_types WHERE code = 'CHAIR');

IF NOT EXISTS (SELECT 1 FROM dbo.trade_in_requests WHERE code = 'TC20261219-0001')
    INSERT dbo.trade_in_requests (code, user_id, description, images, phone, method, showroom_id, type_id, grade, classified_by, est_price, status, created_at, updated_at)
    VALUES ('TC20261219-0001', @uid, N'Sofa 3 chỗ dùng 3 năm, vải còn tốt, một tay vịn hơi xước.', N'[]', '0900000002', 'SHOWROOM', @sr, @sofa, 'B', 'CUSTOMER', 2000000, 'NEW', '2026-12-19T10:00:00', '2026-12-19T10:00:00');
IF NOT EXISTS (SELECT 1 FROM dbo.trade_in_requests WHERE code = 'TC20261217-0001')
    INSERT dbo.trade_in_requests (code, user_id, description, images, phone, method, pickup_address, type_id, grade, classified_by, est_price, scheduled_at, staff_id, status, created_at, updated_at)
    VALUES ('TC20261217-0001', @uid, N'Bàn làm việc gỗ 1m2, dùng 2 năm.', N'[]', '0900000002', 'PICKUP', N'Số 1 đường mẫu, Phường Ninh Kiều, Thành phố Cần Thơ', @desk, 'B', 'CUSTOMER', 800000, '2026-12-23T15:00:00', @staff, 'SCHEDULED', '2026-12-17T09:00:00', '2026-12-18T08:00:00');
IF NOT EXISTS (SELECT 1 FROM dbo.trade_in_requests WHERE code = 'TC20261214-0001')
BEGIN
    INSERT dbo.trade_in_requests (code, user_id, description, images, phone, method, showroom_id, type_id, grade, classified_by, est_price, staff_id, final_type_id, final_grade, final_price, inspect_note, status, created_at, updated_at)
    VALUES ('TC20261214-0001', @uid, N'4 ghế ăn gỗ, chân còn chắc.', N'[]', '0900000002', 'SHOWROOM', @sr, @chair, 'B', 'CUSTOMER', 300000, @staff, @chair, 'C', 150000, N'Mặt ghế bong sơn, xếp loại C.', 'OFFERED', '2026-12-14T09:00:00', '2026-12-16T10:00:00');
    INSERT dbo.used_items (request_id, status, note, received_at, created_at, updated_at)
    VALUES (SCOPE_IDENTITY(), 'CHECKING', N'Đã nhận tại showroom, chờ khách đồng ý giá.', '2026-12-16T09:30:00', '2026-12-16T09:30:00', '2026-12-16T09:30:00');
END;

COMMIT TRANSACTION;
GO
