package dao;

import models.User;
import utils.MysqlPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý truy vấn CSDL liên quan đến bảng users.
 * Bao gồm: đăng ký, đăng nhập, quản lý tài khoản.
 */
public class UserDAO {

    /**
     * Thêm user mới vào CSDL (đăng ký).
     * @return true nếu thêm thành công
     */
    public boolean insert(User user) {
        String sql = "INSERT INTO users (username, password, full_name, role, is_active) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole());
            ps.setBoolean(5, user.isActive());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể thêm tài khoản: " + e.getMessage());
            return false;
        }
    }

    /**
     * Tìm user theo username (dùng cho đăng nhập, kiểm tra trùng).
     */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể tìm tài khoản: " + e.getMessage());
        }
        return null;
    }

    /**
     * Tìm user theo ID.
     */
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể tìm tài khoản: " + e.getMessage());
        }
        return null;
    }

    /**
     * Lấy danh sách tất cả user.
     */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy danh sách user: " + e.getMessage());
        }
        return users;
    }

    /**
     * Cập nhật trạng thái hoạt động (ban/unban) của user.
     */
    public boolean updateActiveStatus(int userId, boolean isActive) {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isActive);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể cập nhật trạng thái: " + e.getMessage());
            return false;
        }
    }

    /**
     * Đếm số lượng Manager đang hoạt động (dùng để chặn vô hiệu hóa manager duy nhất).
     */
    public int countActiveManagers() {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'MANAGER' AND is_active = 1";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể đếm manager: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Chuyển đổi ResultSet thành đối tượng User.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}
