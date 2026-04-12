package presentation;

import models.OrderItem;
import models.User;
import services.OrderService;
import utils.ValidationUtil;

import java.util.List;
import java.util.Scanner;

/**
 * Menu dành cho Đầu bếp (Chef).
 * Bao gồm: xem danh sách món cần nấu, cập nhật trạng thái từng món.
 */
public class ChefMenu {
    private final Scanner scanner;
    private final User currentUser;
    private final OrderService orderService = new OrderService();

    public ChefMenu(Scanner scanner, User currentUser) {
        this.scanner = scanner;
        this.currentUser = currentUser;
    }

    /**
     * Hiển thị menu chính của Đầu bếp.
     */
    public void show() {
        while (true) {
            System.out.println("\n╔══════════════════════════════════════════════╗");
            System.out.println("║     MENU ĐẦU BẾP - " + padRight(currentUser.getFullName(), 24) + "║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║  1. Xem danh sách món cần chuẩn bị          ║");
            System.out.println("║  2. Cập nhật trạng thái món                  ║");
            System.out.println("║  0. Đăng xuất                               ║");
            System.out.println("╚══════════════════════════════════════════════╝");

            int choice = ValidationUtil.readInt(scanner, "  Chọn chức năng: ");

            switch (choice) {
                case 1: viewActiveItems(); break;
                case 2: updateItemStatus(); break;
                case 0:
                    System.out.println("  Đã đăng xuất.");
                    return;
                default:
                    System.out.println("  [!] Lựa chọn không hợp lệ.");
            }
        }
    }

    /**
     * Hiển thị danh sách tất cả các món đang chờ xử lý từ khách hàng.
     * Bao gồm: APPROVED (chờ nấu), COOKING (đang nấu), READY (đã xong).
     */
    private void viewActiveItems() {
        System.out.println("\n  ─── DANH SÁCH MÓN CẦN CHUẨN BỊ ───");

        List<OrderItem> items = orderService.getActiveOrderItems();
        if (items.isEmpty()) {
            System.out.println("  Hiện không có món nào cần chuẩn bị.");
            return;
        }

        System.out.println("  " + String.format("%-6s %-20s %-15s %-5s %-14s %-12s",
                "ID", "Tên món", "Bàn", "SL", "Trạng thái", "Khách"));
        System.out.println("  " + "-".repeat(80));

        for (OrderItem item : items) {
            String statusVn;
            switch (item.getOrderStatus()) {
                case "APPROVED":  statusVn = "Chờ nấu"; break;
                case "COOKING":   statusVn = "Đang nấu"; break;
                case "READY":     statusVn = "Đã xong"; break;
                default:          statusVn = item.getOrderStatus();
            }

            System.out.println("  " + String.format("%-6d %-20s %-15s %-5d %-14s %-12s",
                    item.getId(),
                    item.getMenuItemName(),
                    item.getTableName(),
                    item.getQuantity(),
                    statusVn,
                    item.getCustomerName()));
        }
        System.out.println("  " + "-".repeat(80));
    }

    /**
     * Cập nhật trạng thái món ăn theo luồng tuần tự:
     * APPROVED -> COOKING -> READY -> SERVED
     */
    private void updateItemStatus() {
        System.out.println("\n  ─── CẬP NHẬT TRẠNG THÁI MÓN ───");

        // Hiển thị danh sách món hiện tại
        viewActiveItems();

        List<OrderItem> items = orderService.getActiveOrderItems();
        if (items.isEmpty()) return;

        while (true) {
            System.out.println("\n  Chọn hành động:");
            System.out.println("  1. Bắt đầu nấu (APPROVED -> COOKING)");
            System.out.println("  2. Nấu xong (COOKING -> READY)");
            System.out.println("  3. Đã phục vụ (READY -> SERVED)");
            System.out.println("  0. Quay lại menu chính");

            int choice = ValidationUtil.readInt(scanner, "  Chọn: ");

            if (choice == 0) return;

            String newStatus;
            switch (choice) {
                case 1: newStatus = "COOKING"; break;
                case 2: newStatus = "READY"; break;
                case 3: newStatus = "SERVED"; break;
                default:
                    System.out.println("  [!] Lựa chọn không hợp lệ.");
                    continue;
            }

            int itemId = ValidationUtil.readInt(scanner, "  Nhập ID món: ");

            if (orderService.updateOrderItemStatus(itemId, newStatus)) {
                System.out.println("  [✓] Cập nhật trạng thái thành công!");
                // Hiển thị lại danh sách sau khi cập nhật
                viewActiveItems();
            } else {
                System.out.println("  [✗] Cập nhật thất bại. Kiểm tra lại trạng thái hiện tại.");
            }
        }
    }

    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }
}
