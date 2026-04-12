package dao;

import models.Order;
import utils.MysqlPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý truy vấn CSDL liên quan đến bảng orders.
 * Bao gồm: tạo order, thanh toán, thống kê.
 */
public class OrderDAO {

    /**
     * Tạo đơn hàng mới, trả về ID tự sinh.
     */
    public int insert(Order order) {
        String sql = "INSERT INTO orders (user_id, table_id, status) VALUES (?, ?, ?)";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId());
            ps.setInt(2, order.getTableId());
            ps.setString(3, order.getStatus());
            ps.executeUpdate();

            // Lấy ID vừa được auto-generate
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể tạo đơn hàng: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Tìm đơn hàng ACTIVE của user tại một bàn cụ thể.
     * Một khách tại một bàn chỉ có tối đa 1 đơn ACTIVE.
     */
    public Order findActiveOrderByUserAndTable(int userId, int tableId) {
        String sql = "SELECT * FROM orders WHERE user_id = ? AND table_id = ? AND status = 'ACTIVE'";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, tableId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToOrder(rs);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể tìm đơn hàng: " + e.getMessage());
        }
        return null;
    }

    /**
     * Tìm tất cả đơn ACTIVE của một user (khách hàng).
     */
    public List<Order> findActiveOrdersByUser(int userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, t.table_name FROM orders o " +
                     "JOIN restaurant_tables t ON o.table_id = t.id " +
                     "WHERE o.user_id = ? AND o.status = 'ACTIVE' ORDER BY o.id";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                order.setTableName(rs.getString("table_name"));
                orders.add(order);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy danh sách đơn: " + e.getMessage());
        }
        return orders;
    }

    /**
     * Tìm đơn hàng theo ID.
     */
    public Order findById(int id) {
        String sql = "SELECT o.*, t.table_name, u.full_name as customer_name FROM orders o " +
                     "JOIN restaurant_tables t ON o.table_id = t.id " +
                     "JOIN users u ON o.user_id = u.id " +
                     "WHERE o.id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                order.setTableName(rs.getString("table_name"));
                order.setCustomerName(rs.getString("customer_name"));
                return order;
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể tìm đơn hàng: " + e.getMessage());
        }
        return null;
    }

    /**
     * Hoàn thành đơn hàng (thanh toán): cập nhật status, tổng tiền, thời điểm checkout.
     */
    public boolean checkout(int orderId, double totalAmount) {
        String sql = "UPDATE orders SET status = 'COMPLETED', total_amount = ?, checked_out_at = NOW() WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, totalAmount);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể thanh toán: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lấy tất cả đơn hàng ACTIVE (dùng cho Manager xem tổng quan).
     */
    public List<Order> findAllActive() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, t.table_name, u.full_name as customer_name FROM orders o " +
                     "JOIN restaurant_tables t ON o.table_id = t.id " +
                     "JOIN users u ON o.user_id = u.id " +
                     "WHERE o.status = 'ACTIVE' ORDER BY o.id";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                order.setTableName(rs.getString("table_name"));
                order.setCustomerName(rs.getString("customer_name"));
                orders.add(order);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy danh sách đơn: " + e.getMessage());
        }
        return orders;
    }

    /**
     * Thống kê doanh thu theo khoảng thời gian.
     */
    public double getRevenueByDateRange(String startDate, String endDate) {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders " +
                     "WHERE status = 'COMPLETED' AND DATE(checked_out_at) BETWEEN ? AND ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, startDate);
            ps.setString(2, endDate);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể thống kê doanh thu: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Chuyển đổi ResultSet thành đối tượng Order.
     */
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setTableId(rs.getInt("table_id"));
        order.setStatus(rs.getString("status"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        order.setCheckedOutAt(rs.getTimestamp("checked_out_at"));
        return order;
    }
}
