package util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    /**
     * Hash mật khẩu trước khi lưu vào database
     * @param plainPassword mật khẩu người dùng nhập
     * @return mật khẩu đã được hash bằng BCrypt
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    /**
     * So sánh mật khẩu người dùng nhập với mật khẩu đã hash trong DB
     * @param plainPassword mật khẩu nhập từ form
     * @param hashedPassword mật khẩu đã hash lưu trong DB
     * @return true nếu đúng, false nếu sai
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}
