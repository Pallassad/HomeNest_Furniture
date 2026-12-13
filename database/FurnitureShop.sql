-- =============================================================
-- HomeNest - FurnitureShop: CAU TRUC CSDL (44 bang, khong du lieu)
-- Chay 1 lan tren SQL Server (SSMS: mo file -> Execute).
-- Sau do chay database/SeedData.sql de co du lieu mau.
-- Script KHONG tu xoa CSDL cu: neu FurnitureShop da ton tai thi dung lai.
-- Muon tao lai tu dau: tu xoa CSDL cu trong SSMS (se mat het du lieu).
-- =============================================================
USE [master]
GO
IF DB_ID(N'FurnitureShop') IS NOT NULL
BEGIN
	RAISERROR(N'CSDL FurnitureShop da ton tai. Script dung lai, khong thay doi gi.', 16, 1);
	SET NOEXEC ON;
END
GO
CREATE DATABASE [FurnitureShop] COLLATE Vietnamese_100_CI_AS
GO
USE [FurnitureShop]
GO
/****** Object:  Table [dbo].[addresses]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[addresses](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[user_id] [bigint] NOT NULL,
	[receiver] [nvarchar](100) NOT NULL,
	[phone] [varchar](15) NOT NULL,
	[province] [nvarchar](100) NOT NULL,
	[ward] [nvarchar](100) NOT NULL,
	[detail] [nvarchar](255) NOT NULL,
	[is_default] [bit] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[ai_messages]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[ai_messages](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[session_id] [bigint] NOT NULL,
	[role] [varchar](10) NOT NULL,
	[content] [nvarchar](max) NOT NULL,
	[suggested_products] [nvarchar](max) NULL,
	[created_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[ai_sessions]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[ai_sessions](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[user_id] [bigint] NOT NULL,
	[title] [nvarchar](200) NOT NULL,
	[space_group] [varchar](12) NOT NULL,
	[area_m2] [decimal](6, 1) NULL,
	[budget] [decimal](18, 0) NULL,
	[style] [nvarchar](50) NULL,
	[people_count] [int] NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[appointments]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[appointments](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[code] [varchar](20) NOT NULL,
	[user_id] [bigint] NULL,
	[type] [varchar](10) NOT NULL,
	[showroom_id] [bigint] NULL,
	[visit_address] [nvarchar](500) NULL,
	[contact_name] [nvarchar](100) NOT NULL,
	[phone] [varchar](15) NOT NULL,
	[space_group] [varchar](12) NULL,
	[scheduled_at] [datetime2](0) NOT NULL,
	[note] [nvarchar](1000) NULL,
	[staff_id] [bigint] NULL,
	[status] [varchar](10) NOT NULL,
	[cancel_reason] [nvarchar](500) NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_appt_code] UNIQUE NONCLUSTERED 
(
	[code] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[banners]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[banners](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[title] [nvarchar](200) NOT NULL,
	[image_url] [varchar](500) NOT NULL,
	[link_url] [varchar](500) NULL,
	[sort_order] [int] NOT NULL,
	[start_at] [datetime2](7) NOT NULL,
	[end_at] [datetime2](7) NULL,
	[is_active] [bit] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[brands]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[brands](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[name] [nvarchar](100) NOT NULL,
	[logo_url] [varchar](500) NULL,
	[description] [nvarchar](1000) NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_brands_name] UNIQUE NONCLUSTERED 
(
	[name] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[cart_items]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[cart_items](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[user_id] [bigint] NOT NULL,
	[variant_id] [bigint] NOT NULL,
	[qty] [int] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_cart_line] UNIQUE NONCLUSTERED 
(
	[user_id] ASC,
	[variant_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[categories]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[categories](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[name] [nvarchar](100) NOT NULL,
	[slug] [varchar](120) NOT NULL,
	[parent_id] [bigint] NULL,
	[sort_order] [int] NOT NULL,
	[status] [varchar](10) NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_categories_slug] UNIQUE NONCLUSTERED 
(
	[slug] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[combo_items]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[combo_items](
	[combo_id] [bigint] NOT NULL,
	[variant_id] [bigint] NOT NULL,
	[qty] [int] NOT NULL,
 CONSTRAINT [pk_combo_items] PRIMARY KEY CLUSTERED 
(
	[combo_id] ASC,
	[variant_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[combos]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[combos](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[name] [nvarchar](200) NOT NULL,
	[slug] [varchar](220) NOT NULL,
	[space_id] [bigint] NOT NULL,
	[area_m2] [decimal](6, 1) NULL,
	[seats] [int] NULL,
	[description] [nvarchar](max) NULL,
	[image_url] [varchar](500) NULL,
	[discount_percent] [decimal](5, 2) NOT NULL,
	[status] [varchar](10) NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_combos_slug] UNIQUE NONCLUSTERED 
(
	[slug] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[coupon_usages]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[coupon_usages](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[coupon_id] [bigint] NOT NULL,
	[user_id] [bigint] NOT NULL,
	[order_id] [bigint] NOT NULL,
	[used_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_cu_coupon_user] UNIQUE NONCLUSTERED 
(
	[coupon_id] ASC,
	[user_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_cu_order] UNIQUE NONCLUSTERED 
(
	[order_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[coupons]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[coupons](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[code] [varchar](30) NOT NULL,
	[description] [nvarchar](255) NULL,
	[type] [varchar](10) NOT NULL,
	[value] [decimal](18, 0) NOT NULL,
	[max_discount] [decimal](18, 0) NULL,
	[min_order] [decimal](18, 0) NOT NULL,
	[start_at] [datetime2](7) NOT NULL,
	[end_at] [datetime2](7) NOT NULL,
	[usage_limit] [int] NOT NULL,
	[used_count] [int] NOT NULL,
	[is_active] [bit] NOT NULL,
	[version] [int] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
	[user_id] [bigint] NULL,
	[source] [varchar](10) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_coupons_code] UNIQUE NONCLUSTERED 
(
	[code] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[event_prizes]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[event_prizes](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[event_id] [bigint] NOT NULL,
	[coupon_id] [bigint] NULL,
	[label] [nvarchar](100) NOT NULL,
	[weight] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[event_spins]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[event_spins](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[event_id] [bigint] NOT NULL,
	[user_id] [bigint] NOT NULL,
	[coupon_id] [bigint] NULL,
	[prize_label] [nvarchar](100) NOT NULL,
	[spun_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_es_event_user] UNIQUE NONCLUSTERED 
(
	[event_id] ASC,
	[user_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[events]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[events](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[title] [nvarchar](200) NOT NULL,
	[description] [nvarchar](1000) NULL,
	[start_at] [datetime2](7) NOT NULL,
	[end_at] [datetime2](7) NOT NULL,
	[is_active] [bit] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[order_items]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[order_items](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[order_id] [bigint] NOT NULL,
	[variant_id] [bigint] NOT NULL,
	[product_name] [nvarchar](200) NOT NULL,
	[variant_desc] [nvarchar](200) NULL,
	[sku] [varchar](50) NOT NULL,
	[unit_price] [decimal](18, 0) NOT NULL,
	[qty] [int] NOT NULL,
	[warranty_months] [int] NOT NULL,
	[line_total]  AS ([unit_price]*[qty]) PERSISTED,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_oi_line] UNIQUE NONCLUSTERED 
(
	[order_id] ASC,
	[variant_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[orders]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[orders](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[code] [varchar](20) NOT NULL,
	[user_id] [bigint] NOT NULL,
	[status] [varchar](20) NOT NULL,
	[payment_method] [varchar](10) NOT NULL,
	[receiver_name] [nvarchar](100) NOT NULL,
	[receiver_phone] [varchar](15) NOT NULL,
	[province] [nvarchar](100) NOT NULL,
	[shipping_address] [nvarchar](500) NOT NULL,
	[shipping_zone_id] [bigint] NULL,
	[coupon_id] [bigint] NULL,
	[subtotal] [decimal](18, 0) NOT NULL,
	[discount] [decimal](18, 0) NOT NULL,
	[shipping_fee] [decimal](18, 0) NOT NULL,
	[total] [decimal](18, 0) NOT NULL,
	[note] [nvarchar](500) NULL,
	[cancel_reason] [nvarchar](500) NULL,
	[delivered_at] [datetime2](7) NULL,
	[version] [int] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
	[return_reason] [nvarchar](500) NULL,
	[shipped_at] [datetime2](7) NULL,
	[tracking_code] [varchar](50) NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_orders_code] UNIQUE NONCLUSTERED 
(
	[code] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[password_reset_tokens]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[password_reset_tokens](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[user_id] [bigint] NOT NULL,
	[token_hash] [char](64) NOT NULL,
	[expires_at] [datetime2](7) NOT NULL,
	[used] [bit] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_prt_token] UNIQUE NONCLUSTERED 
(
	[token_hash] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[payments]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[payments](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[order_id] [bigint] NOT NULL,
	[method] [varchar](10) NOT NULL,
	[amount] [decimal](18, 0) NOT NULL,
	[status] [varchar](10) NOT NULL,
	[txn_ref] [varchar](100) NULL,
	[bank_code] [varchar](20) NULL,
	[raw_response] [nvarchar](max) NULL,
	[paid_at] [datetime2](7) NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[post_products]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[post_products](
	[post_id] [bigint] NOT NULL,
	[product_id] [bigint] NOT NULL,
 CONSTRAINT [pk_post_products] PRIMARY KEY CLUSTERED 
(
	[post_id] ASC,
	[product_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[posts]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[posts](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[author_id] [bigint] NOT NULL,
	[title] [nvarchar](200) NOT NULL,
	[slug] [varchar](220) NOT NULL,
	[thumbnail] [varchar](500) NULL,
	[summary] [nvarchar](500) NULL,
	[content] [nvarchar](max) NOT NULL,
	[space_id] [bigint] NULL,
	[status] [varchar](10) NOT NULL,
	[published_at] [datetime2](7) NULL,
	[view_count] [int] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_posts_slug] UNIQUE NONCLUSTERED 
(
	[slug] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[product_images]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[product_images](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[product_id] [bigint] NOT NULL,
	[url] [varchar](500) NOT NULL,
	[sort_order] [int] NOT NULL,
	[is_primary] [bit] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[product_spaces]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[product_spaces](
	[product_id] [bigint] NOT NULL,
	[space_id] [bigint] NOT NULL,
 CONSTRAINT [pk_product_spaces] PRIMARY KEY CLUSTERED 
(
	[product_id] ASC,
	[space_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[product_variants]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[product_variants](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[product_id] [bigint] NOT NULL,
	[sku] [varchar](50) NOT NULL,
	[color] [nvarchar](50) NULL,
	[material] [nvarchar](100) NULL,
	[price] [decimal](18, 0) NOT NULL,
	[stock] [int] NOT NULL,
	[status] [varchar](10) NOT NULL,
	[version] [int] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
	[length_cm] [int] NULL,
	[width_cm] [int] NULL,
	[height_cm] [int] NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_variants_sku] UNIQUE NONCLUSTERED 
(
	[sku] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[products]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[products](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[category_id] [bigint] NOT NULL,
	[brand_id] [bigint] NULL,
	[name] [nvarchar](200) NOT NULL,
	[slug] [varchar](220) NOT NULL,
	[description] [nvarchar](max) NULL,
	[style] [nvarchar](50) NULL,
	[status] [varchar](10) NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
	[warranty_months] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_products_slug] UNIQUE NONCLUSTERED 
(
	[slug] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[quote_items]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[quote_items](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[quote_id] [bigint] NOT NULL,
	[variant_id] [bigint] NOT NULL,
	[qty] [int] NOT NULL,
	[unit_price] [decimal](18, 0) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_qi_line] UNIQUE NONCLUSTERED 
(
	[quote_id] ASC,
	[variant_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[quote_requests]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[quote_requests](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[code] [varchar](20) NOT NULL,
	[user_id] [bigint] NULL,
	[company_name] [nvarchar](200) NOT NULL,
	[contact_name] [nvarchar](100) NOT NULL,
	[phone] [varchar](15) NOT NULL,
	[email] [varchar](255) NULL,
	[space_group] [varchar](12) NOT NULL,
	[area_m2] [decimal](8, 1) NULL,
	[budget] [decimal](18, 0) NULL,
	[requirement] [nvarchar](max) NOT NULL,
	[status] [varchar](10) NOT NULL,
	[staff_id] [bigint] NULL,
	[quoted_total] [decimal](18, 0) NULL,
	[valid_until] [date] NULL,
	[order_id] [bigint] NULL,
	[appointment_id] [bigint] NULL,
	[access_token] [char](64) NULL,
	[reject_reason] [nvarchar](500) NULL,
	[receiver_name] [nvarchar](100) NULL,
	[receiver_phone] [varchar](15) NULL,
	[province] [nvarchar](100) NULL,
	[shipping_address] [nvarchar](400) NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_qr_code] UNIQUE NONCLUSTERED 
(
	[code] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[rental_items]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[rental_items](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[rental_id] [bigint] NOT NULL,
	[variant_id] [bigint] NOT NULL,
	[product_name] [nvarchar](200) NOT NULL,
	[variant_desc] [nvarchar](200) NULL,
	[sku] [varchar](50) NOT NULL,
	[monthly_price] [decimal](18, 0) NOT NULL,
	[deposit] [decimal](18, 0) NOT NULL,
	[qty] [int] NOT NULL,
	[line_monthly]  AS ([monthly_price]*[qty]) PERSISTED,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_ri_line] UNIQUE NONCLUSTERED 
(
	[rental_id] ASC,
	[variant_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[rental_variants]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[rental_variants](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[variant_id] [bigint] NOT NULL,
	[monthly_price] [decimal](18, 0) NOT NULL,
	[deposit] [decimal](18, 0) NOT NULL,
	[min_months] [int] NOT NULL,
	[total_qty] [int] NOT NULL,
	[available_qty] [int] NOT NULL,
	[status] [varchar](10) NOT NULL,
	[version] [int] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_rv_variant] UNIQUE NONCLUSTERED 
(
	[variant_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[rentals]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[rentals](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[code] [varchar](20) NOT NULL,
	[user_id] [bigint] NOT NULL,
	[status] [varchar](20) NOT NULL,
	[receiver_name] [nvarchar](100) NOT NULL,
	[receiver_phone] [varchar](15) NOT NULL,
	[province] [nvarchar](100) NOT NULL,
	[shipping_address] [nvarchar](500) NOT NULL,
	[shipping_zone_id] [bigint] NULL,
	[start_date] [date] NOT NULL,
	[months] [int] NOT NULL,
	[end_date] [date] NOT NULL,
	[rent_total] [decimal](18, 0) NOT NULL,
	[deposit_total] [decimal](18, 0) NOT NULL,
	[shipping_fee] [decimal](18, 0) NOT NULL,
	[total] [decimal](18, 0) NOT NULL,
	[damage_fee] [decimal](18, 0) NOT NULL,
	[deposit_refund] [decimal](18, 0) NULL,
	[note] [nvarchar](500) NULL,
	[cancel_reason] [nvarchar](500) NULL,
	[paid_at] [datetime2](7) NULL,
	[delivered_at] [datetime2](7) NULL,
	[returned_at] [datetime2](7) NULL,
	[version] [int] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_rentals_code] UNIQUE NONCLUSTERED 
(
	[code] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[reviews]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[reviews](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[user_id] [bigint] NOT NULL,
	[order_item_id] [bigint] NOT NULL,
	[rating] [tinyint] NOT NULL,
	[content] [nvarchar](2000) NULL,
	[images] [nvarchar](max) NULL,
	[status] [varchar](10) NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_reviews_item] UNIQUE NONCLUSTERED 
(
	[order_item_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[shipping_zone_provinces]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[shipping_zone_provinces](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[zone_id] [bigint] NOT NULL,
	[province] [nvarchar](100) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_szp_province] UNIQUE NONCLUSTERED 
(
	[province] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[shipping_zones]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[shipping_zones](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[name] [nvarchar](100) NOT NULL,
	[fee] [decimal](18, 0) NOT NULL,
	[free_ship_min] [decimal](18, 0) NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[showrooms]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[showrooms](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[name] [nvarchar](150) NOT NULL,
	[province] [nvarchar](100) NOT NULL,
	[address] [nvarchar](255) NOT NULL,
	[phone] [varchar](15) NOT NULL,
	[open_time] [time](0) NOT NULL,
	[close_time] [time](0) NOT NULL,
	[map_url] [varchar](500) NULL,
	[image_url] [varchar](500) NULL,
	[status] [varchar](10) NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_showrooms_name] UNIQUE NONCLUSTERED 
(
	[name] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[spaces]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[spaces](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[name] [nvarchar](100) NOT NULL,
	[slug] [varchar](120) NOT NULL,
	[space_group] [varchar](12) NOT NULL,
	[image_url] [varchar](500) NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_spaces_slug] UNIQUE NONCLUSTERED 
(
	[slug] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[stock_receipt_items]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[stock_receipt_items](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[receipt_id] [bigint] NOT NULL,
	[variant_id] [bigint] NOT NULL,
	[qty] [int] NOT NULL,
	[unit_cost] [decimal](18, 0) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_sri_line] UNIQUE NONCLUSTERED 
(
	[receipt_id] ASC,
	[variant_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[stock_receipts]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[stock_receipts](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[code] [varchar](20) NOT NULL,
	[supplier_id] [bigint] NOT NULL,
	[created_by] [bigint] NOT NULL,
	[status] [varchar](10) NOT NULL,
	[note] [nvarchar](500) NULL,
	[confirmed_at] [datetime2](7) NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_receipts_code] UNIQUE NONCLUSTERED 
(
	[code] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[suppliers]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[suppliers](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[name] [nvarchar](150) NOT NULL,
	[contact_name] [nvarchar](100) NULL,
	[phone] [varchar](15) NULL,
	[email] [varchar](255) NULL,
	[address] [nvarchar](255) NULL,
	[status] [varchar](10) NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_suppliers_name] UNIQUE NONCLUSTERED 
(
	[name] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[trade_in_requests] ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[trade_in_requests](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[code] [varchar](20) NOT NULL,
	[user_id] [bigint] NOT NULL,
	[description] [nvarchar](1000) NOT NULL,
	[images] [nvarchar](max) NOT NULL,
	[phone] [varchar](15) NOT NULL,
	[method] [varchar](10) NOT NULL,
	[showroom_id] [bigint] NULL,
	[pickup_address] [nvarchar](500) NULL,
	[type_id] [bigint] NULL,
	[grade] [char](1) NULL,
	[classified_by] [varchar](10) NULL,
	[ai_note] [nvarchar](500) NULL,
	[est_price] [decimal](18, 0) NULL,
	[scheduled_at] [datetime2](0) NULL,
	[staff_id] [bigint] NULL,
	[final_type_id] [bigint] NULL,
	[final_grade] [char](1) NULL,
	[final_price] [decimal](18, 0) NULL,
	[inspect_note] [nvarchar](500) NULL,
	[coupon_id] [bigint] NULL,
	[status] [varchar](12) NOT NULL,
	[reason] [nvarchar](500) NULL,
	[version] [int] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_tir_code] UNIQUE NONCLUSTERED 
(
	[code] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[trade_in_types] ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[trade_in_types](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[code] [varchar](20) NOT NULL,
	[name] [nvarchar](100) NOT NULL,
	[price_a] [decimal](18, 0) NOT NULL,
	[price_b] [decimal](18, 0) NOT NULL,
	[price_c] [decimal](18, 0) NOT NULL,
	[price_d] [decimal](18, 0) NOT NULL,
	[sort_order] [int] NOT NULL,
	[is_active] [bit] NOT NULL,
	[version] [int] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_tit_code] UNIQUE NONCLUSTERED 
(
	[code] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[used_items] ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[used_items](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[request_id] [bigint] NOT NULL,
	[status] [varchar](12) NOT NULL,
	[cost] [decimal](18, 0) NULL,
	[disposal_price] [decimal](18, 0) NULL,
	[note] [nvarchar](500) NULL,
	[received_at] [datetime2](0) NOT NULL,
	[closed_at] [datetime2](0) NULL,
	[version] [int] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_ui_request] UNIQUE NONCLUSTERED 
(
	[request_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[users]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[users](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[username] [varchar](50) NOT NULL,
	[email] [varchar](255) NOT NULL,
	[password_hash] [char](60) NOT NULL,
	[full_name] [nvarchar](100) NOT NULL,
	[phone] [varchar](15) NULL,
	[role] [varchar](10) NOT NULL,
	[status] [varchar](10) NOT NULL,
	[last_login_at] [datetime2](7) NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_users_email] UNIQUE NONCLUSTERED 
(
	[email] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_users_username] UNIQUE NONCLUSTERED 
(
	[username] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[warranty_claims]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[warranty_claims](
	[id] [bigint] IDENTITY(1,1) NOT NULL,
	[code] [varchar](20) NOT NULL,
	[order_item_id] [bigint] NOT NULL,
	[user_id] [bigint] NOT NULL,
	[type] [varchar](12) NOT NULL,
	[description] [nvarchar](2000) NOT NULL,
	[images] [nvarchar](max) NULL,
	[service_address] [nvarchar](500) NOT NULL,
	[preferred_date] [date] NULL,
	[technician_id] [bigint] NULL,
	[scheduled_at] [datetime2](0) NULL,
	[is_paid] [bit] NOT NULL,
	[fee] [decimal](18, 0) NOT NULL,
	[status] [varchar](12) NOT NULL,
	[result_note] [nvarchar](1000) NULL,
	[completed_at] [datetime2](7) NULL,
	[created_at] [datetime2](7) NOT NULL,
	[updated_at] [datetime2](7) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [uq_wc_code] UNIQUE NONCLUSTERED 
(
	[code] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[wishlists]    Script Date: 10/12/2026 5:02:16 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[wishlists](
	[user_id] [bigint] NOT NULL,
	[product_id] [bigint] NOT NULL,
	[created_at] [datetime2](7) NOT NULL,
 CONSTRAINT [pk_wishlists] PRIMARY KEY CLUSTERED 
(
	[user_id] ASC,
	[product_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Index [ux_addresses_default]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE UNIQUE NONCLUSTERED INDEX [ux_addresses_default] ON [dbo].[addresses]
(
	[user_id] ASC
)
WHERE ([is_default]=(1))
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_aim_session]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_aim_session] ON [dbo].[ai_messages]
(
	[session_id] ASC,
	[created_at] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [ix_appt_time]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_appt_time] ON [dbo].[appointments]
(
	[scheduled_at] ASC,
	[status] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ux_appt_staff_time]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE UNIQUE NONCLUSTERED INDEX [ux_appt_staff_time] ON [dbo].[appointments]
(
	[staff_id] ASC,
	[scheduled_at] ASC
)
WHERE ([status]='CONFIRMED')
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_coupons_user]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_coupons_user] ON [dbo].[coupons]
(
	[user_id] ASC
)
WHERE ([user_id] IS NOT NULL)
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_order_items_order]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_order_items_order] ON [dbo].[order_items]
(
	[order_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [ix_orders_status]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_orders_status] ON [dbo].[orders]
(
	[status] ASC,
	[created_at] DESC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_orders_user]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_orders_user] ON [dbo].[orders]
(
	[user_id] ASC,
	[created_at] DESC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ux_payments_success]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE UNIQUE NONCLUSTERED INDEX [ux_payments_success] ON [dbo].[payments]
(
	[order_id] ASC
)
WHERE ([status]='SUCCESS')
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [ux_payments_txn]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE UNIQUE NONCLUSTERED INDEX [ux_payments_txn] ON [dbo].[payments]
(
	[txn_ref] ASC
)
WHERE ([txn_ref] IS NOT NULL)
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [ix_posts_status]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_posts_status] ON [dbo].[posts]
(
	[status] ASC,
	[published_at] DESC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ux_images_primary]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE UNIQUE NONCLUSTERED INDEX [ux_images_primary] ON [dbo].[product_images]
(
	[product_id] ASC
)
WHERE ([is_primary]=(1))
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_ps_space]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_ps_space] ON [dbo].[product_spaces]
(
	[space_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [ix_variants_product]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_variants_product] ON [dbo].[product_variants]
(
	[product_id] ASC,
	[status] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [ix_products_category]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_products_category] ON [dbo].[products]
(
	[category_id] ASC,
	[status] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ux_qr_order]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE UNIQUE NONCLUSTERED INDEX [ux_qr_order] ON [dbo].[quote_requests]
(
	[order_id] ASC
)
WHERE ([order_id] IS NOT NULL)
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [ix_rentals_status]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_rentals_status] ON [dbo].[rentals]
(
	[status] ASC,
	[end_date] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_rentals_user]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_rentals_user] ON [dbo].[rentals]
(
	[user_id] ASC,
	[created_at] DESC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [ux_zones_name]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE UNIQUE NONCLUSTERED INDEX [ux_zones_name] ON [dbo].[shipping_zones]
(
	[name] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [ix_wc_status]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_wc_status] ON [dbo].[warranty_claims]
(
	[status] ASC,
	[created_at] DESC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_wc_tech]    Script Date: 10/12/2026 5:02:16 CH ******/
