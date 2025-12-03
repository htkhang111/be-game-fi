package echommo.com.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "items")
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String type; // WEAPON, HELM, ARMOR, BOOTS, RING, NECKLACE
    private String icon; // Link ảnh

    // Chỉ số cộng thêm
    private int bonusAtk;
    private int bonusDef;
    private int bonusHp;
    private int bonusEnergy;

    private boolean isEquipped; // Trạng thái: đang mặc hay trong túi

    @ManyToOne
    @JoinColumn(name = "player_id")
    @JsonIgnore // Ngăn vòng lặp vô hạn khi trả về JSON
    private Player player;
}