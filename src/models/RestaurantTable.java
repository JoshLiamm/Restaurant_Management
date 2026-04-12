package models;

/**
 * Model đại diện cho bàn ăn trong nhà hàng.
 * Trạng thái: AVAILABLE (trống) / OCCUPIED (đang có khách).
 */
public class RestaurantTable {
    private int id;
    private String tableName;
    private int capacity;       // Sức chứa (số ghế)
    private String status;      // AVAILABLE / OCCUPIED

    public RestaurantTable() {}

    public RestaurantTable(String tableName, int capacity) {
        this.tableName = tableName;
        this.capacity = capacity;
        this.status = "AVAILABLE";
    }

    // --- Getter & Setter ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        String statusVn = status.equals("AVAILABLE") ? "Trống" : "Đang dùng";
        return String.format("| %-4d | %-15s | %-10d | %-12s |",
                id, tableName, capacity, statusVn);
    }
}