CREATE NONCLUSTERED INDEX [ix_wc_tech] ON [dbo].[warranty_claims]
(
	[technician_id] ASC,
	[scheduled_at] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ux_wc_open] ******/
CREATE UNIQUE NONCLUSTERED INDEX [ux_wc_open] ON [dbo].[warranty_claims]
(
	[order_item_id] ASC
)
WHERE ([status] IN ('NEW','ASSIGNED','IN_PROGRESS'))
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ux_qr_appt] ******/
CREATE UNIQUE NONCLUSTERED INDEX [ux_qr_appt] ON [dbo].[quote_requests]
(
	[appointment_id] ASC
)
WHERE ([appointment_id] IS NOT NULL)
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_qr_status] ******/
CREATE NONCLUSTERED INDEX [ix_qr_status] ON [dbo].[quote_requests]
(
	[status] ASC,
	[valid_until] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_qr_user] ******/
CREATE NONCLUSTERED INDEX [ix_qr_user] ON [dbo].[quote_requests]
(
	[user_id] ASC
)
WHERE ([user_id] IS NOT NULL)
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ux_tir_coupon] ******/
CREATE UNIQUE NONCLUSTERED INDEX [ux_tir_coupon] ON [dbo].[trade_in_requests]
(
	[coupon_id] ASC
)
WHERE ([coupon_id] IS NOT NULL)
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_tir_user] ******/
CREATE NONCLUSTERED INDEX [ix_tir_user] ON [dbo].[trade_in_requests]
(
	[user_id] ASC,
	[created_at] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_tir_status] ******/
