package ru.myplugin.levels.service;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import ru.myplugin.levels.LevelSystemPlugin;
import ru.myplugin.levels.data.PlayerStats;

import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

public class BookService {

    private final LevelSystemPlugin plugin;
    private final NamespacedKey bookKey;

    public BookService(LevelSystemPlugin plugin) {
        this.plugin = plugin;
        this.bookKey = new NamespacedKey(plugin, "progress_book");
    }

    public void ensureBook(Player player) {
        PlayerInventory inv = player.getInventory();

        if (!hasBook(player)) {
            ItemStack book = createBook(player);
            int slot = plugin.getConfig().getInt("book.slot", 8);
            inv.setItem(slot, book);
        }
    }

    public void updateBook(Player player) {
        PlayerInventory inv = player.getInventory();
        int foundSlot = findBookSlot(player);

        ItemStack book = createBook(player);
        int preferredSlot = plugin.getConfig().getInt("book.slot", 8);

        if (foundSlot != -1) {
            inv.setItem(foundSlot, book);
        } else {
            inv.setItem(preferredSlot, book);
        }
    }

    public boolean hasBook(Player player) {
        return findBookSlot(player) != -1;
    }

    public int findBookSlot(Player player) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            if (isProgressBook(contents[i])) {
                return i;
            }
        }
        return -1;
    }

    public boolean isProgressBook(ItemStack item) {
        if (item == null || item.getType() != Material.WRITTEN_BOOK) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;

        return meta.getPersistentDataContainer().has(bookKey, PersistentDataType.INTEGER);
    }

    public ItemStack createBook(Player player) {
        PlayerStats stats = plugin.getPlayerDataManager().getStats(player.getUniqueId());

        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();
        if (meta == null) return book;

        meta.setTitle(plugin.getConfig().getString("book.title", "Книга прогресса"));
        meta.setAuthor(plugin.getConfig().getString("book.author", "Server"));

        int level = stats.getLevel();
        double exp = stats.getExperience();
        int need = plugin.getLevelService().getRequiredExp(level);

        double dmg = plugin.getBonusService().getDamageBonus(player);
        double move = plugin.getBonusService().getMovementBonus(player);
        double breakSpeed = plugin.getBonusService().getBreakSpeedBonus(player);
        double health = plugin.getBonusService().getExtraHealth(player);
        int crit = plugin.getBonusService().getCritChance(player);

        String topMobs = formatTopMap(stats.getMobKills());
        String topBlocks = formatTopMap(stats.getBlockMines());

        meta.addPage(
                "§lПрогресс игрока\n\n" +
                        "Ник: " + player.getName() + "\n" +
                        "Уровень: " + level + "\n" +
                        "Опыт: " + String.format("%.1f", exp) + "/" + need + "\n" +
                        "Множитель опыта: x" + String.format("%.2f", plugin.getLevelService().getLevelExpMultiplier(level))
        );

        meta.addPage(
                "§lБонусы\n\n" +
                        "Доп. урон: +" + String.format("%.1f", dmg) + "\n" +
                        "Скорость: +" + String.format("%.3f", move) + "\n" +
                        "Скорость добычи: +" + String.format("%.2f", breakSpeed) + "\n" +
                        "Доп. здоровье: +" + String.format("%.1f", health) + "\n" +
                        "Шанс крита: " + crit + "%"
        );

        meta.addPage(
                "§lУбийства\n\n" +
                        "Всего убийств: " + stats.getTotalKills() + "\n\n" +
                        "Топ существ:\n" + topMobs
        );

        meta.addPage(
                "§lДобыча\n\n" +
                        "Всего блоков: " + stats.getTotalBlocksMined() + "\n\n" +
                        "Топ ресурсов:\n" + topBlocks
        );

        meta.addPage(
                "§lНаграды\n\n" +
                        "5 - 5% двойной урон\n" +
                        "10 - железный сет\n" +
                        "15 - 15% двойной урон\n" +
                        "20 - 12 Ока края\n" +
                        "25 - 25% двойной урон\n" +
                        "30 - дыхание под водой\n" +
                        "35 - незеритовый меч\n" +
                        "40 - 10 тотемов\n" +
                        "45 - элитры\n" +
                        "50 - записка про дракона"
        );

        meta.getPersistentDataContainer().set(bookKey, PersistentDataType.INTEGER, 1);
        book.setItemMeta(meta);
        return book;
    }

    private String formatTopMap(Map<String, Integer> map) {
        if (map.isEmpty()) {
            return "Пока пусто";
        }

        return map.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(Collectors.joining("\n"));
    }
}