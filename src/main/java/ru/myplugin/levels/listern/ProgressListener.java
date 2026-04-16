package ru.myplugin.levels.listener;

import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import ru.myplugin.levels.LevelSystemPlugin;
import ru.myplugin.levels.data.PlayerStats;

public class ProgressListener implements Listener {

    private final LevelSystemPlugin plugin;

    public ProgressListener(LevelSystemPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Material type = event.getBlock().getType();

        int baseExp = plugin.getConfig().getInt("block-exp." + type.name(), 0);
        if (baseExp <= 0) {
            return;
        }

        PlayerStats stats = plugin.getPlayerDataManager().getStats(player.getUniqueId());
        stats.addBlockMine(type.name());

        double finalExp = plugin.getLevelService().calculateFinalExp(baseExp, stats.getLevel());
        plugin.getLevelService().addExperience(player, finalExp, "за добычу " + type.name());

        plugin.getPlayerDataManager().save();
        plugin.getBookService().updateBook(player);
    }

    @EventHandler
    public void onMobKill(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Player killer = entity.getKiller();

        if (killer == null) {
            return;
        }

        int baseExp = plugin.getConfig().getInt("mob-exp." + entity.getType().name(), 0);
        if (baseExp <= 0) {
            return;
        }

        PlayerStats stats = plugin.getPlayerDataManager().getStats(killer.getUniqueId());
        stats.addMobKill(entity.getType().name());

        double finalExp = plugin.getLevelService().calculateFinalExp(baseExp, stats.getLevel());
        plugin.getLevelService().addExperience(killer, finalExp, "за убийство " + entity.getType().name());

        plugin.getPlayerDataManager().save();
        plugin.getBookService().updateBook(killer);
    }
}