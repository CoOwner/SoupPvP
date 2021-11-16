package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.profile.ProfileHandler;
import gg.kitpvp.kitpvp.spectator.SpectatorHandler;
import gg.kitpvp.kitpvp.timers.PlayerTimer;
import gg.kitpvp.kitpvp.util.CC_SOUP;
import rip.mine.spartan.command.Command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;


public class SpawnCommand {
	
    @Command(names = "spawn", permission = "")
    public static void spawn(Player sender) {

    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	ProfileHandler ph = KitsPlugin.getInstance().getProfileHandler();
    	SpectatorHandler sh = KitsPlugin.getInstance().getSpectatorHandler();
    	
    	if(sh.spectatingEvent(sender.getUniqueId())) {
    		sh.removeEvent(sender.getUniqueId(), true);
    		return;
    	}
    	if(sh.spectatingMatch(sender.getUniqueId()) != null) {
    		sh.removeMatch(sender.getUniqueId(), true);
    		return;
    	}
    	
    	if(profile.hasCombatLogged()) {
    		 sender.sendMessage(ChatColor.RED + "You can not warp while in combat.");
    		 return;
    	}

		if(PlayerTimer.isOnCooldown("enderpearl", sender)) {
			sender.sendMessage(CC_SOUP.translate("&cYou can not warp while under enderpearl cooldown."));
			return;
		}
    	 
    	if(profile.isSpawnProt() || profile.isDuelMode() && !profile.isInMatch()) {
    		sender.teleport(ph.getSpawnLocation());
    		profile.setSpawnProt(true);
    		profile.setDuelMode(false);
    		KitsPlugin.getInstance().getMatchHandler().cleanup(sender.getUniqueId());
              
    		if (profile.getSelectedKit() == null && !profile.isCustomInv()) {
    			ph.addSpawnItems(sender);
    		}
    		sender.sendMessage(ChatColor.YELLOW + "Warped to " + ChatColor.GOLD + "Spawn" + ChatColor.YELLOW + "." + (profile.getSelectedKit() == null ? "" : ChatColor.GRAY + " (Clear your kit by typing " + ChatColor.WHITE + "/clearkit" + ChatColor.GRAY + ")"));
    		return;
    	}
    	
    	ph.warp(sender, ph.getSpawnLocation(), 3, () -> {
        	
    		profile.setSpawnProt(true);
    		profile.setDuelMode(false);
    		KitsPlugin.getInstance().getMatchHandler().cleanup(sender.getUniqueId());
            
    		if (profile.getSelectedKit() == null && !profile.isCustomInv()) {
    			ph.addSpawnItems(sender);
    		}
    		sender.sendMessage(ChatColor.YELLOW + "Warped to " + ChatColor.GOLD + "Spawn" + ChatColor.YELLOW + "." + (profile.getSelectedKit() == null ? "" : ChatColor.GRAY + " (Clear your kit by typing " + ChatColor.WHITE + "/clearkit" + ChatColor.GRAY + ")"));
        });
    }
}
