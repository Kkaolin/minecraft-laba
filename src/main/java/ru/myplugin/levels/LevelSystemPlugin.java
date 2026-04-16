package ru.myplugin.levels;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.myplugin.levels.command.LevelCommand;
import ru.myplugin.levels.data.PlayerDataManager;
import ru.myplugin.levels.listener.BookProtectionListener;
import ru.myplugin.levels.listener.DamageListener;
import ru.myplugin.levels.listener.DeathRespawnListener;
import ru.myplugin.levels.listener.JoinListener;
import ru.myplugin.levels.listener.ProgressListener;
import ru.myplugin.levels.service.BookService;
import ru.myplugin.levels.service.BonusService;
import ru.myplugin.levels.service.LevelService;
import ru.myplugin.levels.service.RewardService;

public class LevelSystemPlugin extends JavaPlugin {

    private PlayerDataManager playerDataManager;
    private LevelService levelService;
    private BonusService bonusService;
    private RewardService rewardService;
    private BookService bookService;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.playerDataManager = new PlayerDataManager(this);
        this.levelService = new LevelService(this);
        this.bonusService = new BonusService(this);
        this.rewardService = new RewardService(this);
        this.bookService = new BookService(this);

        Bukkit.getPluginManager().registerEvents(new JoinListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ProgressListener(this), this);
        Bukkit.getPluginManager().registerEvents(new DamageListener(this), this);
        Bukkit.getPluginManager().registerEvents(new BookProtectionListener(this), this);
        Bukkit.getPluginManager().registerEvents(new DeathRespawnListener(this), this);

        LevelCommand command = new LevelCommand(this);
        getCommand("level").setExecutor(command);
        getCommand("progressbook").setExecutor(command);
        getCommand("levelreload").setExecutor(command);
        getCommand("leveltest").setExecutor(command);

        startEffectTask();

        for (Player player : Bukkit.getOnlinePlayers()) {
            initializePlayer(player);
        }

        getLogger().info("LevelSystem enabled");
    }

    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.save();
        }
        getLogger().info("LevelSystem disabled");
    }

    private void startEffectTask() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                bonusService.applyPassiveEffects(player);
            }
        }, 20L, 40L);
    }

    public void initializePlayer(Player player) {
        playerDataManager.getStats(player.getUniqueId());
        bonusService.applyAllBonuses(player);
        bookService.ensureBook(player);
        bookService.updateBook(player);
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public LevelService getLevelService() {
        return levelService;
    }

    public BonusService getBonusService() {
        return bonusService;
    }

    public RewardService getRewardService() {
        return rewardService;
    }

    public BookService getBookService() {
        return bookService;
    }
}