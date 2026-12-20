//---------------------------- MAIN ----------------------------//
//  Filename		:	Permission.java
//  Purpose			:	Chuc nang khu quan tri cap cho tung tai khoan
//						STAFF - khop CHECK ck_up_permission cua bang
//						user_permissions
//  Create date		:	20/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;


/**
 * Chức năng (module) của khu quản trị, mỗi mục sidebar một mã.
 * Lưu trong bảng user_permissions (cột permission = name()).
 *
 * Quy tắc:
 *  - ADMIN luôn có mọi chức năng, không lưu dòng nào.
 *  - CUSTOMER không vào khu quản trị, không lưu dòng nào.
 *  - STAFF chỉ được cấp các mã có staffGrantable = true.
 *
 * Thêm module mới: thêm 1 hằng ở đây (đúng nhóm), thêm mã vào CHECK
 * ck_up_permission (database/FurnitureShop.sql),
 * thêm đường dẫn vào AdminPermissions (furniture-web) và bọc mục
 * sidebar bằng currentUser.can['MÃ'].
 * @author Pham Nhut Gia Huy
 */
public enum Permission {
	DASHBOARD(Group.OVERVIEW, "common.overview", true),

	COUPONS(Group.SALES, "common.coupons", true),
	EVENTS(Group.SALES, "nav.events", false),
	ORDERS(Group.SALES, "common.orders", true),
	PAYMENTS(Group.SALES, "nav.payments", true),
	SHIPPING(Group.SALES, "nav.shipping", true),
	RENTALS(Group.SALES, "nav.rentals", true),

	PRODUCTS(Group.CATALOG, "common.products", true),
	CATEGORIES(Group.CATALOG, "catalog.categories", true),
	BRANDS(Group.CATALOG, "catalog.brands", true),
	SPACES(Group.CATALOG, "catalog.spaces", true),
	SUPPLIERS(Group.CATALOG, "nav.suppliers", true),
	STOCK_RECEIPTS(Group.CATALOG, "nav.stockReceipts", true),

	USERS(Group.CUSTOMER_SERVICE, "common.users", false),
	AI_SESSIONS(Group.CUSTOMER_SERVICE, "nav.aiConsultations", true),
	QUOTES(Group.CUSTOMER_SERVICE, "common.businessQuotes", true),
	SHOWROOMS(Group.CUSTOMER_SERVICE, "showroom.admin.crumb", false),
	APPOINTMENTS(Group.CUSTOMER_SERVICE, "appt.nav.admin", true),
	WARRANTY(Group.CUSTOMER_SERVICE, "nav.warranty", true),
	TRADE_IN(Group.CUSTOMER_SERVICE, "nav.tradeIns", true),

	POSTS(Group.CONTENT, "common.articles", true),
	BANNERS(Group.CONTENT, "nav.homeBanners", false),
	REVIEWS(Group.CONTENT, "nav.reviews", true);

	/**
	 * Nhóm chức năng, theo đúng các nhóm của sidebar quản trị.
	 * @author Pham Nhut Gia Huy
	 */
	public enum Group {
		OVERVIEW("common.overview"),
		SALES("nav.sales"),
		CATALOG("nav.catalog"),
		CUSTOMER_SERVICE("nav.customerService"),
		CONTENT("nav.content");

		private final String labelKey;

		/**
		 * Tạo nhóm kèm khóa i18n của tiêu đề nhóm.
		 * @author Pham Nhut Gia Huy
		 * @param labelKey khóa i18n
		 */
		Group(String labelKey) {
			this.labelKey = labelKey;
		}

		public String getLabelKey() {
			return labelKey;
		}

		public String getCode() {
			return name();
		}

		/**
		 * Các chức năng cấp được cho STAFF trong nhóm (để vẽ form).
		 * @author Pham Nhut Gia Huy
		 * @return danh sách theo thứ tự sidebar, có thể rỗng
		 */
		public List<Permission> getPermissions() {
			List<Permission> list = new ArrayList<>();
			for (Permission p : Permission.values()) {
				if (p.group == this && p.staffGrantable) {
					list.add(p);
				}
			}
			return list;
		}
	}

	private final Group group;
	private final String labelKey;
	private final boolean staffGrantable;

	/**
	 * Tạo chức năng.
	 * @author Pham Nhut Gia Huy
	 * @param group nhóm trên sidebar
	 * @param labelKey khóa i18n của tên chức năng (dùng lại khóa
	 *   sidebar)
	 * @param staffGrantable true nếu Admin được cấp cho STAFF;
	 *   false = chỉ ADMIN dùng
	 */
	Permission(Group group, String labelKey, boolean staffGrantable) {
		this.group = group;
		this.labelKey = labelKey;
		this.staffGrantable = staffGrantable;
	}

	public Group getGroup() {
		return group;
	}

	public String getLabelKey() {
		return labelKey;
	}

	public String getCode() {
		return name();
	}

	public boolean isStaffGrantable() {
		return staffGrantable;
	}

	/**
	 * Các chức năng cấp được cho STAFF.
	 * @author Pham Nhut Gia Huy
	 * @return tập chức năng (bản sao, sửa thoải mái)
	 */
	public static Set<Permission> staffGrantable() {
		Set<Permission> set = EnumSet.noneOf(Permission.class);
		for (Permission p : values()) {
			if (p.staffGrantable) {
				set.add(p);
			}
		}
		return set;
	}

	/**
	 * Đổi mã (chuỗi) thành chức năng; mã lạ hoặc rỗng -> null.
	 * @author Pham Nhut Gia Huy
	 * @param code mã gửi từ form
	 * @return chức năng, hoặc null
	 */
	public static Permission parse(String code) {
		if (code == null || code.isBlank()) {
			return null;
		}
		try {
			return valueOf(code.trim());
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	/**
	 * Lọc danh sách mã gửi từ form: bỏ mã lạ, mã trùng.
	 * @author Pham Nhut Gia Huy
	 * @param codes các giá trị checkbox (có thể null)
	 * @return tập chức năng hợp lệ
	 */
	public static Set<Permission> parseAll(String[] codes) {
		Set<Permission> set = EnumSet.noneOf(Permission.class);
		if (codes != null) {
			for (String c : codes) {
				Permission p = parse(c);
				if (p != null) {
					set.add(p);
				}
			}
		}
		return set;
	}

	/**
	 * Chỉ giữ các mã STAFF được cấp; null -> tập rỗng.
	 * @author Pham Nhut Gia Huy
	 * @param perms tập chức năng cần lọc
	 * @return tập mới, chỉ gồm mã cấp được cho STAFF
	 */
	public static Set<Permission> onlyGrantable(
			Collection<Permission> perms) {
		Set<Permission> set = EnumSet.noneOf(Permission.class);
		if (perms != null) {
			for (Permission p : perms) {
				if (p != null && p.staffGrantable) {
					set.add(p);
				}
			}
		}
		return set;
	}

	/**
	 * Các nhóm có ít nhất 1 chức năng cấp được cho STAFF (để vẽ form).
	 * @author Pham Nhut Gia Huy
	 * @return danh sách nhóm theo thứ tự sidebar
	 */
	public static List<Group> grantableGroups() {
		List<Group> list = new ArrayList<>();
		for (Group g : Group.values()) {
			if (!g.getPermissions().isEmpty()) {
				list.add(g);
			}
		}
		return Collections.unmodifiableList(list);
	}
}
