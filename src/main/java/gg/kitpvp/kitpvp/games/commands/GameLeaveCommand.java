package gg.kitpvp.kitpvp.games.commands;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.GameHandler;
import gg.kitpvp.kitpvp.games.GamePlayerState;
import gg.kitpvp.kitpvp.games.GameTeam;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.profile.ProfileHandler;
import gg.kitpvp.kitpvp.spectator.SpectatorHandler;
import rip.mine.spartan.command.Command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameLeaveCommand {

    @Command(names = { "game leave", "event leave", "leave" }, permission = "")
    public static void leave(Player sender) {
    	GameHandler gh = KitsPlugin.getInstance().getGameHandler();
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	ProfileHandler ph = KitsPlugin.getInstance().getProfileHandler();
    	SpectatorHandler sh = KitsPlugin.getInstance().getSpectatorHandler();
    	Game game = null;
    	
    	if(gh.getPlayers().contains(sender.getUniqueId())) {
			gh.leave(sender.getUniqueId());
	   	    profile.setSelectedKit(null);
	   	    profile.setSpawnProt(true);
	   	    profile.setDuelMode(false);
	   	    sender.teleport(ph.getSpawnLocation());
	   	    ph.addSpawnItems(sender);
	   	    
    		sender.sendMessage(ChatColor.YELLOW + "You are no longer participating in the event.");
    	}
    	if( (game = gh.getActiveGame()) != null && game.getPlayers().containsKey(sender.getUniqueId()) && game.getPlayers().get(sender.getUniqueId()) != GamePlayerState.REMOVED) {
    		game.eliminate(sender.getUniqueId());
    		game.getPlayers().put(sender.getUniqueId(), GamePlayerState.REMOVED);
	   	    profile.setSelectedKit(null);
	   	    profile.setSpawnProt(true);
	   	    profile.setDuelMode(false);
	   	    sender.teleport(ph.getSpawnLocation());
	   	    ph.addSpawnItems(sender);
	 		sender.sendMessage(ChatColor.YELLOW + "You are no longer participating in the event.");
    		
	 		if(game.isTeamsEnabled()) {
	 			GameTeam team = game.getTeamByUUID(sender.getUniqueId());
	 			if(team != null) {
	 				team.getPlayers().put(sender.getUniqueId(), GamePlayerState.REMOVED);
	 			}
	 		}
    	}
    	if(sh.inSpectator(sender.getUniqueId())) {
    		if(sh.spectatingEvent(sender.getUniqueId())) {
    			sh.removeEvent(sender.getUniqueId(), true);
    			sender.sendMessage(ChatColor.YELLOW + "You are no longer spectating the event.");
    			return;
    		}
    		
    		if(sh.spectatingMatch(sender.getUniqueId()) != null) {
    			sh.removeMatch(sender.getUniqueId(), true);
    			sender.sendMessage(ChatColor.YELLOW + "You are no longer spectating the match.");
    			return;
    		}
    		
    	}
    	
    }
    
    public static void leave2(Player sender) {
    	GameHandler gh = KitsPlugin.getInstance().getGameHandler();
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	ProfileHandler ph = KitsPlugin.getInstance().getProfileHandler();
    	SpectatorHandler sh = KitsPlugin.getInstance().getSpectatorHandler();
    	Game game = null;
    	
    	if(gh.getPlayers().contains(sender.getUniqueId())) {
			gh.leave(sender.getUniqueId());
	   	    profile.setSelectedKit(null);
	   	    profile.setSpawnProt(true);
	   	    profile.setDuelMode(false);
	   	    sender.teleport(ph.getSpawnLocation());
	   	    ph.addSpawnItems(sender);
	   	    
    	
    	}
    	if( (game = gh.getActiveGame()) != null && game.getPlayers().containsKey(sender.getUniqueId()) && game.getPlayers().get(sender.getUniqueId()) != GamePlayerState.REMOVED) {
    		game.eliminate(sender.getUniqueId());
    		game.getPlayers().put(sender.getUniqueId(), GamePlayerState.REMOVED);
	   	    profile.setSelectedKit(null);
	   	    profile.setSpawnProt(true);
	   	    profile.setDuelMode(false);
	   	    sender.teleport(ph.getSpawnLocation());
	   	    ph.addSpawnItems(sender);

    		
	 		if(game.isTeamsEnabled()) {
	 			GameTeam team = game.getTeamByUUID(sender.getUniqueId());
	 			if(team != null) {
	 				team.getPlayers().put(sender.getUniqueId(), GamePlayerState.REMOVED);
	 			}
	 		}
    	}
    	if(sh.inSpectator(sender.getUniqueId())) {
    		if(sh.spectatingEvent(sender.getUniqueId())) {
    			sh.removeEvent(sender.getUniqueId(), true);
    			return;
    		}
    		
    		if(sh.spectatingMatch(sender.getUniqueId()) != null) {
    			sh.removeMatch(sender.getUniqueId(), true);
    			return;
    		}
    		
    	}
    	
    }
    
}
