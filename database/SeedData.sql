-- =============================================================
-- HomeNest - FurnitureShop: DU LIEU MAU (chay SAU FurnitureShop.sql)
-- Tai khoan mau (mat khau phan biet hoa/thuong):
--   Admin / Admin123 (ADMIN) · Staff / Staff123 (STAFF) · User / User123 (CUSTOMER)
-- Khong co du lieu ca nhan that. Anh san pham chua co (/uploads khong nam trong Git).
-- Chay tren CSDL trong (vua tao). Chay lai tren CSDL da co du lieu se bao trung khoa.
-- =============================================================
USE [FurnitureShop]
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;

SET IDENTITY_INSERT [dbo].[users] ON;
INSERT [dbo].[users] ([id], [username], [email], [password_hash], [full_name], [phone], [role], [status], [last_login_at], [created_at], [updated_at]) VALUES (1, N'Admin', N'admin@furniture.local', N'$2a$10$eurCKXFOcQCndOM1dhLUH.NhE3He2RpBONH.Fx6iOXLQXGX/QTET2', N'Quản trị viên', N'0900000001', N'ADMIN', N'ACTIVE', NULL, CAST(N'2026-11-02T16:06:06.7608251' AS DateTime2), CAST(N'2026-12-10T15:30:46.6285188' AS DateTime2))
INSERT [dbo].[users] ([id], [username], [email], [password_hash], [full_name], [phone], [role], [status], [last_login_at], [created_at], [updated_at]) VALUES (2, N'User', N'user@furniture.local', N'$2a$10$8fHFU6mNDN9nJnrxEHR0G.KmIuLVg0D7ycD8qdPLL6txv8XJSms36', N'Nguyễn Văn An', N'0900000002', N'CUSTOMER', N'ACTIVE', NULL, CAST(N'2026-11-02T16:06:06.7608251' AS DateTime2), CAST(N'2026-12-10T15:29:16.4252793' AS DateTime2))
INSERT [dbo].[users] ([id], [username], [email], [password_hash], [full_name], [phone], [role], [status], [last_login_at], [created_at], [updated_at]) VALUES (8, N'Staff', N'staff@furniture.local', N'$2a$10$7uD0kv0SeoJWK9dY/cLsduESssvGTGcML3LU1lQ7cEr3c8Q6Y0hPy', N'Nhân viên mẫu', N'0900000003', N'STAFF', N'ACTIVE', NULL, CAST(N'2026-12-04T12:07:07.1839960' AS DateTime2), CAST(N'2026-12-10T15:29:29.1297871' AS DateTime2))
SET IDENTITY_INSERT [dbo].[users] OFF;
-- @huy 20/12: Staff mau duoc cap TOAN BO chuc nang cap duoc cho STAFF
-- (Nguoi dung, Showroom, Banner, Su kien chi danh cho ADMIN).
INSERT [dbo].[user_permissions] ([user_id], [permission])
SELECT u.[id], p.[code]
FROM [dbo].[users] u
CROSS JOIN (VALUES
    ('DASHBOARD'), ('COUPONS'), ('ORDERS'), ('PAYMENTS'), ('SHIPPING'),
    ('RENTALS'), ('PRODUCTS'), ('CATEGORIES'), ('BRANDS'), ('SPACES'),
    ('SUPPLIERS'), ('STOCK_RECEIPTS'), ('AI_SESSIONS'), ('QUOTES'), ('APPOINTMENTS'),
    ('WARRANTY'), ('TRADE_IN'), ('POSTS'), ('REVIEWS')
) AS p([code])
WHERE u.[role] = 'STAFF';

SET IDENTITY_INSERT [dbo].[brands] ON;
INSERT [dbo].[brands] ([id], [name], [logo_url], [description], [created_at], [updated_at]) VALUES (16, N'Gốm Mộc Hội An', NULL, N'Đồ gốm và gỗ thủ công từ Hội An.', CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2))
INSERT [dbo].[brands] ([id], [name], [logo_url], [description], [created_at], [updated_at]) VALUES (17, N'HomeNest Studio', NULL, N'Dòng sản phẩm do HomeNest tự thiết kế.', CAST(N'2026-12-09T14:30:11.2671070' AS DateTime2), CAST(N'2026-12-09T14:30:11.2671070' AS DateTime2))
INSERT [dbo].[brands] ([id], [name], [logo_url], [description], [created_at], [updated_at]) VALUES (18, N'Mộc Việt', NULL, N'Đồ gỗ tự nhiên làm thủ công tại Bình Dương.', CAST(N'2026-12-09T14:30:11.2671070' AS DateTime2), CAST(N'2026-12-09T14:30:11.2671070' AS DateTime2))
INSERT [dbo].[brands] ([id], [name], [logo_url], [description], [created_at], [updated_at]) VALUES (19, N'Nordic Living', NULL, N'Nội thất phong cách Bắc Âu, tối giản.', CAST(N'2026-12-09T14:30:11.2671070' AS DateTime2), CAST(N'2026-12-09T14:30:11.2671070' AS DateTime2))
INSERT [dbo].[brands] ([id], [name], [logo_url], [description], [created_at], [updated_at]) VALUES (20, N'Sắt Gỗ Studio', NULL, N'Kết hợp khung thép sơn tĩnh điện và gỗ sồi.', CAST(N'2026-12-09T14:30:11.2671070' AS DateTime2), CAST(N'2026-12-09T14:30:11.2671070' AS DateTime2))
INSERT [dbo].[brands] ([id], [name], [logo_url], [description], [created_at], [updated_at]) VALUES (21, N'Lumi Light', NULL, N'Đèn trang trí và đèn chiếu sáng nội thất.', CAST(N'2026-12-09T14:30:11.2671070' AS DateTime2), CAST(N'2026-12-09T14:30:11.2671070' AS DateTime2))
SET IDENTITY_INSERT [dbo].[brands] OFF;

