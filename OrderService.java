import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    // Danh sách các cột hợp lệ được phép sắp xếp (White-list)
    private static final List<String> ALLOWED_SORT_FIELDS = Arrays.asList("createdAt", "totalPrice", "id");

    public Page<Order> getOrderHistory(Long userId, String status, int page, int size, String sortBy, String sortDir) {

        // ==========================================
        // XỬ LÝ BẪY 2: Tham số sắp xếp linh tinh
        // ==========================================
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            sortBy = "createdAt"; // Gán về giá trị mặc định an toàn
        }
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() :
                Sort.by(sortBy).descending();

        // ==========================================
        // XỬ LÝ BẪY 1 (Phần A): Đảm bảo số trang >= 0 (Spring dùng index 0)
        // ==========================================
        // Nếu user nhập ?page=-5 trên URL, ép nó về trang số 0 (Trang đầu tiên)
        int validPage = Math.max(0, page - 1); // Trừ 1 vì UI thường hiển thị từ 1, DB từ 0

        Pageable pageable = PageRequest.of(validPage, size, sort);
        Page<Order> resultPage = fetchOrders(userId, status, pageable);

        // ==========================================
        // XỬ LÝ BẪY 1 (Phần B): Tràn viền lớn hơn tổng số trang
        // ==========================================
        // VD: Có 5 trang, user nhập ?page=9999
        if (validPage > 0 && validPage >= resultPage.getTotalPages() && resultPage.getTotalPages() > 0) {
            // Tự động gán lại trang cuối cùng và truy vấn lại
            validPage = resultPage.getTotalPages() - 1;
            pageable = PageRequest.of(validPage, size, sort);
            resultPage = fetchOrders(userId, status, pageable);
        }

        return resultPage;
    }

    // Hàm phụ trợ (Helper method) để tránh lặp code khi gọi Repository
    private Page<Order> fetchOrders(Long userId, String status, Pageable pageable) {
        if (status == null || status.equalsIgnoreCase("ALL")) {
            return orderRepository.findByUserId(userId, pageable);
        } else {
            return orderRepository.findByUserIdAndStatus(userId, status, pageable);
        }
    }
}