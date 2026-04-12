package presentation;

import models.*;
import services.*;
import utils.ValidationUtil;

import java.util.List;
import java.util.Scanner;

/**
 * Menu dành cho Quản lý (Manager).
 * Bao gồm: quản lý thực đơn, bàn ăn, duyệt món, quản lý user, thống kê.
 */
public class ManagerMenu {
    private final Scanner scanner;
    private final User currentUser;

    private final MenuItemService menuItemService = new MenuItemService();
    private final TableService tableService = new TableService();
    private final OrderService orderService = new OrderService();
    private final UserService userService = new UserService();
    private final ReviewService reviewService = new ReviewService();

    public ManagerMenu(Scanner scanner, User currentUser) {
        this.scanner = scanner;
        this.currentUser = currentUser;
    }

    /**
     * Hiển thị menu chính của Quản lý.
     */
    public void show() {
        while (true) {
            System.out.println("\n╔══════════════════════════════════════════════╗");
            System.out.println("║       MENU QUẢN LÝ - " + padRight(currentUser.getFullName(), 23) + "║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║  1. Quản lý Thực đơn (Đồ ăn / Đồ uống)     ║");
            System.out.println("║  2. Quản lý Bàn ăn                          ║");
            System.out.println("║  3. Duyệt món theo bàn                      ║");
            System.out.println("║  4. Quản lý Người dùng                      ║");
            System.out.println("║  5. Thống kê & Báo cáo                      ║");
            System.out.println("║  6. Xem đánh giá khách hàng                 ║");
            System.out.println("║  0. Đăng xuất                               ║");
            System.out.println("╚══════════════════════════════════════════════╝");

            int choice = ValidationUtil.readInt(scanner, "  Chọn chức năng: ");

            switch (choice) {
                case 1: menuItemMenu(); break;
                case 2: tableMenu(); break;
                case 3: approveOrderMenu(); break;
                case 4: userManagementMenu(); break;
                case 5: statisticsMenu(); break;
                case 6: viewReviews(); break;
                case 0:
                    System.out.println("  Đã đăng xuất.");
                    return;
                default:
                    System.out.println("  [!] Lựa chọn không hợp lệ.");
            }
        }
    }

    // ==================== QUẢN LÝ THỰC ĐƠN ====================

    /**
     * Menu con: Quản lý thực đơn (CRUD món ăn/đồ uống).
     */
    private void menuItemMenu() {
        while (true) {
            System.out.println("\n  ─── QUẢN LÝ THỰC ĐƠN ───");
            System.out.println("  1. Xem danh sách thực đơn");
            System.out.println("  2. Thêm món mới");
            System.out.println("  3. Sửa thông tin món");
            System.out.println("  4. Xóa món");
            System.out.println("  5. Tìm kiếm món theo tên");
            System.out.println("  0. Quay lại");

            int choice = ValidationUtil.readInt(scanner, "  Chọn: ");

            switch (choice) {
                case 1: showAllMenuItems(); break;
                case 2: addMenuItem(); break;
                case 3: updateMenuItem(); break;
                case 4: deleteMenuItem(); break;
                case 5: searchMenuItem(); break;
                case 0: return;
                default: System.out.println("  [!] Lựa chọn không hợp lệ.");
            }
        }
    }

    /**
     * Hiển thị toàn bộ thực đơn dưới dạng bảng.
     */
    private void showAllMenuItems() {
        List<MenuItem> items = menuItemService.getAllMenuItems();
        if (items.isEmpty()) {
            System.out.println("  Thực đơn trống.");
            return;
        }
        printMenuItemHeader();
        for (MenuItem item : items) {
            System.out.println("  " + item);
        }
        printMenuItemFooter();
    }