SET IDENTITY_INSERT [dbo].[categories] ON;
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (52, N'Thư giãn', N'thu-gian', NULL, 7, N'ACTIVE', CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (53, N'Sofa băng', N'sofa-bang', 52, 1, N'ACTIVE', CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (54, N'Đèn bàn', N'den-ban', 52, 2, N'ACTIVE', CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (55, N'Phòng khách', N'phong-khach', NULL, 1, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2), CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (56, N'Phòng ăn', N'phong-an', NULL, 2, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2), CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (57, N'Phòng ngủ', N'phong-ngu', NULL, 3, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2), CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (58, N'Văn phòng', N'van-phong', NULL, 4, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2), CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (59, N'Đèn và trang trí', N'den-trang-tri', NULL, 5, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2), CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (60, N'Hàng thanh lý', N'hang-thanh-ly', NULL, 9, N'HIDDEN', CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2), CAST(N'2026-12-09T14:30:11.2651108' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (61, N'Sofa', N'sofa', 55, 1, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (62, N'Bàn trà', N'ban-tra', 55, 2, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (63, N'Kệ tivi', N'ke-tivi', 55, 3, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (64, N'Bàn ăn', N'ban-an', 56, 1, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (65, N'Ghế ăn', N'ghe-an', 56, 2, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (66, N'Giường', N'giuong', 57, 1, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (67, N'Tủ quần áo', N'tu-quan-ao', 57, 2, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (68, N'Bàn làm việc', N'ban-lam-viec', 58, 1, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (69, N'Ghế văn phòng', N'ghe-van-phong', 58, 2, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (70, N'Đèn', N'den', 59, 1, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[categories] ([id], [name], [slug], [parent_id], [sort_order], [status], [created_at], [updated_at]) VALUES (71, N'Kệ và giá', N'ke-gia', 59, 2, N'ACTIVE', CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
SET IDENTITY_INSERT [dbo].[categories] OFF;

SET IDENTITY_INSERT [dbo].[spaces] ON;
INSERT [dbo].[spaces] ([id], [name], [slug], [space_group], [image_url], [created_at], [updated_at]) VALUES (22, N'Góc đọc sách', N'goc-doc-sach', N'HOME', NULL, CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2))
INSERT [dbo].[spaces] ([id], [name], [slug], [space_group], [image_url], [created_at], [updated_at]) VALUES (23, N'Phòng khách gia đình', N'phong-khach-gia-dinh', N'HOME', NULL, CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[spaces] ([id], [name], [slug], [space_group], [image_url], [created_at], [updated_at]) VALUES (24, N'Phòng ngủ', N'phong-ngu', N'HOME', NULL, CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[spaces] ([id], [name], [slug], [space_group], [image_url], [created_at], [updated_at]) VALUES (25, N'Phòng ăn', N'phong-an', N'HOME', NULL, CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[spaces] ([id], [name], [slug], [space_group], [image_url], [created_at], [updated_at]) VALUES (26, N'Văn phòng làm việc', N'van-phong-lam-viec', N'OFFICE', NULL, CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[spaces] ([id], [name], [slug], [space_group], [image_url], [created_at], [updated_at]) VALUES (27, N'Phòng họp', N'phong-hop', N'OFFICE', NULL, CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[spaces] ([id], [name], [slug], [space_group], [image_url], [created_at], [updated_at]) VALUES (28, N'Nhà hàng', N'nha-hang', N'RESTAURANT', NULL, CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[spaces] ([id], [name], [slug], [space_group], [image_url], [created_at], [updated_at]) VALUES (29, N'Quán cà phê', N'quan-ca-phe', N'RESTAURANT', NULL, CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2), CAST(N'2026-12-09T14:30:11.2661066' AS DateTime2))
INSERT [dbo].[spaces] ([id], [name], [slug], [space_group], [image_url], [created_at], [updated_at]) VALUES (30, N'Nhà trọ', N'nha-tro', N'HOME', NULL, CAST(N'2026-12-10T13:21:39.1906887' AS DateTime2), CAST(N'2026-12-10T13:21:39.1906887' AS DateTime2))
SET IDENTITY_INSERT [dbo].[spaces] OFF;

SET IDENTITY_INSERT [dbo].[suppliers] ON;
INSERT [dbo].[suppliers] ([id], [name], [contact_name], [phone], [email], [address], [status], [created_at], [updated_at]) VALUES (16, N'Xưởng Mộc Cần Thơ', N'Lê Văn Phúc', N'0900000011', N'xuongmoc@example.com', N'Quận Bình Thủy, TP. Cần Thơ', N'ACTIVE', CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2))
INSERT [dbo].[suppliers] ([id], [name], [contact_name], [phone], [email], [address], [status], [created_at], [updated_at]) VALUES (17, N'Công ty TNHH Gỗ Mộc Việt', N'Trần Văn Minh', N'0900000012', N'mocviet@example.com', N'KCN Tân Uyên, Bình Dương', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2))
INSERT [dbo].[suppliers] ([id], [name], [contact_name], [phone], [email], [address], [status], [created_at], [updated_at]) VALUES (18, N'Xưởng nội thất Nordic Home', N'Lê Thị Hồng', N'0900000013', N'nordichome@example.com', N'Quận 12, TP. Hồ Chí Minh', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2))
INSERT [dbo].[suppliers] ([id], [name], [contact_name], [phone], [email], [address], [status], [created_at], [updated_at]) VALUES (19, N'Công ty CP Thép Nội Thất An Phát', N'Nguyễn Quốc Bảo', N'0900000014', N'anphat@example.com', N'KCN Sóng Thần, Bình Dương', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2))
INSERT [dbo].[suppliers] ([id], [name], [contact_name], [phone], [email], [address], [status], [created_at], [updated_at]) VALUES (20, N'Lumi Light Việt Nam', N'Phạm Thu Trang', N'0900000015', N'lumilight@example.com', N'Quận Hai Bà Trưng, Hà Nội', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2))
INSERT [dbo].[suppliers] ([id], [name], [contact_name], [phone], [email], [address], [status], [created_at], [updated_at]) VALUES (21, N'Xưởng mây tre Phú Vinh', N'Võ Văn Tâm', N'0900000016', NULL, N'Thạnh Phú, Bến Tre', N'HIDDEN', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2))
SET IDENTITY_INSERT [dbo].[suppliers] OFF;

SET IDENTITY_INSERT [dbo].[products] ON;
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (46, 53, 16, N'Sofa băng Kyoto 2 chỗ', N'sofa-bang-kyoto-2-cho', N'Khung gỗ cao su, nệm mút D35 bọc vải linen. Vừa phòng nhỏ 10–15 m².', N'Nhật Bản', N'ACTIVE', CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), 24)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (47, 54, 16, N'Đèn bàn gốm Hội An', N'den-ban-gom-hoi-an', N'Chân gốm men rạn làm thủ công, chụp vải bố, bóng E27.', N'Indochine', N'ACTIVE', CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), 12)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (48, 61, 19, N'Sofa Bắc Âu 3 chỗ Oslo', N'sofa-bac-au-3-cho-oslo', N'Khung gỗ thông sấy khô, đệm mút D40 bọc vải bố chống bám bụi. Chân gỗ sồi tự nhiên.
Phù hợp phòng khách 15–25 m².', N'Bắc Âu', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 24)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (49, 61, 17, N'Sofa góc chữ L Milano', N'sofa-goc-chu-l-milano', N'Sofa góc lớn cho gia đình, đệm ngồi tháo rời được để giặt.', N'Hiện đại', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 24)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (50, 62, 18, N'Bàn trà tròn gỗ sồi Mây', N'ban-tra-tron-go-soi-may', N'Mặt gỗ sồi nguyên tấm, chân đan mây thủ công.', N'Indochine', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 12)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (51, 63, 20, N'Kệ tivi khung thép Loft 180', N'ke-tivi-khung-thep-loft-180', N'Khung thép sơn tĩnh điện, 2 ngăn kéo ray giảm chấn.', N'Công nghiệp', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 12)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (52, 64, 18, N'Bàn ăn gỗ óc chó 6 ghế', N'ban-an-go-oc-cho-6-ghe', N'Mặt bàn gỗ óc chó dày 4 cm, phủ dầu lau an toàn thực phẩm.', N'Hiện đại', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 36)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (53, 65, 19, N'Ghế ăn Hà Giang', N'ghe-an-ha-giang', N'Khung gỗ tần bì, mặt ngồi đan mây. Dùng được cho nhà hàng.', N'Bắc Âu', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 12)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (54, 66, 17, N'Giường ngủ bọc nệm Luna', N'giuong-ngu-boc-nem-luna', N'Đầu giường bọc vải nhung, có hộc chứa đồ dưới gầm.', N'Tối giản', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 24)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (55, 67, 18, N'Tủ quần áo 3 cánh gỗ sồi', N'tu-quan-ao-3-canh-go-soi', N'3 cánh mở, 1 ngăn treo dài, 4 ngăn kéo.', N'Hiện đại', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 24)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (56, 68, 20, N'Bàn làm việc nâng hạ điện Flex', N'ban-lam-viec-nang-ha-dien-flex', N'Động cơ đôi, nâng hạ 72–120 cm, nhớ 3 vị trí.', N'Hiện đại', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 36)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (57, 69, 17, N'Ghế công thái học Ergo Pro', N'ghe-cong-thai-hoc-ergo-pro', N'Tựa lưng lưới, đỡ thắt lưng điều chỉnh, tay ghế 4D.', N'Hiện đại', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 24)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (58, 68, 18, N'Bàn họp gỗ 8 chỗ Meeting', N'ban-hop-go-8-cho-meeting', N'Có hộp ổ điện âm bàn, phù hợp phòng họp 20 m².', N'Tối giản', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 24)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (59, 70, 21, N'Đèn thả trần chuông Bell 40', N'den-tha-tran-chuong-bell-40', N'Chao thép sơn tĩnh điện, đui E27, dây treo điều chỉnh độ cao.', N'Bắc Âu', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 12)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (60, 70, 21, N'Đèn cây đứng Arc', N'den-cay-dung-arc', N'Cần cong, đế đá cẩm thạch chống đổ.', N'Hiện đại', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 12)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (61, 71, 20, N'Kệ sách 3 tầng khung thép 160', N'ke-sach-3-tang-khung-thep-160', N'Gỗ sồi trắng kết hợp thép đen, chịu tải 30 kg mỗi tầng.', N'Công nghiệp', N'ACTIVE', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 12)
INSERT [dbo].[products] ([id], [category_id], [brand_id], [name], [slug], [description], [style], [status], [created_at], [updated_at], [warranty_months]) VALUES (62, 60, 17, N'Ghế bành Retro (mẫu cũ)', N'ghe-banh-retro-mau-cu', N'Mẫu ngừng sản xuất.', N'Cổ điển', N'HIDDEN', CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), CAST(N'2026-12-09T14:30:11.2681068' AS DateTime2), 0)
SET IDENTITY_INSERT [dbo].[products] OFF;

INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (46, 22)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (47, 22)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (48, 23)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (49, 23)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (50, 23)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (51, 23)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (60, 23)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (61, 23)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (54, 24)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (55, 24)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (52, 25)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (53, 25)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (59, 25)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (56, 26)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (57, 26)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (61, 26)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (57, 27)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (58, 27)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (52, 28)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (53, 28)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (59, 28)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (48, 29)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (50, 29)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (53, 29)
INSERT [dbo].[product_spaces] ([product_id], [space_id]) VALUES (59, 29)

SET IDENTITY_INSERT [dbo].[product_variants] ON;
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (79, 46, N'SOFA-KYOTO-XAM', N'Xám', N'Gỗ cao su, vải linen', CAST(7490000 AS Decimal(18, 0)), 4, N'ACTIVE', 0, CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), 160, 80, 78)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (80, 46, N'SOFA-KYOTO-KEM', N'Kem', N'Gỗ cao su, vải linen', CAST(7490000 AS Decimal(18, 0)), 2, N'ACTIVE', 0, CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), 160, 80, 78)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (81, 47, N'DEN-GOM-HA', N'Xanh ngọc', N'Gốm men rạn, vải bố', CAST(890000 AS Decimal(18, 0)), 10, N'ACTIVE', 0, CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), CAST(N'2026-12-04T12:30:58.6689676' AS DateTime2), 30, 30, 48)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (82, 48, N'SOFA-OSLO-XAM', N'Xám tro', N'Vải bố', CAST(12500000 AS Decimal(18, 0)), 3, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 210, 90, 82)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (83, 48, N'SOFA-OSLO-BE', N'Be', N'Vải bố', CAST(12500000 AS Decimal(18, 0)), 2, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 210, 90, 82)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (84, 48, N'SOFA-OSLO-XANH', N'Xanh rêu', N'Nhung', CAST(13900000 AS Decimal(18, 0)), 0, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 210, 90, 82)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (85, 49, N'SOFA-MILANO-TRAI', N'Kem', N'Da PU', CAST(24900000 AS Decimal(18, 0)), 2, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 280, 170, 85)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (86, 49, N'SOFA-MILANO-PHAI', N'Kem', N'Da PU', CAST(24900000 AS Decimal(18, 0)), 2, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 280, 170, 85)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (87, 50, N'BT-MAY-80', N'Gỗ tự nhiên', N'Gỗ sồi, mây', CAST(3450000 AS Decimal(18, 0)), 6, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 80, 80, 45)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (88, 50, N'BT-MAY-60', N'Gỗ tự nhiên', N'Gỗ sồi, mây', CAST(2690000 AS Decimal(18, 0)), 8, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 60, 60, 45)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (89, 51, N'KTV-LOFT-180', N'Đen, sồi', N'Thép, gỗ sồi', CAST(5890000 AS Decimal(18, 0)), 5, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 180, 40, 50)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (90, 52, N'BA-OCCHO-160', N'Nâu óc chó', N'Gỗ óc chó', CAST(18900000 AS Decimal(18, 0)), 3, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 160, 90, 75)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (91, 52, N'BA-OCCHO-200', N'Nâu óc chó', N'Gỗ óc chó', CAST(22500000 AS Decimal(18, 0)), 2, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 200, 95, 75)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (92, 53, N'GA-HAGIANG-XANH', N'Xanh rừng', N'Gỗ tần bì, mây', CAST(1850000 AS Decimal(18, 0)), 24, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 45, 52, 80)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (93, 53, N'GA-HAGIANG-DEN', N'Đen', N'Gỗ tần bì, mây', CAST(1850000 AS Decimal(18, 0)), 12, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 45, 52, 80)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (94, 53, N'GA-HAGIANG-GO', N'Gỗ tự nhiên', N'Gỗ tần bì, mây', CAST(1790000 AS Decimal(18, 0)), 0, N'HIDDEN', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 45, 52, 80)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (95, 54, N'GN-LUNA-160', N'Xám khói', N'Nhung', CAST(15900000 AS Decimal(18, 0)), 3, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 160, 200, NULL)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (96, 54, N'GN-LUNA-180', N'Xám khói', N'Nhung', CAST(17500000 AS Decimal(18, 0)), 2, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 180, 200, NULL)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (97, 55, N'TQA-SOI-3C', N'Sồi trắng', N'Gỗ sồi', CAST(16800000 AS Decimal(18, 0)), 2, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 150, 60, 210)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (98, 56, N'BLV-FLEX-140', N'Trắng', N'Thép, MDF', CAST(8900000 AS Decimal(18, 0)), 10, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 140, 70, NULL)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (99, 56, N'BLV-FLEX-160', N'Đen', N'Thép, gỗ sồi', CAST(10500000 AS Decimal(18, 0)), 6, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 160, 80, NULL)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (100, 57, N'GVP-ERGO-DEN', N'Đen', N'Lưới, nhôm', CAST(6490000 AS Decimal(18, 0)), 12, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), NULL, NULL, NULL)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (101, 57, N'GVP-ERGO-XAM', N'Xám', N'Lưới, nhôm', CAST(6490000 AS Decimal(18, 0)), 8, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), NULL, NULL, NULL)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (102, 58, N'BH-MEET-240', N'Sồi trắng', N'Gỗ sồi, thép', CAST(21000000 AS Decimal(18, 0)), 1, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 240, 110, 75)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (103, 59, N'DEN-BELL40-VANG', N'Vàng mù tạt', N'Thép', CAST(1690000 AS Decimal(18, 0)), 0, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 40, 40, NULL)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (104, 59, N'DEN-BELL40-XANH', N'Xanh rêu', N'Thép', CAST(1690000 AS Decimal(18, 0)), 0, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 40, 40, NULL)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (105, 60, N'DEN-ARC-DEN', N'Đen', N'Thép, đá', CAST(3290000 AS Decimal(18, 0)), 0, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), NULL, NULL, 190)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (106, 61, N'KS-3T-160', N'Sồi, đen', N'Gỗ sồi, thép', CAST(3250000 AS Decimal(18, 0)), 15, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 80, 35, 160)
INSERT [dbo].[product_variants] ([id], [product_id], [sku], [color], [material], [price], [stock], [status], [version], [created_at], [updated_at], [length_cm], [width_cm], [height_cm]) VALUES (107, 62, N'GB-RETRO-NAU', N'Nâu', N'Da thật', CAST(7900000 AS Decimal(18, 0)), 0, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), CAST(N'2026-12-09T14:30:11.2691069' AS DateTime2), 80, 85, 90)
SET IDENTITY_INSERT [dbo].[product_variants] OFF;

SET IDENTITY_INSERT [dbo].[shipping_zones] ON;
INSERT [dbo].[shipping_zones] ([id], [name], [fee], [free_ship_min], [created_at], [updated_at]) VALUES (1, N'Cần Thơ và lân cận', CAST(150000 AS Decimal(18, 0)), CAST(5000000 AS Decimal(18, 0)), CAST(N'2026-12-09T14:29:10.3393374' AS DateTime2), CAST(N'2026-12-09T14:29:10.3393374' AS DateTime2))
INSERT [dbo].[shipping_zones] ([id], [name], [fee], [free_ship_min], [created_at], [updated_at]) VALUES (2, N'Miền Nam', CAST(300000 AS Decimal(18, 0)), CAST(10000000 AS Decimal(18, 0)), CAST(N'2026-12-09T14:29:10.3393374' AS DateTime2), CAST(N'2026-12-09T14:29:10.3393374' AS DateTime2))
INSERT [dbo].[shipping_zones] ([id], [name], [fee], [free_ship_min], [created_at], [updated_at]) VALUES (3, N'Miền Trung – Tây Nguyên', CAST(500000 AS Decimal(18, 0)), CAST(20000000 AS Decimal(18, 0)), CAST(N'2026-12-09T14:29:10.3393374' AS DateTime2), CAST(N'2026-12-09T14:29:10.3393374' AS DateTime2))
INSERT [dbo].[shipping_zones] ([id], [name], [fee], [free_ship_min], [created_at], [updated_at]) VALUES (4, N'Miền Bắc', CAST(700000 AS Decimal(18, 0)), CAST(30000000 AS Decimal(18, 0)), CAST(N'2026-12-09T14:29:10.3393374' AS DateTime2), CAST(N'2026-12-09T14:29:10.3393374' AS DateTime2))
SET IDENTITY_INSERT [dbo].[shipping_zones] OFF;

SET IDENTITY_INSERT [dbo].[shipping_zone_provinces] ON;
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (1, 1, N'Thành phố Cần Thơ')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (2, 1, N'Vĩnh Long')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (3, 1, N'An Giang')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (4, 1, N'Đồng Tháp')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (5, 1, N'Cà Mau')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (6, 2, N'Thành phố Hồ Chí Minh')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (7, 2, N'Đồng Nai')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (8, 2, N'Tây Ninh')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (9, 2, N'Lâm Đồng')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (10, 3, N'Thanh Hóa')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (11, 3, N'Nghệ An')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (12, 3, N'Hà Tĩnh')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (13, 3, N'Quảng Trị')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (14, 3, N'Thành phố Huế')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (15, 3, N'Thành phố Đà Nẵng')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (16, 3, N'Quảng Ngãi')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (17, 3, N'Gia Lai')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (18, 3, N'Khánh Hòa')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (19, 3, N'Đắk Lắk')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (20, 4, N'Thành phố Hà Nội')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (21, 4, N'Thành phố Hải Phòng')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (22, 4, N'Cao Bằng')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (23, 4, N'Tuyên Quang')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (24, 4, N'Điện Biên')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (25, 4, N'Lai Châu')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (26, 4, N'Sơn La')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (27, 4, N'Lào Cai')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (28, 4, N'Thái Nguyên')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (29, 4, N'Lạng Sơn')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (30, 4, N'Quảng Ninh')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (31, 4, N'Bắc Ninh')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (32, 4, N'Phú Thọ')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (33, 4, N'Hưng Yên')
INSERT [dbo].[shipping_zone_provinces] ([id], [zone_id], [province]) VALUES (34, 4, N'Ninh Bình')
SET IDENTITY_INSERT [dbo].[shipping_zone_provinces] OFF;

SET IDENTITY_INSERT [dbo].[coupons] ON;
INSERT [dbo].[coupons] ([id], [code], [description], [type], [value], [max_discount], [min_order], [start_at], [end_at], [usage_limit], [used_count], [is_active], [version], [created_at], [updated_at], [user_id]) VALUES (1, N'LUCKY5', N'Giảm 5% tối đa 300.000đ cho đơn từ 1.000.000đ', N'PERCENT', CAST(5 AS Decimal(18, 0)), CAST(300000 AS Decimal(18, 0)), CAST(1000000 AS Decimal(18, 0)), CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), CAST(N'2027-03-07T14:49:56.5684480' AS DateTime2), 500, 0, 1, 0, CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), NULL)
INSERT [dbo].[coupons] ([id], [code], [description], [type], [value], [max_discount], [min_order], [start_at], [end_at], [usage_limit], [used_count], [is_active], [version], [created_at], [updated_at], [user_id]) VALUES (2, N'LUCKY10', N'Giảm 10% tối đa 1.000.000đ cho đơn từ 3.000.000đ', N'PERCENT', CAST(10 AS Decimal(18, 0)), CAST(1000000 AS Decimal(18, 0)), CAST(3000000 AS Decimal(18, 0)), CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), CAST(N'2027-03-07T14:49:56.5684480' AS DateTime2), 200, 0, 1, 0, CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), NULL)
INSERT [dbo].[coupons] ([id], [code], [description], [type], [value], [max_discount], [min_order], [start_at], [end_at], [usage_limit], [used_count], [is_active], [version], [created_at], [updated_at], [user_id]) VALUES (3, N'LUCKY200K', N'Giảm 200.000đ cho đơn từ 2.000.000đ', N'AMOUNT', CAST(200000 AS Decimal(18, 0)), NULL, CAST(2000000 AS Decimal(18, 0)), CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), CAST(N'2027-03-07T14:49:56.5684480' AS DateTime2), 300, 0, 1, 0, CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), NULL)
INSERT [dbo].[coupons] ([id], [code], [description], [type], [value], [max_discount], [min_order], [start_at], [end_at], [usage_limit], [used_count], [is_active], [version], [created_at], [updated_at], [user_id]) VALUES (4, N'LUCKY500K', N'Giảm 500.000đ cho đơn từ 8.000.000đ', N'AMOUNT', CAST(500000 AS Decimal(18, 0)), NULL, CAST(8000000 AS Decimal(18, 0)), CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), CAST(N'2027-03-07T14:49:56.5684480' AS DateTime2), 100, 0, 1, 0, CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), NULL)
INSERT [dbo].[coupons] ([id], [code], [description], [type], [value], [max_discount], [min_order], [start_at], [end_at], [usage_limit], [used_count], [is_active], [version], [created_at], [updated_at], [user_id]) VALUES (5, N'LUCKY1TR', N'Giảm 1.000.000đ cho đơn từ 20.000.000đ', N'AMOUNT', CAST(1000000 AS Decimal(18, 0)), NULL, CAST(20000000 AS Decimal(18, 0)), CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), CAST(N'2027-03-07T14:49:56.5684480' AS DateTime2), 20, 0, 1, 0, CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), CAST(N'2026-12-07T14:49:56.5684480' AS DateTime2), NULL)
SET IDENTITY_INSERT [dbo].[coupons] OFF;

