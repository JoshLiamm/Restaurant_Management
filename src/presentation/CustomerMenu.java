package presentation;

import models.*;
import services.*;
import utils.ValidationUtil;

import java.util.List;
import java.util.Scanner;

/**
 * Menu dành cho Khách hàng (Customer).
 * Bao gồm: xem thực đơn, chọn bàn, gọi món, theo dõi, hủy món,
 * thanh toán, đánh giá.
 */
public class CustomerMenu {
    private final Scanner scanner;
    private final User currentUser;

    private final MenuItemService menuItemService = new MenuItemService();
    private final TableService tableService = new TableService();
    private final OrderService orderService = new OrderService();
    private final ReviewService reviewService = new ReviewService();

    public CustomerMenu(Scanner scanner, User currentUser) {
        this.scanner = scanner;
        this.currentUser = currentUser;
    }

    /**
     * Hiển thị menu chính của Khách hàng.
     */
    public void show() {
        while (true) {
            System.out.println("\n╔══════════════════════════════════════════════╗");
            System.out.println("║     MENU KHÁCH HÀNG - " + padRight(currentUser.getFullName(), 21) + "║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║  1. Xem thực đơn                            ║");
            System.out.println("║  2. Chọn bàn và gọi món                     ║");
            System.out.println("║  3. Xem món đã gọi & trạng thái             ║");
            System.out.println("║  4. Hủy món (chỉ khi PENDING)               ║");
            System.out.println("║  5. Thanh toán                               ║");
            System.out.println("║  6. Đánh giá dịch vụ                        ║");
            System.out.println("║  0. Đăng xuất                               ║");
            System.out.println("╚══════════════════════════════════════════════╝");

            int choice = ValidationUtil.readInt(scanner, "  Chọn chức năng: ");

            switch (choice) {
                case 1: showMenu(); break;
                case 2: selectTableAndOrder(); break;
                case 3: viewMyOrders(); break;
                case 4: cancelOrderItem(); break;
                case 5: checkout(); break;
                case 6: writeReview(); break;
                case 0:
                    System.out.println("  Đã đăng xuất.");
                    return;
                default:
                    System.out.println("  [!] Lựa chọn không hợp lệ.");
            }
        }
    }

    // ==================== XEM THỰC ĐƠN ====================

    /**
     * Hiển thị danh sách đồ ăn, đồ uống hiện có.
     */
    private void showMenu() {
        List<MenuItem> items = menuItemService.getAvailableMenuItems();
        if (items.isEmpty()) {
            System.out.println("  Thực đơn hiện đang trống.");
            return;
        }

        System.out.println("\n  ═══════════════ THỰC ĐƠN ═══════════════");
        printMenuItemHeader();
        for (MenuItem item : items) {
            System.out.println("  " + item);
        }
        printMenuItemFooter();
    }

    // ==================== CHỌN BÀN & GỌI MÓN ====================

