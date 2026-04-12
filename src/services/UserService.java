package services;

import dao.UserDAO;
import models.User;
import utils.PasswordUtil;

import java.util.List;

/**
 * Service xử lý nghiệp vụ liên quan đến tài khoản người dùng.
 * Bao gồm: đăng ký, đăng nhập, quản lý người dùng.
 */
public class UserService {
    private final UserDAO userDAO = new UserDAO();

    /**
     * Đăng ký tài khoản khách hàng mới.
     * Kiểm tra: username không trùng, thông tin không rỗng.
     * Mật khẩu được hash trước khi lưu.
     */
    public boolean register(String username, String password, String fullName) {
        // Kiểm tra username đã tồn tại chưa
        if (userDAO.findByUsername(username) != null) {
            System.out.println("  [!] Tên đăng nhập '" + username + "' đã tồn tại.");
            return false;
        }

        // Hash mật khẩu và tạo user mới (mặc định role = CUSTOMER)
        User user = new User(username, PasswordUtil.hashPassword(password), fullName, "CUSTOMER");
        return userDAO.insert(user);
    }

    /**
     * Đăng nhập hệ thống.
     * Kiểm tra: username tồn tại, mật khẩu khớp, tài khoản còn hoạt động.
     * @return User nếu đăng nhập thành công, null nếu thất bại
     */
    public User login(String username, String password) {
        User user = userDAO.findByUsername(username);

        if (user == null) {
            System.out.println("  [!] Tên đăng nhập không tồn tại.");
            return null;
        }

        if (!user.isActive()) {
            System.out.println("  [!] Tài khoản đã bị vô hiệu hóa. Liên hệ quản lý.");
            return null;
        }

        if (!PasswordUtil.checkPassword(password, user.getPassword())) {
            System.out.println("  [!] Mật khẩu không chính xác.");
            return null;
        }

        return user;
    }

    /**
     * Tạo tài khoản đầu bếp (chỉ Manager được dùng).
     */
    public boolean createChefAccount(String username, String password, String fullName) {
        if (userDAO.findByUsername(username) != null) {
            System.out.println("  [!] Tên đăng nhập '" + username + "' đã tồn tại.");
            return false;
        }
        User user = new User(username, PasswordUtil.hashPassword(password), fullName, "CHEF");
        return userDAO.insert(user);
    }

    /**
     * Lấy danh sách tất cả người dùng.
     */
    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    /**
     * Vô hiệu hóa (ban) tài khoản.
     * Chặn không cho vô hiệu hóa manager duy nhất còn lại.
     */
    public boolean deactivateUser(int userId) {
        User user = userDAO.findById(userId);
        if (user == null) {
            System.out.println("  [!] Không tìm thấy tài khoản có ID: " + userId);
            return false;
        }

        // Kiểm tra: không cho ban manager duy nhất
        if (user.getRole().equals("MANAGER") && userDAO.countActiveManagers() <= 1) {
            System.out.println("  [!] Không thể vô hiệu hóa quản lý duy nhất trong hệ thống!");
            return false;
        }

        return userDAO.updateActiveStatus(userId, false);
    }

    /**
     * Kích hoạt lại tài khoản bị vô hiệu hóa.
     */
    public boolean activateUser(int userId) {
        User user = userDAO.findById(userId);
        if (user == null) {
            System.out.println("  [!] Không tìm thấy tài khoản có ID: " + userId);
            return false;
        }
        return userDAO.updateActiveStatus(userId, true);
    }
}
