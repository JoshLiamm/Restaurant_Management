package utils;

import java.util.Scanner;

/**
 * Tiện ích kiểm tra dữ liệu đầu vào (validation).
 * Đảm bảo người dùng nhập đúng định dạng, tránh lỗi runtime.
 */
public class ValidationUtil {

    /**
     * Kiểm tra chuỗi không rỗng và không chỉ chứa khoảng trắng.
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Kiểm tra số dương (> 0).
     */
    public static boolean isPositiveNumber(double value) {
        return value > 0;
    }

    /**
     * Kiểm tra số nguyên không âm (>= 0).
     */
    public static boolean isNonNegativeInt(int value) {
        return value >= 0;
    }

    /**
     * Đọc số nguyên an toàn từ Scanner. Nếu nhập sai, yêu cầu nhập lại.
     */
    public static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  [!] Vui lòng nhập một số nguyên hợp lệ.");
            }
        }
    }

    /**
     * Đọc số thực an toàn từ Scanner. Nếu nhập sai, yêu cầu nhập lại.
     */
    public static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  [!] Vui lòng nhập một số hợp lệ.");
            }
        }
    }

    /**
     * Đọc chuỗi không rỗng từ Scanner. Nếu rỗng, yêu cầu nhập lại.
     */
    public static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (isNotEmpty(value)) {
                return value;
            }
            System.out.println("  [!] Thông tin không được để trống. Vui lòng nhập lại.");
        }
    }

    /**
     * Đọc số nguyên dương từ Scanner. Nếu <= 0, yêu cầu nhập lại.
     */
    public static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value > 0) return value;
            System.out.println("  [!] Giá trị phải lớn hơn 0.");
        }
    }

    /**
     * Đọc số thực dương từ Scanner. Nếu <= 0, yêu cầu nhập lại.
     */
    public static double readPositiveDouble(Scanner scanner, String prompt) {
        while (true) {
            double value = readDouble(scanner, prompt);
            if (value > 0) return value;
            System.out.println("  [!] Giá trị phải lớn hơn 0.");
        }
    }
}
