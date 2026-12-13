//---------------------------- MAIN ----------------------------//
//  Filename		:	JsonUtil.java
//  Purpose			:	Doi danh sach link anh <-> mang JSON (cot images)
//  Create date		:	13/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.util;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonString;

import java.io.StringReader;
import java.util.List;


/**
 * Đổi qua lại giữa danh sách chuỗi và mảng JSON (cột images của
 * reviews, warranty_claims).
 * @author Nguyen Ngoc Tuong Vy
 */
public final class JsonUtil {

	/**
	 * Không tạo đối tượng.
	 * @author Nguyen Ngoc Tuong Vy
	 */
	private JsonUtil() {
	}

	/**
	 * Danh sách thành mảng JSON.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param items các chuỗi cần lưu
	 * @return chuỗi JSON, hoặc null nếu danh sách rỗng
	 */
	public static String toArray(List<String> items) {
		if (items == null || items.isEmpty()) {
			return null;
		}
		JsonArrayBuilder array = Json.createArrayBuilder();
		items.forEach(array::add);
		return array.build().toString();
	}

	/**
	 * Mảng JSON thành danh sách chuỗi.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param json chuỗi JSON đọc từ CSDL
	 * @return danh sách; rỗng nếu null hoặc JSON hỏng
	 */
	public static List<String> toList(String json) {
		if (json == null) {
			return List.of();
		}
		try (var reader = Json.createReader(new StringReader(json))) {
			return reader.readArray().getValuesAs(JsonString.class).stream()
					.map(JsonString::getString).toList();
		} catch (RuntimeException e) {
			return List.of();
		}
	}
}
