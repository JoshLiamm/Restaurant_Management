package utils;

import dao.UserDAO;
import models.User;

/**
 * Khởi tạo dữ liệu mẫu lần đầu chạy chương trình.
 * Hash mật khẩu đúng cách bằng BCrypt thay vì hardcode trong SQL.
 */
public class DatabaseSeeder {
    private static final UserDAO userDAO = new UserDAO();

    public static void seed() {
        // Chỉ insert nếu chưa tồn tại (tránh chạy lại bị lỗi trùng)
        insertUserIfNotExists("admin",      "123456", "Admin Quản lý Nhà Hàng", "MANAGER");
        insertUserIfNotExists("chef01",     "123456", "Đầu bếp Minh",     "CHEF");
        insertUserIfNotExists("customer01", "123456", "Khách Hùng",       "CUSTOMER");
    }

    private static void insertUserIfNotExists(String username, String password,
                                               String fullName, String role) {
        if (userDAO.findByUsername(username) == null) {
            User user = new User(username, PasswordUtil.hashPassword(password), fullName, role);
            userDAO.insert(user);
        }
    }
}