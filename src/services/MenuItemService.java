package services;

import dao.MenuItemDAO;
import models.MenuItem;

import java.util.List;

/**
 * Service xử lý nghiệp vụ liên quan đến thực đơn.
 * Bao gồm: CRUD món ăn/đồ uống, tìm kiếm.
 */
public class MenuItemService {
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    /**
     * Thêm món mới vào thực đơn.
     */
    public boolean addMenuItem(String name, String category, double price, int stock) {
        MenuItem item = new MenuItem(name, category, price, stock);
        return menuItemDAO.insert(item);
    }

    /**
     * Cập nhật thông tin món ăn.
     */
    public boolean updateMenuItem(int id, String name, String category, double price, int stock) {
        MenuItem item = menuItemDAO.findById(id);
        if (item == null) {
            System.out.println("  [!] Không tìm thấy món có ID: " + id);
            return false;
        }
        item.setName(name);
        item.setCategory(category);
        item.setPrice(price);
        item.setStock(stock);
        return menuItemDAO.update(item);
    }

    /**
     * Xóa món khỏi thực đơn.
     */
    public boolean deleteMenuItem(int id) {
        MenuItem item = menuItemDAO.findById(id);
        if (item == null) {
            System.out.println("  [!] Không tìm thấy món có ID: " + id);
            return false;
        }
        return menuItemDAO.delete(id);
    }

    /**
     * Tìm món theo ID.
     */
    public MenuItem findById(int id) {
        return menuItemDAO.findById(id);
    }

    /**
     * Lấy tất cả món (dùng cho Manager - kể cả không khả dụng).
     */
    public List<MenuItem> getAllMenuItems() {
        return menuItemDAO.findAll();
    }

    /**
     * Lấy các món còn khả dụng (dùng cho Customer xem menu).
     */
    public List<MenuItem> getAvailableMenuItems() {
        return menuItemDAO.findAllAvailable();
    }

    /**
     * Tìm kiếm món theo tên (tương đối).
     */
    public List<MenuItem> searchByName(String keyword) {
        return menuItemDAO.searchByName(keyword);
    }

    /**
     * Cập nhật tồn kho đồ uống.
     */
    public boolean updateStock(int id, int newStock) {
        return menuItemDAO.updateStock(id, newStock);
    }
}
