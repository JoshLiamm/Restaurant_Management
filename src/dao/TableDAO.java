package dao;

import models.RestaurantTable;
import utils.MysqlPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý truy vấn CSDL liên quan đến bảng restaurant_tables.
 * Bao gồm: CRUD bàn ăn, cập nhật trạng thái bàn.
 */
public class TableDAO {

    /**
     * Thêm bàn ăn mới.
     */
    public boolean insert(RestaurantTable table) {
        String sql = "INSERT INTO restaurant_tables (table_name, capacity, status) VALUES (?, ?, ?)";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, table.getTableName());
            ps.setInt(2, table.getCapacity());
            ps.setString(3, table.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể thêm bàn: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cập nhật thông tin bàn ăn.
     */
    public boolean update(RestaurantTable table) {
        String sql = "UPDATE restaurant_tables SET table_name = ?, capacity = ?, status = ? WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, table.getTableName());
            ps.setInt(2, table.getCapacity());
            ps.setString(3, table.getStatus());
            ps.setInt(4, table.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể cập nhật bàn: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xóa bàn ăn theo ID.
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM restaurant_tables WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể xóa bàn: " + e.getMessage());
            return false;
        }
    }

    /**
     * Tìm bàn theo ID.
     */
    public RestaurantTable findById(int id) {
        String sql = "SELECT * FROM restaurant_tables WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToTable(rs);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể tìm bàn: " + e.getMessage());
        }
        return null;
    }

    /**
     * Lấy danh sách tất cả bàn.
     */
    public List<RestaurantTable> findAll() {
        List<RestaurantTable> tables = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables ORDER BY id";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tables.add(mapResultSetToTable(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy danh sách bàn: " + e.getMessage());
        }
        return tables;
    }

    /**
     * Lấy danh sách bàn trống (AVAILABLE).
     */
    public List<RestaurantTable> findAvailable() {
        List<RestaurantTable> tables = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables WHERE status = 'AVAILABLE' ORDER BY id";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tables.add(mapResultSetToTable(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy danh sách bàn trống: " + e.getMessage());
        }
        return tables;
    }

    /**
     * Cập nhật trạng thái bàn (AVAILABLE / OCCUPIED).
     */
    public boolean updateStatus(int tableId, String status) {
        String sql = "UPDATE restaurant_tables SET status = ? WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, tableId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể cập nhật trạng thái bàn: " + e.getMessage());
            return false;
        }
    }

    /**
     * Chuyển đổi ResultSet thành đối tượng RestaurantTable.
     */
    private RestaurantTable mapResultSetToTable(ResultSet rs) throws SQLException {
        RestaurantTable table = new RestaurantTable();
        table.setId(rs.getInt("id"));
        table.setTableName(rs.getString("table_name"));
        table.setCapacity(rs.getInt("capacity"));
        table.setStatus(rs.getString("status"));
        return table;
    }
}
