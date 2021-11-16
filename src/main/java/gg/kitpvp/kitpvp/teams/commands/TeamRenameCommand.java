package gg.kitpvp.kitpvp.teams.commands;

import java.util.regex.Pattern;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.teams.Team;
import gg.kitpvp.kitpvp.teams.type.PlayerTeam;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;


public class TeamRenameCommand {
	
    /*public static final Pattern ALPHA_NUMERIC;
    
    @Command(names = { "team rename", "t rename", "f rename", "faction rename", "fac rename" }, permission = "")
    public static void teamCreate(Player sender, @Param(name = "newName") String name) {
    	
        Profile profile = Profile.getByPlayer(sender);
        
        if (profile.getFaction() != null) {
        	
            if (TeamRenameCommand.ALPHA_NUMERIC.matcher(name).find()) {
                sender.sendMessage(ChatColor.RED + "Team names must be alphanumeric!");
                return;
            }
            
            if (name.length() > 16) {
                sender.sendMessage(ChatColor.RED + "Maximum team name size is 16 characters!");
                return;
            }
            
            if (name.length() < 3) {
                sender.sendMessage(ChatColor.RED + "Minimum team name size is 3 characters!");
                return;
            }
            
            if (Team.getByName(name) == null) {
                PlayerTeam faction = profile.getFaction();
                faction.sendMessage(ChatColor.GOLD + sender.getName() + ChatColor.YELLOW + " has renamed the faction from " + ChatColor.RED + faction.getName() + ChatColor.YELLOW + " to " + ChatColor.GREEN + name + ChatColor.YELLOW + ".");
                faction.setName(name);
                
            }
            else {
                sender.sendMessage(ChatColor.RED + "That team already exists!");
            }
        }
        else {
            sender.sendMessage(ChatColor.RED + "You do not have a faction!");
        }
    }
    
    static {
        ALPHA_NUMERIC = Pattern.compile("[^a-zA-Z0-9]");
    }*/
}