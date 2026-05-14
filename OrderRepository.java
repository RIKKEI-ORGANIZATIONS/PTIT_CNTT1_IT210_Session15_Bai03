import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // 1. Không lọc trạng thái (Lấy tất cả) có phân trang
    Page<Order> findByUserId(Long userId, Pageable pageable);

    // 2. Có lọc theo trạng thái và phân trang
    Page<Order> findByUserIdAndStatus(Long userId, String status, Pageable pageable);
}