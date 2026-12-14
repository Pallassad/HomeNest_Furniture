//---------------------------- MAIN ----------------------------//
//  Filename		:	AiClient.java
//  Purpose			:	Goi AI chuan OpenAI Chat Completions, dung chung
//						F8 va Thu cu doi moi
//  Create date		:	13/12/2026
//  Author			:	Pham Nhut Gia Huy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.util;

import com.furniture.exception.BusinessException;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;


/**
 * Gọi AI theo chuẩn OpenAI Chat Completions (mặc định Google Gemini).
 * Địa chỉ, model, chế độ thử đọc từ JVM option homenest.ai.baseUrl,
 * model, mock; khóa đọc từ biến môi trường HOMENEST_AI_KEY (JVM option
 * bị GlassFish ghi vào log), không nằm trong code, file hay log.
 * Không dùng EJB hay CSDL, gọi ngoài transaction.
 * @author Pham Nhut Gia Huy
 */
public final class AiClient {

	public static final int TIMEOUT_SECONDS = 30;
	public static final int DOWN_SECONDS = 60;

	private static final String PREFIX = "homenest.ai.";
	private static final String KEY_ENV = "HOMENEST_AI_KEY";
	private static final String DEFAULT_BASE_URL =
			"https://generativelanguage.googleapis.com/v1beta/openai/";
	private static final String DEFAULT_MODEL = "gemini-3.1-flash-lite";
	private static final String GOOGLE_HOST =
			"generativelanguage.googleapis.com";
	private static final int CONNECT_SECONDS = 10;
	private static final int LOG_BODY = 300;
	private static final Logger LOG =
			Logger.getLogger(AiClient.class.getName());
	private static final HttpClient HTTP = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(CONNECT_SECONDS))
			.sslContext(sslContext())
			.version(HttpClient.Version.HTTP_1_1).build();

	private static volatile long downUntil;

	static {
		LOG.log(Level.INFO, "AI config: baseUrl={0}, model={1}, key: {2},"
				+ " mock={3}", new Object[] {baseUrl(), config("model",
				DEFAULT_MODEL), hasKey() ? "đã đặt" : "chưa đặt", isMock()});
	}

	/**
	 * Không tạo đối tượng.
	 * @author Pham Nhut Gia Huy
	 */
	private AiClient() {
	}

	/**
	 * Có thể trả lời được: chế độ thử hoặc đã đặt khóa.
	 * @author Pham Nhut Gia Huy
	 * @return true nếu bật
	 */
	public static boolean isEnabled() {
		return isMock() || hasKey();
	}

	/**
	 * Chế độ thử (-Dhomenest.ai.mock=true): bên gọi tự dựng câu giả.
	 * @author Pham Nhut Gia Huy
	 * @return true nếu bật chế độ thử
	 */
	public static boolean isMock() {
		return "true".equalsIgnoreCase(config("mock", ""));
	}

	/**
	 * Còn trong DOWN_SECONDS giây sau lần lỗi gần nhất.
	 * @author Pham Nhut Gia Huy
	 * @return true nếu tạm ngừng gọi AI
	 */
	public static boolean isDown() {
		return System.currentTimeMillis() < downUntil;
	}

	/**
	 * Đánh dấu tạm ngừng gọi AI trong DOWN_SECONDS giây (cả JVM).
	 * @author Pham Nhut Gia Huy
	 */
	public static void markDown() {
		downUntil = System.currentTimeMillis() + DOWN_SECONDS * 1000L;
	}

	/**
	 * Thời gian chờ tối đa một lần gọi.
	 * @author Pham Nhut Gia Huy
	 * @return số giây
	 */
	public static int timeoutSeconds() {
		return TIMEOUT_SECONDS;
	}

	/**
	 * Chế độ thử: câu chứa [mock:timeout], [mock:error] hoặc
	 * [mock:busy] thì giả lập lỗi tương ứng. Không thử thì bỏ qua.
	 * @author Pham Nhut Gia Huy
	 * @param text câu hỏi của khách
	 */
	public static void mockFault(String text) {
		if (!isMock() || text == null) {
			return;
		}
		String key = text.contains("[mock:timeout]") ? "timeout"
				: text.contains("[mock:error]") ? "failed"
				: text.contains("[mock:busy]") ? "busy" : null;
		if (key != null) {
			markDown();
			throw new BusinessException("error.ai." + key);
		}
	}

	/**
	 * Gọi API thật. Chế độ thử hoặc chưa có khóa thì ném lỗi
	 * error.ai.disabled (bên gọi tự kiểm isMock).
	 * @author Pham Nhut Gia Huy
	 * @param system chỉ dẫn hệ thống
	 * @param turns các lượt hội thoại, lượt cuối là của khách
	 * @param maxTokens giới hạn token của câu trả lời
	 * @return câu trả lời và cờ bị cắt
	 */
	public static Reply complete(String system, List<Turn> turns,
			int maxTokens) {
		if (isMock() || !hasKey()) {
			throw new BusinessException("error.ai.disabled");
		}
		long start = System.currentTimeMillis();
		try {
			HttpResponse<String> r = HTTP.send(request(system, turns,
					maxTokens), HttpResponse.BodyHandlers.ofString());
			int code = r.statusCode();
			if (code == 429) {
				throw fail("error.ai.busy", "HTTP 429");
			}
			if (code / 100 != 2) {
				throw fail("error.ai.failed", "HTTP " + code + " "
						+ cut(r.body()));
			}
			return read(r.body(), start);
		} catch (HttpTimeoutException e) {
			throw fail("error.ai.timeout", "timeout");
		} catch (IOException | IllegalArgumentException e) {
			throw fail("error.ai.failed", causes(e));
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new BusinessException("error.ai.failed");
		}
	}

	/**
	 * Cắt từ dấu { đầu tới dấu } cuối rồi đọc thành đối tượng JSON.
	 * @author Pham Nhut Gia Huy
	 * @param text chữ AI trả về (có thể kèm rào markdown)
	 * @return đối tượng JSON, hoặc null nếu hỏng
	 */
	public static JsonObject extractJson(String text) {
		int from = text == null ? -1 : text.indexOf('{');
		int to = text == null ? -1 : text.lastIndexOf('}');
		if (from < 0 || to <= from) {
			return null;
		}
		try (var reader = Json.createReader(
				new StringReader(text.substring(from, to + 1)))) {
			return reader.readObject();
		} catch (JsonException | IllegalStateException e) {
			return null;
		}
	}

	/**
	 * Đọc giá trị chuỗi của một trường kể cả khi JSON bị cắt giữa chừng.
	 * @author Pham Nhut Gia Huy
	 * @param text chữ AI trả về
	 * @param field tên trường cần đọc
	 * @return giá trị đã giải mã, hoặc null nếu không có
	 */
	public static String readTextField(String text, String field) {
		int at = text == null ? -1 : text.indexOf("\"" + field + "\"");
		int quote = at < 0 ? -1 : text.indexOf('"',
				text.indexOf(':', at) + 1);
		if (quote < 0 || text.indexOf(':', at) < 0) {
			return null;
		}
		StringBuilder out = new StringBuilder();
		for (int i = quote + 1; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c == '"') {
				break;
			}
			if (c != '\\' || i + 1 >= text.length()) {
				out.append(c);
				continue;
			}
			char e = text.charAt(++i);
			if (e == 'u' && i + 4 < text.length()) {
				out.append(unicode(text.substring(i + 1, i + 5)));
				i += 4;
			} else {
				out.append(e == 'n' ? '\n' : e == 't' ? '\t' : e);
			}
		}
		return out.toString();
	}

	/**
	 * Ảnh thành data URL để gửi kèm tin nhắn.
	 * @author Pham Nhut Gia Huy
	 * @param image nội dung ảnh
	 * @param mime kiểu ảnh, VD image/jpeg
	 * @return chuỗi data:...;base64,...
	 */
	public static String toDataUrl(byte[] image, String mime) {
		return "data:" + mime + ";base64,"
				+ Base64.getEncoder().encodeToString(image);
	}

	private static boolean hasKey() {
		return !key().isEmpty();
	}

	private static String key() {
		String v = System.getenv(KEY_ENV);
		return v == null ? "" : v.trim();
	}

	private static String config(String name, String fallback) {
		String v = System.getProperty(PREFIX + name);
		return v == null || v.isBlank() ? fallback : v.trim();
	}

	private static String baseUrl() {
		String url = config("baseUrl", DEFAULT_BASE_URL);
		return url.endsWith("/") ? url : url + "/";
	}

	private static String cut(String s) {
		return s == null || s.length() <= LOG_BODY ? s
				: s.substring(0, LOG_BODY);
	}

	private static char unicode(String hex) {
		try {
			return (char) Integer.parseInt(hex, 16);
		} catch (NumberFormatException e) {
			return '?';
		}
	}

	/** Ghi log (không kèm khóa), đánh dấu tạm ngừng, trả lỗi để ném. */
	private static BusinessException fail(String key, String why) {
		LOG.log(Level.WARNING, "AI call failed: {0}", why);
		markDown();
		return new BusinessException(key);
	}

	/**
	 * SSLContext tin cả kho cacerts của JDK lẫn kho gốc của Windows, vì
	 * kho mặc định của GlassFish có thể thiếu chứng chỉ gốc (hoặc máy
	 * đi qua phần mềm quét HTTPS đã cài chứng chỉ vào Windows). Vẫn kiểm
	 * chứng chỉ đầy đủ. Lỗi nạp một kho thì bỏ qua kho đó.
	 */
	private static SSLContext sslContext() {
		List<X509TrustManager> managers = new ArrayList<>();
		String home = System.getProperty("java.home", "");
		addTrust(managers, "JKS",
				Path.of(home, "lib", "security", "cacerts"));
		if (System.getProperty("os.name", "").contains("Windows")) {
			addTrust(managers, "Windows-ROOT", null);
		}
		try {
			SSLContext ctx = SSLContext.getInstance("TLS");
			ctx.init(null, managers.isEmpty() ? null : new TrustManager[] {
					new MergedTrust(managers)}, null);
			return ctx;
		} catch (GeneralSecurityException e) {
			LOG.log(Level.WARNING, "AI ssl init failed: {0}", causes(e));
			try {
				return SSLContext.getDefault();
			} catch (NoSuchAlgorithmException ex) {
				throw new IllegalStateException(ex);
			}
		}
	}

	private static void addTrust(List<X509TrustManager> into, String type,
			Path file) {
		try {
			KeyStore ks = KeyStore.getInstance(type);
			if (file == null) {
				ks.load(null, null);
			} else {
				try (InputStream in = Files.newInputStream(file)) {
					ks.load(in, "changeit".toCharArray());
				}
			}
			TrustManagerFactory f = TrustManagerFactory.getInstance(
					TrustManagerFactory.getDefaultAlgorithm());
			f.init(ks);
			for (TrustManager t : f.getTrustManagers()) {
				if (t instanceof X509TrustManager x) {
					into.add(x);
				}
			}
		} catch (GeneralSecurityException | IOException
				| RuntimeException e) {
			LOG.log(Level.INFO, "AI trust store {0} skipped", type);
		}
	}

	/** Chuỗi nguyên nhân (lớp và thông điệp), không kèm header hay body. */
	private static String causes(Throwable e) {
		StringBuilder out = new StringBuilder();
		for (Throwable t = e; t != null && out.length() < LOG_BODY
				&& out.length() < 2 * LOG_BODY; t = t.getCause()) {
			out.append(out.length() == 0 ? "" : " <- ")
					.append(t.getClass().getSimpleName()).append(": ")
					.append(t.getMessage());
			if (t.getCause() == t) {
				break;
			}
		}
		return cut(out.toString());
	}

	private static HttpRequest request(String system, List<Turn> turns,
			int maxTokens) {
		String base = baseUrl();
		JsonArrayBuilder messages = Json.createArrayBuilder()
				.add(message("system", system, List.of()));
		for (Turn t : turns) {
			messages.add(message(t.getRole(), t.getText(), t.getImages()));
		}
		JsonObjectBuilder body = Json.createObjectBuilder()
				.add("model", config("model", DEFAULT_MODEL))
				.add("messages", messages).add("max_tokens", maxTokens)
				.add("temperature", 0.4);
		if (GOOGLE_HOST.equals(URI.create(base).getHost())) {
			body.add("reasoning_effort", "minimal");
		}
		return HttpRequest.newBuilder(URI.create(base + "chat/completions"))
				.timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
				.header("Authorization", "Bearer " + key())
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(
						body.build().toString())).build();
	}

	private static JsonObject message(String role, String text,
			List<String> images) {
		JsonObjectBuilder m = Json.createObjectBuilder().add("role", role);
		if (images.isEmpty()) {
			return m.add("content", text).build();
		}
		JsonArrayBuilder parts = Json.createArrayBuilder().add(
				Json.createObjectBuilder().add("type", "text")
						.add("text", text));
		for (String url : images) {
			parts.add(Json.createObjectBuilder().add("type", "image_url")
					.add("image_url", Json.createObjectBuilder()
							.add("url", url)));
		}
		return m.add("content", parts).build();
	}

	private static Reply read(String body, long start) {
		try (var reader = Json.createReader(new StringReader(body))) {
			JsonObject root = reader.readObject();
			JsonObject choice = root.getJsonArray("choices")
					.getJsonObject(0);
			JsonValue content = choice.getJsonObject("message")
					.get("content");
			String finish = choice.getString("finish_reason", "");
			JsonObject usage = root.getJsonObject("usage");
			LOG.log(Level.INFO, "AI reply: model={0}, {1} ms, tokens={2},"
					+ " finish_reason={3}", new Object[] {config("model",
					DEFAULT_MODEL), System.currentTimeMillis() - start,
					usage == null ? "?" : usage.get("total_tokens"),
					finish});
			boolean truncated = "length".equals(finish);
			if (content != null && content.getValueType()
					== JsonValue.ValueType.STRING) {
				return new Reply(((JsonString) content).getString(),
						truncated);
			}
			if (truncated) {
				return new Reply("", true);
			}
			throw fail("error.ai.failed", "no content");
		} catch (JsonException | ClassCastException
				| NullPointerException | IndexOutOfBoundsException e) {
			throw fail("error.ai.failed", "bad JSON");
		}
	}


	/**
	 * Gộp nhiều kho tin cậy: chứng chỉ hợp lệ với kho nào cũng được.
	 * @author Pham Nhut Gia Huy
	 */
	private static final class MergedTrust implements X509TrustManager {

		private final List<X509TrustManager> managers;

		MergedTrust(List<X509TrustManager> managers) {
			this.managers = List.copyOf(managers);
		}

		@Override
		public void checkServerTrusted(X509Certificate[] chain, String type)
				throws CertificateException {
			CertificateException last = new CertificateException("no store");
			for (X509TrustManager m : managers) {
				try {
					m.checkServerTrusted(chain, type);
					return;
				} catch (CertificateException e) {
					last = e;
				}
			}
			throw last;
		}

		@Override
		public void checkClientTrusted(X509Certificate[] chain, String type)
				throws CertificateException {
			throw new CertificateException("client auth not supported");
		}

		@Override
		public X509Certificate[] getAcceptedIssuers() {
			return managers.stream().flatMap(m -> Stream.of(
					m.getAcceptedIssuers())).toArray(X509Certificate[]::new);
		}
	}


	/**
	 * Một lượt hội thoại gửi cho AI.
	 * @author Pham Nhut Gia Huy
	 */
	public static final class Turn implements Serializable {

		private static final long serialVersionUID = 1L;

		private final String role;
		private final String text;
		private final List<String> images;

		/**
		 * Lượt chỉ có chữ.
		 * @author Pham Nhut Gia Huy
		 * @param role user hoặc assistant
		 * @param text nội dung
		 */
		public Turn(String role, String text) {
			this(role, text, List.of());
		}

		/**
		 * Lượt có chữ và ảnh.
		 * @author Pham Nhut Gia Huy
		 * @param role user hoặc assistant
		 * @param text nội dung
		 * @param imageDataUrls ảnh dạng data URL (xem toDataUrl)
		 */
		public Turn(String role, String text, List<String> imageDataUrls) {
			this.role = role;
			this.text = text;
			this.images = imageDataUrls == null ? List.of()
					: List.copyOf(imageDataUrls);
		}

		public String getRole() {
			return role;
		}

		public String getText() {
			return text;
		}

		public List<String> getImages() {
			return images;
		}
	}


	/**
	 * Câu trả lời của AI.
	 * @author Pham Nhut Gia Huy
	 */
	public static final class Reply implements Serializable {

		private static final long serialVersionUID = 1L;

		private final String text;
		private final boolean truncated;

		/**
		 * Tạo câu trả lời.
		 * @author Pham Nhut Gia Huy
		 * @param text nội dung (choices[0].message.content)
		 * @param truncated true nếu finish_reason là length
		 */
		public Reply(String text, boolean truncated) {
			this.text = text;
			this.truncated = truncated;
		}

		public String getText() {
			return text;
		}

		public boolean isTruncated() {
			return truncated;
		}
	}
}