    /**
     * Thêm món mới: nhập tên, loại, giá, tồn kho (nếu đồ uống).
     */
    private void addMenuItem() {
        System.out.println("\n  ─── THÊM MÓN MỚI ───");
        String name = ValidationUtil.readNonEmptyString(scanner, "  Tên món: ");

        // Chọn loại món
        System.out.println("  Loại: 1. Đồ ăn (FOOD)  |  2. Đồ uống (DRINK)");
        int catChoice = ValidationUtil.readInt(scanner, "  Chọn loại: ");
        String category = (catChoice == 2) ? "DRINK" : "FOOD";

        double price = ValidationUtil.readPositiveDouble(scanner, "  Giá tiền (VNĐ): ");

        int stock = 0;
        if (category.equals("DRINK")) {
            stock = ValidationUtil.readInt(scanner, "  Số lượng tồn kho: ");
            if (stock < 0) {
                System.out.println("  [!] Tồn kho không thể âm. Đặt mặc định = 0.");
                stock = 0;
            }
        }

        if (menuItemService.addMenuItem(name, category, price, stock)) {
            System.out.println("  [✓] Thêm món '" + name + "' thành công!");
        } else {
            System.out.println("  [✗] Thêm món thất bại.");
        }
    }

    /**
     * Sửa thông tin món: nhập ID, hiển thị thông tin cũ, nhập thông tin mới.
     */
    private void updateMenuItem() {
        System.out.println("\n  ─── SỬA THÔNG TIN MÓN ───");
        showAllMenuItems();
        int id = ValidationUtil.readInt(scanner, "  Nhập ID món muốn sửa: ");

        MenuItem item = menuItemService.findById(id);
        if (item == null) {
            System.out.println("  [!] Không tìm thấy món có ID: " + id);
            return;
        }

        // Hiển thị thông tin hiện tại
        System.out.println("  Thông tin hiện tại:");
        System.out.println("    Tên: " + item.getName());
        System.out.println("    Loại: " + item.getCategory());
        System.out.println("    Giá: " + String.format("%,.0f", item.getPrice()) + " đ");
        if (item.getCategory().equals("DRINK")) {
            System.out.println("    Tồn kho: " + item.getStock());
        }

        // Nhập thông tin mới
        System.out.println("  Nhập thông tin mới (để trống = giữ nguyên):");
        System.out.print("  Tên mới: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = item.getName();

        String category = item.getCategory();
        System.out.print("  Loại (1=FOOD, 2=DRINK, Enter=giữ nguyên): ");
        String catInput = scanner.nextLine().trim();
        if (catInput.equals("1")) category = "FOOD";
        else if (catInput.equals("2")) category = "DRINK";

        System.out.print("  Giá mới (Enter=giữ nguyên): ");
        String priceInput = scanner.nextLine().trim();
        double price = priceInput.isEmpty() ? item.getPrice() : Double.parseDouble(priceInput);
        if (price <= 0) {
            System.out.println("  [!] Giá phải > 0. Giữ giá cũ.");
            price = item.getPrice();
        }

        int stock = item.getStock();
        if (category.equals("DRINK")) {
            System.out.print("  Tồn kho mới (Enter=giữ nguyên): ");
            String stockInput = scanner.nextLine().trim();
            if (!stockInput.isEmpty()) stock = Integer.parseInt(stockInput);
        }

        if (menuItemService.updateMenuItem(id, name, category, price, stock)) {
            System.out.println("  [✓] Cập nhật thành công!");
        } else {
            System.out.println("  [✗] Cập nhật thất bại.");
        }
    }

    /**
     * Xóa món: nhập ID, xác nhận trước khi xóa.
     */
    private void deleteMenuItem() {
        System.out.println("\n  ─── XÓA MÓN ───");
        showAllMenuItems();
        int id = ValidationUtil.readInt(scanner, "  Nhập ID món muốn xóa: ");

        MenuItem item = menuItemService.findById(id);
        if (item == null) {
            System.out.println("  [!] Không tìm thấy món có ID: " + id);
            return;
        }

        System.out.println("  Bạn có chắc muốn xóa '" + item.getName() + "'?");
        System.out.print("  Nhập 'Y' để xác nhận, bất kỳ phím khác để hủy: ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y")) {
            if (menuItemService.deleteMenuItem(id)) {
                System.out.println("  [✓] Đã xóa món '" + item.getName() + "' thành công!");
            } else {
                System.out.println("  [✗] Xóa thất bại.");
            }
        } else {
            System.out.println("  Đã hủy thao tác xóa.");
        }
    }

