/* =====================================================================
   Patch_0412_KichThuoc.sql – Tách cột product_variants.dimensions
   (chữ, VD "200 x 90 x 85 cm") thành 3 cột số nguyên (cm):
     length_cm  = chiều dài (số thứ 1)
     width_cm   = chiều ngang (số thứ 2)
     height_cm  = chiều cao (số thứ 3)
   dùng cho chức năng không gian 3D. KHÔNG mất dữ liệu:
     - "Ø80 x 45 cm"  -> dài 80, ngang 80, cao 45 (đồ tròn)
     - "160 x 200 cm" -> dài 160, ngang 200, cao để trống
     - "Cao 190 cm"   -> chỉ có chiều cao
   Dòng không đọc được sẽ được liệt kê trước khi xóa cột cũ để nhập
   lại trong trang Sửa sản phẩm.
   Chạy sau FurnitureShop.sql bản cũ (và Patch_0212.sql nếu cần).
   Chạy được nhiều lần: phần nào đã có thì bỏ qua.
   ===================================================================== */
USE FurnitureShop;
GO

IF COL_LENGTH('dbo.product_variants', 'length_cm') IS NULL
BEGIN
    ALTER TABLE product_variants ADD
        length_cm INT NULL,
        width_cm  INT NULL,
        height_cm INT NULL;
    PRINT N'Đã thêm cột length_cm, width_cm, height_cm.';
END
GO

/* Chuyển dữ liệu cũ. Dùng EXEC vì cột dimensions có thể đã bị xóa
   (chạy lần 2), nếu viết thẳng thì cả lô báo lỗi tên cột. */
IF COL_LENGTH('dbo.product_variants', 'dimensions') IS NOT NULL
BEGIN
    EXEC(N'
    WITH s AS (
        SELECT id,
               CASE WHEN dimensions LIKE N''%Ø%'' THEN 1 ELSE 0 END AS tron,
               CASE WHEN LTRIM(dimensions) LIKE N''Cao%'' THEN 1 ELSE 0 END AS chi_cao,
               REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(
                   LOWER(dimensions), N''cao'', N''''), N''cm'', N''''),
                   N''ø'', N''''), N''Ø'', N''''), N''×'', N''x''), N'' '', N'''') AS d
        FROM product_variants
        WHERE dimensions IS NOT NULL AND length_cm IS NULL
          AND width_cm IS NULL AND height_cm IS NULL
    ), p AS (
        SELECT id, tron, chi_cao, d, CHARINDEX(N''x'', d) AS x1 FROM s
    ), q AS (
        SELECT id, tron, chi_cao, d, x1,
               CASE WHEN x1 > 0 THEN CHARINDEX(N''x'', d, x1 + 1) ELSE 0 END AS x2
        FROM p
    ), n AS (
        SELECT id, tron, chi_cao,
               TRY_CAST(CASE WHEN x1 > 0 THEN LEFT(d, x1 - 1) ELSE d END AS DECIMAL(9,1)) AS a,
               TRY_CAST(CASE WHEN x1 = 0 THEN NULL
                             WHEN x2 > 0 THEN SUBSTRING(d, x1 + 1, x2 - x1 - 1)
                             ELSE SUBSTRING(d, x1 + 1, 100) END AS DECIMAL(9,1)) AS b,
               TRY_CAST(CASE WHEN x2 > 0 THEN SUBSTRING(d, x2 + 1, 100) END AS DECIMAL(9,1)) AS c
        FROM q
    )
    UPDATE v SET
        length_cm = CASE WHEN n.chi_cao = 1 THEN NULL ELSE CAST(ROUND(n.a, 0) AS INT) END,
        width_cm  = CASE WHEN n.chi_cao = 1 THEN NULL
                         WHEN n.tron = 1 THEN CAST(ROUND(n.a, 0) AS INT)
                         ELSE CAST(ROUND(n.b, 0) AS INT) END,
        height_cm = CASE WHEN n.chi_cao = 1 THEN CAST(ROUND(n.a, 0) AS INT)
                         WHEN n.tron = 1 THEN CAST(ROUND(n.b, 0) AS INT)
                         ELSE CAST(ROUND(n.c, 0) AS INT) END
    FROM product_variants v JOIN n ON n.id = v.id;

    /* Số ngoài khoảng 1–10000 thì bỏ, tránh vi phạm ràng buộc bên dưới */
    UPDATE product_variants SET length_cm = NULL WHERE length_cm NOT BETWEEN 1 AND 10000;
    UPDATE product_variants SET width_cm  = NULL WHERE width_cm  NOT BETWEEN 1 AND 10000;
    UPDATE product_variants SET height_cm = NULL WHERE height_cm NOT BETWEEN 1 AND 10000;

    SELECT id, sku, dimensions AS kich_thuoc_cu, length_cm, width_cm, height_cm,
           N''Cần nhập lại kích thước'' AS ghi_chu
    FROM product_variants
    WHERE dimensions IS NOT NULL
      AND length_cm IS NULL AND width_cm IS NULL AND height_cm IS NULL;

    ALTER TABLE product_variants DROP COLUMN dimensions;
    ');
    PRINT N'Đã chuyển dữ liệu và xóa cột dimensions.';
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints
               WHERE name = 'ck_variants_size')
    ALTER TABLE product_variants ADD CONSTRAINT ck_variants_size
        CHECK (length_cm BETWEEN 1 AND 10000
           AND width_cm  BETWEEN 1 AND 10000
           AND height_cm BETWEEN 1 AND 10000);
GO

SELECT sku, length_cm AS dai, width_cm AS ngang, height_cm AS cao
FROM product_variants
ORDER BY sku;
GO