    /**
     * Khách chọn bàn trống, sau đó gọi các món từ thực đơn.
     * Mỗi món thêm vào sẽ có trạng thái PENDING.
     */
    private void selectTableAndOrder() {
        System.out.println("\n  ─── CHỌN BÀN VÀ GỌI MÓN ───");

        // Hiển thị bàn trống
        List<RestaurantTable> availableTables = tableService.getAvailableTables();
        if (availableTables.isEmpty()) {
            System.out.println("  Hiện không có bàn trống. Vui lòng quay lại sau.");
            return;
        }

        System.out.println("  Danh sách bàn trống:");
        printTableHeader();
        for (RestaurantTable t : availableTables) {
            System.out.println("  " + t);
        }
        printTableFooter();

        int tableId = ValidationUtil.readInt(scanner, "  Chọn ID bàn: ");
        RestaurantTable table = tableService.findById(tableId);
        if (table == null || !table.getStatus().equals("AVAILABLE")) {
            System.out.println("  [!] Bàn không hợp lệ hoặc đã có người.");
            return;
        }

        // Tạo hoặc lấy đơn hàng hiện có
        Order order = orderService.getOrCreateOrder(currentUser.getId(), tableId);
        if (order == null) {
            System.out.println("  [!] Không thể tạo đơn hàng. Thử lại sau.");
            return;
        }

        System.out.println("  [✓] Đã ngồi vào " + table.getTableName() + ". Đơn #" + order.getId());

        // Hiển thị menu để gọi món
        showMenu();

        // Vòng lặp gọi món
        while (true) {
            System.out.println("\n  Nhập ID món muốn gọi (0 để kết thúc gọi món):");
            int menuItemId = ValidationUtil.readInt(scanner, "  ID món: ");
            if (menuItemId == 0) break;

            MenuItem item = menuItemService.findById(menuItemId);
            if (item == null || !item.isAvailable()) {
                System.out.println("  [!] Món không tồn tại hoặc không khả dụng.");
                continue;
            }

            int quantity = ValidationUtil.readPositiveInt(scanner, "  Số lượng: ");

            if (orderService.addItemToOrder(order.getId(), menuItemId, quantity)) {
                System.out.println("  [✓] Đã thêm " + quantity + "x " + item.getName() + " vào đơn.");
            } else {
                System.out.println("  [✗] Thêm món thất bại.");
            }
        }

        System.out.println("  Đã hoàn tất gọi món. Đơn hàng đang chờ Quản lý duyệt.");
    }

    // ==================== XEM MÓN ĐÃ GỌI ====================

    /**
     * Hiển thị danh sách đơn hàng và chi tiết các món đã gọi kèm trạng thái.
     * Chỉ hiển thị đơn của khách hàng hiện tại (bảo mật).
     */
    private void viewMyOrders() {
        System.out.println("\n  ─── MÓN ĐÃ GỌI & TRẠNG THÁI ───");

        List<Order> orders = orderService.getActiveOrders(currentUser.getId());
        if (orders.isEmpty()) {
            System.out.println("  Bạn chưa có đơn hàng nào đang hoạt động.");
            return;
        }

        for (Order order : orders) {
            System.out.println("\n  Đơn #" + order.getId() + " | " + order.getTableName());
            List<OrderItem> items = orderService.getOrderItems(order.getId());
            if (items.isEmpty()) {
                System.out.println("    Chưa có món nào.");
            } else {
                printOrderItemHeader();
                double total = 0;
                for (OrderItem item : items) {
                    System.out.println("  " + item);
                    if (!item.getOrderStatus().equals("CANCELLED")) {
                        total += item.getMenuItemPrice() * item.getQuantity();
                    }
                }
                printOrderItemFooter();
                System.out.printf("  Tạm tính: %,.0f VNĐ%n", total);
            }
        }
    }

    // ==================== HỦY MÓN ====================

    /**
     * Hủy món đã gọi. Chỉ cho phép khi trạng thái là PENDING.
     */
    private void cancelOrderItem() {
        System.out.println("\n  ─── HỦY MÓN ĐÃ GỌI ───");

        // Hiển thị các đơn hiện tại
        viewMyOrders();

        List<Order> orders = orderService.getActiveOrders(currentUser.getId());
        if (orders.isEmpty()) return;

        int itemId = ValidationUtil.readInt(scanner, "  Nhập ID món muốn hủy: ");

        if (orderService.cancelOrderItem(itemId)) {
            System.out.println("  [✓] Đã hủy món thành công!");
        } else {
            System.out.println("  [✗] Hủy món thất bại.");
        }
    }

    // ==================== THANH TOÁN ====================