    /**
     * Tìm kiếm món theo tên (tìm kiếm tương đối với LIKE).
     */
    private void searchMenuItem() {
        System.out.println("\n  ─── TÌM KIẾM MÓN ───");
        String keyword = ValidationUtil.readNonEmptyString(scanner, "  Nhập tên món cần tìm: ");

        List<MenuItem> results = menuItemService.searchByName(keyword);
        if (results.isEmpty()) {
            System.out.println("  Không tìm thấy món nào phù hợp với '" + keyword + "'.");
        } else {
            System.out.println("  Tìm thấy " + results.size() + " kết quả:");
            printMenuItemHeader();
            for (MenuItem item : results) {
                System.out.println("  " + item);
            }
            printMenuItemFooter();
        }
    }

    // ==================== QUẢN LÝ BÀN ĂN ====================

    /**
     * Menu con: Quản lý bàn ăn (CRUD).
     */
    private void tableMenu() {
        while (true) {
            System.out.println("\n  ─── QUẢN LÝ BÀN ĂN ───");
            System.out.println("  1. Xem danh sách bàn");
            System.out.println("  2. Thêm bàn mới");
            System.out.println("  3. Sửa thông tin bàn");
            System.out.println("  4. Xóa bàn");
            System.out.println("  0. Quay lại");

            int choice = ValidationUtil.readInt(scanner, "  Chọn: ");

            switch (choice) {
                case 1: showAllTables(); break;
                case 2: addTable(); break;
                case 3: updateTable(); break;
                case 4: deleteTable(); break;
                case 0: return;
                default: System.out.println("  [!] Lựa chọn không hợp lệ.");
            }
        }
    }

    /**
     * Hiển thị danh sách tất cả bàn ăn.
     */
    private void showAllTables() {
        List<RestaurantTable> tables = tableService.getAllTables();
        if (tables.isEmpty()) {
            System.out.println("  Chưa có bàn nào.");
            return;
        }
        printTableHeader();
        for (RestaurantTable t : tables) {
            System.out.println("  " + t);
        }
        printTableFooter();
    }

    /**
     * Thêm bàn mới.
     */
    private void addTable() {
        System.out.println("\n  ─── THÊM BÀN MỚI ───");
        String name = ValidationUtil.readNonEmptyString(scanner, "  Tên bàn: ");
        int capacity = ValidationUtil.readPositiveInt(scanner, "  Sức chứa (số ghế): ");

        if (tableService.addTable(name, capacity)) {
            System.out.println("  [✓] Thêm bàn '" + name + "' thành công!");
        } else {
            System.out.println("  [✗] Thêm bàn thất bại.");
        }
    }

    /**
     * Sửa thông tin bàn.
     */
    private void updateTable() {
        System.out.println("\n  ─── SỬA THÔNG TIN BÀN ───");
        showAllTables();
        int id = ValidationUtil.readInt(scanner, "  Nhập ID bàn muốn sửa: ");

        RestaurantTable table = tableService.findById(id);
        if (table == null) {
            System.out.println("  [!] Không tìm thấy bàn có ID: " + id);
            return;
        }

        System.out.println("  Thông tin hiện tại: " + table.getTableName() + " | Sức chứa: " + table.getCapacity());

        System.out.print("  Tên bàn mới (Enter=giữ nguyên): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = table.getTableName();

        System.out.print("  Sức chứa mới (Enter=giữ nguyên): ");
        String capInput = scanner.nextLine().trim();
        int capacity = capInput.isEmpty() ? table.getCapacity() : Integer.parseInt(capInput);
        if (capacity <= 0) {
            System.out.println("  [!] Sức chứa phải > 0. Giữ nguyên.");
            capacity = table.getCapacity();
        }

        if (tableService.updateTable(id, name, capacity)) {
            System.out.println("  [✓] Cập nhật bàn thành công!");
        } else {
            System.out.println("  [✗] Cập nhật thất bại.");
        }
    }

    /**
     * Xóa bàn: xác nhận trước khi xóa.
     */
    private void deleteTable() {
        System.out.println("\n  ─── XÓA BÀN ───");
        showAllTables();
        int id = ValidationUtil.readInt(scanner, "  Nhập ID bàn muốn xóa: ");

        RestaurantTable table = tableService.findById(id);
        if (table == null) {
            System.out.println("  [!] Không tìm thấy bàn có ID: " + id);
            return;
        }

        System.out.println("  Bạn có chắc muốn xóa '" + table.getTableName() + "'?");
        System.out.print("  Nhập 'Y' để xác nhận: ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y")) {
            if (tableService.deleteTable(id)) {
                System.out.println("  [✓] Đã xóa bàn thành công!");
            } else {
                System.out.println("  [✗] Xóa thất bại.");
            }
        } else {
            System.out.println("  Đã hủy thao tác xóa.");
        }
    }

