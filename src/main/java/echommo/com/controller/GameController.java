package echommo.com.controller;

import echommo.com.model.Item;
import echommo.com.model.Player;
import echommo.com.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:5173")
public class GameController {

    @Autowired private GameService gameService;

    @GetMapping("/player/{id}")
    public Player getPlayer(@PathVariable Long id) {
        return gameService.getPlayerOrCreate(id);
    }

    @PostMapping("/attack")
    public Map<String, Object> attack(
            @RequestParam Long playerId,
            @RequestParam(defaultValue = "false") boolean isParried,
            @RequestParam(defaultValue = "normal") String attackType
    ) {
        return gameService.attackEnemy(playerId, isParried, attackType);
    }

    @PostMapping("/explore")
    public Map<String, Object> explore(@RequestParam Long playerId) {
        return gameService.explore(playerId);
    }

    @PostMapping("/rest")
    public Player rest(@RequestParam Long playerId) {
        return gameService.restAtInn(playerId);
    }

    @GetMapping("/inventory/{playerId}")
    public List<Item> getInventory(@PathVariable Long playerId) {
        return gameService.getInventory(playerId);
    }

    @PostMapping("/equip")
    public Map<String, Object> equip(@RequestParam Long playerId, @RequestParam Long itemId) {
        return gameService.equipItem(playerId, itemId);
    }

    // --- API GỠ TRANG BỊ ---
    @PostMapping("/unequip")
    public Map<String, Object> unequip(@RequestParam Long playerId, @RequestParam Long itemId) {
        return gameService.unequipItem(playerId, itemId);
    }
}