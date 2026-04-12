package dao;

import models.Review;
import utils.MysqlPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý truy vấn CSDL liên quan đến bảng reviews.
 * Bao gồm: thêm đánh giá, xem danh sách đánh giá.
 */
public class ReviewDAO {

    /**
     * Thêm đánh giá mới.
     */
    public boolean insert(Review review) {
        String sql = "INSERT INTO reviews (user_id, order_id, menu_item_id, rating, comment) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, review.getUserId());
            // order_id và menu_item_id có thể null
            if (review.getOrderId() != null) {
                ps.setInt(2, review.getOrderId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            if (review.getMenuItemId() != null) {
                ps.setInt(3, review.getMenuItemId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, review.getRating());
            ps.setString(5, review.getComment());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể thêm đánh giá: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lấy tất cả đánh giá (kèm tên khách, tên món).
     */
    public List<Review> findAll() {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name AS customer_name, mi.name AS menu_item_name " +
                     "FROM reviews r " +
                     "JOIN users u ON r.user_id = u.id " +
                     "LEFT JOIN menu_items mi ON r.menu_item_id = mi.id " +
                     "ORDER BY r.created_at DESC";
        try (Connection conn = MysqlPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reviews.add(mapResultSetToReview(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [Lỗi] Không thể lấy danh sách đánh giá: " + e.getMessage());
        }
        return reviews;
    }

    /**
     * Chuyển đổi ResultSet thành đối tượng Review.
     */
    private Review mapResultSetToReview(ResultSet rs) throws SQLException {
        Review review = new Review();
        review.setId(rs.getInt("id"));
        review.setUserId(rs.getInt("user_id"));

        int orderId = rs.getInt("order_id");
        review.setOrderId(rs.wasNull() ? null : orderId);

        int menuItemId = rs.getInt("menu_item_id");
        review.setMenuItemId(rs.wasNull() ? null : menuItemId);

        review.setRating(rs.getInt("rating"));
        review.setComment(rs.getString("comment"));
        review.setCreatedAt(rs.getTimestamp("created_at"));
        review.setCustomerName(rs.getString("customer_name"));
        review.setMenuItemName(rs.getString("menu_item_name"));
        return review;
    }
}
