package echommo.com.repository;

import echommo.com.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByPlayerId(Long playerId);

    // Tìm món đồ đang mặc ở vị trí cụ thể (để tháo ra)
    Item findByPlayerIdAndTypeAndIsEquippedTrue(Long playerId, String type);
}