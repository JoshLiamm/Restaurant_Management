package services;

import dao.MenuItemDAO;
import dao.OrderDAO;
import dao.OrderItemDAO;
import dao.TableDAO;
import models.MenuItem;
import models.Order;
import models.OrderItem;

import java.util.List;

/**
 * Service xử lý nghiệp vụ liên quan đến đặt món và đơn hàng.
 * Bao gồm: tạo đơn, gọi món, hủy món, thanh toán, duyệt món.
 */
public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final TableDAO tableDAO = new TableDAO();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    /**
     * Tạo đơn hàng mới cho khách tại một bàn.
     * Nếu khách đã có đơn ACTIVE tại bàn đó thì trả về đơn cũ.
     * Đồng thời cập nhật trạng thái bàn thành OCCUPIED.
     */
    public Order getOrCreateOrder(int userId, int tableId) {
        // Kiểm tra đã có đơn ACTIVE chưa
        Order existing = orderDAO.findActiveOrderByUserAndTable(userId, tableId);
        if (existing != null) {
            return existing;
        }

        // Tạo đơn mới
        Order newOrder = new Order(userId, tableId);
        int orderId = orderDAO.insert(newOrder);
        if (orderId > 0) {
            newOrder.setId(orderId);
            // Cập nhật bàn thành OCCUPIED
            tableDAO.updateStatus(tableId, "OCCUPIED");
            return newOrder;
        }
        return null;
    }

    /**
     * Thêm món vào đơn hàng (gọi món).
     * Trạng thái mặc định: PENDING (chờ duyệt).
     */
    public boolean addItemToOrder(int orderId, int menuItemId, int quantity) {
        OrderItem item = new OrderItem(orderId, menuItemId, quantity);
        return orderItemDAO.insert(item);
    }

    /**
     * Lấy danh sách các món trong một đơn hàng.
     */
    public List<OrderItem> getOrderItems(int orderId) {
        return orderItemDAO.findByOrderId(orderId);
    }

    /**
     * Lấy tất cả đơn hàng ACTIVE của một khách.
     */
    public List<Order> getActiveOrders(int userId) {
        return orderDAO.findActiveOrdersByUser(userId);
    }

    /**
     * Hủy một món đã gọi (chỉ cho phép khi trạng thái là PENDING).
     * @return true nếu hủy thành công
     */
    public boolean cancelOrderItem(int orderItemId) {
        OrderItem item = orderItemDAO.findById(orderItemId);
        if (item == null) {
            System.out.println("  [!] Không tìm thấy món có ID: " + orderItemId);
            return false;
        }
        if (!item.getOrderStatus().equals("PENDING")) {
            System.out.println("  [!] Không thể hủy! Món đang ở trạng thái: " + item.getOrderStatus());
            System.out.println("      Chỉ có thể hủy khi món ở trạng thái PENDING (Chờ duyệt).");
            return false;
        }
        return orderItemDAO.updateStatus(orderItemId, "CANCELLED");
    }

    // ================ CHEF - Cập nhật trạng thái ================

    /**
     * Lấy danh sách tất cả món đang chờ xử lý (cho đầu bếp).
     */
    public List<OrderItem> getActiveOrderItems() {
        return orderItemDAO.findAllActiveItems();
    }

    /**
     * Cập nhật trạng thái món ăn theo luồng tuần tự.
     * APPROVED -> COOKING -> READY -> SERVED
     */
    public boolean updateOrderItemStatus(int orderItemId, String newStatus) {
        OrderItem item = orderItemDAO.findById(orderItemId);
        if (item == null) {
            System.out.println("  [!] Không tìm thấy món có ID: " + orderItemId);
            return false;
        }

        // Kiểm tra luồng trạng thái hợp lệ
        String currentStatus = item.getOrderStatus();
        boolean valid = false;

        switch (currentStatus) {
            case "APPROVED":
                valid = newStatus.equals("COOKING");
                break;
            case "COOKING":
                valid = newStatus.equals("READY");
                break;
            case "READY":
                valid = newStatus.equals("SERVED");
                break;
        }

        if (!valid) {
            System.out.println("  [!] Không thể chuyển từ " + currentStatus + " sang " + newStatus);
            System.out.println("      Luồng hợp lệ: APPROVED -> COOKING -> READY -> SERVED");
            return false;
        }

        return orderItemDAO.updateStatus(orderItemId, newStatus);
    }

    // ================ MANAGER - Duyệt món ================

    /**
     * Lấy danh sách món PENDING theo bàn (cho Manager duyệt).
     */
    public List<OrderItem> getPendingItemsByTable(int tableId) {
        return orderItemDAO.findPendingItemsByTable(tableId);
    }

    /**
     * Duyệt một món (PENDING -> APPROVED).
     * Kiểm tra logic: đồ uống phải còn tồn kho đủ.
     */
    public boolean approveOrderItem(int orderItemId) {
        OrderItem item = orderItemDAO.findById(orderItemId);
        if (item == null) {
            System.out.println("  [!] Không tìm thấy món có ID: " + orderItemId);
            return false;
        }
        if (!item.getOrderStatus().equals("PENDING")) {
            System.out.println("  [!] Món không ở trạng thái PENDING, không thể duyệt.");
            return false;
        }

        // Kiểm tra tồn kho nếu là đồ uống
        MenuItem menuItem = menuItemDAO.findById(item.getMenuItemId());
        if (menuItem != null && menuItem.getCategory().equals("DRINK")) {
            if (menuItem.getStock() < item.getQuantity()) {
                System.out.println("  [!] Đồ uống '" + menuItem.getName() + "' không đủ tồn kho!");
                System.out.println("      Tồn kho: " + menuItem.getStock() + " | Yêu cầu: " + item.getQuantity());
                return false;
            }
            // Trừ tồn kho
            menuItemDAO.updateStock(menuItem.getId(), menuItem.getStock() - item.getQuantity());
        }

        return orderItemDAO.updateStatus(orderItemId, "APPROVED");
    }

    /**
     * Từ chối món (PENDING -> CANCELLED).
     */
    public boolean rejectOrderItem(int orderItemId) {
        OrderItem item = orderItemDAO.findById(orderItemId);
        if (item == null || !item.getOrderStatus().equals("PENDING")) {
            System.out.println("  [!] Không thể từ chối món này.");
            return false;
        }
        return orderItemDAO.updateStatus(orderItemId, "CANCELLED");
    }

    // ================ Thanh toán ================

    /**
     * Thanh toán đơn hàng: tính tổng tiền, cập nhật trạng thái, giải phóng bàn.
     */
    public double checkout(int orderId) {
        Order order = orderDAO.findById(orderId);
        if (order == null) {
            System.out.println("  [!] Không tìm thấy đơn hàng.");
            return -1;
        }

        // Tính tổng tiền (chỉ tính các món không bị hủy)
        List<OrderItem> items = orderItemDAO.findByOrderId(orderId);
        double total = 0;
        for (OrderItem item : items) {
            if (!item.getOrderStatus().equals("CANCELLED")) {
                total += item.getMenuItemPrice() * item.getQuantity();
            }
        }

        // Cập nhật đơn hàng: COMPLETED + tổng tiền + thời điểm checkout
        orderDAO.checkout(orderId, total);

        // Giải phóng bàn (chuyển về AVAILABLE)
        tableDAO.updateStatus(order.getTableId(), "AVAILABLE");

        return total;
    }

    /**
     * Tìm đơn hàng theo ID.
     */
    public Order findOrderById(int orderId) {
        return orderDAO.findById(orderId);
    }

    /**
     * Lấy tất cả đơn hàng ACTIVE.
     */
    public List<Order> getAllActiveOrders() {
        return orderDAO.findAllActive();
    }

    // ================ Thống kê ================

    /**
     * Thống kê doanh thu theo khoảng ngày.
     */
    public double getRevenue(String startDate, String endDate) {
        return orderDAO.getRevenueByDateRange(startDate, endDate);
    }

    /**
     * Thống kê top món được gọi nhiều nhất.
     */
    public List<String[]> getTopOrderedItems(int limit) {
        return orderItemDAO.getTopOrderedItems(limit);
    }
}
