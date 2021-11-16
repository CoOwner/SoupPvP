package gg.kitpvp.kitpvp.games.commands;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.GameHandler;
import gg.kitpvp.kitpvp.games.menu.GameMenu;
import gg.kitpvp.kitpvp.profile.Profile;
import rip.mine.spartan.command.Command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameJoinCommand {

	@Command(names = { "host", "event", "events", "games" }, permission = "")
	public static void game(Player sender) {
		new GameMenu().openMenu(sender);
	}

    @Command(names = { "game join", "event join", "join" }, permission = "")
    public static void join(Player sender) {
    	GameHandler gh = KitsPlugin.getInstance().getGameHandler();
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	
    	if(gh.getActiveGame() != null) {
    		sender.sendMessage(ChatColor.RED + "The event has already started.");
    		return;
    	}
    	
    	if(gh.getUpcomingGame() == null) {
    		sender.sendMessage(ChatColor.RED + "There is no joinable event.");
    		return;
    	}
    	
    	if( !KitsPlugin.getInstance().getSpectatorHandler().inSpectator(sender.getUniqueId()) && (profile.isSpawnProt())) {
    		
    		if(KitsPlugin.getInstance().getMatchHandler().getMatch(sender) != null) {
    			sender.sendMessage(ChatColor.RED + "You cannot join until your match is over.");
    			return;
    		}
    		if(gh.getPlayers().contains(sender.getUniqueId())) {
    			sender.sendMessage(ChatColor.RED + "You are already in an event.");
    			return;
    		}
    		
	    	profile.setSpawnProt(false);
	    	profile.setDuelMode(false);
	    	profile.setSelectedKit(null);
    		
    		gh.join(sender.getUniqueId());	
    	} else {
    		sender.sendMessage(ChatColor.RED + "You must have Spawn Protection to join this event.");
    	}
    	
    }
    
}
