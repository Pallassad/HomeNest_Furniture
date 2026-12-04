/* =====================================================================
   SanPhamMau_2.sql – Thêm nhanh 2 sản phẩm mẫu để thử F2 (04/12/2026)

   - Sofa băng Kyoto 2 chỗ (2 biến thể: Xám, Kem)
   - Đèn bàn gốm Hội An   (1 biến thể)
   Tạo kèm: 2 danh mục, 1 thương hiệu, 1 không gian, 1 nhà cung cấp và
   1 phiếu nhập ĐÃ DUYỆT (tồn kho = số lượng nhập, đúng nghiệp vụ F4).

   Tên / slug / SKU không trùng SeedData_F2_F4.sql, nên sau này vẫn chạy
   seed đầy đủ được. Chạy lại file này lần 2 sẽ tự bỏ qua.
   ===================================================================== */
USE FurnitureShop;
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF EXISTS (SELECT 1 FROM products WHERE slug = 'sofa-bang-kyoto-2-cho')
BEGIN
    PRINT N'Đã có 2 sản phẩm mẫu, bỏ qua.';
    RETURN;
END

DECLARE @admin BIGINT = (SELECT id FROM users WHERE username = 'Admin');
DECLARE @receipt BIGINT;

BEGIN TRANSACTION;

/* Danh mục cấp 1 + cấp 2 */
INSERT INTO categories (name, slug, parent_id, sort_order, status)
VALUES (N'Thư giãn', 'thu-gian', NULL, 7, 'ACTIVE');

INSERT INTO categories (name, slug, parent_id, sort_order, status)
SELECT v.name, v.slug, p.id, v.sort_order, 'ACTIVE'
FROM (VALUES
    (N'Sofa băng', 'sofa-bang', 1),
    (N'Đèn bàn',   'den-ban',   2)
) v(name, slug, sort_order)
CROSS JOIN categories p
WHERE p.slug = 'thu-gian';

INSERT INTO brands (name, description)
VALUES (N'Gốm Mộc Hội An', N'Đồ gốm và gỗ thủ công từ Hội An.');

INSERT INTO spaces (name, slug, space_group)
VALUES (N'Góc đọc sách', 'goc-doc-sach', 'HOME');

INSERT INTO suppliers (name, contact_name, phone, email, address, status)
VALUES (N'Xưởng Mộc Cần Thơ', N'Lê Văn Phúc', '0939123456',
        'xuongmoc.ct@gmail.com', N'Quận Bình Thủy, TP. Cần Thơ', 'ACTIVE');

/* Sản phẩm */
INSERT INTO products (category_id, brand_id, name, slug, description,
                      style, warranty_months, status)
SELECT c.id, b.id, v.name, v.slug, v.descr, v.style, v.warranty, 'ACTIVE'
FROM (VALUES
    ('sofa-bang', N'Sofa băng Kyoto 2 chỗ', 'sofa-bang-kyoto-2-cho',
        N'Khung gỗ cao su, nệm mút D35 bọc vải linen. Vừa phòng nhỏ 10–15 m².',
        N'Nhật Bản', 24),
    ('den-ban',   N'Đèn bàn gốm Hội An',    'den-ban-gom-hoi-an',
        N'Chân gốm men rạn làm thủ công, chụp vải bố, bóng E27.',
        N'Indochine', 12)
) v(cat_slug, name, slug, descr, style, warranty)
JOIN categories c ON c.slug = v.cat_slug
CROSS JOIN brands b
WHERE b.name = N'Gốm Mộc Hội An';

/* Biến thể: tồn kho để 0, cộng qua phiếu nhập bên dưới */
INSERT INTO product_variants (product_id, sku, color, material, length_cm, width_cm, height_cm,
                              price, stock, status)
SELECT p.id, v.sku, v.color, v.material, v.len, v.wid, v.hei, v.price, 0, 'ACTIVE'
FROM (VALUES
    ('sofa-bang-kyoto-2-cho', 'SOFA-KYOTO-XAM', N'Xám',
        N'Gỗ cao su, vải linen', 160, 80, 78, 7490000),
    ('sofa-bang-kyoto-2-cho', 'SOFA-KYOTO-KEM', N'Kem',
        N'Gỗ cao su, vải linen', 160, 80, 78, 7490000),
    ('den-ban-gom-hoi-an',    'DEN-GOM-HA',     N'Xanh ngọc',
        N'Gốm men rạn, vải bố',  30, 30, 48,    890000)
) v(product_slug, sku, color, material, len, wid, hei, price)
JOIN products p ON p.slug = v.product_slug;

INSERT INTO product_spaces (product_id, space_id)
SELECT p.id, s.id
FROM products p
CROSS JOIN spaces s
WHERE p.slug IN ('sofa-bang-kyoto-2-cho', 'den-ban-gom-hoi-an')
  AND s.slug = 'goc-doc-sach';

/* Phiếu nhập đã duyệt -> cộng tồn kho */
INSERT INTO stock_receipts (code, supplier_id, created_by, status, note,
                            confirmed_at, created_at, updated_at)
SELECT 'PN20261130-0001', s.id, @admin, 'CONFIRMED',
       N'Nhập 2 sản phẩm mẫu.',
       CAST('2026-11-30T10:00:00' AS DATETIME2),
       CAST('2026-11-30T09:00:00' AS DATETIME2),
       CAST('2026-11-30T10:00:00' AS DATETIME2)
FROM suppliers s
WHERE s.name = N'Xưởng Mộc Cần Thơ';
SET @receipt = SCOPE_IDENTITY();

INSERT INTO stock_receipt_items (receipt_id, variant_id, qty, unit_cost)
SELECT @receipt, pv.id, v.qty, v.cost
FROM (VALUES
    ('SOFA-KYOTO-XAM', 4, 5200000),
    ('SOFA-KYOTO-KEM', 2, 5200000),
    ('DEN-GOM-HA',    10,  520000)
) v(sku, qty, cost)
JOIN product_variants pv ON pv.sku = v.sku;

UPDATE pv
SET pv.stock = pv.stock + i.qty
FROM product_variants pv
JOIN stock_receipt_items i ON i.variant_id = pv.id
WHERE i.receipt_id = @receipt;

COMMIT TRANSACTION;

SELECT p.name, pv.sku, pv.color, pv.price, pv.stock
FROM products p
JOIN product_variants pv ON pv.product_id = p.id
WHERE p.slug IN ('sofa-bang-kyoto-2-cho', 'den-ban-gom-hoi-an');
GO