CREATE NONCLUSTERED INDEX [ix_tir_status] ON [dbo].[trade_in_requests]
(
	[status] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_tir_staff] ******/
CREATE NONCLUSTERED INDEX [ix_tir_staff] ON [dbo].[trade_in_requests]
(
	[staff_id] ASC,
	[scheduled_at] ASC
)
WHERE ([status]='SCHEDULED')
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [ix_ui_status] ******/
CREATE NONCLUSTERED INDEX [ix_ui_status] ON [dbo].[used_items]
(
	[status] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
ALTER TABLE [dbo].[addresses] ADD  DEFAULT ((0)) FOR [is_default]
GO
ALTER TABLE [dbo].[addresses] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[addresses] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[ai_messages] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[ai_sessions] ADD  DEFAULT (N'Phiên tư vấn mới') FOR [title]
GO
ALTER TABLE [dbo].[ai_sessions] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[ai_sessions] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[appointments] ADD  DEFAULT ('PENDING') FOR [status]
GO
ALTER TABLE [dbo].[appointments] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[appointments] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[banners] ADD  DEFAULT ((0)) FOR [sort_order]
GO
ALTER TABLE [dbo].[banners] ADD  DEFAULT (sysdatetime()) FOR [start_at]
GO
ALTER TABLE [dbo].[banners] ADD  DEFAULT ((1)) FOR [is_active]
GO
ALTER TABLE [dbo].[banners] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[banners] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[brands] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[brands] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[cart_items] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[cart_items] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[categories] ADD  DEFAULT ((0)) FOR [sort_order]
GO
ALTER TABLE [dbo].[categories] ADD  DEFAULT ('ACTIVE') FOR [status]
GO
ALTER TABLE [dbo].[categories] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[categories] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[combos] ADD  DEFAULT ((0)) FOR [discount_percent]
GO
ALTER TABLE [dbo].[combos] ADD  DEFAULT ('ACTIVE') FOR [status]
GO
ALTER TABLE [dbo].[combos] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[combos] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[coupon_usages] ADD  DEFAULT (sysdatetime()) FOR [used_at]
GO
ALTER TABLE [dbo].[coupons] ADD  DEFAULT ((0)) FOR [min_order]
GO
ALTER TABLE [dbo].[coupons] ADD  DEFAULT ((0)) FOR [used_count]
GO
ALTER TABLE [dbo].[coupons] ADD  DEFAULT ((1)) FOR [is_active]
GO
ALTER TABLE [dbo].[coupons] ADD  DEFAULT ((0)) FOR [version]
GO
ALTER TABLE [dbo].[coupons] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[coupons] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[event_prizes] ADD  DEFAULT ((10)) FOR [weight]
GO
ALTER TABLE [dbo].[event_spins] ADD  DEFAULT (sysdatetime()) FOR [spun_at]
GO
ALTER TABLE [dbo].[events] ADD  DEFAULT ((1)) FOR [is_active]
GO
ALTER TABLE [dbo].[events] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[events] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[orders] ADD  DEFAULT ('PENDING') FOR [status]
GO
ALTER TABLE [dbo].[orders] ADD  DEFAULT ((0)) FOR [discount]
GO
ALTER TABLE [dbo].[orders] ADD  DEFAULT ((0)) FOR [shipping_fee]
GO
ALTER TABLE [dbo].[orders] ADD  DEFAULT ((0)) FOR [version]
GO
ALTER TABLE [dbo].[orders] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[orders] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[password_reset_tokens] ADD  DEFAULT ((0)) FOR [used]
GO
ALTER TABLE [dbo].[password_reset_tokens] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[payments] ADD  DEFAULT ('PENDING') FOR [status]
GO
ALTER TABLE [dbo].[payments] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[payments] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[posts] ADD  DEFAULT ('DRAFT') FOR [status]
GO
ALTER TABLE [dbo].[posts] ADD  DEFAULT ((0)) FOR [view_count]
GO
ALTER TABLE [dbo].[posts] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[posts] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[product_images] ADD  DEFAULT ((0)) FOR [sort_order]
GO
ALTER TABLE [dbo].[product_images] ADD  DEFAULT ((0)) FOR [is_primary]
GO
ALTER TABLE [dbo].[product_images] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[product_variants] ADD  DEFAULT ((0)) FOR [stock]
GO
ALTER TABLE [dbo].[product_variants] ADD  DEFAULT ('ACTIVE') FOR [status]
GO
ALTER TABLE [dbo].[product_variants] ADD  DEFAULT ((0)) FOR [version]
GO
ALTER TABLE [dbo].[product_variants] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[product_variants] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[products] ADD  DEFAULT ('ACTIVE') FOR [status]
GO
ALTER TABLE [dbo].[products] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[products] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[products] ADD  CONSTRAINT [df_products_warranty]  DEFAULT ((12)) FOR [warranty_months]
GO
ALTER TABLE [dbo].[quote_requests] ADD  DEFAULT ('NEW') FOR [status]
GO
ALTER TABLE [dbo].[quote_requests] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[quote_requests] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[rental_items] ADD  DEFAULT ((0)) FOR [deposit]
GO
ALTER TABLE [dbo].[rental_variants] ADD  DEFAULT ((0)) FOR [deposit]
GO
ALTER TABLE [dbo].[rental_variants] ADD  DEFAULT ((1)) FOR [min_months]
GO
ALTER TABLE [dbo].[rental_variants] ADD  DEFAULT ((0)) FOR [total_qty]
GO
ALTER TABLE [dbo].[rental_variants] ADD  DEFAULT ((0)) FOR [available_qty]
GO
ALTER TABLE [dbo].[rental_variants] ADD  DEFAULT ('ACTIVE') FOR [status]
GO
ALTER TABLE [dbo].[rental_variants] ADD  DEFAULT ((0)) FOR [version]
GO
ALTER TABLE [dbo].[rental_variants] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[rental_variants] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[rentals] ADD  DEFAULT ('PENDING') FOR [status]
GO
ALTER TABLE [dbo].[rentals] ADD  DEFAULT ((0)) FOR [deposit_total]
GO
ALTER TABLE [dbo].[rentals] ADD  DEFAULT ((0)) FOR [shipping_fee]
GO
ALTER TABLE [dbo].[rentals] ADD  DEFAULT ((0)) FOR [damage_fee]
GO
ALTER TABLE [dbo].[rentals] ADD  DEFAULT ((0)) FOR [version]
GO
ALTER TABLE [dbo].[rentals] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[rentals] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[reviews] ADD  DEFAULT ('VISIBLE') FOR [status]
GO
ALTER TABLE [dbo].[reviews] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[reviews] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[shipping_zones] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[shipping_zones] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[showrooms] ADD  DEFAULT ('08:30') FOR [open_time]
GO
ALTER TABLE [dbo].[showrooms] ADD  DEFAULT ('21:00') FOR [close_time]
GO
ALTER TABLE [dbo].[showrooms] ADD  DEFAULT ('ACTIVE') FOR [status]
GO
ALTER TABLE [dbo].[showrooms] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[showrooms] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[spaces] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[spaces] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[stock_receipts] ADD  DEFAULT ('DRAFT') FOR [status]
GO
ALTER TABLE [dbo].[stock_receipts] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[stock_receipts] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[suppliers] ADD  DEFAULT ('ACTIVE') FOR [status]
GO
ALTER TABLE [dbo].[suppliers] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[suppliers] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[users] ADD  DEFAULT ('CUSTOMER') FOR [role]
GO
ALTER TABLE [dbo].[users] ADD  DEFAULT ('ACTIVE') FOR [status]
GO
ALTER TABLE [dbo].[users] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[users] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[warranty_claims] ADD  DEFAULT ((0)) FOR [is_paid]
GO
ALTER TABLE [dbo].[warranty_claims] ADD  DEFAULT ((0)) FOR [fee]
GO
ALTER TABLE [dbo].[warranty_claims] ADD  DEFAULT ('NEW') FOR [status]
GO
ALTER TABLE [dbo].[warranty_claims] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[warranty_claims] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[wishlists] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[coupons] ADD  CONSTRAINT [df_coupons_source] DEFAULT ('MANUAL') FOR [source]
GO
ALTER TABLE [dbo].[trade_in_requests] ADD  DEFAULT ((0)) FOR [version]
GO
ALTER TABLE [dbo].[trade_in_requests] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[trade_in_requests] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[trade_in_types] ADD  DEFAULT ((0)) FOR [version]
GO
ALTER TABLE [dbo].[trade_in_types] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[trade_in_types] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[used_items] ADD  DEFAULT ((0)) FOR [version]
GO
ALTER TABLE [dbo].[used_items] ADD  DEFAULT (sysdatetime()) FOR [created_at]
GO
ALTER TABLE [dbo].[used_items] ADD  DEFAULT (sysdatetime()) FOR [updated_at]
GO
ALTER TABLE [dbo].[trade_in_requests] ADD  DEFAULT ('NEW') FOR [status]
GO
ALTER TABLE [dbo].[trade_in_types] ADD  DEFAULT ((0)) FOR [sort_order]
GO
ALTER TABLE [dbo].[trade_in_types] ADD  DEFAULT ((1)) FOR [is_active]
GO
ALTER TABLE [dbo].[used_items] ADD  DEFAULT ('CHECKING') FOR [status]
GO
ALTER TABLE [dbo].[used_items] ADD  DEFAULT (sysdatetime()) FOR [received_at]
GO
ALTER TABLE [dbo].[addresses]  WITH CHECK ADD  CONSTRAINT [fk_addresses_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[addresses] CHECK CONSTRAINT [fk_addresses_user]
GO
ALTER TABLE [dbo].[ai_messages]  WITH CHECK ADD  CONSTRAINT [fk_aim_session] FOREIGN KEY([session_id])
REFERENCES [dbo].[ai_sessions] ([id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[ai_messages] CHECK CONSTRAINT [fk_aim_session]
GO
ALTER TABLE [dbo].[ai_sessions]  WITH CHECK ADD  CONSTRAINT [fk_ais_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[ai_sessions] CHECK CONSTRAINT [fk_ais_user]
GO
ALTER TABLE [dbo].[appointments]  WITH CHECK ADD  CONSTRAINT [fk_appt_showroom] FOREIGN KEY([showroom_id])
REFERENCES [dbo].[showrooms] ([id])
GO
ALTER TABLE [dbo].[appointments] CHECK CONSTRAINT [fk_appt_showroom]
GO
ALTER TABLE [dbo].[appointments]  WITH CHECK ADD  CONSTRAINT [fk_appt_staff] FOREIGN KEY([staff_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[appointments] CHECK CONSTRAINT [fk_appt_staff]
GO
ALTER TABLE [dbo].[appointments]  WITH CHECK ADD  CONSTRAINT [fk_appt_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[appointments] CHECK CONSTRAINT [fk_appt_user]
GO
ALTER TABLE [dbo].[cart_items]  WITH CHECK ADD  CONSTRAINT [fk_cart_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[cart_items] CHECK CONSTRAINT [fk_cart_user]
GO
ALTER TABLE [dbo].[cart_items]  WITH CHECK ADD  CONSTRAINT [fk_cart_variant] FOREIGN KEY([variant_id])
REFERENCES [dbo].[product_variants] ([id])
GO
ALTER TABLE [dbo].[cart_items] CHECK CONSTRAINT [fk_cart_variant]
GO
ALTER TABLE [dbo].[categories]  WITH CHECK ADD  CONSTRAINT [fk_categories_parent] FOREIGN KEY([parent_id])
REFERENCES [dbo].[categories] ([id])
GO
ALTER TABLE [dbo].[categories] CHECK CONSTRAINT [fk_categories_parent]
GO
ALTER TABLE [dbo].[combo_items]  WITH CHECK ADD  CONSTRAINT [fk_ci_combo] FOREIGN KEY([combo_id])
REFERENCES [dbo].[combos] ([id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[combo_items] CHECK CONSTRAINT [fk_ci_combo]
GO
ALTER TABLE [dbo].[combo_items]  WITH CHECK ADD  CONSTRAINT [fk_ci_variant] FOREIGN KEY([variant_id])
REFERENCES [dbo].[product_variants] ([id])
GO
ALTER TABLE [dbo].[combo_items] CHECK CONSTRAINT [fk_ci_variant]
GO
ALTER TABLE [dbo].[combos]  WITH CHECK ADD  CONSTRAINT [fk_combos_space] FOREIGN KEY([space_id])
REFERENCES [dbo].[spaces] ([id])
GO
ALTER TABLE [dbo].[combos] CHECK CONSTRAINT [fk_combos_space]
GO
ALTER TABLE [dbo].[coupon_usages]  WITH CHECK ADD  CONSTRAINT [fk_cu_coupon] FOREIGN KEY([coupon_id])
REFERENCES [dbo].[coupons] ([id])
GO
ALTER TABLE [dbo].[coupon_usages] CHECK CONSTRAINT [fk_cu_coupon]
GO
ALTER TABLE [dbo].[coupon_usages]  WITH CHECK ADD  CONSTRAINT [fk_cu_order] FOREIGN KEY([order_id])
REFERENCES [dbo].[orders] ([id])
GO
ALTER TABLE [dbo].[coupon_usages] CHECK CONSTRAINT [fk_cu_order]
GO
ALTER TABLE [dbo].[coupon_usages]  WITH CHECK ADD  CONSTRAINT [fk_cu_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[coupon_usages] CHECK CONSTRAINT [fk_cu_user]
GO
ALTER TABLE [dbo].[coupons]  WITH CHECK ADD  CONSTRAINT [fk_coupons_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[coupons] CHECK CONSTRAINT [fk_coupons_user]
GO
ALTER TABLE [dbo].[event_prizes]  WITH CHECK ADD  CONSTRAINT [fk_ep_coupon] FOREIGN KEY([coupon_id])
REFERENCES [dbo].[coupons] ([id])
GO
ALTER TABLE [dbo].[event_prizes] CHECK CONSTRAINT [fk_ep_coupon]
GO
ALTER TABLE [dbo].[event_prizes]  WITH CHECK ADD  CONSTRAINT [fk_ep_event] FOREIGN KEY([event_id])
REFERENCES [dbo].[events] ([id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[event_prizes] CHECK CONSTRAINT [fk_ep_event]
GO
ALTER TABLE [dbo].[event_spins]  WITH CHECK ADD  CONSTRAINT [fk_es_coupon] FOREIGN KEY([coupon_id])
REFERENCES [dbo].[coupons] ([id])
GO
ALTER TABLE [dbo].[event_spins] CHECK CONSTRAINT [fk_es_coupon]
GO
ALTER TABLE [dbo].[event_spins]  WITH CHECK ADD  CONSTRAINT [fk_es_event] FOREIGN KEY([event_id])
REFERENCES [dbo].[events] ([id])
GO
ALTER TABLE [dbo].[event_spins] CHECK CONSTRAINT [fk_es_event]
GO
ALTER TABLE [dbo].[event_spins]  WITH CHECK ADD  CONSTRAINT [fk_es_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[event_spins] CHECK CONSTRAINT [fk_es_user]
GO
ALTER TABLE [dbo].[order_items]  WITH CHECK ADD  CONSTRAINT [fk_oi_order] FOREIGN KEY([order_id])
REFERENCES [dbo].[orders] ([id])
GO
ALTER TABLE [dbo].[order_items] CHECK CONSTRAINT [fk_oi_order]
GO
ALTER TABLE [dbo].[order_items]  WITH CHECK ADD  CONSTRAINT [fk_oi_variant] FOREIGN KEY([variant_id])
REFERENCES [dbo].[product_variants] ([id])
GO
ALTER TABLE [dbo].[order_items] CHECK CONSTRAINT [fk_oi_variant]
GO
ALTER TABLE [dbo].[orders]  WITH CHECK ADD  CONSTRAINT [fk_orders_coupon] FOREIGN KEY([coupon_id])
REFERENCES [dbo].[coupons] ([id])
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [fk_orders_coupon]
GO
ALTER TABLE [dbo].[orders]  WITH CHECK ADD  CONSTRAINT [fk_orders_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [fk_orders_user]
GO
ALTER TABLE [dbo].[orders]  WITH CHECK ADD  CONSTRAINT [fk_orders_zone] FOREIGN KEY([shipping_zone_id])
REFERENCES [dbo].[shipping_zones] ([id])
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [fk_orders_zone]
GO
ALTER TABLE [dbo].[password_reset_tokens]  WITH CHECK ADD  CONSTRAINT [fk_prt_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[password_reset_tokens] CHECK CONSTRAINT [fk_prt_user]
GO
ALTER TABLE [dbo].[payments]  WITH CHECK ADD  CONSTRAINT [fk_payments_order] FOREIGN KEY([order_id])
REFERENCES [dbo].[orders] ([id])
GO
ALTER TABLE [dbo].[payments] CHECK CONSTRAINT [fk_payments_order]
GO
ALTER TABLE [dbo].[post_products]  WITH CHECK ADD  CONSTRAINT [fk_pp_post] FOREIGN KEY([post_id])
REFERENCES [dbo].[posts] ([id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[post_products] CHECK CONSTRAINT [fk_pp_post]
GO
ALTER TABLE [dbo].[post_products]  WITH CHECK ADD  CONSTRAINT [fk_pp_product] FOREIGN KEY([product_id])
REFERENCES [dbo].[products] ([id])
GO
ALTER TABLE [dbo].[post_products] CHECK CONSTRAINT [fk_pp_product]
GO
ALTER TABLE [dbo].[posts]  WITH CHECK ADD  CONSTRAINT [fk_posts_author] FOREIGN KEY([author_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[posts] CHECK CONSTRAINT [fk_posts_author]
GO
ALTER TABLE [dbo].[posts]  WITH CHECK ADD  CONSTRAINT [fk_posts_space] FOREIGN KEY([space_id])
REFERENCES [dbo].[spaces] ([id])
GO
ALTER TABLE [dbo].[posts] CHECK CONSTRAINT [fk_posts_space]
GO
ALTER TABLE [dbo].[product_images]  WITH CHECK ADD  CONSTRAINT [fk_images_product] FOREIGN KEY([product_id])
REFERENCES [dbo].[products] ([id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[product_images] CHECK CONSTRAINT [fk_images_product]
GO
ALTER TABLE [dbo].[product_spaces]  WITH CHECK ADD  CONSTRAINT [fk_ps_product] FOREIGN KEY([product_id])
REFERENCES [dbo].[products] ([id])
GO
ALTER TABLE [dbo].[product_spaces] CHECK CONSTRAINT [fk_ps_product]
GO
ALTER TABLE [dbo].[product_spaces]  WITH CHECK ADD  CONSTRAINT [fk_ps_space] FOREIGN KEY([space_id])
REFERENCES [dbo].[spaces] ([id])
GO
ALTER TABLE [dbo].[product_spaces] CHECK CONSTRAINT [fk_ps_space]
GO
ALTER TABLE [dbo].[product_variants]  WITH CHECK ADD  CONSTRAINT [fk_variants_product] FOREIGN KEY([product_id])
REFERENCES [dbo].[products] ([id])
GO
ALTER TABLE [dbo].[product_variants] CHECK CONSTRAINT [fk_variants_product]
GO
ALTER TABLE [dbo].[products]  WITH CHECK ADD  CONSTRAINT [fk_products_brand] FOREIGN KEY([brand_id])
REFERENCES [dbo].[brands] ([id])
GO
ALTER TABLE [dbo].[products] CHECK CONSTRAINT [fk_products_brand]
GO
ALTER TABLE [dbo].[products]  WITH CHECK ADD  CONSTRAINT [fk_products_category] FOREIGN KEY([category_id])
REFERENCES [dbo].[categories] ([id])
GO
ALTER TABLE [dbo].[products] CHECK CONSTRAINT [fk_products_category]
GO
ALTER TABLE [dbo].[quote_items]  WITH CHECK ADD  CONSTRAINT [fk_qi_quote] FOREIGN KEY([quote_id])
REFERENCES [dbo].[quote_requests] ([id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[quote_items] CHECK CONSTRAINT [fk_qi_quote]
GO
ALTER TABLE [dbo].[quote_items]  WITH CHECK ADD  CONSTRAINT [fk_qi_variant] FOREIGN KEY([variant_id])
REFERENCES [dbo].[product_variants] ([id])
GO
ALTER TABLE [dbo].[quote_items] CHECK CONSTRAINT [fk_qi_variant]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [fk_qr_order] FOREIGN KEY([order_id])
REFERENCES [dbo].[orders] ([id])
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [fk_qr_order]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [fk_qr_staff] FOREIGN KEY([staff_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [fk_qr_staff]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [fk_qr_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [fk_qr_appt] FOREIGN KEY([appointment_id])
REFERENCES [dbo].[appointments] ([id])
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [fk_qr_appt]
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [fk_qr_user]
GO
ALTER TABLE [dbo].[rental_items]  WITH CHECK ADD  CONSTRAINT [fk_ri_rental] FOREIGN KEY([rental_id])
REFERENCES [dbo].[rentals] ([id])
GO
ALTER TABLE [dbo].[rental_items] CHECK CONSTRAINT [fk_ri_rental]
GO
ALTER TABLE [dbo].[rental_items]  WITH CHECK ADD  CONSTRAINT [fk_ri_variant] FOREIGN KEY([variant_id])
REFERENCES [dbo].[product_variants] ([id])
GO
ALTER TABLE [dbo].[rental_items] CHECK CONSTRAINT [fk_ri_variant]
GO
ALTER TABLE [dbo].[rental_variants]  WITH CHECK ADD  CONSTRAINT [fk_rv_variant] FOREIGN KEY([variant_id])
REFERENCES [dbo].[product_variants] ([id])
GO
ALTER TABLE [dbo].[rental_variants] CHECK CONSTRAINT [fk_rv_variant]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [fk_rentals_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [fk_rentals_user]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [fk_rentals_zone] FOREIGN KEY([shipping_zone_id])
REFERENCES [dbo].[shipping_zones] ([id])
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [fk_rentals_zone]
GO
ALTER TABLE [dbo].[reviews]  WITH CHECK ADD  CONSTRAINT [fk_reviews_item] FOREIGN KEY([order_item_id])
REFERENCES [dbo].[order_items] ([id])
GO
ALTER TABLE [dbo].[reviews] CHECK CONSTRAINT [fk_reviews_item]
GO
ALTER TABLE [dbo].[reviews]  WITH CHECK ADD  CONSTRAINT [fk_reviews_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[reviews] CHECK CONSTRAINT [fk_reviews_user]
GO
ALTER TABLE [dbo].[shipping_zone_provinces]  WITH CHECK ADD  CONSTRAINT [fk_szp_zone] FOREIGN KEY([zone_id])
REFERENCES [dbo].[shipping_zones] ([id])
GO
ALTER TABLE [dbo].[shipping_zone_provinces] CHECK CONSTRAINT [fk_szp_zone]
GO
ALTER TABLE [dbo].[stock_receipt_items]  WITH CHECK ADD  CONSTRAINT [fk_sri_receipt] FOREIGN KEY([receipt_id])
REFERENCES [dbo].[stock_receipts] ([id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[stock_receipt_items] CHECK CONSTRAINT [fk_sri_receipt]
GO
ALTER TABLE [dbo].[stock_receipt_items]  WITH CHECK ADD  CONSTRAINT [fk_sri_variant] FOREIGN KEY([variant_id])
REFERENCES [dbo].[product_variants] ([id])
GO
ALTER TABLE [dbo].[stock_receipt_items] CHECK CONSTRAINT [fk_sri_variant]
GO
ALTER TABLE [dbo].[stock_receipts]  WITH CHECK ADD  CONSTRAINT [fk_receipts_supplier] FOREIGN KEY([supplier_id])
REFERENCES [dbo].[suppliers] ([id])
GO
ALTER TABLE [dbo].[stock_receipts] CHECK CONSTRAINT [fk_receipts_supplier]
GO
ALTER TABLE [dbo].[stock_receipts]  WITH CHECK ADD  CONSTRAINT [fk_receipts_user] FOREIGN KEY([created_by])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[stock_receipts] CHECK CONSTRAINT [fk_receipts_user]
GO
ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [fk_wc_item] FOREIGN KEY([order_item_id])
REFERENCES [dbo].[order_items] ([id])
GO
ALTER TABLE [dbo].[warranty_claims] CHECK CONSTRAINT [fk_wc_item]
GO
ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [fk_wc_tech] FOREIGN KEY([technician_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[warranty_claims] CHECK CONSTRAINT [fk_wc_tech]
GO
ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [fk_wc_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[warranty_claims] CHECK CONSTRAINT [fk_wc_user]
GO
ALTER TABLE [dbo].[wishlists]  WITH CHECK ADD  CONSTRAINT [fk_wishlists_product] FOREIGN KEY([product_id])
REFERENCES [dbo].[products] ([id])
GO
ALTER TABLE [dbo].[wishlists] CHECK CONSTRAINT [fk_wishlists_product]
GO
ALTER TABLE [dbo].[wishlists]  WITH CHECK ADD  CONSTRAINT [fk_wishlists_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[wishlists] CHECK CONSTRAINT [fk_wishlists_user]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [fk_tir_user] FOREIGN KEY([user_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [fk_tir_user]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [fk_tir_showroom] FOREIGN KEY([showroom_id])
REFERENCES [dbo].[showrooms] ([id])
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [fk_tir_showroom]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [fk_tir_type] FOREIGN KEY([type_id])
REFERENCES [dbo].[trade_in_types] ([id])
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [fk_tir_type]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [fk_tir_ftype] FOREIGN KEY([final_type_id])
REFERENCES [dbo].[trade_in_types] ([id])
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [fk_tir_ftype]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [fk_tir_staff] FOREIGN KEY([staff_id])
REFERENCES [dbo].[users] ([id])
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [fk_tir_staff]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [fk_tir_coupon] FOREIGN KEY([coupon_id])
REFERENCES [dbo].[coupons] ([id])
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [fk_tir_coupon]
GO
ALTER TABLE [dbo].[used_items]  WITH CHECK ADD  CONSTRAINT [fk_ui_request] FOREIGN KEY([request_id])
REFERENCES [dbo].[trade_in_requests] ([id])
GO
ALTER TABLE [dbo].[used_items] CHECK CONSTRAINT [fk_ui_request]
GO
ALTER TABLE [dbo].[ai_messages]  WITH CHECK ADD  CONSTRAINT [ck_aim_json] CHECK  (([suggested_products] IS NULL OR isjson([suggested_products])=(1)))
GO
ALTER TABLE [dbo].[ai_messages] CHECK CONSTRAINT [ck_aim_json]
GO
ALTER TABLE [dbo].[ai_messages]  WITH CHECK ADD  CONSTRAINT [ck_aim_role] CHECK  (([role]='ASSISTANT' OR [role]='USER'))
GO
ALTER TABLE [dbo].[ai_messages] CHECK CONSTRAINT [ck_aim_role]
GO
ALTER TABLE [dbo].[ai_sessions]  WITH CHECK ADD  CONSTRAINT [ck_ais_area] CHECK  (([area_m2] IS NULL OR [area_m2]>(0)))
GO
ALTER TABLE [dbo].[ai_sessions] CHECK CONSTRAINT [ck_ais_area]
GO
ALTER TABLE [dbo].[ai_sessions]  WITH CHECK ADD  CONSTRAINT [ck_ais_budget] CHECK  (([budget] IS NULL OR [budget]>(0)))
GO
ALTER TABLE [dbo].[ai_sessions] CHECK CONSTRAINT [ck_ais_budget]
GO
ALTER TABLE [dbo].[ai_sessions]  WITH CHECK ADD  CONSTRAINT [ck_ais_group] CHECK  (([space_group]='RESTAURANT' OR [space_group]='OFFICE' OR [space_group]='HOME'))
GO
ALTER TABLE [dbo].[ai_sessions] CHECK CONSTRAINT [ck_ais_group]
GO
ALTER TABLE [dbo].[ai_sessions]  WITH CHECK ADD  CONSTRAINT [ck_ais_people] CHECK  (([people_count] IS NULL OR [people_count]>(0)))
GO
ALTER TABLE [dbo].[ai_sessions] CHECK CONSTRAINT [ck_ais_people]
GO
ALTER TABLE [dbo].[appointments]  WITH CHECK ADD  CONSTRAINT [ck_appt_cancel] CHECK  (([status]<>'CANCELLED' OR [cancel_reason] IS NOT NULL))
GO
ALTER TABLE [dbo].[appointments] CHECK CONSTRAINT [ck_appt_cancel]
GO
ALTER TABLE [dbo].[appointments]  WITH CHECK ADD  CONSTRAINT [ck_appt_group] CHECK  (([space_group] IS NULL OR ([space_group]='RESTAURANT' OR [space_group]='OFFICE' OR [space_group]='HOME')))
GO
ALTER TABLE [dbo].[appointments] CHECK CONSTRAINT [ck_appt_group]
GO
ALTER TABLE [dbo].[appointments]  WITH CHECK ADD  CONSTRAINT [ck_appt_place] CHECK  (([type]='SHOWROOM' AND [showroom_id] IS NOT NULL OR [type]='HOME_VISIT' AND [visit_address] IS NOT NULL))
GO
ALTER TABLE [dbo].[appointments] CHECK CONSTRAINT [ck_appt_place]
GO
ALTER TABLE [dbo].[appointments]  WITH CHECK ADD  CONSTRAINT [ck_appt_staff] CHECK  (([status]='CANCELLED' OR [status]='PENDING' OR [staff_id] IS NOT NULL))
GO
ALTER TABLE [dbo].[appointments] CHECK CONSTRAINT [ck_appt_staff]
GO
ALTER TABLE [dbo].[appointments]  WITH CHECK ADD  CONSTRAINT [ck_appt_status] CHECK  (([status]='CANCELLED' OR [status]='COMPLETED' OR [status]='CONFIRMED' OR [status]='PENDING'))
GO
ALTER TABLE [dbo].[appointments] CHECK CONSTRAINT [ck_appt_status]
GO
ALTER TABLE [dbo].[appointments]  WITH CHECK ADD  CONSTRAINT [ck_appt_type] CHECK  (([type]='HOME_VISIT' OR [type]='SHOWROOM'))
GO
ALTER TABLE [dbo].[appointments] CHECK CONSTRAINT [ck_appt_type]
GO
ALTER TABLE [dbo].[banners]  WITH CHECK ADD  CONSTRAINT [ck_banners_order] CHECK  (([sort_order]>=(0)))
GO
ALTER TABLE [dbo].[banners] CHECK CONSTRAINT [ck_banners_order]
GO
ALTER TABLE [dbo].[banners]  WITH CHECK ADD  CONSTRAINT [ck_banners_time] CHECK  (([end_at] IS NULL OR [end_at]>[start_at]))
GO
ALTER TABLE [dbo].[banners] CHECK CONSTRAINT [ck_banners_time]
GO
ALTER TABLE [dbo].[cart_items]  WITH CHECK ADD  CONSTRAINT [ck_cart_qty] CHECK  (([qty]>=(1) AND [qty]<=(99)))
GO
ALTER TABLE [dbo].[cart_items] CHECK CONSTRAINT [ck_cart_qty]
GO
ALTER TABLE [dbo].[categories]  WITH CHECK ADD  CONSTRAINT [ck_categories_self] CHECK  (([parent_id] IS NULL OR [parent_id]<>[id]))
GO
ALTER TABLE [dbo].[categories] CHECK CONSTRAINT [ck_categories_self]
GO
ALTER TABLE [dbo].[categories]  WITH CHECK ADD  CONSTRAINT [ck_categories_status] CHECK  (([status]='HIDDEN' OR [status]='ACTIVE'))
GO
ALTER TABLE [dbo].[categories] CHECK CONSTRAINT [ck_categories_status]
GO
ALTER TABLE [dbo].[combo_items]  WITH CHECK ADD  CONSTRAINT [ck_ci_qty] CHECK  (([qty]>(0)))
GO
ALTER TABLE [dbo].[combo_items] CHECK CONSTRAINT [ck_ci_qty]
GO
ALTER TABLE [dbo].[combos]  WITH CHECK ADD  CONSTRAINT [ck_combos_area] CHECK  (([area_m2] IS NULL OR [area_m2]>(0)))
GO
ALTER TABLE [dbo].[combos] CHECK CONSTRAINT [ck_combos_area]
GO
ALTER TABLE [dbo].[combos]  WITH CHECK ADD  CONSTRAINT [ck_combos_discount] CHECK  (([discount_percent]>=(0) AND [discount_percent]<=(50)))
GO
ALTER TABLE [dbo].[combos] CHECK CONSTRAINT [ck_combos_discount]
GO
ALTER TABLE [dbo].[combos]  WITH CHECK ADD  CONSTRAINT [ck_combos_seats] CHECK  (([seats] IS NULL OR [seats]>(0)))
GO
ALTER TABLE [dbo].[combos] CHECK CONSTRAINT [ck_combos_seats]
GO
ALTER TABLE [dbo].[combos]  WITH CHECK ADD  CONSTRAINT [ck_combos_status] CHECK  (([status]='HIDDEN' OR [status]='ACTIVE'))
GO
ALTER TABLE [dbo].[combos] CHECK CONSTRAINT [ck_combos_status]
GO
ALTER TABLE [dbo].[coupons]  WITH CHECK ADD  CONSTRAINT [ck_coupons_max] CHECK  (([max_discount] IS NULL OR [max_discount]>(0)))
GO
ALTER TABLE [dbo].[coupons] CHECK CONSTRAINT [ck_coupons_max]
GO
ALTER TABLE [dbo].[coupons]  WITH CHECK ADD  CONSTRAINT [ck_coupons_min] CHECK  (([min_order]>=(0)))
GO
ALTER TABLE [dbo].[coupons] CHECK CONSTRAINT [ck_coupons_min]
GO
ALTER TABLE [dbo].[coupons]  WITH CHECK ADD  CONSTRAINT [ck_coupons_time] CHECK  (([end_at]>[start_at]))
GO
ALTER TABLE [dbo].[coupons] CHECK CONSTRAINT [ck_coupons_time]
GO
ALTER TABLE [dbo].[coupons]  WITH CHECK ADD  CONSTRAINT [ck_coupons_type] CHECK  (([type]='AMOUNT' OR [type]='PERCENT'))
GO
ALTER TABLE [dbo].[coupons] CHECK CONSTRAINT [ck_coupons_type]
GO
ALTER TABLE [dbo].[coupons]  WITH CHECK ADD  CONSTRAINT [ck_coupons_usage] CHECK  (([usage_limit]>(0) AND [used_count]>=(0) AND [used_count]<=[usage_limit]))
GO
ALTER TABLE [dbo].[coupons] CHECK CONSTRAINT [ck_coupons_usage]
GO
ALTER TABLE [dbo].[coupons]  WITH CHECK ADD  CONSTRAINT [ck_coupons_value] CHECK  (([value]>(0) AND ([type]<>'PERCENT' OR [value]<=(100))))
GO
ALTER TABLE [dbo].[coupons] CHECK CONSTRAINT [ck_coupons_value]
GO
ALTER TABLE [dbo].[event_prizes]  WITH CHECK ADD  CONSTRAINT [ck_ep_weight] CHECK  (([weight]>=(1) AND [weight]<=(1000)))
GO
ALTER TABLE [dbo].[event_prizes] CHECK CONSTRAINT [ck_ep_weight]
GO
ALTER TABLE [dbo].[events]  WITH CHECK ADD  CONSTRAINT [ck_events_time] CHECK  (([end_at]>[start_at]))
GO
ALTER TABLE [dbo].[events] CHECK CONSTRAINT [ck_events_time]
GO
ALTER TABLE [dbo].[order_items]  WITH CHECK ADD  CONSTRAINT [ck_oi_price] CHECK  (([unit_price]>(0)))
GO
ALTER TABLE [dbo].[order_items] CHECK CONSTRAINT [ck_oi_price]
GO
ALTER TABLE [dbo].[order_items]  WITH CHECK ADD  CONSTRAINT [ck_oi_qty] CHECK  (([qty]>(0)))
GO
ALTER TABLE [dbo].[order_items] CHECK CONSTRAINT [ck_oi_qty]
GO
ALTER TABLE [dbo].[order_items]  WITH CHECK ADD  CONSTRAINT [ck_oi_warranty] CHECK  (([warranty_months]>=(0) AND [warranty_months]<=(120)))
GO
ALTER TABLE [dbo].[order_items] CHECK CONSTRAINT [ck_oi_warranty]
GO
ALTER TABLE [dbo].[orders]  WITH CHECK ADD  CONSTRAINT [ck_orders_cancel] CHECK  (([status]<>'CANCELLED' OR [cancel_reason] IS NOT NULL))
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [ck_orders_cancel]
GO
ALTER TABLE [dbo].[orders]  WITH CHECK ADD  CONSTRAINT [ck_orders_deliver] CHECK  ((NOT ([status]='RETURNED' OR [status]='RETURN_REQUESTED' OR [status]='DELIVERED') OR [delivered_at] IS NOT NULL))
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [ck_orders_deliver]
GO
ALTER TABLE [dbo].[orders]  WITH CHECK ADD  CONSTRAINT [ck_orders_discount] CHECK  (([discount]<=[subtotal]))
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [ck_orders_discount]
GO
ALTER TABLE [dbo].[orders]  WITH CHECK ADD  CONSTRAINT [ck_orders_method] CHECK  (([payment_method]='VNPAY' OR [payment_method]='COD'))
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [ck_orders_method]
GO
ALTER TABLE [dbo].[orders]  WITH CHECK ADD  CONSTRAINT [ck_orders_money] CHECK  (([subtotal]>=(0) AND [discount]>=(0) AND [shipping_fee]>=(0)))
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [ck_orders_money]
GO
ALTER TABLE [dbo].[orders]  WITH NOCHECK ADD  CONSTRAINT [ck_orders_return] CHECK  ((NOT ([status]='RETURNED' OR [status]='RETURN_REQUESTED') OR [return_reason] IS NOT NULL))
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [ck_orders_return]
GO
ALTER TABLE [dbo].[orders]  WITH NOCHECK ADD  CONSTRAINT [ck_orders_ship] CHECK  ((NOT ([status]='RETURNED' OR [status]='RETURN_REQUESTED' OR [status]='DELIVERED' OR [status]='SHIPPING') OR [shipped_at] IS NOT NULL))
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [ck_orders_ship]
GO
ALTER TABLE [dbo].[orders]  WITH CHECK ADD  CONSTRAINT [ck_orders_status] CHECK  (([status]='RETURNED' OR [status]='RETURN_REQUESTED' OR [status]='CANCELLED' OR [status]='DELIVERED' OR [status]='SHIPPING' OR [status]='CONFIRMED' OR [status]='PENDING'))
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [ck_orders_status]
GO
ALTER TABLE [dbo].[orders]  WITH CHECK ADD  CONSTRAINT [ck_orders_total] CHECK  (([total]=(([subtotal]-[discount])+[shipping_fee])))
GO
ALTER TABLE [dbo].[orders] CHECK CONSTRAINT [ck_orders_total]
GO
ALTER TABLE [dbo].[password_reset_tokens]  WITH CHECK ADD  CONSTRAINT [ck_prt_expiry] CHECK  (([expires_at]>[created_at]))
GO
ALTER TABLE [dbo].[password_reset_tokens] CHECK CONSTRAINT [ck_prt_expiry]
GO
ALTER TABLE [dbo].[payments]  WITH CHECK ADD  CONSTRAINT [ck_payments_amount] CHECK  (([amount]>(0)))
GO
ALTER TABLE [dbo].[payments] CHECK CONSTRAINT [ck_payments_amount]
GO
ALTER TABLE [dbo].[payments]  WITH CHECK ADD  CONSTRAINT [ck_payments_method] CHECK  (([method]='VNPAY' OR [method]='COD'))
GO
ALTER TABLE [dbo].[payments] CHECK CONSTRAINT [ck_payments_method]
GO
ALTER TABLE [dbo].[payments]  WITH CHECK ADD  CONSTRAINT [ck_payments_paid] CHECK  (([status]<>'SUCCESS' OR [paid_at] IS NOT NULL))
GO
ALTER TABLE [dbo].[payments] CHECK CONSTRAINT [ck_payments_paid]
GO
ALTER TABLE [dbo].[payments]  WITH CHECK ADD  CONSTRAINT [ck_payments_status] CHECK  (([status]='REFUNDED' OR [status]='FAILED' OR [status]='SUCCESS' OR [status]='PENDING'))
GO
ALTER TABLE [dbo].[payments] CHECK CONSTRAINT [ck_payments_status]
GO
ALTER TABLE [dbo].[payments]  WITH CHECK ADD  CONSTRAINT [ck_payments_vnpay] CHECK  (([method]<>'VNPAY' OR [txn_ref] IS NOT NULL))
GO
ALTER TABLE [dbo].[payments] CHECK CONSTRAINT [ck_payments_vnpay]
GO
ALTER TABLE [dbo].[posts]  WITH CHECK ADD  CONSTRAINT [ck_posts_publish] CHECK  (([status]<>'PUBLISHED' OR [published_at] IS NOT NULL))
GO
ALTER TABLE [dbo].[posts] CHECK CONSTRAINT [ck_posts_publish]
GO
ALTER TABLE [dbo].[posts]  WITH CHECK ADD  CONSTRAINT [ck_posts_status] CHECK  (([status]='HIDDEN' OR [status]='PUBLISHED' OR [status]='DRAFT'))
GO
ALTER TABLE [dbo].[posts] CHECK CONSTRAINT [ck_posts_status]
GO
ALTER TABLE [dbo].[posts]  WITH CHECK ADD  CONSTRAINT [ck_posts_views] CHECK  (([view_count]>=(0)))
GO
ALTER TABLE [dbo].[posts] CHECK CONSTRAINT [ck_posts_views]
GO
ALTER TABLE [dbo].[product_variants]  WITH CHECK ADD  CONSTRAINT [ck_variants_price] CHECK  (([price]>(0)))
GO
ALTER TABLE [dbo].[product_variants] CHECK CONSTRAINT [ck_variants_price]
GO
ALTER TABLE [dbo].[product_variants]  WITH CHECK ADD  CONSTRAINT [ck_variants_size] CHECK  (([length_cm]>=(1) AND [length_cm]<=(10000) AND ([width_cm]>=(1) AND [width_cm]<=(10000)) AND ([height_cm]>=(1) AND [height_cm]<=(10000))))
GO
ALTER TABLE [dbo].[product_variants] CHECK CONSTRAINT [ck_variants_size]
GO
ALTER TABLE [dbo].[product_variants]  WITH CHECK ADD  CONSTRAINT [ck_variants_status] CHECK  (([status]='HIDDEN' OR [status]='ACTIVE'))
GO
ALTER TABLE [dbo].[product_variants] CHECK CONSTRAINT [ck_variants_status]
GO
ALTER TABLE [dbo].[product_variants]  WITH CHECK ADD  CONSTRAINT [ck_variants_stock] CHECK  (([stock]>=(0)))
GO
ALTER TABLE [dbo].[product_variants] CHECK CONSTRAINT [ck_variants_stock]
GO
ALTER TABLE [dbo].[products]  WITH CHECK ADD  CONSTRAINT [ck_products_status] CHECK  (([status]='HIDDEN' OR [status]='ACTIVE'))
GO
ALTER TABLE [dbo].[products] CHECK CONSTRAINT [ck_products_status]
GO
ALTER TABLE [dbo].[products]  WITH CHECK ADD  CONSTRAINT [ck_products_warranty] CHECK  (([warranty_months]>=(0) AND [warranty_months]<=(120)))
GO
ALTER TABLE [dbo].[products] CHECK CONSTRAINT [ck_products_warranty]
GO
ALTER TABLE [dbo].[quote_items]  WITH CHECK ADD  CONSTRAINT [ck_qi_price] CHECK  (([unit_price]>(0)))
GO
ALTER TABLE [dbo].[quote_items] CHECK CONSTRAINT [ck_qi_price]
GO
ALTER TABLE [dbo].[quote_items]  WITH CHECK ADD  CONSTRAINT [ck_qi_qty] CHECK  (([qty]>(0)))
GO
ALTER TABLE [dbo].[quote_items] CHECK CONSTRAINT [ck_qi_qty]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [ck_qr_area] CHECK  (([area_m2] IS NULL OR [area_m2]>(0)))
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [ck_qr_area]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [ck_qr_budget] CHECK  (([budget] IS NULL OR [budget]>(0)))
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [ck_qr_budget]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [ck_qr_convert] CHECK  (([status]='CONVERTED' AND [order_id] IS NOT NULL OR [status]<>'CONVERTED' AND [order_id] IS NULL))
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [ck_qr_convert]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [ck_qr_group] CHECK  (([space_group]='RESTAURANT' OR [space_group]='OFFICE' OR [space_group]='HOME'))
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [ck_qr_group]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [ck_qr_quoted] CHECK  (([status]='REJECTED' OR [status]='NEW' OR [staff_id] IS NOT NULL AND [quoted_total] IS NOT NULL AND [valid_until] IS NOT NULL))
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [ck_qr_quoted]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [ck_qr_status] CHECK  (([status]='EXPIRED' OR [status]='REJECTED' OR [status]='CONVERTED' OR [status]='ACCEPTED' OR [status]='QUOTED' OR [status]='NEW'))
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [ck_qr_status]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [ck_qr_email] CHECK  (([email] IS NOT NULL OR [status]='NEW' OR [status]='REJECTED'))
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [ck_qr_email]
GO
ALTER TABLE [dbo].[quote_requests]  WITH CHECK ADD  CONSTRAINT [ck_qr_delivery] CHECK  (([status]<>'CONVERTED' OR [receiver_name] IS NOT NULL AND [receiver_phone] IS NOT NULL AND [province] IS NOT NULL AND [shipping_address] IS NOT NULL))
GO
ALTER TABLE [dbo].[quote_requests] CHECK CONSTRAINT [ck_qr_delivery]
GO
ALTER TABLE [dbo].[rental_items]  WITH CHECK ADD  CONSTRAINT [ck_ri_price] CHECK  (([monthly_price]>(0) AND [deposit]>=(0)))
GO
ALTER TABLE [dbo].[rental_items] CHECK CONSTRAINT [ck_ri_price]
GO
ALTER TABLE [dbo].[rental_items]  WITH CHECK ADD  CONSTRAINT [ck_ri_qty] CHECK  (([qty]>=(1) AND [qty]<=(99)))
GO
ALTER TABLE [dbo].[rental_items] CHECK CONSTRAINT [ck_ri_qty]
GO
ALTER TABLE [dbo].[rental_variants]  WITH CHECK ADD  CONSTRAINT [ck_rv_months] CHECK  (([min_months]>=(1) AND [min_months]<=(36)))
GO
ALTER TABLE [dbo].[rental_variants] CHECK CONSTRAINT [ck_rv_months]
GO
ALTER TABLE [dbo].[rental_variants]  WITH CHECK ADD  CONSTRAINT [ck_rv_price] CHECK  (([monthly_price]>(0) AND [deposit]>=(0)))
GO
ALTER TABLE [dbo].[rental_variants] CHECK CONSTRAINT [ck_rv_price]
GO
ALTER TABLE [dbo].[rental_variants]  WITH CHECK ADD  CONSTRAINT [ck_rv_qty] CHECK  (([total_qty]>=(0) AND ([available_qty]>=(0) AND [available_qty]<=[total_qty])))
GO
ALTER TABLE [dbo].[rental_variants] CHECK CONSTRAINT [ck_rv_qty]
GO
ALTER TABLE [dbo].[rental_variants]  WITH CHECK ADD  CONSTRAINT [ck_rv_status] CHECK  (([status]='HIDDEN' OR [status]='ACTIVE'))
GO
ALTER TABLE [dbo].[rental_variants] CHECK CONSTRAINT [ck_rv_status]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [ck_rentals_cancel] CHECK  (([status]<>'CANCELLED' OR [cancel_reason] IS NOT NULL))
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [ck_rentals_cancel]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [ck_rentals_deliver] CHECK  ((NOT ([status]='RETURNED' OR [status]='RETURNING' OR [status]='RENTING') OR [delivered_at] IS NOT NULL AND [paid_at] IS NOT NULL))
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [ck_rentals_deliver]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [ck_rentals_end] CHECK  (([end_date]=dateadd(month,[months],[start_date])))
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [ck_rentals_end]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [ck_rentals_money] CHECK  (([rent_total]>(0) AND [deposit_total]>=(0) AND [shipping_fee]>=(0) AND [damage_fee]>=(0)))
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [ck_rentals_money]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [ck_rentals_months] CHECK  (([months]>=(1) AND [months]<=(36)))
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [ck_rentals_months]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [ck_rentals_refund] CHECK  (([deposit_refund] IS NULL OR [deposit_refund]>=(0) AND [deposit_refund]<=[deposit_total]))
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [ck_rentals_refund]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [ck_rentals_return] CHECK  (([status]<>'RETURNED' OR [returned_at] IS NOT NULL AND [deposit_refund] IS NOT NULL))
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [ck_rentals_return]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [ck_rentals_status] CHECK  (([status]='CANCELLED' OR [status]='RETURNED' OR [status]='RETURNING' OR [status]='RENTING' OR [status]='CONFIRMED' OR [status]='PENDING'))
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [ck_rentals_status]
GO
ALTER TABLE [dbo].[rentals]  WITH CHECK ADD  CONSTRAINT [ck_rentals_total] CHECK  (([total]=(([rent_total]+[deposit_total])+[shipping_fee])))
GO
ALTER TABLE [dbo].[rentals] CHECK CONSTRAINT [ck_rentals_total]
GO
ALTER TABLE [dbo].[reviews]  WITH CHECK ADD  CONSTRAINT [ck_reviews_images] CHECK  (([images] IS NULL OR isjson([images])=(1)))
GO
ALTER TABLE [dbo].[reviews] CHECK CONSTRAINT [ck_reviews_images]
GO
ALTER TABLE [dbo].[reviews]  WITH CHECK ADD  CONSTRAINT [ck_reviews_rating] CHECK  (([rating]>=(1) AND [rating]<=(5)))
GO
ALTER TABLE [dbo].[reviews] CHECK CONSTRAINT [ck_reviews_rating]
GO
ALTER TABLE [dbo].[reviews]  WITH CHECK ADD  CONSTRAINT [ck_reviews_status] CHECK  (([status]='HIDDEN' OR [status]='VISIBLE'))
GO
ALTER TABLE [dbo].[reviews] CHECK CONSTRAINT [ck_reviews_status]
GO
ALTER TABLE [dbo].[shipping_zones]  WITH CHECK ADD  CONSTRAINT [ck_zones_fee] CHECK  (([fee]>=(0)))
GO
ALTER TABLE [dbo].[shipping_zones] CHECK CONSTRAINT [ck_zones_fee]
GO
ALTER TABLE [dbo].[shipping_zones]  WITH CHECK ADD  CONSTRAINT [ck_zones_free] CHECK  (([free_ship_min] IS NULL OR [free_ship_min]>(0)))
GO
ALTER TABLE [dbo].[shipping_zones] CHECK CONSTRAINT [ck_zones_free]
GO
ALTER TABLE [dbo].[showrooms]  WITH CHECK ADD  CONSTRAINT [ck_showrooms_hours] CHECK  (([close_time]>[open_time]))
GO
ALTER TABLE [dbo].[showrooms] CHECK CONSTRAINT [ck_showrooms_hours]
GO
ALTER TABLE [dbo].[showrooms]  WITH CHECK ADD  CONSTRAINT [ck_showrooms_status] CHECK  (([status]='HIDDEN' OR [status]='ACTIVE'))
GO
ALTER TABLE [dbo].[showrooms] CHECK CONSTRAINT [ck_showrooms_status]
GO
ALTER TABLE [dbo].[spaces]  WITH CHECK ADD  CONSTRAINT [ck_spaces_group] CHECK  (([space_group]='RESTAURANT' OR [space_group]='OFFICE' OR [space_group]='HOME'))
GO
ALTER TABLE [dbo].[spaces] CHECK CONSTRAINT [ck_spaces_group]
GO
ALTER TABLE [dbo].[stock_receipt_items]  WITH CHECK ADD  CONSTRAINT [ck_sri_cost] CHECK  (([unit_cost]>=(0)))
GO
ALTER TABLE [dbo].[stock_receipt_items] CHECK CONSTRAINT [ck_sri_cost]
GO
ALTER TABLE [dbo].[stock_receipt_items]  WITH CHECK ADD  CONSTRAINT [ck_sri_qty] CHECK  (([qty]>(0)))
GO
ALTER TABLE [dbo].[stock_receipt_items] CHECK CONSTRAINT [ck_sri_qty]
GO
ALTER TABLE [dbo].[stock_receipts]  WITH CHECK ADD  CONSTRAINT [ck_receipts_confirm] CHECK  (([status]<>'CONFIRMED' OR [confirmed_at] IS NOT NULL))
GO
ALTER TABLE [dbo].[stock_receipts] CHECK CONSTRAINT [ck_receipts_confirm]
GO
ALTER TABLE [dbo].[stock_receipts]  WITH CHECK ADD  CONSTRAINT [ck_receipts_status] CHECK  (([status]='CANCELLED' OR [status]='CONFIRMED' OR [status]='DRAFT'))
GO
ALTER TABLE [dbo].[stock_receipts] CHECK CONSTRAINT [ck_receipts_status]
GO
ALTER TABLE [dbo].[suppliers]  WITH CHECK ADD  CONSTRAINT [ck_suppliers_status] CHECK  (([status]='HIDDEN' OR [status]='ACTIVE'))
GO
ALTER TABLE [dbo].[suppliers] CHECK CONSTRAINT [ck_suppliers_status]
GO
ALTER TABLE [dbo].[users]  WITH CHECK ADD  CONSTRAINT [ck_users_email] CHECK  (([email] like '_%@_%._%'))
GO
ALTER TABLE [dbo].[users] CHECK CONSTRAINT [ck_users_email]
GO
ALTER TABLE [dbo].[users]  WITH CHECK ADD  CONSTRAINT [ck_users_role] CHECK  (([role]='CUSTOMER' OR [role]='STAFF' OR [role]='ADMIN'))
GO
ALTER TABLE [dbo].[users] CHECK CONSTRAINT [ck_users_role]
GO
ALTER TABLE [dbo].[users]  WITH CHECK ADD  CONSTRAINT [ck_users_status] CHECK  (([status]='LOCKED' OR [status]='ACTIVE'))
GO
ALTER TABLE [dbo].[users] CHECK CONSTRAINT [ck_users_status]
GO
ALTER TABLE [dbo].[users]  WITH CHECK ADD  CONSTRAINT [ck_users_username] CHECK  ((len([username])>=(3) AND NOT [username] like '% %'))
GO
ALTER TABLE [dbo].[users] CHECK CONSTRAINT [ck_users_username]
GO
ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [ck_wc_assign] CHECK  (([status]='CANCELLED' OR [status]='REJECTED' OR [status]='NEW' OR [technician_id] IS NOT NULL AND [scheduled_at] IS NOT NULL))
GO
ALTER TABLE [dbo].[warranty_claims] CHECK CONSTRAINT [ck_wc_assign]
GO
ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [ck_wc_done] CHECK  (([status]<>'DONE' OR [completed_at] IS NOT NULL))
GO
ALTER TABLE [dbo].[warranty_claims] CHECK CONSTRAINT [ck_wc_done]
GO
ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [ck_wc_fee] CHECK  (([fee]>=(0) AND ([is_paid]=(1) OR [fee]=(0))))
GO
ALTER TABLE [dbo].[warranty_claims] CHECK CONSTRAINT [ck_wc_fee]
GO
ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [ck_wc_images] CHECK  (([images] IS NULL OR isjson([images])=(1)))
GO
ALTER TABLE [dbo].[warranty_claims] CHECK CONSTRAINT [ck_wc_images]
GO
ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [ck_wc_reject] CHECK  (([status]<>'REJECTED' OR [result_note] IS NOT NULL))
GO
ALTER TABLE [dbo].[warranty_claims] CHECK CONSTRAINT [ck_wc_reject]
GO
ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [ck_wc_status] CHECK  (([status]='CANCELLED' OR [status]='REJECTED' OR [status]='DONE' OR [status]='IN_PROGRESS' OR [status]='ASSIGNED' OR [status]='NEW'))
GO
ALTER TABLE [dbo].[warranty_claims] CHECK CONSTRAINT [ck_wc_status]
GO
ALTER TABLE [dbo].[warranty_claims]  WITH CHECK ADD  CONSTRAINT [ck_wc_type] CHECK  (([type]='ASSEMBLY' OR [type]='MAINTENANCE' OR [type]='REPAIR'))
GO
ALTER TABLE [dbo].[warranty_claims] CHECK CONSTRAINT [ck_wc_type]
GO
ALTER TABLE [dbo].[coupons]  WITH CHECK ADD  CONSTRAINT [ck_coupons_source] CHECK  (([source]='MANUAL' OR [source]='TRADE_IN' OR [source]='EVENT'))
GO
ALTER TABLE [dbo].[coupons] CHECK CONSTRAINT [ck_coupons_source]
GO
ALTER TABLE [dbo].[trade_in_types]  WITH CHECK ADD  CONSTRAINT [ck_tit_price] CHECK  (([price_d]>=(0) AND [price_c]>=[price_d] AND [price_b]>=[price_c] AND [price_a]>=[price_b]))
GO
ALTER TABLE [dbo].[trade_in_types] CHECK CONSTRAINT [ck_tit_price]
GO
ALTER TABLE [dbo].[trade_in_types]  WITH CHECK ADD  CONSTRAINT [ck_tit_sort] CHECK  (([sort_order]>=(0) AND [sort_order]<=(999)))
GO
ALTER TABLE [dbo].[trade_in_types] CHECK CONSTRAINT [ck_tit_sort]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [ck_tir_status] CHECK  (([status]='NEW' OR [status]='SCHEDULED' OR [status]='RECEIVED' OR [status]='OFFERED' OR [status]='COMPLETED' OR [status]='DECLINED' OR [status]='REJECTED' OR [status]='CANCELLED'))
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [ck_tir_status]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [ck_tir_method] CHECK  (([method]='SHOWROOM' OR [method]='PICKUP'))
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [ck_tir_method]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [ck_tir_place] CHECK  (([method]='SHOWROOM' AND [showroom_id] IS NOT NULL OR [method]='PICKUP' AND [pickup_address] IS NOT NULL))
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [ck_tir_place]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [ck_tir_images] CHECK  ((isjson([images])=(1)))
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [ck_tir_images]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [ck_tir_grade] CHECK  ((([grade] IS NULL OR ([grade]='A' OR [grade]='B' OR [grade]='C' OR [grade]='D')) AND ([final_grade] IS NULL OR ([final_grade]='A' OR [final_grade]='B' OR [final_grade]='C' OR [final_grade]='D'))))
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [ck_tir_grade]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [ck_tir_class] CHECK  (([type_id] IS NULL AND [grade] IS NULL AND [classified_by] IS NULL AND [est_price] IS NULL OR [type_id] IS NOT NULL AND [grade] IS NOT NULL AND ([classified_by]='AI' OR [classified_by]='CUSTOMER') AND [est_price]>=(0)))
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [ck_tir_class]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [ck_tir_sched] CHECK  (([status]<>'SCHEDULED' OR [scheduled_at] IS NOT NULL AND [staff_id] IS NOT NULL))
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [ck_tir_sched]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [ck_tir_offer] CHECK  (([status] NOT IN ('OFFERED','COMPLETED','DECLINED') OR [final_type_id] IS NOT NULL AND [final_grade] IS NOT NULL AND [final_price]>=(0) AND [staff_id] IS NOT NULL))
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [ck_tir_offer]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [ck_tir_coupon] CHECK  ((([coupon_id] IS NULL OR [status]='COMPLETED') AND ([status]<>'COMPLETED' OR [final_price]=(0) OR [coupon_id] IS NOT NULL)))
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [ck_tir_coupon]
GO
ALTER TABLE [dbo].[trade_in_requests]  WITH CHECK ADD  CONSTRAINT [ck_tir_reject] CHECK  (([status]<>'REJECTED' OR [reason] IS NOT NULL))
GO
ALTER TABLE [dbo].[trade_in_requests] CHECK CONSTRAINT [ck_tir_reject]
GO
ALTER TABLE [dbo].[used_items]  WITH CHECK ADD  CONSTRAINT [ck_ui_status] CHECK  (([status]='CHECKING' OR [status]='STORED' OR [status]='RECYCLED' OR [status]='LIQUIDATED' OR [status]='RETURNED'))
GO
ALTER TABLE [dbo].[used_items] CHECK CONSTRAINT [ck_ui_status]
GO
ALTER TABLE [dbo].[used_items]  WITH CHECK ADD  CONSTRAINT [ck_ui_closed] CHECK  (([status]='CHECKING' OR [status]='STORED' OR [closed_at] IS NOT NULL))
GO
ALTER TABLE [dbo].[used_items] CHECK CONSTRAINT [ck_ui_closed]
GO
ALTER TABLE [dbo].[used_items]  WITH CHECK ADD  CONSTRAINT [ck_ui_cost] CHECK  ((([cost] IS NULL OR [cost]>=(0)) AND ([status]='CHECKING' OR [status]='RETURNED' OR [cost] IS NOT NULL)))
GO
ALTER TABLE [dbo].[used_items] CHECK CONSTRAINT [ck_ui_cost]
GO
ALTER TABLE [dbo].[used_items]  WITH CHECK ADD  CONSTRAINT [ck_ui_disposal] CHECK  ((([disposal_price] IS NULL OR [disposal_price]>=(0)) AND ([status]<>'LIQUIDATED' OR [disposal_price] IS NOT NULL)))
GO
ALTER TABLE [dbo].[used_items] CHECK CONSTRAINT [ck_ui_disposal]
GO
SET NOEXEC OFF;
GO
