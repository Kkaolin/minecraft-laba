package ru.myplugin.levels.service;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import ru.myplugin.levels.LevelSystemPlugin;
import ru.myplugin.levels.data.PlayerStats;

public class RewardService {

    private final LevelSystemPlugin plugin;

    public RewardService(LevelSystemPlugin plugin) {
        this.plugin = plugin;
    }

    public void checkRewards(Player player) {
        PlayerStats stats = plugin.getPlayerDataManager().getStats(player.getUniqueId());
        int level = stats.getLevel();

        rewardLevel5(player, stats, level);
        rewardLevel10(player, stats, level);
        rewardLevel15(player, stats, level);
        rewardLevel20(player, stats, level);
        rewardLevel25(player, stats, level);
        rewardLevel30(player, stats, level);
        rewardLevel35(player, stats, level);
        rewardLevel40(player, stats, level);
        rewardLevel45(player, stats, level);
        rewardLevel50(player, stats, level);

        plugin.getPlayerDataManager().save();
        plugin.getBookService().updateBook(player);
    }

    private void rewardLevel5(Player player, PlayerStats stats, int level) {
        if (level >= 5 && !stats.hasClaimedReward(5)) {
            stats.markRewardClaimed(5);
            player.sendMessage("§d[Награда] Уровень 5: шанс 5% нанести двойной урон.");
        }
    }

    private void rewardLevel10(Player player, PlayerStats stats, int level) {
        if (level >= 10 && !stats.hasClaimedReward(10)) {
            stats.markRewardClaimed(10);
            give(player, new ItemStack(Material.IRON_HELMET));
            give(player, new ItemStack(Material.IRON_CHESTPLATE));
            give(player, new ItemStack(Material.IRON_LEGGINGS));
            give(player, new ItemStack(Material.IRON_BOOTS));
            player.sendMessage("§d[Награда] Уровень 10: выдан полный сет железной брони.");
        }
    }

    private void rewardLevel15(Player player, PlayerStats stats, int level) {
        if (level >= 15 && !stats.hasClaimedReward(15)) {
            stats.markRewardClaimed(15);
            player.sendMessage("§d[Награда] Уровень 15: шанс двойного урона увеличен до 15%.");
        }
    }

    private void rewardLevel20(Player player, PlayerStats stats, int level) {
        if (level >= 20 && !stats.hasClaimedReward(20)) {
            stats.markRewardClaimed(20);
            give(player, new ItemStack(Material.ENDER_EYE, 12));
            player.sendMessage("§d[Награда] Уровень 20: выдано 12 Ока края.");
        }
    }

    private void rewardLevel25(Player player, PlayerStats stats, int level) {
        if (level >= 25 && !stats.hasClaimedReward(25)) {
            stats.markRewardClaimed(25);
            player.sendMessage("§d[Награда] Уровень 25: шанс двойного урона увеличен до 25%.");
        }
    }

    private void rewardLevel30(Player player, PlayerStats stats, int level) {
        if (level >= 30 && !stats.hasClaimedReward(30)) {
            stats.markRewardClaimed(30);
            player.sendMessage("§d[Награда] Уровень 30: теперь вы можете дышать под водой.");
        }
    }

    private void rewardLevel35(Player player, PlayerStats stats, int level) {
        if (level >= 35 && !stats.hasClaimedReward(35)) {
            stats.markRewardClaimed(35);
            give(player, new ItemStack(Material.NETHERITE_SWORD));
            player.sendMessage("§d[Награда] Уровень 35: выдан незеритовый меч.");
        }
    }

    private void rewardLevel40(Player player, PlayerStats stats, int level) {
        if (level >= 40 && !stats.hasClaimedReward(40)) {
            stats.markRewardClaimed(40);
            give(player, new ItemStack(Material.TOTEM_OF_UNDYING, 10));
            player.sendMessage("§d[Награда] Уровень 40: выдано 10 тотемов бессмертия.");
        }
    }

    private void rewardLevel45(Player player, PlayerStats stats, int level) {
        if (level >= 45 && !stats.hasClaimedReward(45)) {
            stats.markRewardClaimed(45);
            give(player, new ItemStack(Material.ELYTRA));
            player.sendMessage("§d[Награда] Уровень 45: выданы элитры.");
        }
    }

    private void rewardLevel50(Player player, PlayerStats stats, int level) {
        if (level >= 50 && !stats.hasClaimedReward(50)) {
            stats.markRewardClaimed(50);

            ItemStack note = new ItemStack(Material.WRITTEN_BOOK);
            BookMeta meta = (BookMeta) note.getItemMeta();
            if (meta != null) {
                meta.setTitle("Последнее поручение");
                meta.setAuthor("Server");
                meta.addPage("Иди и убей дракона.");
                note.setItemMeta(meta);
            }

            give(player, note);
            player.sendMessage("§d[Награда] Уровень 50: получена записка с последней целью.");
        }
    }

    private void give(Player player, ItemStack item) {
        player.getInventory().addItem(item);
    }
}