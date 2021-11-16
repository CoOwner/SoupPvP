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

public class TeamKickCommand {

    /*@Command(names = { "team kick", "t kick", "f kick", "faction kick", "fac kick" }, permission = "")
    public static void teamKick(Player sender, @Param(name = "player") String target) {
    	 
    	Profile profile = Profile.getByPlayer(sender);
         PlayerTeam faction = profile.getFaction();

         if (target.equalsIgnoreCase(sender.getName())) {
        	 sender.sendMessage(ChatColor.RED + "You cannot kick yourself from your faction!");
        	 return;
         }
         
         if(faction.getOfficers().contains(sender.getUniqueId()) || faction.getLeader().equals(sender.getUniqueId())) {
	         
	    	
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
	        	 sender.sendMessage(ChatColor.RED + "You cannot kick the team leader!");
	             return;
	         }
	         
	         if (faction.getOfficers().contains(uuid) && faction.getOfficers().contains(sender.getUniqueId())) {
	        	 sender.sendMessage(ChatColor.RED + "Only the leader can kick other captains!");
	             return;
	         }
	         faction.getOfficers().remove(uuid);
	         faction.getMembers().remove(uuid);
	         faction.sendMessage(ChatColor.GOLD + sender.getName() + ChatColor.YELLOW + " has kicked " + ChatColor.RED + name + ChatColor.YELLOW + " from the team.");
         }
    }*/
}
