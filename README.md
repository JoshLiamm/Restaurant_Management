# Restaurant Management System

Hệ thống quản lý nhà hàng dựa trên giao diện dòng lệnh (CLI), được xây dựng bằng Java với kiến trúc phân lớp 3 tầng.

## Công nghệ sử dụng

- **Java** — Ngôn ngữ chính
- **MySQL** — Cơ sở dữ liệu
- **Tomcat JDBC Connection Pool** — Quản lý kết nối hiệu quả
- **BCrypt (jBCrypt)** — Mã hóa mật khẩu
- **JDBC Prepared Statements** — Truy vấn an toàn, chống SQL Injection

## Kiến trúc hệ thống

```
┌─────────────────────────────────────┐
│         Presentation Layer          │
│  AuthMenu · CustomerMenu · ChefMenu│
│            ManagerMenu              │
├─────────────────────────────────────┤
│          Service Layer              │
│  UserService · OrderService         │
│  MenuItemService · TableService     │
│  ReviewService                      │
├─────────────────────────────────────┤
│         Data Access Layer           │
│  UserDAO · OrderDAO · OrderItemDAO  │
│  MenuItemDAO · TableDAO · ReviewDAO │
├─────────────────────────────────────┤
│        MySQL Database               │
│  (Tomcat JDBC Connection Pool)      │
└─────────────────────────────────────┘
```

## Sơ đồ cơ sở dữ liệu

```
users ──────────< orders >──────────── restaurant_tables
                    │
                    └───< order_items >──── menu_items
                    
users ──────────< reviews >──── menu_items (nullable)
```

| Bảng               | Mô tả                                       |
|---------------------|----------------------------------------------|
| `users`             | Tài khoản người dùng (MANAGER, CHEF, CUSTOMER) |
| `restaurant_tables` | Bàn ăn (trạng thái: AVAILABLE, OCCUPIED)     |
| `menu_items`        | Thực đơn (FOOD, DRINK) — DRINK có quản lý tồn kho |
| `orders`            | Đơn hàng (ACTIVE, COMPLETED)                |
| `order_items`       | Món trong đơn hàng — theo state machine      |
| `reviews`           | Đánh giá của khách hàng (1–5 sao)           |

## Workflow tổng quan

### 1. Khởi động ứng dụng

```
Main.java
  ├── DatabaseSeeder.seedData()     ← Tạo dữ liệu mẫu (3 tài khoản, 5 bàn, 10 món)
  ├── Tạo Scanner dùng chung
  └── AuthMenu.show()               ← Hiển thị màn hình đăng nhập
```

### 2. Xác thực & Phân quyền

```
              ┌──────────────┐
              │   AuthMenu   │
              │  1. Đăng nhập│
              │  2. Đăng ký  │
              │  0. Thoát    │
              └──────┬───────┘
                     │
            ┌────────┼────────┐
            ▼        ▼        ▼
      ManagerMenu ChefMenu CustomerMenu
      (MANAGER)   (CHEF)   (CUSTOMER)
```

- **Đăng ký**: Mặc định role = CUSTOMER, mật khẩu được hash bằng BCrypt
- **Đăng nhập**: Kiểm tra tài khoản active → xác thực mật khẩu → điều hướng theo role

**Tài khoản mặc định:**

| Username     | Password | Role     |
|-------------|----------|----------|
| admin       | 123456   | MANAGER  |
| chef01      | 123456   | CHEF     |
| customer01  | 123456   | CUSTOMER |

---

### 3. Workflow theo vai trò

#### 3.1. Customer (Khách hàng)

```
CustomerMenu
  ├── 1. Xem thực đơn          → Hiển thị món FOOD + DRINK (có stock)
  ├── 2. Chọn bàn & Đặt món   → Chọn bàn trống → Thêm món (PENDING)
  ├── 3. Xem đơn hàng          → Danh sách đơn ACTIVE + trạng thái từng món
  ├── 4. Hủy món                → Chỉ hủy được khi trạng thái = PENDING
  ├── 5. Thanh toán             → Tính tổng → In hóa đơn → Trả bàn
  ├── 6. Viết đánh giá          → Đánh giá nhà hàng hoặc món cụ thể (1–5 ⭐)
  └── 0. Đăng xuất
```

**Quy trình đặt món:**
```
Chọn bàn trống → Bàn chuyển OCCUPIED
      ↓
Chọn món + số lượng → OrderItem tạo với status = PENDING
      ↓
Chờ Manager duyệt → Theo dõi trạng thái qua "Xem đơn hàng"
      ↓
Thanh toán → Tổng tiền (trừ món CANCELLED) → Bàn chuyển AVAILABLE
```

#### 3.2. Chef (Đầu bếp)

```
ChefMenu
  ├── 1. Xem danh sách món cần nấu   → Hiển thị các món APPROVED / COOKING / READY
  ├── 2. Cập nhật trạng thái món      → Chuyển trạng thái theo quy trình
  └── 0. Đăng xuất
```

#### 3.3. Manager (Quản lý)

