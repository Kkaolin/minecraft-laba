package ru.myplugin.levels.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import ru.myplugin.levels.LevelSystemPlugin;

public class JoinListener implements Listener {

    private final LevelSystemPlugin plugin;

    public JoinListener(LevelSystemPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.initializePlayer(event.getPlayer());
    }
}