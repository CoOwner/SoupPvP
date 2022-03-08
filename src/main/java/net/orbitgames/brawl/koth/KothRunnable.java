package net.orbitgames.brawl.koth;

import net.orbitgames.brawl.Brawl;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.scheduler.BukkitRunnable;
import net.orbitgames.pivot.util.CC;


public class KothRunnable extends BukkitRunnable {

    private Brawl plugin;
    public KothRunnable(Brawl plugin) {
        this.plugin = plugin;
        plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, this, 20L, 20L);
    }

    @Override
    public void run() {
    	Koth koth = plugin.getActiveKoth();
    	if(koth != null) {
    		if(koth.getContestingPlayer() == null) {
    			koth.getRandomKothParticipant();
    		}
    		if(koth.getAnnouncementTime().contains(koth.getContestingTime())) {
    			Bukkit.broadcastMessage(ChatColor.YELLOW + "[Event] " + ChatColor.DARK_GREEN + koth.getKothName() + ChatColor.YELLOW + " is being controlled by " + ChatColor.BLUE + "someone" + ChatColor.GOLD + ".");
    		}
    		if(System.currentTimeMillis() - koth.getContestingTime() >= koth.getLength()) {
    			if(koth.getContestingPlayer() == null && koth.getContestingTime() == 0L)
    				return;
//    			Bukkit.broadcastMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "[KOTH] " + ChatColor.WHITE + koth.getContestingPlayer().getName() + ChatColor.YELLOW + " has captured koth " + ChatColor.GOLD + koth.getKothName() + ChatColor.YELLOW + ".");
//    			Bukkit.broadcastMessage(ChatColor.GRAY + "This koth has been active for " + ChatColor.WHITE + koth.getStartTime() + ChatColor.GRAY + ".");

    			Bukkit.broadcastMessage(ChatColor.BLUE + ChatColor.BOLD.toString() + " KOTH Captured");
    			Bukkit.broadcastMessage(ChatColor.BLUE + " " + koth.getContestingPlayer().getName() + ChatColor.YELLOW + " has been controlled by " + koth.getContestingPlayer().getDisplayName() + ChatColor.YELLOW + '!');
    			Bukkit.broadcastMessage(ChatColor.YELLOW + " They've received 1x " + ChatColor.BLUE + "Tier II" + CC.YELLOW + " and 500 credits."); //depends how long the koth was up, the player gets Tier X key

    			plugin.setActiveKoth(null);
    			this.cancel();
    		}
    	}
    }

}