SET IDENTITY_INSERT [dbo].[events] ON;
INSERT [dbo].[events] ([id], [title], [description], [start_at], [end_at], [is_active], [created_at], [updated_at]) VALUES (1, N'Vòng quay may mắn mùa lễ 2026', N'Quay 1 lần, nhận ngay mã giảm giá cho đơn nội thất mùa Giáng sinh và Tết.', CAST(N'2026-12-07T14:48:56.5829463' AS DateTime2), CAST(N'2027-01-31T23:59:00.0000000' AS DateTime2), 1, CAST(N'2026-12-07T14:49:56.5829463' AS DateTime2), CAST(N'2026-12-07T14:49:56.5829463' AS DateTime2))
SET IDENTITY_INSERT [dbo].[events] OFF;

SET IDENTITY_INSERT [dbo].[event_prizes] ON;
INSERT [dbo].[event_prizes] ([id], [event_id], [coupon_id], [label], [weight]) VALUES (1, 1, 1, N'Giảm 5%', 30)
INSERT [dbo].[event_prizes] ([id], [event_id], [coupon_id], [label], [weight]) VALUES (2, 1, 3, N'Giảm 200K', 20)
INSERT [dbo].[event_prizes] ([id], [event_id], [coupon_id], [label], [weight]) VALUES (3, 1, NULL, N'Chúc may mắn', 25)
INSERT [dbo].[event_prizes] ([id], [event_id], [coupon_id], [label], [weight]) VALUES (4, 1, 2, N'Giảm 10%', 15)
INSERT [dbo].[event_prizes] ([id], [event_id], [coupon_id], [label], [weight]) VALUES (5, 1, 4, N'Giảm 500K', 8)
INSERT [dbo].[event_prizes] ([id], [event_id], [coupon_id], [label], [weight]) VALUES (6, 1, 5, N'Giảm 1 triệu', 2)
SET IDENTITY_INSERT [dbo].[event_prizes] OFF;

