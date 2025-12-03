package echommo.com.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "players")
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int hp;
    private int maxHp;

    private int energy;
    private int maxEnergy;

    private int atk;
    private int def;
    private int spd;

    private int lv;
    private int exp;
    private int gold;
}