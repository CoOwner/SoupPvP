package gg.kitpvp.kitpvp.games.commands;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.GameHandler;
import rip.mine.spartan.command.Command;


import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Param;

public class GameStartCommand {

    
    @Command(names = { "game start", "event start", }, permission = "op")
    public static void gui(Player sender, @Param(name = "gameName") Game game) {
    	
    	GameHandler gh = KitsPlugin.getInstance().getGameHandler();
    	
    	if(gh.getActiveGame() != null) {
    		sender.sendMessage(ChatColor.RED + "Event has already started.");
    		return;
    	}
    	
    	if(gh.getUpcomingGame() != null) {
    		sender.sendMessage(ChatColor.RED + "Event has already started.");
    		return;
    	}
    	
    	KitsPlugin.getInstance().getGameHandler().startGame(game, 45, sender.getUniqueId());
    	
    }
    
}
