package ru.myplugin.levels.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.myplugin.levels.LevelSystemPlugin;
import ru.myplugin.levels.data.PlayerStats;

public class LevelCommand implements CommandExecutor {

    private final LevelSystemPlugin plugin;

    public LevelCommand(LevelSystemPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (command.getName().equalsIgnoreCase("level")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Только для игрока.");
                return true;
            }

            PlayerStats stats = plugin.getPlayerDataManager().getStats(player.getUniqueId());
            int need = plugin.getLevelService().getRequiredExp(stats.getLevel());

            player.sendMessage("§6===== Ваш прогресс =====");
            player.sendMessage("§eУровень: §f" + stats.getLevel());
            player.sendMessage("§eОпыт: §f" + String.format("%.1f", stats.getExperience()) + "/" + need);
            player.sendMessage("§eДоп. урон: §f+" + String.format("%.1f", plugin.getBonusService().getDamageBonus(player)));
            player.sendMessage("§eШанс крита: §f" + plugin.getBonusService().getCritChance(player) + "%");
            player.sendMessage("§eУбийств: §f" + stats.getTotalKills());
            player.sendMessage("§eДобыто блоков: §f" + stats.getTotalBlocksMined());
            return true;
        }

        if (command.getName().equalsIgnoreCase("progressbook")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Только для игрока.");
                return true;
            }

            plugin.getBookService().ensureBook(player);
            plugin.getBookService().updateBook(player);
            player.sendMessage("§aКнига прогресса обновлена.");
            return true;
        }

        if (command.getName().equalsIgnoreCase("levelreload")) {
            if (!sender.hasPermission("levels.admin")) {
                sender.sendMessage("Недостаточно прав.");
                return true;
            }

            plugin.reloadConfig();
            for (Player online : Bukkit.getOnlinePlayers()) {
                plugin.getBonusService().applyAllBonuses(online);
                plugin.getBookService().updateBook(online);
            }

            sender.sendMessage("§aКонфигурация перезагружена.");
            return true;
        }

        if (command.getName().equalsIgnoreCase("leveltest")) {
            if (!sender.hasPermission("levels.admin")) {
                sender.sendMessage("Недостаточно прав.");
                return true;
            }

            if (args.length == 0) {
                sender.sendMessage("/leveltest addexp <ник> <число>");
                sender.sendMessage("/leveltest setlevel <ник> <число>");
                sender.sendMessage("/leveltest rewardcheck <ник>");
                return true;
            }

            if (args[0].equalsIgnoreCase("addexp") && args.length >= 3) {
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("Игрок не найден.");
                    return true;
                }

                try {
                    double amount = Double.parseDouble(args[2]);
                    plugin.getLevelService().addExperience(target, amount, "(тест)");
                    sender.sendMessage("Опыт добавлен.");
                } catch (NumberFormatException e) {
                    sender.sendMessage("Неверное число.");
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("setlevel") && args.length >= 3) {
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("Игрок не найден.");
                    return true;
                }

                try {
                    int level = Integer.parseInt(args[2]);
                    PlayerStats stats = plugin.getPlayerDataManager().getStats(target.getUniqueId());
                    stats.setLevel(level);
                    stats.setExperience(0);
                    plugin.getBonusService().applyAllBonuses(target);
                    plugin.getRewardService().checkRewards(target);
                    plugin.getBookService().updateBook(target);
                    plugin.getPlayerDataManager().save();
                    sender.sendMessage("Уровень установлен.");
                } catch (NumberFormatException e) {
                    sender.sendMessage("Неверное число.");
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("rewardcheck") && args.length >= 2) {
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("Игрок не найден.");
                    return true;
                }

                plugin.getRewardService().checkRewards(target);
                sender.sendMessage("Награды проверены.");
                return true;
            }

            sender.sendMessage("Неизвестная команда.");
            return true;
        }

        return false;
    }
}
