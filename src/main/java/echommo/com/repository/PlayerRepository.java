package echommo.com.repository;

import echommo.com.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {
    // JpaRepository đã có sẵn các hàm findById, save, delete...
}