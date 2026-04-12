package utils;

import org.apache.tomcat.jdbc.pool.DataSource;
import org.apache.tomcat.jdbc.pool.PoolProperties;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Quản lý Connection Pool kết nối MySQL.
 * Sử dụng Tomcat JDBC Pool để tái sử dụng connection hiệu quả.
 */
public class MysqlPool {
    private static DataSource dataSource;

    static {
        PoolProperties p = new PoolProperties();

        // 1. Cấu hình kết nối cơ bản
        p.setUrl("jdbc:mysql://localhost:3306/restaurant_db");
        p.setDriverClassName("com.mysql.cj.jdbc.Driver");
        p.setUsername("root");
        p.setPassword("CuongQiqi3000~");

        // 2. Cấu hình Pool (số lượng connection)
        p.setInitialSize(5);        // Khởi tạo sẵn 5 connection
        p.setMaxActive(20);         // Tối đa 20 connection đồng thời
        p.setMaxIdle(10);           // Giữ tối đa 10 connection rảnh
        p.setMinIdle(5);            // Luôn duy trì tối thiểu 5 connection
        p.setMaxWait(10000);        // Chờ tối đa 10 giây nếu hết connection

        // Khởi tạo DataSource dựa trên cấu hình
        dataSource = new DataSource();
        dataSource.setPoolProperties(p);
    }

    /**
     * Lấy một Connection từ pool.
     * Nhớ đóng connection sau khi sử dụng (try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
