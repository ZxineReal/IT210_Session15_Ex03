# Báo cáo phân tích và thiết kế
1. Phân tích I/O
- Input - Query Parameters từ URL:
  | Tham số | Kiểu dữ liệu | Giá trị mặc định | Mô tả |
  |--------|--------------|------------------|-------|
  | userId | Long         | (bắt buộc)       | Mã khách hàng đang đăng nhập |
  | status | String       | "" (rỗng)        | Trạng thái đơn hàng: "DELIVERING", "CANCELLED", "PROCESSING", "DELIVERED" |
  | page   | int          | 0                | Số trang hiện tại (bắt đầu từ 0) |
  | size   | int          | 10               | Số lượng đơn hàng mỗi trang |
  | sortBy | String       | "createdAt"      | Tên cột để sắp xếp |
  | sortDir| String       | "DESC"           | Hướng sắp xếp: "ASC" hoặc "DESC" |
- Output - Model đóng gói xuống View:
~~~
public class OrderHistoryModel {
    private Page<Order> orderPage;          // Đối tượng Page chứa dữ liệu phân trang
    private String currentStatus;            // Trạng thái đang được lọc
    private String currentSortBy;            // Cột đang sắp xếp
    private String currentSortDir;           // Hướng sắp xếp hiện tại
    private Integer totalPages;               // Tổng số trang
    private Long totalElements;               // Tổng số đơn hàng
    private Integer currentPage;              // Trang hiện tại
    private List<Integer> pageNumbers;        // Danh sách số trang để hiển thị nút bấm
}
~~~
2. Đề xuất giải pháp kỹ thuật
- Spring Data JPA Components:
  | Component   | Mục đích                         | Class/Interface sử dụng                  |
  |-------------|----------------------------------|------------------------------------------|
  | Phân trang  | Chia nhỏ dữ liệu                 | Pageable, PageRequest                    |
  | Sắp xếp     | Order by động                    | Sort, Sort.Order                         |
  | Kết quả     | Đóng gói dữ liệu + metadata      | Page<T>                                  |
  | Truy vấn    | Query dynamic theo status        | Page<T> findByUserIdAndStatus(...)       |
3. Thiết kế luồng xử lý chi tiết
~~~
┌─────────────────────────────────────────────────────────────────────────┐
│                            LUỒNG XỬ LÝ LỊCH SỬ ĐƠN HÀNG                    │
└─────────────────────────────────────────────────────────────────────────┘

[Trình duyệt]
     │
     │ 1. GET /orders?userId=1&status=DELIVERING&page=2&size=10
     │    &sortBy=totalAmount&sortDir=DESC
     ▼
[Controller Layer]
     │
     │ 2. Nhận @RequestParam, gán giá trị mặc định
     │ 3. Validate và chặn BẪY DỮ LIỆU:
     │    - page < 0 → page = 0
     │    - page > maxPage → page = maxPage
     │    - sortBy không hợp lệ → sortBy = default
     ▼
[Service Layer]
     │
     │ 4. Xử lý logic nghiệp vụ
     │ 5. Tạo Pageable object:
     │    Sort sort = Sort.by(sortDir, validSortBy)
     │    Pageable pageable = PageRequest.of(page, size, sort)
     │ 6. Gọi repository với userId và status
     ▼
[Repository Layer]
     │
     │ 7. Spring Data JPA thực thi Derived Query
     │ 8. SELECT * FROM orders 
     │    WHERE user_id = ? AND status = ?
     │    ORDER BY ? ? LIMIT ? OFFSET ?
     │ 9. COUNT total records cho phân trang
     ▼
[Service Layer]
     │
     │ 10. Nhận Page<Order> từ repository
     │ 11. Kiểm tra lại bẫy trang (page > totalPages)
     │ 12. Chuyển tiếp lên Controller
     ▼
[Controller Layer]
     │
     │ 13. Đóng gói vào Model:
     │     - orderPage
     │     - currentStatus, sortBy, sortDir
     │     - totalPages, totalElements
     │     - pageNumbers[] (tính toán)
     ▼
[View Layer - Thymeleaf/JSP]
     │
     │ 14. Hiển thị dữ liệu phân trang
     │ 15. Render nút bấm Previous/Next/Number
     │ 16. Hiển thị select status và sort links
     ▼
[Trình duyệt hiển thị lịch sử đơn hàng]
~~~