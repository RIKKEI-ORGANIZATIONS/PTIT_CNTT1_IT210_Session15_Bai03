1. Phân tích tham số (I/O)

Input (Query Parameters từ URL):

userId (Long): Mã người dùng (thường lấy ngầm từ Session đang đăng nhập).

status (String): Trạng thái đơn hàng cần lọc (VD: "ALL", "SHIPPING", "CANCELLED"). Mặc định là "ALL".

page (int): Trang hiện tại người dùng muốn xem. (Trang đầu tiên đối với người dùng là 1, nhưng Spring Data hiểu là 0).

size (int): Số lượng đơn hàng trên một trang (Mặc định: 10).

sortBy (String): Tên cột muốn sắp xếp (Mặc định: "createdAt" - Ngày tạo).

sortDir (String): Chiều sắp xếp ("ASC" hoặc "DESC", mặc định "DESC" để xem đơn mới nhất).

Output (Đóng gói vào Model truyền xuống View):

Đối tượng Page<Order>: Chứa danh sách đơn hàng của trang hiện tại, tổng số trang (totalPages), tổng số phần tử (totalElements).

Các tham số trạng thái (để View giữ lại lựa chọn của người dùng trên UI): currentPage, currentStatus, sortBy, sortDir.

2. Đề xuất giải pháp (Spring Data JPA)

Sử dụng interface Pageable và class triển khai PageRequest để đóng gói thông tin (trang số mấy, bao nhiêu dòng, sắp xếp theo cột nào).

Sử dụng lớp Sort để chỉ định cột và chiều sắp xếp (ASC/DESC).

Kiểu dữ liệu trả về trong Repository là interface Page<Order> thay vì List<Order>.

3. Thiết kế luồng xử lý (Flowchart Text)

Browser: Gọi URL /orders?status=SHIPPING&page=2&sortBy=totalPrice

Controller: Hứng các tham số bằng @RequestParam và đẩy xuống OrderService.

Service (Bẫy lỗi logic):

Xử lý Bẫy 2: Kiểm tra chuỗi sortBy có nằm trong danh sách an toàn không. Nếu sai, gán về "createdAt".

Xử lý Bẫy 1: Ép page về mức hợp lệ (>= 0).

Khởi tạo Pageable và gọi OrderRepository.

Xử lý tràn viền: Nhận kết quả từ Repository, nếu phát hiện page người dùng nhập > totalPages, tự động tính lại page = totalPages - 1 và truy vấn Database lần 2 để lấy trang cuối cùng.

Repository: Dịch Pageable thành câu lệnh SQL với từ khóa LIMIT và OFFSET tương ứng, trả về Page<Order>.

Controller: Nhận Page<Order>, đính kèm vào Model và trả về orders.html.