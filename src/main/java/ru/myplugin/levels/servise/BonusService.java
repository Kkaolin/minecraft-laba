package ru.myplugin.levels.service;

import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.myplugin.levels.LevelSystemPlugin;
import ru.myplugin.levels.data.PlayerStats;

public class BonusService {

    private final LevelSystemPlugin plugin;

    public BonusService(LevelSystemPlugin plugin) {
        this.plugin = plugin;
    }

    public void applyAllBonuses(Player player) {
        PlayerStats stats = plugin.getPlayerDataManager().getStats(player.getUniqueId());
        int level = stats.getLevel();

        double extraHealth = (level / 5) * plugin.getConfig().getDouble("stats.health-per-5-levels", 2.0);
        double maxHealth = 20.0 + extraHealth;

        setAttribute(player, Attribute.GENERIC_MAX_HEALTH, maxHealth);

        double movementBase = 0.1;
        double movementBonus = level * plugin.getConfig().getDouble("stats.movement-speed-per-level", 0.002);
        setAttribute(player, Attribute.GENERIC_MOVEMENT_SPEED, movementBase + movementBonus);

        double breakBase = 1.0;
        double breakBonus = level * plugin.getConfig().getDouble("stats.break-speed-per-level", 0.01);
        setAttribute(player, Attribute.PLAYER_BLOCK_BREAK_SPEED, breakBase + breakBonus);

        if (player.getHealth() > maxHealth) {
            player.setHealth(maxHealth);
        } else if (player.getHealth() < maxHealth) {
            player.setHealth(Math.min(maxHealth, player.getHealth() + 2.0));
        }

        applyPassiveEffects(player);
    }

    public void applyPassiveEffects(Player player) {
        PlayerStats stats = plugin.getPlayerDataManager().getStats(player.getUniqueId());
        int level = stats.getLevel();

        int waterLevel = plugin.getConfig().getInt("effects.water-breathing-level", 30);
        if (level >= waterLevel) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.WATER_BREATHING,
                    15 * 20,
                    0,
                    true,
                    false,
                    true
            ));
        }

        if (plugin.getConfig().getBoolean("effects.particles-above-level-25", true) && level > 25) {
            player.getWorld().spawnParticle(
                    Particle.ENCHANT,
                    player.getLocation().add(0, 1.0, 0),
                    8,
                    0.35, 0.6, 0.35,
                    0.0
            );
        }
    }

    public double getDamageBonus(Player player) {
        PlayerStats stats = plugin.getPlayerDataManager().getStats(player.getUniqueId());
        double perLevel = plugin.getConfig().getDouble("stats.damage-per-level", 0.5);
        return stats.getLevel() * perLevel;
    }

    public int getCritChance(Player player) {
        int level = plugin.getPlayerDataManager().getStats(player.getUniqueId()).getLevel();

        if (level >= 25) return 25;
        if (level >= 15) return 15;
        if (level >= 5) return 5;
        return 0;
    }

    public double getMovementBonus(Player player) {
        int level = plugin.getPlayerDataManager().getStats(player.getUniqueId()).getLevel();
        return level * plugin.getConfig().getDouble("stats.movement-speed-per-level", 0.002);
    }

    public double getBreakSpeedBonus(Player player) {
        int level = plugin.getPlayerDataManager().getStats(player.getUniqueId()).getLevel();
        return level * plugin.getConfig().getDouble("stats.break-speed-per-level", 0.01);
    }

    public double getExtraHealth(Player player) {
        int level = plugin.getPlayerDataManager().getStats(player.getUniqueId()).getLevel();
        return (level / 5) * plugin.getConfig().getDouble("stats.health-per-5-levels", 2.0);
    }

    private void setAttribute(Player player, Attribute attribute, double value) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }
}