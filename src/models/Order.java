package models;

import java.sql.Timestamp;

/**
 * Model đại diện cho một đơn hàng (order) của khách.
 * Mỗi order gắn với 1 user (khách) và 1 bàn ăn.
 * Trạng thái: ACTIVE (đang dùng) / COMPLETED (đã thanh toán).
 */
public class Order {
    private int id;
    private int userId;
    private int tableId;
    private String status;          // ACTIVE / COMPLETED
    private double totalAmount;
    private Timestamp createdAt;
    private Timestamp checkedOutAt;

    // Thông tin bổ sung để hiển thị (không lưu DB trực tiếp)
    private String tableName;
    private String customerName;

    public Order() {}

    public Order(int userId, int tableId) {
        this.userId = userId;
        this.tableId = tableId;
        this.status = "ACTIVE";
        this.totalAmount = 0;
    }

    // --- Getter & Setter ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getTableId() { return tableId; }
    public void setTableId(int tableId) { this.tableId = tableId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getCheckedOutAt() { return checkedOutAt; }
    public void setCheckedOutAt(Timestamp checkedOutAt) { this.checkedOutAt = checkedOutAt; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
}
