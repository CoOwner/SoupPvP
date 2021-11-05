package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.spectator.SpectatorHandler;
import rip.mine.spartan.command.Command;


import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Param;

public class SpectatorCommands {
	
    @Command(names = "spec", permission = "kitpvp.spectator")
    public static void spectator(Player sender, @Param(name = "playerName") Player target) {
		
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	Profile targetProfile = Profile.getByUuid(target.getUniqueId());
    	
    	if(sender == target) {
    		sender.sendMessage(ChatColor.RED + "Nope! You cannot spectate yourself!");
    		return;
    	}
    	
    	SpectatorHandler sh = KitsPlugin.getInstance().getSpectatorHandler();
    	if(KitsPlugin.getInstance().getMatchHandler().getMatch(sender) != null) {
			sender.sendMessage(ChatColor.RED + "You cannot spectate until your match is over.");
			return;
		}
    	
    		
    	if(targetProfile.isInMatch()) {

    		if(!profile.isDuelMode() || profile.isSpawnProt() || profile.isInMatch() || KitsPlugin.getInstance().getMatchHandler().inQueue(sender.getUniqueId())) {
    			sender.sendMessage(ChatColor.RED + "You must be in the duel arena to spectate duels.");
        		return;
        	}    		
    		sh.spectateMatch(sender.getUniqueId(), KitsPlugin.getInstance().getMatchHandler().getMatch(target), target);
    		
    	} else if(KitsPlugin.getInstance().getGameHandler().getActiveGame() != null && KitsPlugin.getInstance().getGameHandler().getActiveGame().getPlayers().containsKey(target.getUniqueId()) || KitsPlugin.getInstance().getGameHandler().getUpcomingGame() != null && KitsPlugin.getInstance().getGameHandler().getPlayers().contains(target.getUniqueId())) {
    		
    		if(!profile.isDuelMode() || profile.isInMatch() || KitsPlugin.getInstance().getMatchHandler().inQueue(sender.getUniqueId())) {
        		sender.sendMessage(ChatColor.RED + "You must have spawn protection to spectate events.");
        		return;
        	}
    		sh.spectateEvent(sender.getUniqueId());	
    	} else {
    		sender.sendMessage(ChatColor.RED + "That player is not in the duel arena or event.");;
    	}
    	
    }
}
