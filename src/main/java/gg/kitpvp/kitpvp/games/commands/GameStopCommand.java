package gg.kitpvp.kitpvp.games.commands;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.GameHandler;
import gg.kitpvp.kitpvp.games.GameState;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.util.CC;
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
    		Bukkit.broadcastMessage(CC.BD_RED + gh.getActiveGame().getName() + " was forcibly stopped by an admin.");
       
    		gh.getActiveGame().finish();
    	} else if(gh.getUpcomingGame() != null) {
			Bukkit.broadcastMessage(CC.BD_RED + gh.getActiveGame().getName() + " was forcibly stopped by an admin.");
        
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
