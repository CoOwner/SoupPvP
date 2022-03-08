package net.orbitgames.brawl.koth.commands;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.koth.Koth;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import net.orbitgames.spartan.command.Command;

public class KOTHDeactivateCommand {

    @Command(names={ "KOTH Deactivate", "KOTH Inactive", "event deactivate" }, permission= "op")
    public static void kothDectivate(CommandSender sender) {
        Koth koth = Brawl.getInstance().getActiveKoth();

        Bukkit.broadcastMessage(CC_SOUP.translate("&6[KingOfTheHill] &9" + koth.getKothName() + "&e has been terminated."));

        Brawl.getInstance().setActiveKoth(null);
        sender.sendMessage(ChatColor.GRAY + "Deactivated.");
    }

}

