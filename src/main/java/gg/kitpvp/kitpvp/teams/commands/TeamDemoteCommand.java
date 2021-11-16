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

public class TeamDemoteCommand {

    /*@Command(names = { "team demote", "t demote", "f demote", "faction demote", "fac demote" }, permission = "")
    public static void teamKick(Player sender, @Param(name = "player") String target) {
    	 
    	Profile profile = Profile.getByPlayer(sender);
         PlayerTeam faction = profile.getFaction();

         if (target.equalsIgnoreCase(sender.getName())) {
        	 sender.sendMessage(ChatColor.RED + "You cannot promote yourself!");
        	 return;
         }
         
         if(faction.getLeader().equals(sender.getUniqueId())) {
	    	
	         UUID uuid;
	         String name;
	         Player toDemote = Bukkit.getPlayer(target);
	
	         if (toDemote == null) {
	        	 SimpleOfflinePlayer offlinePlayer = SimpleOfflinePlayer.getByName(target);
	        	 
	             if (offlinePlayer != null) {
	                 uuid = offlinePlayer.getUuid();
	                 name = offlinePlayer.getName();
	             }
	             else {
	                 sender.sendMessage(ChatColor.RED + "No player with the name \"" + target + "\" found.");
	                 return;
	             }
	         } else {
	             uuid = toDemote.getUniqueId();
	             name = toDemote.getName();
	         }
	    	
	         if (!faction.getAllPlayerUuids().contains(uuid)) {
	             sender.sendMessage(ChatColor.RED + "No player with the name \"" + name + "\" found.");
	             return;
	         }
	
	         if (faction.getLeader().equals(uuid)) {
	        	 sender.sendMessage(ChatColor.RED + "You cannot demote the team leader!");
	             return;
	         }
	         
	         if (!faction.getOfficers().contains(uuid)) {
	        	 sender.sendMessage(ChatColor.RED + "That player is already the lowest ranking possible!");
	             return;
	         }
	         
	         faction.getMembers().add(uuid);
	         faction.getOfficers().remove(uuid);
	         faction.sendMessage(ChatColor.RED + name + ChatColor.YELLOW + " has been demoted from captain by " + ChatColor.GOLD + sender.getName() + ChatColor.YELLOW + ".");
         } else {
        	 sender.sendMessage(ChatColor.RED + "Only leaders can promote players!");
         }
    }*/

}
