package ru.myplugin.levels.service;

import org.bukkit.entity.Player;
import ru.myplugin.levels.LevelSystemPlugin;
import ru.myplugin.levels.data.PlayerStats;

public class LevelService {

    private final LevelSystemPlugin plugin;

    public LevelService(LevelSystemPlugin plugin) {
        this.plugin = plugin;
    }

    public int getRequiredExp(int level) {
        int base = plugin.getConfig().getInt("exp.base-exp-to-level", 100);
        int growth = plugin.getConfig().getInt("exp.growth-per-level", 35);
        return base + ((level - 1) * growth);
    }

    public double getLevelExpMultiplier(int level) {
        double percent = plugin.getConfig().getDouble("exp.level-exp-bonus-percent", 2.0);
        return 1.0 + ((level - 1) * percent / 100.0);
    }

    public double calculateFinalExp(int baseExp, int level) {
        return baseExp * getLevelExpMultiplier(level);
    }

    public void addExperience(Player player, double amount, String reason) {
        PlayerStats stats = plugin.getPlayerDataManager().getStats(player.getUniqueId());

        double exp = stats.getExperience() + amount;
        int level = stats.getLevel();
        boolean leveledUp = false;

        while (exp >= getRequiredExp(level)) {
            exp -= getRequiredExp(level);
            level++;
            leveledUp = true;
            player.sendMessage("§6[Level] Новый уровень: §e" + level);
        }

        stats.setExperience(exp);
        stats.setLevel(level);

        if (leveledUp) {
            plugin.getBonusService().applyAllBonuses(player);
            plugin.getRewardService().checkRewards(player);
        }

        plugin.getBookService().updateBook(player);
        plugin.getPlayerDataManager().save();

        player.sendMessage("§a[EXP] +" + String.format("%.1f", amount) + " опыта " + reason);
    }
}