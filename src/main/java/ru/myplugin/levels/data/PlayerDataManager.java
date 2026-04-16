package ru.myplugin.levels.data;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class PlayerDataManager {

    private final JavaPlugin plugin;
    private final Map<UUID, PlayerStats> statsMap = new HashMap<>();

    private File dataFile;
    private YamlConfiguration dataConfig;

    public PlayerDataManager(JavaPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        dataFile = new File(plugin.getDataFolder(), "players.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        statsMap.clear();

        for (String key : dataConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                PlayerStats stats = new PlayerStats();

                stats.setLevel(dataConfig.getInt(key + ".level", 1));
                stats.setExperience(dataConfig.getDouble(key + ".experience", 0.0));
                stats.setTotalKills(dataConfig.getInt(key + ".total-kills", 0));
                stats.setTotalBlocksMined(dataConfig.getInt(key + ".total-blocks-mined", 0));

                Map<String, Integer> mobKills = new HashMap<>();
                ConfigurationSection mobSection = dataConfig.getConfigurationSection(key + ".mob-kills");
                if (mobSection != null) {
                    for (String mobKey : mobSection.getKeys(false)) {
                        mobKills.put(mobKey, mobSection.getInt(mobKey, 0));
                    }
                }
                stats.setMobKills(mobKills);

                Map<String, Integer> blockMines = new HashMap<>();
                ConfigurationSection blockSection = dataConfig.getConfigurationSection(key + ".block-mines");
                if (blockSection != null) {
                    for (String blockKey : blockSection.getKeys(false)) {
                        blockMines.put(blockKey, blockSection.getInt(blockKey, 0));
                    }
                }
                stats.setBlockMines(blockMines);

                Set<Integer> claimed = new HashSet<>(dataConfig.getIntegerList(key + ".claimed-rewards"));
                stats.setClaimedRewards(claimed);

                statsMap.put(uuid, stats);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public void save() {
        for (String key : dataConfig.getKeys(false)) {
            dataConfig.set(key, null);
        }

        for (Map.Entry<UUID, PlayerStats> entry : statsMap.entrySet()) {
            String key = entry.getKey().toString();
            PlayerStats stats = entry.getValue();

            dataConfig.set(key + ".level", stats.getLevel());
            dataConfig.set(key + ".experience", stats.getExperience());
            dataConfig.set(key + ".total-kills", stats.getTotalKills());
            dataConfig.set(key + ".total-blocks-mined", stats.getTotalBlocksMined());

            dataConfig.set(key + ".mob-kills", null);
            for (Map.Entry<String, Integer> mobEntry : stats.getMobKills().entrySet()) {
                dataConfig.set(key + ".mob-kills." + mobEntry.getKey(), mobEntry.getValue());
            }

            dataConfig.set(key + ".block-mines", null);
            for (Map.Entry<String, Integer> blockEntry : stats.getBlockMines().entrySet()) {
                dataConfig.set(key + ".block-mines." + blockEntry.getKey(), blockEntry.getValue());
            }

            dataConfig.set(key + ".claimed-rewards", new ArrayList<>(stats.getClaimedRewards()));
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public PlayerStats getStats(UUID uuid) {
        return statsMap.computeIfAbsent(uuid, k -> new PlayerStats());
    }
}