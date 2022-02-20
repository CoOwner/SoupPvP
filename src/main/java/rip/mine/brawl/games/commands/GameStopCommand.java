package rip.mine.brawl.games.commands;

//import com.lunarclient.bukkitapi.LunarClientAPI;
//import com.lunarclient.bukkitapi.object.LCWaypoint;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.GameHandler;
import rip.mine.brawl.games.GameState;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.command.Command;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Flag;

public class GameStopCommand {

    @Command(names = { "game stop", "event stop", "game forceend", "event forceend", "game forcestop", "event forcestop" }, permission = "op")
    public static void stop(Player sender, @Flag(value = "a", description = "Announce your name in public chat.") boolean announce) {
    	GameHandler gh = Brawl.getInstance().getGameHandler();
    	if(gh.getActiveGame() != null) {
    		if(gh.getActiveGame().getState() == GameState.FINISHED) {
    			sender.sendMessage(ChatColor.RED + "The event is already ending!");
    			return;
    		}

			for (Player player : Bukkit.getOnlinePlayers()) {
				if (announce) {
					player.sendMessage(ChatColor.RED + sender.getDisplayName() + " has force cancelled the event.");
				} else {
					player.sendMessage(ChatColor.DARK_RED + ChatColor.BOLD.toString() + gh.getActiveGame().getName() + " was forcibly stopped by an admin.");
				}

			}
    		System.out.println(ChatColor.DARK_RED + ChatColor.BOLD.toString() + gh.getActiveGame().getName() + " was forcibly stopped by " + sender.getName() + '.');
       
    		gh.getActiveGame().finish();
    	} else if(gh.getUpcomingGame() != null) {
         	if(gh.getPlayers() != null && !gh.getPlayers().isEmpty()) {
	         	
         		for(UUID uuid : gh.getPlayers()) {
					gh.leave(uuid);
				}
         	}

			for (Player player : Bukkit.getOnlinePlayers()) {
				if (announce) {
					player.sendMessage(ChatColor.RED + sender.getDisplayName() + " has force cancelled the event.");
				} else {
					player.sendMessage(ChatColor.DARK_RED + ChatColor.BOLD.toString() + gh.getUpcomingGame().getName() + " was forcibly stopped by an admin.");
				}

			}
			System.out.println(ChatColor.DARK_RED + ChatColor.BOLD.toString() + gh.getUpcomingGame().getName() + " was forcibly stopped by " + sender.getName() + '.');

			gh.destroy();
    	} else {
    		sender.sendMessage(ChatColor.RED + "There is no active events.");
    	}
    }
}
