package models;

import java.sql.Timestamp;

/**
 * Model đại diện cho một món trong thực đơn.
 * Phân loại: FOOD (đồ ăn) / DRINK (đồ uống).
 * Đồ uống có thêm thuộc tính stock (tồn kho).
 */
public class MenuItem {
    private int id;
    private String name;
    private String category;    // FOOD / DRINK
    private double price;
    private int stock;          // Tồn kho (chỉ dùng cho DRINK)
    private boolean isAvailable;
    private Timestamp createdAt;

    public MenuItem() {}

    public MenuItem(String name, String category, double price, int stock) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.isAvailable = true;
    }

    // --- Getter & Setter ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        String catVn = category.equals("FOOD") ? "Đồ ăn" : "Đồ uống";
        String stockStr = category.equals("DRINK") ? String.valueOf(stock) : "N/A";
        return String.format("| %-4d | %-25s | %-10s | %,12.0f đ | %-8s |",
                id, name, catVn, price, stockStr);
    }
}
