package dao;

import models.MenuItem;
import utils.MysqlPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý truy vấn CSDL liên quan đến bảng menu_items.
 * Bao gồm: CRUD thực đơn (đồ ăn, đồ uống).
 */
public class MenuItemDAO {

    /**
     * Thêm món mới vào thực đơn.
     */
    public boolean insert(MenuItem item) {
        String sql = "INSERT INTO menu_items (name, category, price, stock, is_available) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setDouble(3, item.getPrice());
            ps.setInt(4, item.getStock());
            ps.setBoolean(5, item.isAvailable());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể thêm món: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cập nhật thông tin món ăn theo ID.
     */
    public boolean update(MenuItem item) {
        String sql = "UPDATE menu_items SET name = ?, category = ?, price = ?, stock = ?, is_available = ? WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setDouble(3, item.getPrice());
            ps.setInt(4, item.getStock());
            ps.setBoolean(5, item.isAvailable());
            ps.setInt(6, item.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể cập nhật món: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xóa món khỏi thực đơn theo ID.
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM menu_items WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể xóa món: " + e.getMessage());
            return false;
        }
    }

    /**
     * Tìm món theo ID.
     */
    public MenuItem findById(int id) {
        String sql = "SELECT * FROM menu_items WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToMenuItem(rs);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể tìm món: " + e.getMessage());
        }
        return null;
    }

    /**
     * Lấy toàn bộ thực đơn (chỉ các món còn khả dụng).
     */
    public List<MenuItem> findAllAvailable() {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE is_available = 1 ORDER BY category, id";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapResultSetToMenuItem(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy thực đơn: " + e.getMessage());
        }
        return items;
    }

    /**
     * Lấy toàn bộ thực đơn (kể cả không khả dụng, dùng cho Manager).
     */
    public List<MenuItem> findAll() {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items ORDER BY category, id";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapResultSetToMenuItem(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy thực đơn: " + e.getMessage());
        }
        return items;
    }

    /**
     * Tìm kiếm món theo tên (tìm kiếm tương đối - LIKE).
     */
    public List<MenuItem> searchByName(String keyword) {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE name LIKE ? ORDER BY category, id";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(mapResultSetToMenuItem(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể tìm kiếm: " + e.getMessage());
        }
        return items;
    }

    /**
     * Cập nhật tồn kho đồ uống (trừ số lượng khi được duyệt).
     */
    public boolean updateStock(int id, int newStock) {
        String sql = "UPDATE menu_items SET stock = ? WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể cập nhật tồn kho: " + e.getMessage());
            return false;
        }
    }

    /**
     * Chuyển đổi ResultSet thành đối tượng MenuItem.
     */
    private MenuItem mapResultSetToMenuItem(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem();
        item.setId(rs.getInt("id"));
        item.setName(rs.getString("name"));
        item.setCategory(rs.getString("category"));
        item.setPrice(rs.getDouble("price"));
        item.setStock(rs.getInt("stock"));
        item.setAvailable(rs.getBoolean("is_available"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        return item;
    }
}
