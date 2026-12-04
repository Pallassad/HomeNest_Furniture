/* =====================================================================
   SeedData_F2_F4.sql – Dữ liệu mẫu cho F2 Sản phẩm, F3 Nhà cung cấp,
   F4 Nhập kho (Nguyễn Văn Đăng, 03/12/2026)

   Chạy SAU FurnitureShop.sql (cần sẵn tài khoản Admin; có Staff thì
   phiếu nháp ghi người lập là Staff).
   Script chạy 1 lần: nếu đã có danh mục 'phong-khach' thì bỏ qua.
   Tồn kho = tổng số lượng của các phiếu nhập ĐÃ DUYỆT (khớp nghiệp vụ:
   tồn kho chỉ tăng khi duyệt phiếu). Vài biến thể cố ý để tồn 0
   (SOFA-OSLO-XANH, đèn chờ phiếu nháp) để thử nhãn "Tạm hết hàng".
   Chưa có ảnh: trang khách dùng hình minh họa. Thêm ảnh ở trang sửa
   sản phẩm (link https://... hoặc /assets/...).
   ===================================================================== */
USE FurnitureShop;
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

IF EXISTS (SELECT 1 FROM categories WHERE slug = 'phong-khach')
BEGIN
    PRINT N'Đã có dữ liệu mẫu F2-F4, bỏ qua.';
