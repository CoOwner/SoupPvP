package gg.kitpvp.kitpvp.teams.commands;

import static com.mongodb.client.model.Filters.eq;

import java.util.UUID;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.teams.Team;
import gg.kitpvp.kitpvp.teams.type.PlayerTeam;
import rip.mine.spartan.command.Command;

public class TeamDisbandCommand {
	
    /*public static final Pattern ALPHA_NUMERIC;
    
    @Command(names = { "team disband", "t disband", "f disband", "faction disband", "fac disband" }, permission = "")
    public static void teamdisband(Player sender) {
    	
        Profile profile = Profile.getByPlayer(sender);
        PlayerTeam faction = profile.getFaction();
        
        if(faction == null) {
        	sender.sendMessage(ChatColor.RED + "You are not in a team!");
        	return;
        }
        
        if(!faction.getLeader().equals(sender.getUniqueId())) {
        	sender.sendMessage(ChatColor.RED + "You must be Leader to disband your faction!");
        	return;
        }
        
        
        faction.sendMessage(ChatColor.GOLD + "**" + sender.getName() + ChatColor.YELLOW + " has disbanded your team.");
        for (UUID member : faction.getAllPlayerUuids()) {
            Profile memberProfile = Profile.getByUuid(member);

            if (memberProfile != null && memberProfile.getFaction().equals(faction)) {
                memberProfile.setFaction(null);
            }
        }	
        Team.getFactions().remove(faction);

        Bukkit.getScheduler().runTaskAsynchronously(KitsPlugin.getInstance(), new Runnable() {
            @Override
            public void run() {
                KitsPlugin.getInstance().getKitsDatabase().getDatabase().getCollection("playerFactions").deleteOne(eq("uuid", faction.getUuid().toString()));
            }
        });
    }
    
    static {
        ALPHA_NUMERIC = Pattern.compile("[^a-zA-Z0-9]");
    }*/
}