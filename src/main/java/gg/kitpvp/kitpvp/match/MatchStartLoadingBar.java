package gg.kitpvp.kitpvp.match;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class MatchStartLoadingBar extends BukkitRunnable {

	private Match match;
	private int countdown;
	
	public MatchStartLoadingBar(Match match) {
		this.match = match;
		this.countdown = 3;
	}
	
	@Override
	public void run() {
		if(match != null || match.getState() != MatchState.FINISHED) {
			Player player1 = Bukkit.getPlayer(match.getPlayer1());
			Player player2 = Bukkit.getPlayer(match.getPlayer2());
			
			if(player1 != null && player2 != null) {
				player1.showPlayer(player2);
				player2.showPlayer(player1);
			} else {
				this.cancel();
			}
			
			if(countdown <= 0) {
				match.playSound(true);
	    		match.broadcast(ChatColor.YELLOW + "The match has started!");	
				this.cancel();	
				return;
				
			}

			match.playSound(false);
			match.broadcast(ChatColor.YELLOW + "The match starts in " + ChatColor.GOLD + countdown + ChatColor.YELLOW + " second(s)...");
			countdown--;
		} else {	
			this.cancel();
		}

	}
	
}
