package net.orbitgames.brawl.games.commands;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.spectator.SpectatorHandler;
import net.orbitgames.spartan.command.Command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameSpectateCommand {

    @Command(names = { "specevent", "spec event", "game spec", "games spec", "event spec", "events spec" }, permission = "kitpvp.spectator")
    public static void spectator(Player sender) {
		
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
   
    	SpectatorHandler sh = Brawl.getInstance().getSpectatorHandler();

    	if(Brawl.getInstance().getGameHandler().getSpectators().contains(sender.getUniqueId())) {
    		sender.sendMessage(ChatColor.RED + "You are already spectating an event.");
    		return;
    	}
    	
		if(Brawl.getInstance().getMatchHandler().getMatch(sender) != null) {
			sender.sendMessage(ChatColor.RED + "You cannot spectate until your match is over.");
			return;
		}
    	if(Brawl.getInstance().getGameHandler().getActiveGame() != null || Brawl.getInstance().getGameHandler().getUpcomingGame() != null) {
    		
    		if(profile.isSpawnProt() || !profile.isDuelMode() && profile.isInMatch() && !Brawl.getInstance().getMatchHandler().inQueue(sender.getUniqueId())) {
    			sh.spectateEvent(sender.getUniqueId());
    		} else {
    			sender.sendMessage(ChatColor.RED + "You must have spawn protection to spectate events.");
    		}
    		
    	
    	} else {
    		sender.sendMessage(ChatColor.RED + "There is no active events.");
    	}
    	
    }
    
}