SET IDENTITY_INSERT [dbo].[rental_variants] ON;
INSERT [dbo].[rental_variants] ([id], [variant_id], [monthly_price], [deposit], [min_months], [total_qty], [available_qty], [status], [version], [created_at], [updated_at]) VALUES (1, 79, CAST(375000 AS Decimal(18, 0)), CAST(2247000 AS Decimal(18, 0)), 3, 3, 3, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:05.1239866' AS DateTime2), CAST(N'2026-12-09T14:30:05.1239866' AS DateTime2))
INSERT [dbo].[rental_variants] ([id], [variant_id], [monthly_price], [deposit], [min_months], [total_qty], [available_qty], [status], [version], [created_at], [updated_at]) VALUES (2, 80, CAST(375000 AS Decimal(18, 0)), CAST(2247000 AS Decimal(18, 0)), 3, 3, 3, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:05.1239866' AS DateTime2), CAST(N'2026-12-09T14:30:05.1239866' AS DateTime2))
INSERT [dbo].[rental_variants] ([id], [variant_id], [monthly_price], [deposit], [min_months], [total_qty], [available_qty], [status], [version], [created_at], [updated_at]) VALUES (3, 81, CAST(45000 AS Decimal(18, 0)), CAST(267000 AS Decimal(18, 0)), 3, 3, 3, N'ACTIVE', 0, CAST(N'2026-12-09T14:30:05.1239866' AS DateTime2), CAST(N'2026-12-09T14:30:05.1239866' AS DateTime2))
SET IDENTITY_INSERT [dbo].[rental_variants] OFF;

SET IDENTITY_INSERT [dbo].[showrooms] ON;
INSERT [dbo].[showrooms] ([id], [name], [province], [address], [phone], [open_time], [close_time], [map_url], [image_url], [status], [created_at], [updated_at]) VALUES (1, N'Showroom HomeNest Cần Thơ', N'Thành phố Cần Thơ', N'Địa chỉ mẫu (sửa khi demo)', N'0900000010', CAST(N'08:30:00' AS Time), CAST(N'21:00:00' AS Time), NULL, NULL, N'ACTIVE', CAST(N'2026-12-02T18:03:57.5397116' AS DateTime2), CAST(N'2026-12-02T20:05:03.9304232' AS DateTime2))
SET IDENTITY_INSERT [dbo].[showrooms] OFF;

SET IDENTITY_INSERT [dbo].[stock_receipts] ON;
INSERT [dbo].[stock_receipts] ([id], [code], [supplier_id], [created_by], [status], [note], [confirmed_at], [created_at], [updated_at]) VALUES (1, N'PN20261130-0001', 16, 1, N'CONFIRMED', N'Nhập 2 sản phẩm mẫu.', CAST(N'2026-11-30T10:00:00.0000000' AS DateTime2), CAST(N'2026-11-30T09:00:00.0000000' AS DateTime2), CAST(N'2026-11-30T10:00:00.0000000' AS DateTime2))
INSERT [dbo].[stock_receipts] ([id], [code], [supplier_id], [created_by], [status], [note], [confirmed_at], [created_at], [updated_at]) VALUES (2, N'PN20261201-0001', 17, 1, N'CONFIRMED', N'Nhập hàng đầu mùa.', CAST(N'2026-12-01T10:30:00.0000000' AS DateTime2), CAST(N'2026-12-01T09:00:00.0000000' AS DateTime2), CAST(N'2026-12-01T09:00:00.0000000' AS DateTime2))
INSERT [dbo].[stock_receipts] ([id], [code], [supplier_id], [created_by], [status], [note], [confirmed_at], [created_at], [updated_at]) VALUES (3, N'PN20261202-0001', 19, 8, N'CONFIRMED', NULL, CAST(N'2026-12-02T15:10:00.0000000' AS DateTime2), CAST(N'2026-12-02T14:00:00.0000000' AS DateTime2), CAST(N'2026-12-02T14:00:00.0000000' AS DateTime2))
INSERT [dbo].[stock_receipts] ([id], [code], [supplier_id], [created_by], [status], [note], [confirmed_at], [created_at], [updated_at]) VALUES (4, N'PN20261202-0002', 18, 8, N'CONFIRMED', N'Sofa, giường, ghế văn phòng.', CAST(N'2026-12-02T17:00:00.0000000' AS DateTime2), CAST(N'2026-12-02T16:20:00.0000000' AS DateTime2), CAST(N'2026-12-02T16:20:00.0000000' AS DateTime2))
INSERT [dbo].[stock_receipts] ([id], [code], [supplier_id], [created_by], [status], [note], [confirmed_at], [created_at], [updated_at]) VALUES (5, N'PN20261203-0001', 20, 8, N'DRAFT', N'Chờ hàng về kho Thủ Đức.', NULL, CAST(N'2026-12-03T08:45:00.0000000' AS DateTime2), CAST(N'2026-12-03T08:45:00.0000000' AS DateTime2))
INSERT [dbo].[stock_receipts] ([id], [code], [supplier_id], [created_by], [status], [note], [confirmed_at], [created_at], [updated_at]) VALUES (6, N'PN20261203-0002', 18, 8, N'CANCELLED', N'Nhà cung cấp báo trễ hàng.', NULL, CAST(N'2026-12-03T09:20:00.0000000' AS DateTime2), CAST(N'2026-12-03T09:20:00.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[stock_receipts] OFF;

SET IDENTITY_INSERT [dbo].[stock_receipt_items] ON;
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (1, 1, 79, 4, CAST(5200000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (2, 1, 80, 2, CAST(5200000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (3, 1, 81, 10, CAST(520000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (4, 2, 87, 6, CAST(2100000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (5, 2, 88, 8, CAST(1600000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (6, 2, 90, 3, CAST(12500000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (7, 2, 91, 2, CAST(15000000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (8, 2, 92, 24, CAST(1050000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (9, 2, 93, 12, CAST(1050000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (10, 2, 97, 2, CAST(11000000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (11, 2, 102, 1, CAST(14000000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (12, 3, 89, 5, CAST(3600000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (13, 3, 98, 10, CAST(5500000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (14, 3, 99, 6, CAST(6800000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (15, 3, 106, 15, CAST(1900000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (16, 4, 82, 3, CAST(8200000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (17, 4, 83, 2, CAST(8200000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (18, 4, 85, 2, CAST(16500000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (19, 4, 86, 2, CAST(16500000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (20, 4, 95, 3, CAST(10200000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (21, 4, 96, 2, CAST(11400000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (22, 4, 100, 12, CAST(3900000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (23, 4, 101, 8, CAST(3900000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (24, 5, 103, 20, CAST(950000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (25, 5, 104, 20, CAST(950000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (26, 5, 105, 8, CAST(1900000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (27, 6, 82, 4, CAST(8200000 AS Decimal(18, 0)))
INSERT [dbo].[stock_receipt_items] ([id], [receipt_id], [variant_id], [qty], [unit_cost]) VALUES (28, 6, 83, 4, CAST(8200000 AS Decimal(18, 0)))
SET IDENTITY_INSERT [dbo].[stock_receipt_items] OFF;

COMMIT TRANSACTION;
GO

-- =============================================================
-- F10 Danh gia mau: 3 don DELIVERED (COD) cua tai khoan User + 8 danh gia.
-- Mon khong co danh gia (DEN-GOM-HA, BT-MAY-80) de thu nut Viet danh gia.
-- Don mau khong tru ton kho. Khong co anh (/uploads khong nam trong Git).
-- =============================================================
SET XACT_ABORT ON;
BEGIN TRANSACTION;

DECLARE @uid BIGINT = (SELECT id FROM dbo.users WHERE username = N'User');

INSERT dbo.orders (code, user_id, status, payment_method, receiver_name, receiver_phone, province, shipping_address, shipping_zone_id, subtotal, discount, shipping_fee, total, delivered_at, version, created_at, updated_at, shipped_at, tracking_code)
VALUES
 ('OD20261120-0001', @uid, 'DELIVERED', 'COD', N'Khách hàng mẫu', '0900000002', N'Cần Thơ', N'Địa chỉ mẫu, Cần Thơ', 1, 19880000, 0, 0, 19880000, '2026-11-23T10:00:00', 0, '2026-11-20T09:00:00', '2026-11-23T10:00:00', '2026-11-21T08:00:00', 'MAU-0001'),
 ('OD20261124-0001', @uid, 'DELIVERED', 'COD', N'Khách hàng mẫu', '0900000002', N'Cần Thơ', N'Địa chỉ mẫu, Cần Thơ', 1, 19650000, 0, 0, 19650000, '2026-11-28T15:30:00', 0, '2026-11-24T14:00:00', '2026-11-28T15:30:00', '2026-11-26T08:00:00', 'MAU-0002'),
 ('OD20261129-0001', @uid, 'DELIVERED', 'COD', N'Khách hàng mẫu', '0900000002', N'Cần Thơ', N'Địa chỉ mẫu, Cần Thơ', 1, 22240000, 0, 0, 22240000, '2026-12-03T11:15:00', 0, '2026-11-29T20:00:00', '2026-12-03T11:15:00', '2026-12-01T08:00:00', 'MAU-0003');

DECLARE @items TABLE (code VARCHAR(20), sku VARCHAR(50), qty INT);
INSERT @items VALUES
 ('OD20261120-0001', 'SOFA-OSLO-XAM', 1), ('OD20261120-0001', 'GVP-ERGO-DEN', 1), ('OD20261120-0001', 'DEN-GOM-HA', 1),
 ('OD20261124-0001', 'SOFA-OSLO-BE', 1), ('OD20261124-0001', 'GA-HAGIANG-XANH', 2), ('OD20261124-0001', 'BT-MAY-80', 1),
 ('OD20261129-0001', 'SOFA-OSLO-XAM', 1), ('OD20261129-0001', 'KS-3T-160', 1), ('OD20261129-0001', 'GVP-ERGO-DEN', 1);

INSERT dbo.order_items (order_id, variant_id, product_name, variant_desc, sku, unit_price, qty, warranty_months)
SELECT o.id, v.id, p.name, CONCAT_WS(N' · ', v.color, v.material), v.sku, v.price, i.qty, p.warranty_months
FROM @items i
JOIN dbo.orders o ON o.code = i.code
JOIN dbo.product_variants v ON v.sku = i.sku
JOIN dbo.products p ON p.id = v.product_id;

INSERT dbo.payments (order_id, method, amount, status, paid_at, created_at, updated_at)
SELECT o.id, 'COD', o.total, 'SUCCESS', o.delivered_at, o.delivered_at, o.delivered_at
FROM dbo.orders o WHERE o.code IN ('OD20261120-0001', 'OD20261124-0001', 'OD20261129-0001');

DECLARE @rv TABLE (code VARCHAR(20), sku VARCHAR(50), rating TINYINT, content NVARCHAR(2000), status VARCHAR(10), at DATETIME2);
INSERT @rv VALUES
 ('OD20261120-0001', 'SOFA-OSLO-XAM', 5, N'Sofa êm, khung chắc, giao đúng hẹn. Màu xám ngoài đời đẹp hơn ảnh.', 'VISIBLE', '2026-11-26T09:10:00'),
 ('OD20261120-0001', 'GVP-ERGO-DEN', 5, N'Ngồi cả ngày không mỏi lưng.', 'VISIBLE', '2026-11-26T09:20:00'),
 ('OD20261124-0001', 'SOFA-OSLO-BE', 4, N'Sofa đẹp, nệm hơi cứng lúc đầu nhưng ngồi vài hôm thì ổn.', 'VISIBLE', '2026-12-01T19:40:00'),
 ('OD20261124-0001', 'GA-HAGIANG-XANH', 3, N'Ghế đẹp nhưng lắp hơi khó.' + CHAR(10) + N'Mong có thêm hướng dẫn.', 'VISIBLE', '2026-12-01T19:45:00'),
 ('OD20261129-0001', 'SOFA-OSLO-XAM', 3, N'Sofa ổn so với giá, vải dễ bám lông thú cưng.', 'VISIBLE', '2026-12-05T08:30:00'),
 ('OD20261129-0001', 'KS-3T-160', 1, N'Kệ bị xước một góc khi nhận hàng.', 'VISIBLE', '2026-12-05T08:35:00'),
 ('OD20261129-0001', 'GVP-ERGO-DEN', 2, N'Nội dung mẫu đã bị Admin ẩn (dùng thử nút Hiện lại).', 'HIDDEN', '2026-12-06T21:00:00');

INSERT dbo.reviews (user_id, order_item_id, rating, content, images, status, created_at, updated_at)
SELECT @uid, oi.id, r.rating, r.content, NULL, r.status, r.at, r.at
FROM @rv r
JOIN dbo.orders o ON o.code = r.code
JOIN dbo.order_items oi ON oi.order_id = o.id AND oi.sku = r.sku;

COMMIT TRANSACTION;
GO

-- =============================================================
-- F12 Bao hanh mau: 4 yeu cau cua User tren don mau F10.
-- Mon con trong de thu gui moi: DEN-GOM-HA, BT-MAY-80, GVP-ERGO-DEN.
-- =============================================================
SET XACT_ABORT ON;
BEGIN TRANSACTION;

DECLARE @uid BIGINT = (SELECT id FROM dbo.users WHERE username = N'User');
DECLARE @tech BIGINT = (SELECT id FROM dbo.users WHERE username = N'Staff');
DECLARE @addr NVARCHAR(500) = N'Khách hàng mẫu · 0900000002 · Địa chỉ mẫu, Cần Thơ';

DECLARE @wc TABLE (code VARCHAR(20), ocode VARCHAR(20), sku VARCHAR(50), type VARCHAR(12), description NVARCHAR(2000), preferred DATE,
 tech BIGINT, sched DATETIME2(0), status VARCHAR(12), note NVARCHAR(1000), done DATETIME2(7), at DATETIME2(7));
INSERT @wc VALUES
 ('BH20261125-0001', 'OD20261120-0001', 'SOFA-OSLO-XAM', 'MAINTENANCE', N'Nhờ kiểm tra khung sofa, hơi kêu khi ngồi, kèm vệ sinh nệm.', '2026-11-27', @tech, '2026-11-27T14:00:00', 'DONE', N'Đã siết lại khung, vệ sinh nệm.', '2026-11-27T15:30:00', '2026-11-25T08:00:00'),
 ('BH20261201-0001', 'OD20261124-0001', 'GA-HAGIANG-XANH', 'ASSEMBLY', N'Cần nhân viên đến lắp 2 ghế ăn.', '2026-12-03', NULL, NULL, 'CANCELLED', NULL, NULL, '2026-12-01T20:00:00'),
 ('BH20261205-0001', 'OD20261129-0001', 'KS-3T-160', 'REPAIR', N'Kệ bị xước một góc khi nhận hàng, nhờ xử lý lại.', '2026-12-07', @tech, '2026-12-29T09:00:00', 'ASSIGNED', NULL, NULL, '2026-12-05T09:00:00'),
 ('BH20261210-0001', 'OD20261124-0001', 'SOFA-OSLO-BE', 'REPAIR', N'Đường may ở tay vịn sofa bị bung chỉ.', '2026-12-12', NULL, NULL, 'NEW', NULL, NULL, '2026-12-10T10:00:00');

INSERT dbo.warranty_claims (code, order_item_id, user_id, type, description, images, service_address, preferred_date, technician_id, scheduled_at, is_paid, fee, status, result_note, completed_at, created_at, updated_at)
SELECT w.code, oi.id, @uid, w.type, w.description, NULL, @addr, w.preferred, w.tech, w.sched, 0, 0, w.status, w.note, w.done, w.at, COALESCE(w.done, w.at)
FROM @wc w
JOIN dbo.orders o ON o.code = w.ocode
JOIN dbo.order_items oi ON oi.order_id = o.id AND oi.sku = w.sku;

COMMIT TRANSACTION;
GO

-- =============================================================
-- Thu cu doi moi: khung gia mau (8 loai)
-- =============================================================
SET XACT_ABORT ON;
BEGIN TRANSACTION;

INSERT dbo.trade_in_types (code, name, price_a, price_b, price_c, price_d, sort_order) VALUES
 ('SOFA', N'Sofa', 3000000, 2000000, 1000000, 200000, 10),
 ('BED', N'Giường', 2500000, 1600000, 800000, 150000, 20),
 ('WARDROBE', N'Tủ quần áo', 2000000, 1300000, 600000, 100000, 30),
 ('DINING_TABLE', N'Bàn ăn', 1500000, 1000000, 500000, 100000, 40),
 ('DESK', N'Bàn làm việc', 1200000, 800000, 400000, 80000, 50),
 ('SHELF', N'Kệ, tủ sách', 800000, 500000, 250000, 50000, 60),
 ('COFFEE_TABLE', N'Bàn trà', 700000, 450000, 200000, 0, 70),
 ('CHAIR', N'Ghế (ăn, làm việc)', 500000, 300000, 150000, 30000, 80);

COMMIT TRANSACTION;
GO


-- =============================================================
-- Dia chi mau (du lieu gia) cua tai khoan User, mac dinh, o Can Tho.
-- De thu thanh toan va form bao hanh F12.
-- =============================================================
INSERT dbo.addresses (user_id, receiver, phone, province, ward, detail, is_default)
SELECT id, N'Nguyễn Văn An', '0900000002', N'Thành phố Cần Thơ', N'Phường Ninh Kiều', N'Số 1 đường mẫu', 1
FROM dbo.users WHERE username = N'User';
GO


-- =============================================================
-- Du lieu mau 20/12 cho cac man hinh con trong
-- (Tu van AI, Bao gia doanh nghiep, Lich hen, Thu cu doi moi).
-- Anh thu cu de trong ([]).
-- =============================================================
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
