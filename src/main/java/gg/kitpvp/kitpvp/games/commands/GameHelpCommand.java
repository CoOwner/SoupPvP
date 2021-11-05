package gg.kitpvp.kitpvp.games.commands;

import rip.mine.spartan.command.Command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameHelpCommand {

    @Command(names = { "game help", "event help" }, permission = "")
    public static void help(Player sender) {
    	
    	sender.sendMessage(" ");
    	sender.sendMessage(ChatColor.GOLD + "Game Commands");
    	sender.sendMessage(ChatColor.YELLOW + "  /game join" + ChatColor.GRAY + " (Join an event)");
    	sender.sendMessage(ChatColor.YELLOW + "  /game host <gameName>" + ChatColor.GRAY + " (Host a game)");
    	sender.sendMessage(" ");
    }
   
    
}
