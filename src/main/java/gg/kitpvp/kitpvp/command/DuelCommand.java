package gg.kitpvp.kitpvp.command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.match.gui.duel.DuelMenu;
import gg.kitpvp.kitpvp.profile.Profile;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;


public class DuelCommand {

	@Command(names = "duel", permission = "")
	public static void duel(Player sender, @Param(name = "playerName") Player target) {
		if(sender == target) {
			sender.sendMessage(ChatColor.RED + "Nope! You cannot duel yourself.");
			return;
		}
    	
		Profile profile = Profile.getByUuid(sender.getUniqueId());
    	 
		if(!profile.isDuelMode()) {
    		 sender.sendMessage(ChatColor.RED + "You must be in the duel arena to send duel requests.");
    		 return;
    	 }
		
    	 Profile profile2 = Profile.getByUuid(target.getUniqueId());
    	 
    	 if (!profile2.isDuelMode() || KitsPlugin.getInstance().getMatchHandler().isInMatch(target)) {
             sender.sendMessage(ChatColor.RED + "That player is not in the duel arena.");
             return;
         }
    	 
    	 if(!profile2.isToggleDuels()) {
    		 sender.sendMessage(target.getDisplayName() + ChatColor.RED + " has disabled duel requests.");
    		 return;
    	 }
    	 new DuelMenu(target).openMenu(sender);
    }

}
