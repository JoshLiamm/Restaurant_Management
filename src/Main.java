import presentation.AuthMenu;
import utils.DatabaseSeeder;

import java.util.Scanner;

/**
 * Điểm khởi chạy chương trình Hệ thống Quản lý Nhà Hàng.
 * Khởi tạo Scanner dùng chung và hiển thị màn hình đăng nhập/đăng ký.
 */
public class Main {
    public static void main(String[] args) {

        DatabaseSeeder.seed();

        System.out.println("========================================");
        System.out.println("  HỆ THỐNG QUẢN LÝ NHÀ HÀNG");
        System.out.println("  Restaurant Management System v1.0");
        System.out.println("========================================");

        // Tạo Scanner dùng chung cho toàn bộ ứng dụng
        Scanner scanner = new Scanner(System.in);

        // Khởi chạy màn hình xác thực (đăng nhập / đăng ký)
        AuthMenu authMenu = new AuthMenu(scanner);
        authMenu.show();
    }
}