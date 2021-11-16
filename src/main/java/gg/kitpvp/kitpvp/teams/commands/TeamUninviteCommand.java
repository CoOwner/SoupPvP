package gg.kitpvp.kitpvp.teams.commands;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.teams.type.PlayerTeam;
import rip.mine.spartan.command.Command;

import gg.kitpvp.kitpvp.util.SimpleOfflinePlayer;
import rip.mine.spartan.command.Param;

public class TeamUninviteCommand {

	/*@Command(names = { "team uninvite", "t uninvite", "f uninvite", "faction uninvite", "fac uninvite", "team revoke", "t revoke", "f revoke", "faction revoke", "fac revoke" }, permission = "")
    public static void teamInvite(Player sender, @Param(name = "all | player") String factionName) {
    		
    	Profile profile = Profile.getByPlayer(sender);
    	PlayerTeam faction = profile.getFaction();
    	
    	if(faction == null) {
    		sender.sendMessage(ChatColor.RED + "You are not on a team!");
    		return;
    	}
   
    	
    	if(factionName.equalsIgnoreCase(sender.getName())) {
    		sender.sendMessage(ChatColor.RED + "Nope! Nice Try.");
    		return;
    	}
    	
    	if(faction.getLeader().equals(sender.getUniqueId())) {
    		if(factionName.equalsIgnoreCase("all")) {
    			faction.getInvitedPlayers().clear();
    			sender.sendMessage(ChatColor.GREEN + "You have cleared all pending invitations.");
    			return;
    		}
    		
    		UUID uuid;
    		String name;
    		Player toInvite = Bukkit.getPlayer(factionName);
    		
    		if (toInvite == null) {
                SimpleOfflinePlayer offlinePlayer = SimpleOfflinePlayer.getByName(factionName);
                if (offlinePlayer != null) {
                    uuid = offlinePlayer.getUuid();
                    name = offlinePlayer.getName();
                } else {
                	sender.sendMessage(ChatColor.RED + "No player with the name \"" + factionName + "\" found.");
                    return;
                }
            } else {
                uuid = toInvite.getUniqueId();
                name = toInvite.getName();
            }

            if (!faction.getInvitedPlayers().containsKey(uuid)) {
                sender.sendMessage(ChatColor.RED + "That player has not been invited to your team.");
                return;
            }

            faction.getInvitedPlayers().remove(uuid);
    		faction.sendMessage(ChatColor.RED + name + ChatColor.YELLOW + " invitation has been revoked by " + ChatColor.GOLD + sender.getName() + ChatColor.YELLOW + ".");
    	} else {
    		sender.sendMessage(ChatColor.RED + "You must be a team captain or above to invite players!");
    	}
    }*/
}
