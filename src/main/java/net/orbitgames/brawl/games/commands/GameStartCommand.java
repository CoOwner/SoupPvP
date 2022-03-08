package net.orbitgames.brawl.games.commands;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.spartan.command.Command;


import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.Param;

public class GameStartCommand {

    
    @Command(names = { "game start", "event start", }, permission = "op")
    public static void gui(Player sender, @Param(name = "gameName") Game game) {
    	
    	GameHandler gh = Brawl.getInstance().getGameHandler();
    	
    	if(gh.getActiveGame() != null) {
    		sender.sendMessage(ChatColor.RED + "Event has already started.");
    		return;
    	}
    	
    	if(gh.getUpcomingGame() != null) {
    		sender.sendMessage(ChatColor.RED + "Event has already started.");
    		return;
    	}
    	
    	Brawl.getInstance().getGameHandler().startGame(game, 45, sender.getUniqueId());
    	
    }
    
}
