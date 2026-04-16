package ru.myplugin.levels.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import ru.myplugin.levels.LevelSystemPlugin;

public class BookProtectionListener implements Listener {

    private final LevelSystemPlugin plugin;

    public BookProtectionListener(LevelSystemPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        ItemStack item = event.getItemDrop().getItemStack();
        if (plugin.getBookService().isProgressBook(item)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cЭту книгу нельзя выбросить.");
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        ItemStack current = event.getCurrentItem();
        if (plugin.getBookService().isProgressBook(current)) {
            event.setCancelled(true);
            player.sendMessage("§cЭту книгу нельзя перемещать.");
        }
    }
}