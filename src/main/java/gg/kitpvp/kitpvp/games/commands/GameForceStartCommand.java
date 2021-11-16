package gg.kitpvp.kitpvp.games.commands;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.GameHandler;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.command.Command;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameForceStartCommand {
    
    @Command(names = { "game forcestart", "event forcestart", "game fs", }, permission = "op")
    public static void start(Player sender) {
    	
    	GameHandler gh = KitsPlugin.getInstance().getGameHandler();
    	
    	if(gh.getActiveGame() != null) {
    		sender.sendMessage(ChatColor.RED + "Event has already started.");
    	} else if(gh.getUpcomingGame() == null) {
    		sender.sendMessage(ChatColor.RED + "There is no events active.");
    	} else {
    		gh.setStartTime(0);
    		Bukkit.broadcastMessage(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + gh.getUpcomingGame().getName() + ChatColor.YELLOW + " has forcefully started.");
    	}
    }
    
}
