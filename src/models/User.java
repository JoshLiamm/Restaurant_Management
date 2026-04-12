package models;

import java.sql.Timestamp;

/**
 * Model đại diện cho người dùng trong hệ thống.
 * Bao gồm 3 vai trò: MANAGER, CHEF, CUSTOMER.
 */
public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String role;        // MANAGER / CHEF / CUSTOMER
    private boolean isActive;   // true = hoạt động, false = bị vô hiệu hóa
    private Timestamp createdAt;

    public User() {}

    public User(String username, String password, String fullName, String role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.isActive = true;
    }

    // --- Getter & Setter ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format("| %-4d | %-15s | %-20s | %-10s | %-10s |",
                id, username, fullName, role, isActive ? "Hoạt động" : "Bị khóa");
    }
}