```
ManagerMenu
  ├── 1. Quản lý thực đơn
  │     ├── Xem tất cả món
  │     ├── Thêm món mới (tên, loại, giá, tồn kho nếu DRINK)
  │     ├── Sửa món
  │     ├── Xóa món
  │     └── Tìm kiếm theo tên
  │
  ├── 2. Quản lý bàn
  │     ├── Xem tất cả bàn
  │     ├── Thêm bàn (tên, sức chứa)
  │     ├── Sửa bàn
  │     └── Xóa bàn
  │
  ├── 3. Duyệt đơn hàng
  │     ├── Chọn bàn → Xem các món PENDING
  │     ├── Duyệt (APPROVE) → Kiểm tra tồn kho DRINK → Trừ stock
  │     └── Từ chối (REJECT) → Chuyển sang CANCELLED
  │
  ├── 4. Quản lý người dùng
  │     ├── Xem danh sách user
  │     ├── Tạo tài khoản Chef
  │     ├── Khóa tài khoản (ban)
  │     └── Mở khóa tài khoản (unban)
  │
  ├── 5. Thống kê
  │     ├── Doanh thu theo khoảng thời gian
  │     └── Top món được đặt nhiều nhất
  │
  ├── 6. Xem đánh giá khách hàng
  └── 0. Đăng xuất
```

---

### 4. State Machine — Trạng thái món ăn (OrderItem)

Đây là luồng trạng thái chính của hệ thống:

```
                    Customer đặt món
                          │
                          ▼
                    ┌──────────┐
                    │ PENDING  │ ← Chờ Manager duyệt
                    └────┬─────┘
                    ┌────┴─────┐
            Manager │          │ Manager
            APPROVE │          │ REJECT
                    ▼          ▼
             ┌──────────┐  ┌───────────┐
             │ APPROVED │  │ CANCELLED │
             └────┬─────┘  └───────────┘
                  │                ▲
            Chef  │                │ Customer hủy
            bắt đầu nấu           │ (chỉ khi PENDING)
                  ▼
             ┌──────────┐
             │ COOKING  │
             └────┬─────┘
                  │
            Chef  │ nấu xong
                  ▼
             ┌──────────┐
             │  READY   │
             └────┬─────┘
                  │
            Chef  │ phục vụ
                  ▼
             ┌──────────┐
             │  SERVED  │
             └──────────┘
```

**Quy tắc chuyển trạng thái:**
- `PENDING → APPROVED` : Manager duyệt (kiểm tra stock nếu DRINK)
- `PENDING → CANCELLED` : Manager từ chối hoặc Customer tự hủy
- `APPROVED → COOKING` : Chef bắt đầu nấu
- `COOKING → READY` : Chef nấu xong
- `READY → SERVED` : Chef giao cho khách
- **Không được bỏ bước** — Phải đi tuần tự

---

### 5. Vòng đời bàn ăn (Table Lifecycle)

```
AVAILABLE ──── Customer chọn bàn ────→ OCCUPIED
    ▲                                      │
    └──── Customer thanh toán ─────────────┘
```

### 6. Quản lý tồn kho (Inventory — chỉ DRINK)

```
Manager thêm DRINK với stock = N
         │
         ▼
Customer đặt DRINK → OrderItem = PENDING
         │
         ▼
Manager APPROVE → Kiểm tra stock ≥ quantity?
         │                    │
         ▼ (Đủ)              ▼ (Không đủ)
   stock -= quantity      Từ chối duyệt
```

### 7. Quy trình thanh toán (Checkout)

```
Customer chọn đơn hàng ACTIVE
         │
         ▼
Tính tổng tiền = SUM(price × quantity) với status ≠ CANCELLED
         │
         ▼
Cập nhật: order.status = COMPLETED
          order.total_amount = tổng tiền
          order.checked_out_at = NOW()
         │
         ▼
Trả bàn: table.status = AVAILABLE
         │
         ▼
Hiển thị hóa đơn chi tiết
```

---

## Cấu trúc thư mục

```
├── main.sql                  # Script tạo database & bảng
├── lib/                      # Thư viện (JDBC, BCrypt, Tomcat Pool)
├── src/
│   ├── Main.java             # Entry point
│   ├── Testing.java          # Test tiện ích (BCrypt)
│   ├── models/               # Data objects (POJO)
│   │   ├── User.java
│   │   ├── MenuItem.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   ├── RestaurantTable.java
│   │   └── Review.java
│   ├── dao/                  # Data Access Objects (JDBC)
│   │   ├── UserDAO.java
│   │   ├── MenuItemDAO.java
│   │   ├── OrderDAO.java
│   │   ├── OrderItemDAO.java
│   │   ├── TableDAO.java
│   │   └── ReviewDAO.java
│   ├── services/             # Business logic
│   │   ├── UserService.java
│   │   ├── MenuItemService.java
│   │   ├── OrderService.java
│   │   ├── TableService.java
│   │   └── ReviewService.java
│   ├── presentation/         # CLI menus
│   │   ├── AuthMenu.java
│   │   ├── CustomerMenu.java
│   │   ├── ChefMenu.java
│   │   └── ManagerMenu.java
│   └── utils/                # Tiện ích
│       ├── MysqlPool.java       # Connection pooling
│       ├── DatabaseSeeder.java  # Seed dữ liệu mẫu
│       ├── PasswordUtil.java    # BCrypt hash/verify
│       └── ValidationUtil.java  # Validate input
```

## Cách chạy

1. Tạo database MySQL bằng file `main.sql`
2. Cấu hình kết nối trong `MysqlPool.java` (host, port, username, password)
3. Thêm các thư viện trong `lib/` vào classpath
4. Chạy `Main.java`
5. Hệ thống tự seed dữ liệu mẫu lần đầu khởi động

## Business Rules

- Không thể khóa (ban) tài khoản Manager cuối cùng còn active
- Customer chỉ có thể hủy món khi trạng thái là PENDING
- Mỗi Customer chỉ có 1 đơn hàng ACTIVE trên mỗi bàn tại một thời điểm
- Duyệt món DRINK tự động kiểm tra và trừ tồn kho
- Trạng thái món phải đi tuần tự, không được bỏ bước
- Thanh toán chỉ tính các món không bị CANCELLED
