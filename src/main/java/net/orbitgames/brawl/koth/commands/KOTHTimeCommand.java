package net.orbitgames.brawl.koth.commands;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.koth.Koth;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.Command;
import net.orbitgames.spartan.command.Param;


public class KOTHTimeCommand {

    @Command(names = {"KOTH Time"}, permission = "foxtrot.koth.admin")
    public static void kothTime(Player sender, @Param(name = "koth") String koth, @Param(name = "time (in seconds)", defaultValue = "150", wildcard = true) float time) {
        if (time > 20F) {
            sender.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "This command was changed! The time parameter is now in minutes, not seconds. For example, to set a KOTH's capture time to 3 minutes 30 seconds, use /koth time 3.5");
        }

        Koth koth1 = Brawl.getInstance().getActiveKoth();
        if(koth1 == null) {
            sender.sendMessage(ChatColor.RED + "returned.");
            return;
        }

        koth1.setContestingTime((int) (time * 60F));
        sender.sendMessage(ChatColor.GRAY + "Set cap time for the " + koth + " KOTH.");
    }
}
