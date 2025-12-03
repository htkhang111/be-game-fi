package echommo.com.service;

import echommo.com.model.Item;
import echommo.com.model.Player;
import echommo.com.repository.ItemRepository;
import echommo.com.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class GameService {

    @Autowired private PlayerRepository playerRepo;
    @Autowired private ItemRepository itemRepo;

    public Player getPlayerOrCreate(Long id) {
        return playerRepo.findById(id).orElseGet(() -> {
            Player newP = new Player();
            newP.setName("Samurai");
            newP.setHp(100); newP.setMaxHp(100);
            newP.setEnergy(50); newP.setMaxEnergy(50);
            newP.setAtk(10); newP.setDef(5); newP.setGold(100);
            newP.setLv(1); newP.setExp(0);
            return playerRepo.save(newP);
        });
    }

    private String checkLevelUp(Player player) {
        long requiredExp = 100L * (long) Math.pow(player.getLv(), 2);
        if (player.getExp() >= requiredExp) {
            player.setExp((int)(player.getExp() - requiredExp));
            player.setLv(player.getLv() + 1);
            player.setAtk(player.getAtk() + 2);
            player.setDef(player.getDef() + 1);
            player.setMaxHp(player.getMaxHp() + 20);
            player.setMaxEnergy(player.getMaxEnergy() + 5);
            player.setHp(player.getMaxHp());
            player.setEnergy(player.getMaxEnergy());
            return "LEVEL UP! Cấp " + player.getLv();
        }
        return null;
    }

    private Item generateDrop(Player player) {
        Random rand = new Random();
        Item item = new Item();
        item.setPlayer(player);
        item.setEquipped(false);
        int roll = rand.nextInt(6);
        int tier = player.getLv();

        switch (roll) {
            case 0: item.setType("WEAPON"); item.setName("Kiếm Cấp " + tier); item.setIcon("https://cdn-icons-png.flaticon.com/512/2665/2665903.png"); item.setBonusAtk(5 + tier * 2); break;
            case 1: item.setType("HELM"); item.setName("Mũ Cấp " + tier); item.setIcon("https://cdn-icons-png.flaticon.com/512/3026/3026369.png"); item.setBonusDef(2 + tier); item.setBonusHp(10 + tier * 5); break;
            case 2: item.setType("ARMOR"); item.setName("Áo Giáp Cấp " + tier); item.setIcon("https://cdn-icons-png.flaticon.com/512/2553/2553235.png"); item.setBonusDef(5 + tier * 2); break;
            case 3: item.setType("BOOTS"); item.setName("Giày Cấp " + tier); item.setIcon("https://cdn-icons-png.flaticon.com/512/2650/2650212.png"); item.setBonusDef(1 + tier); item.setBonusEnergy(5 + tier); break;
            case 4: item.setType("RING"); item.setName("Nhẫn Cấp " + tier); item.setIcon("https://cdn-icons-png.flaticon.com/512/3227/3227447.png"); item.setBonusAtk(2 + tier); break;
            case 5: item.setType("NECKLACE"); item.setName("Dây Chuyền Cấp " + tier); item.setIcon("https://cdn-icons-png.flaticon.com/512/1066/1066487.png"); item.setBonusHp(20 + tier * 10); break;
        }
        return itemRepo.save(item);
    }

    public Map<String, Object> attackEnemy(Long playerId, boolean isParried, String attackType) {
        Player player = getPlayerOrCreate(playerId);
        Map<String, Object> result = new HashMap<>();
        int enemyAtk = 15 + player.getLv();
        int expReward = 35;

        double damageMultiplier = 1.0;
        if ("strong".equals(attackType) && player.getEnergy() >= 5) {
            player.setEnergy(player.getEnergy() - 5);
            damageMultiplier = 2.0;
        }

        int damageDealt = (int) (player.getAtk() * (0.9 + Math.random() * 0.2) * damageMultiplier);
        int damageTaken = isParried ? 0 : Math.max(1, enemyAtk - (player.getDef() / 2));

        int currentHp = Math.max(0, player.getHp() - damageTaken);
        player.setHp(currentHp);

        String message;
        if (currentHp == 0) {
            result.put("status", "DIED");
            message = "💀 Thất bại...";
            player.setHp(10);
        } else {
            result.put("status", "ALIVE");
            player.setExp(player.getExp() + expReward);
            message = "Trúng! (+" + expReward + " EXP)";

            if (Math.random() < 0.3) {
                Item droppedItem = generateDrop(player);
                message += " [NHẶT: " + droppedItem.getName() + "]";
                result.put("drop", droppedItem);
            }

            String lvUpMsg = checkLevelUp(player);
            if (lvUpMsg != null) {
                message = lvUpMsg;
                result.put("levelUp", true);
            }
        }
        playerRepo.save(player);

        result.put("playerHp", currentHp);
        result.put("playerEnergy", player.getEnergy());
        result.put("damageDealt", damageDealt);
        result.put("damageTaken", damageTaken);
        result.put("playerExp", player.getExp());
        result.put("playerLv", player.getLv());
        result.put("playerMaxHp", player.getMaxHp());
        result.put("nextLevelExp", 100L * (long) Math.pow(player.getLv(), 2));
        result.put("message", isParried ? "🛡️ PARRY! " + message : ("strong".equals(attackType) ? "💥 CHÍ MẠNG! " + message : message));

        return result;
    }

    public List<Item> getInventory(Long playerId) {
        return itemRepo.findByPlayerId(playerId);
    }

    public Map<String, Object> equipItem(Long playerId, Long itemId) {
        Player player = playerRepo.findById(playerId).orElseThrow();
        Item itemToEquip = itemRepo.findById(itemId).orElseThrow();
        Map<String, Object> result = new HashMap<>();

        if (!itemToEquip.getPlayer().getId().equals(playerId)) {
            result.put("success", false);
            return result;
        }

        Item currentItem = itemRepo.findByPlayerIdAndTypeAndIsEquippedTrue(playerId, itemToEquip.getType());
        if (currentItem != null) {
            currentItem.setEquipped(false);
            player.setAtk(player.getAtk() - currentItem.getBonusAtk());
            player.setDef(player.getDef() - currentItem.getBonusDef());
            player.setMaxHp(player.getMaxHp() - currentItem.getBonusHp());
            player.setMaxEnergy(player.getMaxEnergy() - currentItem.getBonusEnergy());
            itemRepo.save(currentItem);
        }

        itemToEquip.setEquipped(true);
        player.setAtk(player.getAtk() + itemToEquip.getBonusAtk());
        player.setDef(player.getDef() + itemToEquip.getBonusDef());
        player.setMaxHp(player.getMaxHp() + itemToEquip.getBonusHp());
        player.setMaxEnergy(player.getMaxEnergy() + itemToEquip.getBonusEnergy());

        itemRepo.save(itemToEquip);
        playerRepo.save(player);

        result.put("success", true);
        result.put("player", player);
        return result;
    }

    // --- LOGIC GỠ TRANG BỊ (MỚI) ---
    public Map<String, Object> unequipItem(Long playerId, Long itemId) {
        Player player = playerRepo.findById(playerId).orElseThrow();
        Item item = itemRepo.findById(itemId).orElseThrow();
        Map<String, Object> result = new HashMap<>();

        // Kiểm tra xem item có phải của player và đang mặc không
        if (!item.getPlayer().getId().equals(playerId) || !item.isEquipped()) {
            result.put("success", false);
            return result;
        }

        // Gỡ đồ
        item.setEquipped(false);

        // Trừ chỉ số
        player.setAtk(player.getAtk() - item.getBonusAtk());
        player.setDef(player.getDef() - item.getBonusDef());
        player.setMaxHp(player.getMaxHp() - item.getBonusHp());
        player.setMaxEnergy(player.getMaxEnergy() - item.getBonusEnergy());

        // Đảm bảo HP/Energy hiện tại không lớn hơn Max mới
        if (player.getHp() > player.getMaxHp()) player.setHp(player.getMaxHp());
        if (player.getEnergy() > player.getMaxEnergy()) player.setEnergy(player.getMaxEnergy());

        itemRepo.save(item);
        playerRepo.save(player);

        result.put("success", true);
        result.put("player", player); // Trả về stats mới
        return result;
    }

    public Map<String, Object> explore(Long playerId) {
        Player player = getPlayerOrCreate(playerId);
        Map<String, Object> result = new HashMap<>();
        int expGain = 10;
        player.setExp(player.getExp() + expGain);

        String lvMsg = checkLevelUp(player);
        boolean isLevelUp = (lvMsg != null);

        double roll = Math.random() * 100;
        String message = "";

        if (roll < 40) {
            result.put("type", "NOTHING");
            message = "Khu rừng yên tĩnh...";
        } else if (roll < 70) {
            int goldGain = (int) (Math.random() * 20) + 10;
            player.setGold(player.getGold() + goldGain);
            result.put("type", "GOLD");
            message = "Nhặt được " + goldGain + " vàng!";
        } else {
            result.put("type", "ENEMY");
            message = "Quái vật xuất hiện!";
        }

        message += " (+" + expGain + " EXP)";
        if(isLevelUp) message += " [LÊN CẤP!]";

        playerRepo.save(player);

        result.put("message", message);
        result.put("currentGold", player.getGold());
        result.put("playerExp", player.getExp());
        result.put("playerLv", player.getLv());
        result.put("playerMaxHp", player.getMaxHp());
        result.put("playerHp", player.getHp());
        result.put("playerEnergy", player.getEnergy());
        result.put("nextLevelExp", 100L * (long) Math.pow(player.getLv(), 2));

        return result;
    }

    public Player restAtInn(Long playerId) {
        Player player = getPlayerOrCreate(playerId);
        player.setHp(player.getMaxHp());
        player.setEnergy(player.getMaxEnergy());
        return playerRepo.save(player);
    }
}