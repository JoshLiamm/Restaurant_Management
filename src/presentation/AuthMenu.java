package presentation;

import models.User;
import services.UserService;
import utils.ValidationUtil;

import java.util.Scanner;

/**
 * Màn hình đăng nhập & đăng ký.
 * Điểm vào đầu tiên khi chạy chương trình.
 */
public class AuthMenu {
    private final Scanner scanner;
    private final UserService userService = new UserService();

    public AuthMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Hiển thị menu chính: Đăng nhập / Đăng ký / Thoát.
     * Sau khi đăng nhập thành công, phân quyền vào menu tương ứng.
     */
    public void show() {
        while (true) {
            System.out.println("\n╔══════════════════════════════════════════════╗");
            System.out.println("║     HỆ THỐNG QUẢN LÝ NHÀ HÀNG              ║");
            System.out.println("║     Restaurant Management System             ║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║  1. Đăng nhập                                ║");
            System.out.println("║  2. Đăng ký (Khách hàng)                     ║");
            System.out.println("║  0. Thoát chương trình                       ║");
            System.out.println("╚══════════════════════════════════════════════╝");

            int choice = ValidationUtil.readInt(scanner, "  Chọn chức năng: ");

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 0:
                    System.out.println("  Cảm ơn bạn đã sử dụng hệ thống. Tạm biệt!");
                    System.exit(0);
                default:
                    System.out.println("  [!] Lựa chọn không hợp lệ. Vui lòng chọn lại.");
            }
        }
    }

    /**
     * Xử lý đăng nhập: nhập username/password, kiểm tra, phân quyền.
     */
    private void login() {
        System.out.println("\n  ─── ĐĂNG NHẬP ───");
        String username = ValidationUtil.readNonEmptyString(scanner, "  Tên đăng nhập: ");
        String password = ValidationUtil.readNonEmptyString(scanner, "  Mật khẩu: ");

        User user = userService.login(username, password);
        if (user != null) {
            System.out.println("  [✓] Đăng nhập thành công! Xin chào, " + user.getFullName());
            // Phân quyền vào menu riêng theo role
            switch (user.getRole()) {
                case "MANAGER":
                    new ManagerMenu(scanner, user).show();
                    break;
                case "CHEF":
                    new ChefMenu(scanner, user).show();
                    break;
                case "CUSTOMER":
                    new CustomerMenu(scanner, user).show();
                    break;
            }
        } else {
            System.out.println("  Vui lòng thử lại.");
        }
    }

    /**
     * Xử lý đăng ký khách hàng: nhập thông tin, validate, lưu CSDL.
     */
    private void register() {
        System.out.println("\n  ─── ĐĂNG KÝ TÀI KHOẢN KHÁCH HÀNG ───");

        String username = ValidationUtil.readNonEmptyString(scanner, "  Tên đăng nhập: ");
        String password = ValidationUtil.readNonEmptyString(scanner, "  Mật khẩu: ");
        String fullName = ValidationUtil.readNonEmptyString(scanner, "  Họ và tên: ");

        if (userService.register(username, password, fullName)) {
            System.out.println("  [✓] Đăng ký thành công! Bạn có thể đăng nhập ngay.");
        } else {
            System.out.println("  [✗] Đăng ký thất bại. Vui lòng thử lại.");
        }
    }
}
