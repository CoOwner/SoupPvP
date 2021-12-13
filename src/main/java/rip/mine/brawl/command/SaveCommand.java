package rip.mine.brawl.command;

import rip.mine.brawl.util.BackupUtils;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import rip.mine.brawl.Brawl;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.command.Command;

public class SaveCommand {

    @Command(names = { "Save" }, permission =  "op")
    public static void save(CommandSender sender) {
        sender.sendMessage(ChatColor.RED + "/savemongo - saves changes to mongo");
        sender.sendMessage(ChatColor.RED + "/saveserver - [alpha] takes a backup of the server directory");
    }

    @Command(names = { "SaveRedis ForceAll", "savemongo forceall" }, permission =  "op")
    public static void saveRedis(CommandSender sender) {
        Brawl.saveData();
    }

    @Command(names = { "SaveServer" }, permission =  "op")
    public static void saveServer(CommandSender sender) {
        sender.sendMessage(ChatColor.YELLOW + "Server save and backup started.");
        BackupUtils.fullBackup(object -> sender.sendMessage(CC.YELLOW + "Server save and backup completed."));
    }
}