    // ==================== DUYỆT MÓN THEO BÀN ====================

    /**
     * Duyệt món: Manager xem danh sách PENDING theo bàn, duyệt hoặc từ chối.
     */
    private void approveOrderMenu() {
        System.out.println("\n  ─── DUYỆT MÓN THEO BÀN ───");

        // Hiển thị danh sách bàn đang có khách
        List<RestaurantTable> tables = tableService.getAllTables();
        printTableHeader();
        for (RestaurantTable t : tables) {
            System.out.println("  " + t);
        }
        printTableFooter();

        int tableId = ValidationUtil.readInt(scanner, "  Nhập ID bàn cần duyệt: ");
        List<OrderItem> pendingItems = orderService.getPendingItemsByTable(tableId);

        if (pendingItems.isEmpty()) {
            System.out.println("  Không có món nào đang chờ duyệt tại bàn này.");
            return;
        }

        // Hiển thị danh sách món chờ duyệt
        System.out.println("\n  Danh sách món chờ duyệt:");
        printOrderItemHeader();
        for (OrderItem item : pendingItems) {
            System.out.println("  " + item);
        }
        printOrderItemFooter();

        // Duyệt từng món
        while (true) {
            System.out.println("\n  1. Duyệt món (APPROVE)");
            System.out.println("  2. Từ chối món (REJECT)");
            System.out.println("  0. Quay lại");

            int choice = ValidationUtil.readInt(scanner, "  Chọn: ");

            if (choice == 0) return;

            int itemId = ValidationUtil.readInt(scanner, "  Nhập ID món: ");

            if (choice == 1) {
                if (orderService.approveOrderItem(itemId)) {
                    System.out.println("  [✓] Đã duyệt món thành công!");
                } else {
                    System.out.println("  [✗] Duyệt thất bại.");
                }
            } else if (choice == 2) {
                if (orderService.rejectOrderItem(itemId)) {
                    System.out.println("  [✓] Đã từ chối món.");
                } else {
                    System.out.println("  [✗] Từ chối thất bại.");
                }
            }
        }
    }

    // ==================== QUẢN LÝ NGƯỜI DÙNG ====================

    /**
     * Menu con: Quản lý người dùng (xem, tạo chef, ban/unban).
     */
    private void userManagementMenu() {
        while (true) {
            System.out.println("\n  ─── QUẢN LÝ NGƯỜI DÙNG ───");
            System.out.println("  1. Xem danh sách người dùng");
            System.out.println("  2. Tạo tài khoản Đầu bếp");
            System.out.println("  3. Vô hiệu hóa tài khoản");
            System.out.println("  4. Kích hoạt lại tài khoản");
            System.out.println("  0. Quay lại");

            int choice = ValidationUtil.readInt(scanner, "  Chọn: ");

            switch (choice) {
                case 1: showAllUsers(); break;
                case 2: createChefAccount(); break;
                case 3: deactivateUser(); break;
                case 4: activateUser(); break;
                case 0: return;
                default: System.out.println("  [!] Lựa chọn không hợp lệ.");
            }
        }
    }

    /**
     * Hiển thị danh sách tất cả người dùng.
     */
    private void showAllUsers() {
        List<User> users = userService.getAllUsers();
        System.out.println("\n  " + String.format("%-6s %-17s %-22s %-12s %-12s", "ID", "Username", "Họ tên", "Vai trò", "Trạng thái"));
        System.out.println("  " + "-".repeat(70));
        for (User u : users) {
            System.out.println("  " + u);
        }
    }

    /**
     * Tạo tài khoản đầu bếp mới.
     */
    private void createChefAccount() {
        System.out.println("\n  ─── TẠO TÀI KHOẢN ĐẦU BẾP ───");
        String username = ValidationUtil.readNonEmptyString(scanner, "  Tên đăng nhập: ");
        String password = ValidationUtil.readNonEmptyString(scanner, "  Mật khẩu: ");
        String fullName = ValidationUtil.readNonEmptyString(scanner, "  Họ và tên: ");

        if (userService.createChefAccount(username, password, fullName)) {
            System.out.println("  [✓] Tạo tài khoản đầu bếp thành công!");
        } else {
            System.out.println("  [✗] Tạo tài khoản thất bại.");
        }
    }

