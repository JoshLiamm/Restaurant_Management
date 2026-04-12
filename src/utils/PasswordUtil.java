package utils;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Tiện ích mã hóa mật khẩu sử dụng BCrypt.
 * Đảm bảo mật khẩu không lưu dạng plain text trong CSDL.
 */
public class PasswordUtil {

    /**
     * Hash mật khẩu bằng BCrypt.
     * @param plainPassword Mật khẩu gốc (plain text)
     * @return Chuỗi đã hash
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    /**
     * Kiểm tra mật khẩu nhập vào có khớp với hash đã lưu không.
     * @param plainPassword Mật khẩu người dùng nhập
     * @param hashedPassword Hash đã lưu trong DB
     * @return true nếu khớp
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}
