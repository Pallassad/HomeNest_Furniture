//---------------------------- MAIN ----------------------------//
//  Filename		:	UploadService.java
//  Purpose			:	Luu anh tai len ra thu muc ngoai file WAR
//  Create date		:	03/12/2026
//  Author			:	Nguyen Ngoc Tuong Vy
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.service;

import com.furniture.exception.BusinessException;

import jakarta.ejb.Stateless;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;


/**
 * Lưu ảnh tải lên ra thư mục ngoài file WAR.
 *
 * Thư mục gốc: biến môi trường HOMENEST_UPLOAD_DIR, không có thì dùng
 * {thư mục người dùng}/homenest-uploads (Windows:
 * C:\Users\{tên}\homenest-uploads).
 *
 * Kiểu ảnh nhận dạng theo vài byte đầu của file, không theo tên file,
 * và không nhận SVG (SVG chứa được script).
 * @author Nguyen Ngoc Tuong Vy
 */
@Stateless
public class UploadService implements UploadServiceLocal {

	private static final Logger LOG =
			Logger.getLogger(UploadService.class.getName());
	private static final String URL_PREFIX = "/uploads/";
	private static final Pattern FOLDER = Pattern.compile("^[a-z]{2,20}$");
	private static final Pattern NAME = Pattern.compile(
			"^[a-z]{2,20}/[0-9a-f]{32}\\.(jpg|png|gif|webp)$");
	private static final int HEADER = 12;
	private static final int CHUNK = 8192;

	/**
	 * Lưu ảnh, kiểm tra kiểu và dung lượng.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param folder thư mục con (VD "posts")
	 * @param in nội dung file
	 * @return đường dẫn /uploads/... để lưu vào CSDL
	 */
	@Override
	public String save(String folder, InputStream in) {
		if (in == null || folder == null || !FOLDER.matcher(folder)
				.matches()) {
			throw new BusinessException("error.upload.failed");
		}
		BufferedInputStream buf = new BufferedInputStream(in);
		String ext = detect(buf);
		if (ext == null) {
			throw new BusinessException("error.upload.type");
		}
		String relative = folder + "/" + UUID.randomUUID().toString()
				.replace("-", "") + "." + ext;
		Path target = root().resolve(relative);
		boolean tooLarge = false;
		try {
			Files.createDirectories(target.getParent());
			try (OutputStream out = Files.newOutputStream(target)) {
				tooLarge = copy(buf, out);
			}
		} catch (IOException e) {
			LOG.log(Level.WARNING, "Khong luu duoc anh " + target, e);
			deleteQuietly(target);
			throw new BusinessException("error.upload.failed");
		}
		if (tooLarge) {
			deleteQuietly(target);
			throw new BusinessException("error.upload.tooLarge");
		}
		return URL_PREFIX + relative;
	}

	/**
	 * Tìm file trên đĩa, chặn đường dẫn lạ.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param relative phần sau "/uploads/"
	 * @return file, hoặc null
	 */
	@Override
	public Path resolve(String relative) {
		if (relative == null || !NAME.matcher(relative).matches()) {
			return null;
		}
		Path root = root();
		Path p = root.resolve(relative).normalize();
		return p.startsWith(root) && Files.isRegularFile(p) ? p : null;
	}

	/**
	 * Xóa ảnh đã tải lên; link ngoài hoặc null thì bỏ qua.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param url đường dẫn đã lưu trong CSDL
	 */
	@Override
	public void delete(String url) {
		if (url == null || !url.startsWith(URL_PREFIX)) {
			return;
		}
		Path p = resolve(url.substring(URL_PREFIX.length()));
		if (p != null) {
			deleteQuietly(p);
		}
	}

	// ===================== HÀM NỘI BỘ =====================

	/**
	 * Thư mục gốc chứa ảnh.
	 * @author Nguyen Ngoc Tuong Vy
	 * @return đường dẫn tuyệt đối
	 */
	private static Path root() {
		String dir = System.getenv("HOMENEST_UPLOAD_DIR");
		Path p = dir == null || dir.isBlank()
				? Paths.get(System.getProperty("user.home"),
						"homenest-uploads")
				: Paths.get(dir);
		return p.toAbsolutePath().normalize();
	}

	/**
	 * Đọc vài byte đầu để biết kiểu ảnh, rồi trả luồng về đầu file.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param buf luồng đọc file (hỗ trợ mark/reset)
	 * @return đuôi file (jpg, png, gif, webp), hoặc null nếu không phải
	 *     ảnh được hỗ trợ
	 */
	private static String detect(BufferedInputStream buf) {
		byte[] h;
		try {
			buf.mark(HEADER);
			h = buf.readNBytes(HEADER);
			buf.reset();
		} catch (IOException e) {
			return null;
		}
		if (h.length < HEADER) {
			return null;
		}
		if ((h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8
				&& (h[2] & 0xFF) == 0xFF) {
			return "jpg";
		}
		if ((h[0] & 0xFF) == 0x89 && ascii(h, 1, "PNG")) {
			return "png";
		}
		if (ascii(h, 0, "GIF8")) {
			return "gif";
		}
		if (ascii(h, 0, "RIFF") && ascii(h, 8, "WEBP")) {
			return "webp";
		}
		return null;
	}

	/**
	 * So một đoạn byte với chuỗi ASCII.
	 * @author Nguyen Ngoc Tuong Vy
	 * @param h mảng byte đầu file
	 * @param offset vị trí bắt đầu so
	 * @param text chuỗi cần khớp
	 * @return true nếu khớp
	 */
	private static boolean ascii(byte[] h, int offset, String text) {
		byte[] t = text.getBytes(StandardCharsets.US_ASCII);
		for (int i = 0; i < t.length; i++) {
			if (h[offset + i] != t[i]) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Chép dữ liệu, dừng ngay khi vượt MAX_BYTES (không đọc hết file
	 * quá lớn vào đĩa).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param in luồng đọc
	 * @param out luồng ghi
	 * @return true nếu file vượt dung lượng cho phép
	 * @throws IOException lỗi đọc / ghi
	 */
	private static boolean copy(InputStream in, OutputStream out)
			throws IOException {
		byte[] chunk = new byte[CHUNK];
		long total = 0;
		int n = in.read(chunk);
		while (n != -1) {
			total += n;
			if (total > MAX_BYTES) {
				return true;
			}
			out.write(chunk, 0, n);
			n = in.read(chunk);
		}
		return false;
	}

	/**
	 * Xóa file, lỗi thì chỉ ghi log (không làm hỏng thao tác chính).
	 * @author Nguyen Ngoc Tuong Vy
	 * @param p file cần xóa
	 */
	private static void deleteQuietly(Path p) {
		try {
			Files.deleteIfExists(p);
		} catch (IOException e) {
			LOG.log(Level.WARNING, "Khong xoa duoc anh " + p, e);
		}
	}
}
