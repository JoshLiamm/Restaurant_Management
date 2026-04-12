package dao;

import models.OrderItem;
import utils.MysqlPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý truy vấn CSDL liên quan đến bảng order_items.
 * Bao gồm: thêm món vào đơn, cập nhật trạng thái, xem chi tiết.
 */
public class OrderItemDAO {

    /**
     * Thêm một món vào đơn hàng.
     */
    public boolean insert(OrderItem item) {
        String sql = "INSERT INTO order_items (order_id, menu_item_id, quantity, order_status) VALUES (?, ?, ?, ?)";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getMenuItemId());
            ps.setInt(3, item.getQuantity());
            ps.setString(4, item.getOrderStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể thêm món vào đơn: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lấy danh sách các món trong một đơn hàng (kèm thông tin tên, giá).
     */
    public List<OrderItem> findByOrderId(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.*, mi.name AS menu_item_name, mi.price AS menu_item_price " +
                     "FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "WHERE oi.order_id = ? ORDER BY oi.id";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(mapResultSetToOrderItem(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy chi tiết đơn: " + e.getMessage());
        }
        return items;
    }

    /**
     * Tìm OrderItem theo ID (kèm thông tin món, bàn, khách).
     */
    public OrderItem findById(int id) {
        String sql = "SELECT oi.*, mi.name AS menu_item_name, mi.price AS menu_item_price, " +
                     "t.table_name, u.full_name AS customer_name " +
                     "FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "JOIN orders o ON oi.order_id = o.id " +
                     "JOIN restaurant_tables t ON o.table_id = t.id " +
                     "JOIN users u ON o.user_id = u.id " +
                     "WHERE oi.id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                OrderItem item = mapResultSetToOrderItem(rs);
                item.setTableName(rs.getString("table_name"));
                item.setCustomerName(rs.getString("customer_name"));
                return item;
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể tìm OrderItem: " + e.getMessage());
        }
        return null;
    }

    /**
     * Cập nhật trạng thái của một OrderItem.
     */
    public boolean updateStatus(int id, String newStatus) {
        String sql = "UPDATE order_items SET order_status = ? WHERE id = ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể cập nhật trạng thái: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lấy tất cả order_items chưa hoàn thành (cho đầu bếp xem).
     * Chỉ lấy các món có status: PENDING, APPROVED, COOKING, READY.
     */
    public List<OrderItem> findAllActiveItems() {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.*, mi.name AS menu_item_name, mi.price AS menu_item_price, " +
                     "t.table_name, u.full_name AS customer_name " +
                     "FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "JOIN orders o ON oi.order_id = o.id " +
                     "JOIN restaurant_tables t ON o.table_id = t.id " +
                     "JOIN users u ON o.user_id = u.id " +
                     "WHERE oi.order_status IN ('APPROVED', 'COOKING', 'READY') " +
                     "ORDER BY oi.created_at ASC";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                OrderItem item = mapResultSetToOrderItem(rs);
                item.setTableName(rs.getString("table_name"));
                item.setCustomerName(rs.getString("customer_name"));
                items.add(item);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy danh sách món cho bếp: " + e.getMessage());
        }
        return items;
    }

    /**
     * Lấy danh sách món PENDING theo bàn (cho Manager duyệt).
     */
    public List<OrderItem> findPendingItemsByTable(int tableId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.*, mi.name AS menu_item_name, mi.price AS menu_item_price, " +
                     "t.table_name, u.full_name AS customer_name " +
                     "FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "JOIN orders o ON oi.order_id = o.id " +
                     "JOIN restaurant_tables t ON o.table_id = t.id " +
                     "JOIN users u ON o.user_id = u.id " +
                     "WHERE o.table_id = ? AND oi.order_status = 'PENDING' " +
                     "ORDER BY oi.created_at ASC";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderItem item = mapResultSetToOrderItem(rs);
                item.setTableName(rs.getString("table_name"));
                item.setCustomerName(rs.getString("customer_name"));
                items.add(item);
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy danh sách món cần duyệt: " + e.getMessage());
        }
        return items;
    }

    /**
     * Thống kê top món ăn được gọi nhiều nhất.
     * Trả về danh sách: [tên món, số lần gọi].
     */
    public List<String[]> getTopOrderedItems(int limit) {
        List<String[]> result = new ArrayList<>();
        String sql = "SELECT mi.name, SUM(oi.quantity) AS total_qty " +
                     "FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "WHERE oi.order_status != 'CANCELLED' " +
                     "GROUP BY mi.name ORDER BY total_qty DESC LIMIT ?";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.add(new String[]{rs.getString("name"), String.valueOf(rs.getInt("total_qty"))});
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể thống kê: " + e.getMessage());
        }
        return result;
    }

    /**
     * Chuyển đổi ResultSet thành đối tượng OrderItem.
     */
    private OrderItem mapResultSetToOrderItem(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(rs.getInt("id"));
        item.setOrderId(rs.getInt("order_id"));
        item.setMenuItemId(rs.getInt("menu_item_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setOrderStatus(rs.getString("order_status"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        item.setMenuItemName(rs.getString("menu_item_name"));
        item.setMenuItemPrice(rs.getDouble("menu_item_price"));
        return item;
    }
}
