package gg.kitpvp.kitpvp.teams.commands;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.teams.type.PlayerTeam;
import gg.kitpvp.kitpvp.util.SimpleOfflinePlayer;
import mkremins.fanciful.FancyMessage;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;

import java.util.UUID;

public class TeamInviteCommand {

    /*@Command(names = { "team invite", "t invite", "f invite", "faction invite", "fac invite" }, permission = "")
    public static void teamInvite(Player sender, @Param(name = "player") String targetString) {
    		
    	Profile profile = Profile.getByPlayer(sender);
    	PlayerTeam faction = profile.getFaction();
    	
    	if(faction == null) {
    		sender.sendMessage(ChatColor.RED + "You are not on a team!");
    		return;
    	}
    	
    	if(faction.getAllPlayerUuids().size() >= 5) {
    		sender.sendMessage(ChatColor.RED + "The max team size is " + 5 + "!");
    		return;
    	}
    	
    	if(targetString.equalsIgnoreCase(sender.getName())) {
    		sender.sendMessage(ChatColor.RED + "Nope! Nice Try.");
    		return;
    	}
    	
    	if(faction.getOfficers().contains(sender.getUniqueId()) || faction.getLeader().equals(sender.getUniqueId())) {
    		UUID uuid;
    		String name;
    		Player toInvite = Bukkit.getPlayer(targetString);
    		
    		if (toInvite == null) {
    			SimpleOfflinePlayer offlinePlayer = SimpleOfflinePlayer.getByName(targetString);
    			if (offlinePlayer != null) {
    				uuid = offlinePlayer.getUuid();
    				name = offlinePlayer.getName();
    			} else {
    				sender.sendMessage(ChatColor.RED + "No player with the name \"" + targetString + "\" found.");
    				return;
    			}
    		} else {
    			uuid = toInvite.getUniqueId();
    			name = toInvite.getName();
    		}
	         
    		if(faction.getAllPlayerUuids().contains(uuid)) {
    			sender.sendMessage(ChatColor.RED + "That player is already in your team.");
    			return;
    		}
	         
    		if(faction.getInvitedPlayers().containsKey(uuid)) {
    			sender.sendMessage(ChatColor.RED + "That player has already been invited.");
    			return;
    		}
	         
    		if (toInvite != null) {
    			FancyMessage message = new FancyMessage()
    			.text(ChatColor.GOLD + sender.getName() + ChatColor.YELLOW + " has invited you to join '" + ChatColor.GOLD + faction.getName() + ChatColor.YELLOW + "' Type " + ChatColor.GOLD + "/t accept " + faction.getName() + ChatColor.YELLOW + " or " + ChatColor.GOLD + "Click Here" + ChatColor.YELLOW + ".")
    			.command("/f join " + faction.getName().toLowerCase());
    			message.send(toInvite);
    		}
	
    		faction.getInvitedPlayers().put(uuid, sender.getUniqueId());
    		faction.sendMessage(ChatColor.RED + name + ChatColor.YELLOW + " has been invited to the team by " + ChatColor.GOLD + sender.getName() + ChatColor.YELLOW + ".");
    	} else {
    		sender.sendMessage(ChatColor.RED + "You must be a team captain or above to invite players!");
    	}
    }*/
}
