package rip.mine.brawl.games.commands;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.GameHandler;
import rip.mine.brawl.games.menu.GameMenu;
import rip.mine.brawl.profile.Profile;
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
    	GameHandler gh = Brawl.getInstance().getGameHandler();
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	
    	if(gh.getActiveGame() != null) {
    		sender.sendMessage(ChatColor.RED + "The event has already started.");
    		return;
    	}
    	
    	if(gh.getUpcomingGame() == null) {
    		sender.sendMessage(ChatColor.RED + "There is no join-able event.");
    		return;
    	}
    	
    	if( !Brawl.getInstance().getSpectatorHandler().inSpectator(sender.getUniqueId()) && (profile.isSpawnProt())) {
    		
    		if(Brawl.getInstance().getMatchHandler().getMatch(sender) != null) {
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
