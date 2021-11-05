package gg.kitpvp.kitpvp.games.commands;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.GameHandler;
import gg.kitpvp.kitpvp.games.GameState;
import rip.mine.spartan.command.Command;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameStopCommand {

    @Command(names = { "game stop", "event stop", "game forceend", "event forceend", "game forcestop", "event forcestop" }, permission = "op")
    public static void join(Player sender) {
    	GameHandler gh = KitsPlugin.getInstance().getGameHandler();
    	if(gh.getActiveGame() != null) {
    		if(gh.getActiveGame().getState() == GameState.FINISHED) {
    			sender.sendMessage(ChatColor.RED + "The event is already ending!");
    			return;
    		}
    		Bukkit.broadcastMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "[Event] " + ChatColor.WHITE + gh.getActiveGame().getName() + ChatColor.YELLOW + " was forcefully ended.");
       
    		gh.getActiveGame().finish();
    	} else if(gh.getUpcomingGame() != null) {
    		Bukkit.broadcastMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "[Event] " + ChatColor.WHITE + gh.getUpcomingGame().getName() + ChatColor.YELLOW + " was forcefully ended.");
        
         	if(gh.getPlayers() != null && !gh.getPlayers().isEmpty()) {
	         	
         		for(UUID uuid : gh.getPlayers()) {
					gh.leave(uuid);
				}
         	}
			gh.destroy();
    	} else {
    		sender.sendMessage(ChatColor.RED + "There is no active events.");
    	}
    }
}
