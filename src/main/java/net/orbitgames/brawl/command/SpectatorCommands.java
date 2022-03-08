package net.orbitgames.brawl.command;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.spectator.SpectatorHandler;
import net.orbitgames.spartan.command.Command;


import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.Param;

public class SpectatorCommands {
	
    @Command(names = "spec", permission = "kitpvp.spectator")
    public static void spectator(Player sender, @Param(name = "playerName") Player target) {
		
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	Profile targetProfile = Profile.getByUuid(target.getUniqueId());
    	
    	if(sender == target) {
    		sender.sendMessage(ChatColor.RED + "Nope! You cannot spectate yourself!");
    		return;
    	}
    	
    	SpectatorHandler sh = Brawl.getInstance().getSpectatorHandler();
    	if(Brawl.getInstance().getMatchHandler().getMatch(sender) != null) {
			sender.sendMessage(ChatColor.RED + "You cannot spectate until your match is over.");
			return;
		}
    	
    		
    	if(targetProfile.isInMatch()) {

    		if(!profile.isDuelMode() || profile.isSpawnProt() || profile.isInMatch() || Brawl.getInstance().getMatchHandler().inQueue(sender.getUniqueId())) {
    			sender.sendMessage(ChatColor.RED + "You must be in the duel arena to spectate duels.");
        		return;
        	}    		
    		sh.spectateMatch(sender.getUniqueId(), Brawl.getInstance().getMatchHandler().getMatch(target), target);
    		
    	} else if(Brawl.getInstance().getGameHandler().getActiveGame() != null && Brawl.getInstance().getGameHandler().getActiveGame().getPlayers().containsKey(target.getUniqueId()) || Brawl.getInstance().getGameHandler().getUpcomingGame() != null && Brawl.getInstance().getGameHandler().getPlayers().contains(target.getUniqueId())) {
    		
    		if(!profile.isDuelMode() || profile.isInMatch() || Brawl.getInstance().getMatchHandler().inQueue(sender.getUniqueId())) {
        		sender.sendMessage(ChatColor.RED + "You must have spawn protection to spectate events.");
        		return;
        	}
    		sh.spectateEvent(sender.getUniqueId());	
    	} else {
    		sender.sendMessage(ChatColor.RED + "That player is not in the duel arena or event.");;
    	}
    	
    }
}
