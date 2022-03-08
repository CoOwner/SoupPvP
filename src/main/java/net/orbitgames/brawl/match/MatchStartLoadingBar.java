package net.orbitgames.brawl.match;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import net.orbitgames.pivot.util.CC;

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
	    		match.broadcast(ChatColor.GREEN + "GO!");
				if (match.isArcade()) {
					match.broadcast(CC.YELLOW + "You have been given " + CC.B_GREEN + match.getArcadeKit().getName() + CC.YELLOW + " to fight, kill or be killed.");
				}
				this.cancel();	
				return;
				
			}

			match.playSound(false);

			if (countdown >= 5) {
				match.broadcast(CC.D_RED + countdown + "...");
			} else if (countdown >= 4)  {
				match.broadcast(CC.RED + countdown + "...");
			} else if (countdown >= 3) {
				match.broadcast(CC.GOLD + countdown + "...");
			} else if (countdown >= 2) {
				match.broadcast(CC.YELLOW + countdown + "...");
			} else if (countdown >= 1) {
				match.broadcast(CC.BD_GREEN + countdown + "...");
			}

				countdown--;
		} else {	
			this.cancel();
		}

	}
	
}
