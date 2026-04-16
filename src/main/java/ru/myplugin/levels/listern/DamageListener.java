package ru.myplugin.levels.listener;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import ru.myplugin.levels.LevelSystemPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class DamageListener implements Listener {

    private final LevelSystemPlugin plugin;

    public DamageListener(LevelSystemPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }

        double base = event.getDamage();
        double bonus = plugin.getBonusService().getDamageBonus(player);

        double total = base + bonus;

        int critChance = plugin.getBonusService().getCritChance(player);
        if (critChance > 0) {
            int roll = ThreadLocalRandom.current().nextInt(100);
            if (roll < critChance) {
                total *= 2.0;
                player.sendMessage("§c[Крит] Сработал двойной урон!");
                player.getWorld().spawnParticle(Particle.CRIT, event.getEntity().getLocation().add(0, 1, 0), 15, 0.3, 0.3, 0.3, 0.05);
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1f, 1f);
            }
        }

        event.setDamage(total);
    }
}