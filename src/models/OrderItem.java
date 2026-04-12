package models;

import java.sql.Timestamp;

/**
 * Model đại diện cho chi tiết một món trong đơn hàng.
 * Trạng thái luồng: PENDING -> APPROVED -> COOKING -> READY -> SERVED
 * (CANCELLED nếu khách hủy hoặc manager từ chối duyệt)
 */
public class OrderItem {
    private int id;
    private int orderId;
    private int menuItemId;
    private int quantity;
    private String orderStatus;     // PENDING / APPROVED / COOKING / READY / SERVED / CANCELLED
    private Timestamp createdAt;

    // Thông tin bổ sung để hiển thị
    private String menuItemName;
    private double menuItemPrice;
    private String tableName;
    private String customerName;

    public OrderItem() {}

    public OrderItem(int orderId, int menuItemId, int quantity) {
        this.orderId = orderId;
        this.menuItemId = menuItemId;
        this.quantity = quantity;
        this.orderStatus = "PENDING";
    }

    // --- Getter & Setter ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getMenuItemId() { return menuItemId; }
    public void setMenuItemId(int menuItemId) { this.menuItemId = menuItemId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getMenuItemName() { return menuItemName; }
    public void setMenuItemName(String menuItemName) { this.menuItemName = menuItemName; }

    public double getMenuItemPrice() { return menuItemPrice; }
    public void setMenuItemPrice(double menuItemPrice) { this.menuItemPrice = menuItemPrice; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    @Override
    public String toString() {
        String statusVn;
        switch (orderStatus) {
            case "PENDING":   statusVn = "Chờ duyệt"; break;
            case "APPROVED":  statusVn = "Đã duyệt"; break;
            case "COOKING":   statusVn = "Đang nấu"; break;
            case "READY":     statusVn = "Đã xong"; break;
            case "SERVED":    statusVn = "Đã phục vụ"; break;
            case "CANCELLED": statusVn = "Đã hủy"; break;
            default:          statusVn = orderStatus;
        }
        return String.format("| %-4d | %-25s | %-5d | %,12.0f đ | %-12s |",
                id, menuItemName, quantity, menuItemPrice * quantity, statusVn);
    }
}
