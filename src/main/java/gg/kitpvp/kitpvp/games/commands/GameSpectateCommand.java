package gg.kitpvp.kitpvp.games.commands;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.spectator.SpectatorHandler;
import rip.mine.spartan.command.Command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameSpectateCommand {

    @Command(names = { "specevent", "spec event", "game spec", "games spec", "event spec", "events spec" }, permission = "kitpvp.spectator")
    public static void spectator(Player sender) {
		
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
   
    	SpectatorHandler sh = KitsPlugin.getInstance().getSpectatorHandler();

    	if(KitsPlugin.getInstance().getGameHandler().getSpectators().contains(sender.getUniqueId())) {
    		sender.sendMessage(ChatColor.RED + "You are already spectating an event.");
    		return;
    	}
    	
		if(KitsPlugin.getInstance().getMatchHandler().getMatch(sender) != null) {
			sender.sendMessage(ChatColor.RED + "You cannot spectate until your match is over.");
			return;
		}
    	if(KitsPlugin.getInstance().getGameHandler().getActiveGame() != null || KitsPlugin.getInstance().getGameHandler().getUpcomingGame() != null) {
    		
    		if(profile.isSpawnProt() || !profile.isDuelMode() && profile.isInMatch() && !KitsPlugin.getInstance().getMatchHandler().inQueue(sender.getUniqueId())) {
    			sh.spectateEvent(sender.getUniqueId());
    		} else {
    			sender.sendMessage(ChatColor.RED + "You must have spawn protection to spectate events.");
    		}
    		
    	
    	} else {
    		sender.sendMessage(ChatColor.RED + "There is no active events.");
    	}
    	
    }
    
}
