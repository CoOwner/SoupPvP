package gg.kitpvp.kitpvp.teams.commands;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.teams.type.PlayerTeam;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;


public class TeamAnnouncementCommand {

    /*@Command(names = { "team announcement", "t announcement", "f announcement", "faction announcement", "fac announcement",
    		 "team desc", "t desc", "f desc", "faction desc", "fac desc",
    		 "team description", "t description", "f description", "faction description", "fac description"}, permission = "")
    public static void teamAnnouncement(Player sender, @Param(wildcard = true, name = "message") String message) {
    	String message2 = message.replaceAll("(&([a-f0-9l-or]))", "\u00A7$2");
    	Profile profile = Profile.getByPlayer(sender);
    	PlayerTeam faction = profile.getFaction();
    	if(faction == null) {
    		return;
    	}
         
    	if(faction.getOfficers().contains(sender.getUniqueId()) || faction.getLeader().equals(sender.getUniqueId())) {
         
    		if(message2.equalsIgnoreCase("clear")) {
    			sender.sendMessage(ChatColor.YELLOW + "You have cleared the announcement message");
    			faction.setAnnouncement(null);
    			faction.sendMessage(ChatColor.GOLD + sender.getName() + ChatColor.YELLOW + " cleared team announcement.");
    		} else {
    			faction.sendMessage(ChatColor.GOLD + sender.getName() + ChatColor.YELLOW + " set team announcement to \"" + ChatColor.GOLD + message + ChatColor.YELLOW + "\".");
    			faction.setAnnouncement(message);
    		}
        	 
    	} else {
        	 
    		sender.sendMessage(ChatColor.RED + "You must be a Captain or above to set announcements!");
         
    	}
    }*/
}
