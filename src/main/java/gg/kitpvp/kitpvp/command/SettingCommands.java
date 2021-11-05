package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.scoreboard.ScoreboardPreset;
import gg.kitpvp.kitpvp.settings.SettingsMenu;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;

public class SettingCommands {

    @Command(names = {"settings", "config", "options"}, permission = "")
    public static void settings(Player sender) {
    	(new SettingsMenu()).openMenu(sender);
    }
    
    @Command(names = {"toggleduels"}, permission = "")
    public static void toggleduels(Player player) {
    	Profile profile = Profile.getByUuid(player.getUniqueId());
		profile.setToggleDuels(!profile.isToggleDuels());
		if(!profile.isToggleDuels()) {
			player.sendMessage(ChatColor.RED + "Players are no longer able to send duel requests.");
		} else {
			player.sendMessage(ChatColor.GREEN + "Players are now able to send duel requests.");
		}
    }
    
    @Command(names = {"preset"}, permission = "")
    public static void preset(Player player) {
    	Profile profile = Profile.getByUuid(player.getUniqueId());
		if(profile.getPreset() == ScoreboardPreset.ORIGINAL) {
			profile.setPreset(ScoreboardPreset.ORIGINAL_V2);
		} else {
			profile.setPreset(ScoreboardPreset.ORIGINAL);
		}
    }
    
    
    @Command(names = {"togglespecs"}, permission = "")
    public static void togglespecs(Player player) {
    	Profile profile = Profile.getByUuid(player.getUniqueId());
		profile.setAllowSpectators(!profile.isAllowSpectators());
		if(!profile.isAllowSpectators()) {
			player.sendMessage(ChatColor.RED + "Players are no longer able to spectate your match.");
		} else {
			player.sendMessage(ChatColor.GREEN + "Players are now able to spectate your match.");
		}
    }
    
    
    
    
}
