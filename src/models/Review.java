package models;

import java.sql.Timestamp;

/**
 * Model đại diện cho đánh giá (review) của khách hàng.
 * Khách có thể đánh giá chung nhà hàng hoặc từng món ăn cụ thể.
 */
public class Review {
    private int id;
    private int userId;
    private Integer orderId;        // Có thể null
    private Integer menuItemId;     // null = đánh giá chung nhà hàng
    private int rating;             // 1-5 sao
    private String comment;
    private Timestamp createdAt;

    // Thông tin bổ sung để hiển thị
    private String customerName;
    private String menuItemName;

    public Review() {}

    public Review(int userId, Integer orderId, Integer menuItemId, int rating, String comment) {
        this.userId = userId;
        this.orderId = orderId;
        this.menuItemId = menuItemId;
        this.rating = rating;
        this.comment = comment;
    }

    // --- Getter & Setter ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }

    public Integer getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Integer menuItemId) { this.menuItemId = menuItemId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getMenuItemName() { return menuItemName; }
    public void setMenuItemName(String menuItemName) { this.menuItemName = menuItemName; }

    @Override
    public String toString() {
        String stars = "★".repeat(rating) + "☆".repeat(5 - rating);
        String itemInfo = menuItemName != null ? menuItemName : "Nhà hàng (chung)";
        return String.format("| %-4d | %-15s | %-20s | %s | %-30s |",
                id, customerName, itemInfo, stars, comment != null ? comment : "");
    }
}
