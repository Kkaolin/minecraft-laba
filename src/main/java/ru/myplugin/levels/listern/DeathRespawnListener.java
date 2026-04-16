package ru.myplugin.levels.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import ru.myplugin.levels.LevelSystemPlugin;

public class DeathRespawnListener implements Listener {

    private final LevelSystemPlugin plugin;

    public DeathRespawnListener(LevelSystemPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        event.setKeepInventory(true);
        event.getDrops().clear();

        event.setKeepLevel(true);
        event.setDroppedExp(0);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            plugin.getBonusService().applyAllBonuses(event.getPlayer());
            plugin.getBookService().ensureBook(event.getPlayer());
            plugin.getBookService().updateBook(event.getPlayer());
        }, 1L);
    }
}