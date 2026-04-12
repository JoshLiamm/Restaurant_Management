package services;

import dao.TableDAO;
import models.RestaurantTable;

import java.util.List;

/**
 * Service xử lý nghiệp vụ liên quan đến bàn ăn.
 * Bao gồm: CRUD bàn, cập nhật trạng thái.
 */
public class TableService {
    private final TableDAO tableDAO = new TableDAO();

    /**
     * Thêm bàn ăn mới.
     */
    public boolean addTable(String tableName, int capacity) {
        RestaurantTable table = new RestaurantTable(tableName, capacity);
        return tableDAO.insert(table);
    }

    /**
     * Cập nhật thông tin bàn.
     */
    public boolean updateTable(int id, String tableName, int capacity) {
        RestaurantTable table = tableDAO.findById(id);
        if (table == null) {
            System.out.println("  [!] Không tìm thấy bàn có ID: " + id);
            return false;
        }
        table.setTableName(tableName);
        table.setCapacity(capacity);
        return tableDAO.update(table);
    }

    /**
     * Xóa bàn ăn.
     */
    public boolean deleteTable(int id) {
        RestaurantTable table = tableDAO.findById(id);
        if (table == null) {
            System.out.println("  [!] Không tìm thấy bàn có ID: " + id);
            return false;
        }
        return tableDAO.delete(id);
    }

    /**
     * Tìm bàn theo ID.
     */
    public RestaurantTable findById(int id) {
        return tableDAO.findById(id);
    }

    /**
     * Lấy tất cả bàn.
     */
    public List<RestaurantTable> getAllTables() {
        return tableDAO.findAll();
    }

    /**
     * Lấy danh sách bàn trống.
     */
    public List<RestaurantTable> getAvailableTables() {
        return tableDAO.findAvailable();
    }

    /**
     * Cập nhật trạng thái bàn.
     */
    public boolean updateTableStatus(int tableId, String status) {
        return tableDAO.updateStatus(tableId, status);
    }
}