END
ELSE
BEGIN
    BEGIN TRANSACTION;

    /* ---------- Danh mục cấp 1 ---------- */
    INSERT INTO categories (name, slug, parent_id, sort_order, status) VALUES
    (N'Phòng khách',        'phong-khach',    NULL, 1, 'ACTIVE'),
    (N'Phòng ăn',           'phong-an',       NULL, 2, 'ACTIVE'),
    (N'Phòng ngủ',          'phong-ngu',      NULL, 3, 'ACTIVE'),
    (N'Văn phòng',          'van-phong',      NULL, 4, 'ACTIVE'),
    (N'Đèn và trang trí',   'den-trang-tri',  NULL, 5, 'ACTIVE'),
    (N'Hàng thanh lý',      'hang-thanh-ly',  NULL, 9, 'HIDDEN');

    /* ---------- Danh mục cấp 2 ---------- */
    INSERT INTO categories (name, slug, parent_id, sort_order, status)
    SELECT v.name, v.slug, p.id, v.sort_order, 'ACTIVE'
    FROM (VALUES
        (N'Sofa',             'sofa',            'phong-khach',   1),
        (N'Bàn trà',          'ban-tra',         'phong-khach',   2),
        (N'Kệ tivi',          'ke-tivi',         'phong-khach',   3),
        (N'Bàn ăn',           'ban-an',          'phong-an',      1),
        (N'Ghế ăn',           'ghe-an',          'phong-an',      2),
        (N'Giường',           'giuong',          'phong-ngu',     1),
        (N'Tủ quần áo',       'tu-quan-ao',      'phong-ngu',     2),
        (N'Bàn làm việc',     'ban-lam-viec',    'van-phong',     1),
        (N'Ghế văn phòng',    'ghe-van-phong',   'van-phong',     2),
        (N'Đèn',              'den',             'den-trang-tri', 1),
        (N'Kệ và giá',        'ke-gia',          'den-trang-tri', 2)
    ) v(name, slug, parent_slug, sort_order)
    JOIN categories p ON p.slug = v.parent_slug;

    /* ---------- Không gian ---------- */
    INSERT INTO spaces (name, slug, space_group) VALUES
    (N'Phòng khách gia đình', 'phong-khach-gia-dinh', 'HOME'),
    (N'Phòng ngủ',            'phong-ngu',            'HOME'),
    (N'Phòng ăn',             'phong-an',             'HOME'),
    (N'Văn phòng làm việc',   'van-phong-lam-viec',   'OFFICE'),
    (N'Phòng họp',            'phong-hop',            'OFFICE'),
    (N'Nhà hàng',             'nha-hang',             'RESTAURANT'),
    (N'Quán cà phê',          'quan-ca-phe',          'RESTAURANT');

    /* ---------- Thương hiệu ---------- */
    INSERT INTO brands (name, description) VALUES
    (N'HomeNest Studio', N'Dòng sản phẩm do HomeNest tự thiết kế.'),
    (N'Mộc Việt',        N'Đồ gỗ tự nhiên làm thủ công tại Bình Dương.'),
    (N'Nordic Living',   N'Nội thất phong cách Bắc Âu, tối giản.'),
    (N'Sắt Gỗ Studio',   N'Kết hợp khung thép sơn tĩnh điện và gỗ sồi.'),
    (N'Lumi Light',      N'Đèn trang trí và đèn chiếu sáng nội thất.');

    /* ---------- Nhà cung cấp (1 nhà cung cấp đang ẩn) ---------- */
    INSERT INTO suppliers (name, contact_name, phone, email, address, status) VALUES
    (N'Công ty TNHH Gỗ Mộc Việt',         N'Trần Văn Minh',   '0903123456', 'sales@mocviet.vn',     N'KCN Tân Uyên, Bình Dương', 'ACTIVE'),
    (N'Xưởng nội thất Nordic Home',       N'Lê Thị Hồng',     '0912345678', 'order@nordichome.vn',  N'Quận 12, TP. Hồ Chí Minh', 'ACTIVE'),
    (N'Công ty CP Thép Nội Thất An Phát', N'Nguyễn Quốc Bảo', '0988776655', 'kinhdoanh@anphat.vn',  N'KCN Sóng Thần, Bình Dương', 'ACTIVE'),
    (N'Lumi Light Việt Nam',              N'Phạm Thu Trang',  '0935111222', 'hello@lumilight.vn',   N'Quận Hai Bà Trưng, Hà Nội', 'ACTIVE'),
    (N'Xưởng mây tre Phú Vinh',           N'Võ Văn Tâm',      '0977333444', NULL,                   N'Thạnh Phú, Bến Tre',        'HIDDEN');

    /* ---------- Sản phẩm (1 sản phẩm đang ẩn) ---------- */
    INSERT INTO products (category_id, brand_id, name, slug, description, style, warranty_months, status)
    SELECT c.id, b.id, v.name, v.slug, v.descr, v.style, v.warranty, v.status
    FROM (VALUES
        ('sofa',          N'Nordic Living',   N'Sofa Bắc Âu 3 chỗ Oslo',          'sofa-bac-au-3-cho-oslo',
            N'Khung gỗ thông sấy khô, đệm mút D40 bọc vải bố chống bám bụi. Chân gỗ sồi tự nhiên.' + CHAR(10) + N'Phù hợp phòng khách 15–25 m².', N'Bắc Âu', 24, 'ACTIVE'),
        ('sofa',          N'HomeNest Studio', N'Sofa góc chữ L Milano',           'sofa-goc-chu-l-milano',
            N'Sofa góc lớn cho gia đình, đệm ngồi tháo rời được để giặt.', N'Hiện đại', 24, 'ACTIVE'),
        ('ban-tra',       N'Mộc Việt',        N'Bàn trà tròn gỗ sồi Mây',         'ban-tra-tron-go-soi-may',
            N'Mặt gỗ sồi nguyên tấm, chân đan mây thủ công.', N'Indochine', 12, 'ACTIVE'),
        ('ke-tivi',       N'Sắt Gỗ Studio',   N'Kệ tivi khung thép Loft 180',     'ke-tivi-khung-thep-loft-180',
            N'Khung thép sơn tĩnh điện, 2 ngăn kéo ray giảm chấn.', N'Công nghiệp', 12, 'ACTIVE'),
        ('ban-an',        N'Mộc Việt',        N'Bàn ăn gỗ óc chó 6 ghế',          'ban-an-go-oc-cho-6-ghe',
            N'Mặt bàn gỗ óc chó dày 4 cm, phủ dầu lau an toàn thực phẩm.', N'Hiện đại', 36, 'ACTIVE'),
        ('ghe-an',        N'Nordic Living',   N'Ghế ăn Hà Giang',                 'ghe-an-ha-giang',
            N'Khung gỗ tần bì, mặt ngồi đan mây. Dùng được cho nhà hàng.', N'Bắc Âu', 12, 'ACTIVE'),
        ('giuong',        N'HomeNest Studio', N'Giường ngủ bọc nệm Luna',         'giuong-ngu-boc-nem-luna',
            N'Đầu giường bọc vải nhung, có hộc chứa đồ dưới gầm.', N'Tối giản', 24, 'ACTIVE'),
        ('tu-quan-ao',    N'Mộc Việt',        N'Tủ quần áo 3 cánh gỗ sồi',        'tu-quan-ao-3-canh-go-soi',
            N'3 cánh mở, 1 ngăn treo dài, 4 ngăn kéo.', N'Hiện đại', 24, 'ACTIVE'),
        ('ban-lam-viec',  N'Sắt Gỗ Studio',   N'Bàn làm việc nâng hạ điện Flex',  'ban-lam-viec-nang-ha-dien-flex',
            N'Động cơ đôi, nâng hạ 72–120 cm, nhớ 3 vị trí.', N'Hiện đại', 36, 'ACTIVE'),
        ('ghe-van-phong', N'HomeNest Studio', N'Ghế công thái học Ergo Pro',      'ghe-cong-thai-hoc-ergo-pro',
            N'Tựa lưng lưới, đỡ thắt lưng điều chỉnh, tay ghế 4D.', N'Hiện đại', 24, 'ACTIVE'),
        ('ban-lam-viec',  N'Mộc Việt',        N'Bàn họp gỗ 8 chỗ Meeting',        'ban-hop-go-8-cho-meeting',
            N'Có hộp ổ điện âm bàn, phù hợp phòng họp 20 m².', N'Tối giản', 24, 'ACTIVE'),
        ('den',           N'Lumi Light',      N'Đèn thả trần chuông Bell 40',     'den-tha-tran-chuong-bell-40',
            N'Chao thép sơn tĩnh điện, đui E27, dây treo điều chỉnh độ cao.', N'Bắc Âu', 12, 'ACTIVE'),
        ('den',           N'Lumi Light',      N'Đèn cây đứng Arc',                'den-cay-dung-arc',
            N'Cần cong, đế đá cẩm thạch chống đổ.', N'Hiện đại', 12, 'ACTIVE'),
        ('ke-gia',        N'Sắt Gỗ Studio',   N'Kệ sách 3 tầng khung thép 160',   'ke-sach-3-tang-khung-thep-160',
            N'Gỗ sồi trắng kết hợp thép đen, chịu tải 30 kg mỗi tầng.', N'Công nghiệp', 12, 'ACTIVE'),
        ('hang-thanh-ly', N'HomeNest Studio', N'Ghế bành Retro (mẫu cũ)',         'ghe-banh-retro-mau-cu',
            N'Mẫu ngừng sản xuất.', N'Cổ điển', 0, 'HIDDEN')
    ) v(cat, brand, name, slug, descr, style, warranty, status)
    JOIN categories c ON c.slug = v.cat
    LEFT JOIN brands b ON b.name = v.brand;

    /* ---------- Biến thể (tồn kho cập nhật ở cuối script) ---------- */
    INSERT INTO product_variants (product_id, sku, color, material, length_cm, width_cm, height_cm, price, stock, status)
    SELECT p.id, v.sku, v.color, v.material, v.len, v.wid, v.hei, v.price, 0, v.status
    FROM (VALUES
        ('sofa-bac-au-3-cho-oslo',         'SOFA-OSLO-XAM',    N'Xám tro',     N'Vải bố',          210, 90, 82,       12500000, 'ACTIVE'),
        ('sofa-bac-au-3-cho-oslo',         'SOFA-OSLO-BE',     N'Be',          N'Vải bố',          210, 90, 82,       12500000, 'ACTIVE'),
        ('sofa-bac-au-3-cho-oslo',         'SOFA-OSLO-XANH',   N'Xanh rêu',    N'Nhung',           210, 90, 82,       13900000, 'ACTIVE'),
        ('sofa-goc-chu-l-milano',          'SOFA-MILANO-TRAI', N'Kem',         N'Da PU',           280, 170, 85,      24900000, 'ACTIVE'),
        ('sofa-goc-chu-l-milano',          'SOFA-MILANO-PHAI', N'Kem',         N'Da PU',           280, 170, 85,      24900000, 'ACTIVE'),
        ('ban-tra-tron-go-soi-may',        'BT-MAY-80',        N'Gỗ tự nhiên', N'Gỗ sồi, mây',     80, 80, 45,         3450000, 'ACTIVE'),
        ('ban-tra-tron-go-soi-may',        'BT-MAY-60',        N'Gỗ tự nhiên', N'Gỗ sồi, mây',     60, 60, 45,         2690000, 'ACTIVE'),
        ('ke-tivi-khung-thep-loft-180',    'KTV-LOFT-180',     N'Đen, sồi',    N'Thép, gỗ sồi',    180, 40, 50,        5890000, 'ACTIVE'),
        ('ban-an-go-oc-cho-6-ghe',         'BA-OCCHO-160',     N'Nâu óc chó',  N'Gỗ óc chó',       160, 90, 75,       18900000, 'ACTIVE'),
        ('ban-an-go-oc-cho-6-ghe',         'BA-OCCHO-200',     N'Nâu óc chó',  N'Gỗ óc chó',       200, 95, 75,       22500000, 'ACTIVE'),
        ('ghe-an-ha-giang',                'GA-HAGIANG-XANH',  N'Xanh rừng',   N'Gỗ tần bì, mây',  45, 52, 80,         1850000, 'ACTIVE'),
        ('ghe-an-ha-giang',                'GA-HAGIANG-DEN',   N'Đen',         N'Gỗ tần bì, mây',  45, 52, 80,         1850000, 'ACTIVE'),
        ('ghe-an-ha-giang',                'GA-HAGIANG-GO',    N'Gỗ tự nhiên', N'Gỗ tần bì, mây',  45, 52, 80,         1790000, 'HIDDEN'),
        ('giuong-ngu-boc-nem-luna',        'GN-LUNA-160',      N'Xám khói',    N'Nhung',           160, 200, NULL,    15900000, 'ACTIVE'),
        ('giuong-ngu-boc-nem-luna',        'GN-LUNA-180',      N'Xám khói',    N'Nhung',           180, 200, NULL,    17500000, 'ACTIVE'),
        ('tu-quan-ao-3-canh-go-soi',       'TQA-SOI-3C',       N'Sồi trắng',   N'Gỗ sồi',          150, 60, 210,      16800000, 'ACTIVE'),
        ('ban-lam-viec-nang-ha-dien-flex', 'BLV-FLEX-140',     N'Trắng',       N'Thép, MDF',       140, 70, NULL,      8900000, 'ACTIVE'),
        ('ban-lam-viec-nang-ha-dien-flex', 'BLV-FLEX-160',     N'Đen',         N'Thép, gỗ sồi',    160, 80, NULL,     10500000, 'ACTIVE'),
        ('ghe-cong-thai-hoc-ergo-pro',     'GVP-ERGO-DEN',     N'Đen',         N'Lưới, nhôm',      NULL, NULL, NULL,   6490000, 'ACTIVE'),
        ('ghe-cong-thai-hoc-ergo-pro',     'GVP-ERGO-XAM',     N'Xám',         N'Lưới, nhôm',      NULL, NULL, NULL,   6490000, 'ACTIVE'),
        ('ban-hop-go-8-cho-meeting',       'BH-MEET-240',      N'Sồi trắng',   N'Gỗ sồi, thép',    240, 110, 75,      21000000, 'ACTIVE'),
        ('den-tha-tran-chuong-bell-40',    'DEN-BELL40-VANG',  N'Vàng mù tạt', N'Thép',            40, 40, NULL,       1690000, 'ACTIVE'),
        ('den-tha-tran-chuong-bell-40',    'DEN-BELL40-XANH',  N'Xanh rêu',    N'Thép',            40, 40, NULL,       1690000, 'ACTIVE'),
        ('den-cay-dung-arc',               'DEN-ARC-DEN',      N'Đen',         N'Thép, đá',        NULL, NULL, 190,    3290000, 'ACTIVE'),
        ('ke-sach-3-tang-khung-thep-160',  'KS-3T-160',        N'Sồi, đen',    N'Gỗ sồi, thép',    80, 35, 160,        3250000, 'ACTIVE'),
        ('ghe-banh-retro-mau-cu',          'GB-RETRO-NAU',     N'Nâu',         N'Da thật',         80, 85, 90,         7900000, 'ACTIVE')
    ) v(product_slug, sku, color, material, len, wid, hei, price, status)
    JOIN products p ON p.slug = v.product_slug;

    /* ---------- Sản phẩm - không gian ---------- */
    INSERT INTO product_spaces (product_id, space_id)
    SELECT p.id, s.id
    FROM (VALUES
        ('sofa-bac-au-3-cho-oslo',         'phong-khach-gia-dinh'),
        ('sofa-bac-au-3-cho-oslo',         'quan-ca-phe'),
        ('sofa-goc-chu-l-milano',          'phong-khach-gia-dinh'),
        ('ban-tra-tron-go-soi-may',        'phong-khach-gia-dinh'),
        ('ban-tra-tron-go-soi-may',        'quan-ca-phe'),
        ('ke-tivi-khung-thep-loft-180',    'phong-khach-gia-dinh'),
        ('ban-an-go-oc-cho-6-ghe',         'phong-an'),
        ('ban-an-go-oc-cho-6-ghe',         'nha-hang'),
        ('ghe-an-ha-giang',                'phong-an'),
        ('ghe-an-ha-giang',                'nha-hang'),
        ('ghe-an-ha-giang',                'quan-ca-phe'),
        ('giuong-ngu-boc-nem-luna',        'phong-ngu'),
        ('tu-quan-ao-3-canh-go-soi',       'phong-ngu'),
        ('ban-lam-viec-nang-ha-dien-flex', 'van-phong-lam-viec'),
        ('ghe-cong-thai-hoc-ergo-pro',     'van-phong-lam-viec'),
        ('ghe-cong-thai-hoc-ergo-pro',     'phong-hop'),
        ('ban-hop-go-8-cho-meeting',       'phong-hop'),
        ('den-tha-tran-chuong-bell-40',    'phong-an'),
        ('den-tha-tran-chuong-bell-40',    'nha-hang'),
        ('den-tha-tran-chuong-bell-40',    'quan-ca-phe'),
        ('den-cay-dung-arc',               'phong-khach-gia-dinh'),
        ('ke-sach-3-tang-khung-thep-160',  'phong-khach-gia-dinh'),
        ('ke-sach-3-tang-khung-thep-160',  'van-phong-lam-viec')
    ) v(product_slug, space_slug)
    JOIN products p ON p.slug = v.product_slug
    JOIN spaces s ON s.slug = v.space_slug;

    /* ---------- Phiếu nhập: 3 đã duyệt, 1 nháp, 1 đã hủy ---------- */
    DECLARE @admin BIGINT = (SELECT id FROM users WHERE username = 'Admin');
    DECLARE @staff BIGINT = COALESCE((SELECT id FROM users WHERE username = 'Staff'), @admin);

    INSERT INTO stock_receipts (code, supplier_id, created_by, status, note, confirmed_at, created_at, updated_at)
    SELECT v.code, s.id, v.created_by, v.status, v.note, v.confirmed_at, v.created_at, v.created_at
    FROM (VALUES
        ('PN20261201-0001', N'Công ty TNHH Gỗ Mộc Việt',         @admin, 'CONFIRMED', N'Nhập hàng đầu mùa.',          CAST('2026-12-01T10:30:00' AS DATETIME2), CAST('2026-12-01T09:00:00' AS DATETIME2)),
        ('PN20261202-0001', N'Công ty CP Thép Nội Thất An Phát', @staff, 'CONFIRMED', NULL,                            CAST('2026-12-02T15:10:00' AS DATETIME2), CAST('2026-12-02T14:00:00' AS DATETIME2)),
        ('PN20261202-0002', N'Xưởng nội thất Nordic Home',       @staff, 'CONFIRMED', N'Sofa, giường, ghế văn phòng.', CAST('2026-12-02T17:00:00' AS DATETIME2), CAST('2026-12-02T16:20:00' AS DATETIME2)),
        ('PN20261203-0001', N'Lumi Light Việt Nam',              @staff, 'DRAFT',     N'Chờ hàng về kho Thủ Đức.',     NULL,                                  CAST('2026-12-03T08:45:00' AS DATETIME2)),
        ('PN20261203-0002', N'Xưởng nội thất Nordic Home',       @staff, 'CANCELLED', N'Nhà cung cấp báo trễ hàng.',   NULL,                                  CAST('2026-12-03T09:20:00' AS DATETIME2))
    ) v(code, supplier_name, created_by, status, note, confirmed_at, created_at)
    JOIN suppliers s ON s.name = v.supplier_name;

    INSERT INTO stock_receipt_items (receipt_id, variant_id, qty, unit_cost)
    SELECT r.id, pv.id, v.qty, v.unit_cost
    FROM (VALUES
        ('PN20261201-0001', 'BT-MAY-80',        6,  2100000),
        ('PN20261201-0001', 'BT-MAY-60',        8,  1600000),
        ('PN20261201-0001', 'BA-OCCHO-160',     3, 12500000),
        ('PN20261201-0001', 'BA-OCCHO-200',     2, 15000000),
        ('PN20261201-0001', 'GA-HAGIANG-XANH', 24,  1050000),
        ('PN20261201-0001', 'GA-HAGIANG-DEN',  12,  1050000),
        ('PN20261201-0001', 'TQA-SOI-3C',       2, 11000000),
        ('PN20261201-0001', 'BH-MEET-240',      1, 14000000),
        ('PN20261202-0001', 'KTV-LOFT-180',     5,  3600000),
        ('PN20261202-0001', 'BLV-FLEX-140',    10,  5500000),
        ('PN20261202-0001', 'BLV-FLEX-160',     6,  6800000),
        ('PN20261202-0001', 'KS-3T-160',       15,  1900000),
        ('PN20261202-0002', 'SOFA-OSLO-XAM',    3,  8200000),
        ('PN20261202-0002', 'SOFA-OSLO-BE',     2,  8200000),
        ('PN20261202-0002', 'SOFA-MILANO-TRAI', 2, 16500000),
        ('PN20261202-0002', 'SOFA-MILANO-PHAI', 2, 16500000),
        ('PN20261202-0002', 'GN-LUNA-160',      3, 10200000),
        ('PN20261202-0002', 'GN-LUNA-180',      2, 11400000),
        ('PN20261202-0002', 'GVP-ERGO-DEN',    12,  3900000),
        ('PN20261202-0002', 'GVP-ERGO-XAM',     8,  3900000),
        ('PN20261203-0001', 'DEN-BELL40-VANG', 20,   950000),
        ('PN20261203-0001', 'DEN-BELL40-XANH', 20,   950000),
        ('PN20261203-0001', 'DEN-ARC-DEN',      8,  1900000),
        ('PN20261203-0002', 'SOFA-OSLO-XAM',    4,  8200000),
        ('PN20261203-0002', 'SOFA-OSLO-BE',     4,  8200000)
    ) v(code, sku, qty, unit_cost)
    JOIN stock_receipts r ON r.code = v.code
    JOIN product_variants pv ON pv.sku = v.sku;

    /* ---------- Tồn kho = tổng phiếu đã duyệt ---------- */
    UPDATE pv SET stock = t.qty
    FROM product_variants pv
    JOIN (SELECT i.variant_id, SUM(i.qty) AS qty
          FROM stock_receipt_items i
          JOIN stock_receipts r ON r.id = i.receipt_id
          WHERE r.status = 'CONFIRMED'
          GROUP BY i.variant_id) t ON t.variant_id = pv.id;

    COMMIT TRANSACTION;
    PRINT N'Đã thêm dữ liệu mẫu F2-F4.';
END
GO

/* Kiểm tra nhanh */
SELECT c.name AS danh_muc, p.name AS san_pham, v.sku, v.price, v.stock, v.status
FROM product_variants v
JOIN products p ON p.id = v.product_id
JOIN categories c ON c.id = p.category_id
ORDER BY c.name, p.name, v.sku;