    /**
     * Vô hiệu hóa (ban) tài khoản.
     */
    private void deactivateUser() {
        showAllUsers();
        int id = ValidationUtil.readInt(scanner, "  Nhập ID tài khoản cần vô hiệu hóa: ");
        if (userService.deactivateUser(id)) {
            System.out.println("  [✓] Đã vô hiệu hóa tài khoản ID: " + id);
        } else {
            System.out.println("  [✗] Vô hiệu hóa thất bại.");
        }
    }

    /**
     * Kích hoạt lại tài khoản bị ban.
     */
    private void activateUser() {
        showAllUsers();
        int id = ValidationUtil.readInt(scanner, "  Nhập ID tài khoản cần kích hoạt: ");
        if (userService.activateUser(id)) {
            System.out.println("  [✓] Đã kích hoạt lại tài khoản ID: " + id);
        } else {
            System.out.println("  [✗] Kích hoạt thất bại.");
        }
    }

    // ==================== THỐNG KÊ & BÁO CÁO ====================

    /**
     * Menu thống kê: doanh thu, top món.
     */
    private void statisticsMenu() {
        while (true) {
            System.out.println("\n  ─── THỐNG KÊ & BÁO CÁO ───");
            System.out.println("  1. Thống kê doanh thu theo ngày");
            System.out.println("  2. Top món ăn được gọi nhiều nhất");
            System.out.println("  0. Quay lại");

            int choice = ValidationUtil.readInt(scanner, "  Chọn: ");

            switch (choice) {
                case 1: revenueReport(); break;
                case 2: topItemsReport(); break;
                case 0: return;
                default: System.out.println("  [!] Lựa chọn không hợp lệ.");
            }
        }
    }

    /**
     * Thống kê doanh thu: nhập khoảng ngày, hiển thị tổng.
     */
    private void revenueReport() {
        System.out.println("\n  ─── THỐNG KÊ DOANH THU ───");
        String start = ValidationUtil.readNonEmptyString(scanner, "  Từ ngày (yyyy-MM-dd): ");
        String end = ValidationUtil.readNonEmptyString(scanner, "  Đến ngày (yyyy-MM-dd): ");

        double revenue = orderService.getRevenue(start, end);
        System.out.println("  ┌─────────────────────────────────────┐");
        System.out.println("  │  Doanh thu từ " + start + " đến " + end);
        System.out.printf("  │  Tổng: %,.0f VNĐ%n", revenue);
        System.out.println("  └─────────────────────────────────────┘");
    }

    /**
     * Thống kê top món được gọi nhiều nhất.
     */
    private void topItemsReport() {
        System.out.println("\n  ─── TOP MÓN ĂN ĐƯỢC GỌI NHIỀU NHẤT ───");
        int limit = ValidationUtil.readPositiveInt(scanner, "  Số lượng top (VD: 5, 10): ");
        List<String[]> topItems = orderService.getTopOrderedItems(limit);

        if (topItems.isEmpty()) {
            System.out.println("  Chưa có dữ liệu.");
            return;
        }

        System.out.println("  " + String.format("%-5s %-30s %-15s", "STT", "Tên món", "Số lần gọi"));
        System.out.println("  " + "-".repeat(50));
        int stt = 1;
        for (String[] item : topItems) {
            System.out.println("  " + String.format("%-5d %-30s %-15s", stt++, item[0], item[1]));
        }
    }

    // ==================== XEM ĐÁNH GIÁ ====================

    /**
     * Hiển thị tất cả đánh giá từ khách hàng.
     */
    private void viewReviews() {
        System.out.println("\n  ─── ĐÁNH GIÁ TỪ KHÁCH HÀNG ───");
        List<Review> reviews = reviewService.getAllReviews();
        if (reviews.isEmpty()) {
            System.out.println("  Chưa có đánh giá nào.");
            return;
        }
        for (Review r : reviews) {
            System.out.println("  " + r);
        }
    }

    // ==================== HELPER - In header/footer bảng ====================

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
