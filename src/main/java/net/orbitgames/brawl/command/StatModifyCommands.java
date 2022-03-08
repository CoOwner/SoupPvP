package net.orbitgames.brawl.command;


import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.profile.Profile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.Command;
import net.orbitgames.spartan.command.Param;

public class StatModifyCommands {

    @Command(names = "sm setkills", permission = "op")
    public static void setKills(Player sender, @Param(name = "kills") int kills) {
        Profile profile = Profile.getByUuid(sender.getUniqueId());

        profile.getStats().set(StatSlot.KILLS, kills);

        sender.sendMessage(ChatColor.GREEN + "You've set your own kills to: " + kills);
        sender.sendMessage(ChatColor.RED + ChatColor.BOLD.toString() + "NOTE: " + ChatColor.YELLOW + "Your killstreak does not update.");

        profile.save();
    }

    @Command(names = "sm setdeaths", permission = "op")
    public static void setDeaths(Player sender, @Param(name = "deaths") int deaths) {
        Profile profile = Profile.getByUuid(sender.getUniqueId());

        profile.getStats().set(StatSlot.DEATHS, deaths);

        sender.sendMessage(ChatColor.GREEN + "You've set your own deaths to: " + deaths);

        profile.save();
    }

    @Command(names = "sm setbounty", permission = "op")
    public static void setBounty(Player sender, @Param(name = "bounty") int bounty) {
        Profile profile = Profile.getByUuid(sender.getUniqueId());

        profile.setBounty(bounty);

        sender.sendMessage(ChatColor.GREEN + "You've set your own bounty to: " + bounty);
        sender.sendMessage(ChatColor.RED + ChatColor.BOLD.toString() + "NOTE: " + ChatColor.YELLOW + "It has overridden your past placed bounty.");

        profile.save();
    }
}