    /**
     * Thanh toán đơn hàng: tính tổng tiền, in hóa đơn, giải phóng bàn.
     */
    private void checkout() {
        System.out.println("\n  ─── THANH TOÁN ───");

        List<Order> orders = orderService.getActiveOrders(currentUser.getId());
        if (orders.isEmpty()) {
            System.out.println("  Bạn không có đơn hàng nào cần thanh toán.");
            return;
        }

        // Hiển thị các đơn
        for (Order order : orders) {
            System.out.println("  Đơn #" + order.getId() + " | " + order.getTableName());
        }

        int orderId = ValidationUtil.readInt(scanner, "  Nhập ID đơn cần thanh toán: ");

        // Kiểm tra đơn thuộc về khách hàng hiện tại
        Order order = orderService.findOrderById(orderId);
        if (order == null || order.getUserId() != currentUser.getId()) {
            System.out.println("  [!] Đơn hàng không hợp lệ.");
            return;
        }

        double total = orderService.checkout(orderId);
        if (total >= 0) {
            // In hóa đơn
            System.out.println("\n  ╔══════════════════════════════════════╗");
            System.out.println("  ║           HÓA ĐƠN THANH TOÁN         ║");
            System.out.println("  ╠══════════════════════════════════════╣");
            System.out.println("  ║  Đơn hàng: #" + orderId);
            System.out.println("  ║  Khách hàng: " + currentUser.getFullName());

            List<OrderItem> items = orderService.getOrderItems(orderId);
            for (OrderItem item : items) {
                if (!item.getOrderStatus().equals("CANCELLED")) {
                    System.out.printf("  ║  %-20s x%-3d %,10.0f đ%n",
                            item.getMenuItemName(), item.getQuantity(),
                            item.getMenuItemPrice() * item.getQuantity());
                }
            }

            System.out.println("  ╠══════════════════════════════════════╣");
            System.out.printf("  ║  TỔNG CỘNG: %,15.0f VNĐ      ║%n", total);
            System.out.println("  ╚══════════════════════════════════════╝");
            System.out.println("  [✓] Thanh toán thành công! Cảm ơn quý khách.");
        }
    }

    // ==================== ĐÁNH GIÁ ====================

    /**
     * Khách hàng viết đánh giá: cho điểm sao và bình luận.
     * Có thể đánh giá chung nhà hàng hoặc từng món cụ thể.
     */
    private void writeReview() {
        System.out.println("\n  ─── ĐÁNH GIÁ DỊCH VỤ ───");
        System.out.println("  1. Đánh giá chung nhà hàng");
        System.out.println("  2. Đánh giá một món ăn cụ thể");

        int choice = ValidationUtil.readInt(scanner, "  Chọn: ");

        Integer menuItemId = null;
        if (choice == 2) {
            showMenu();
            menuItemId = ValidationUtil.readInt(scanner, "  Nhập ID món muốn đánh giá: ");
            if (menuItemService.findById(menuItemId) == null) {
                System.out.println("  [!] Món không tồn tại.");
                return;
            }
        }

        int rating;
        while (true) {
            rating = ValidationUtil.readInt(scanner, "  Số sao (1-5): ");
            if (rating >= 1 && rating <= 5) break;
            System.out.println("  [!] Vui lòng nhập từ 1 đến 5.");
        }

        System.out.print("  Bình luận (Enter để bỏ qua): ");
        String comment = scanner.nextLine().trim();
        if (comment.isEmpty()) comment = null;

        if (reviewService.addReview(currentUser.getId(), null, menuItemId, rating, comment)) {
            System.out.println("  [✓] Cảm ơn bạn đã đánh giá!");
        } else {
            System.out.println("  [✗] Gửi đánh giá thất bại.");
        }
    }

    // ==================== HELPER ====================

    private void printMenuItemHeader() {
        System.out.println("  " + String.format("%-6s %-27s %-12s %-15s %-10s", "ID", "Tên món", "Loại", "Giá", "Tồn kho"));
        System.out.println("  " + "-".repeat(75));
    }

    private void printMenuItemFooter() {
        System.out.println("  " + "-".repeat(75));
    }

    private void printTableHeader() {
        System.out.println("  " + String.format("%-6s %-17s %-12s %-14s", "ID", "Tên bàn", "Sức chứa", "Trạng thái"));
        System.out.println("  " + "-".repeat(50));
    }

    private void printTableFooter() {
        System.out.println("  " + "-".repeat(50));
    }

    private void printOrderItemHeader() {
        System.out.println("  " + String.format("%-6s %-27s %-7s %-15s %-14s", "ID", "Tên món", "SL", "Thành tiền", "Trạng thái"));
        System.out.println("  " + "-".repeat(75));
    }

    private void printOrderItemFooter() {
        System.out.println("  " + "-".repeat(75));
    }

    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }
}
