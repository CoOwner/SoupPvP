package net.orbitgames.brawl.command;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import net.orbitgames.spartan.command.Command;

public class SetSpawnCommand {

    @Command(names = "setspawn", permission = "kitpvp.setspawn")
    public static void setspawn(Player sender) {
        Location l = sender.getLocation();
        sender.sendMessage(ChatColor.YELLOW + "You have updated the spawn location to " + ChatColor.GOLD + l.getBlockX() + ", " + l.getBlockY() + ", " + l.getBlockZ() + ChatColor.YELLOW + ".");
        sender.getWorld().setSpawnLocation(l.getBlockX(), l.getBlockY(), l.getBlockZ());
    }
}
