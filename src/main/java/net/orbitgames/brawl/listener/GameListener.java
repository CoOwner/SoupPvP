package net.orbitgames.brawl.listener;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.games.GameState;
import net.orbitgames.brawl.match.Match;
import net.orbitgames.brawl.match.MatchHandler;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class GameListener implements Listener {
	
	@EventHandler
	public void onQuit(PlayerMoveEvent event) {
		Player player = event.getPlayer();
		
		if(player.getLocation().getBlockY() <= 0) {
			GameHandler gameHandler = Brawl.getInstance().getGameHandler();
			MatchHandler matchHandler = Brawl.getInstance().getMatchHandler();
			
			if(gameHandler.getSpectators().contains(player.getUniqueId())) {
				player.teleport(gameHandler.getLobbyLocation());	
			} else if(gameHandler.getPlayers().contains(player.getUniqueId())) {
				player.teleport(gameHandler.getLobbyLocation());
			} else if(matchHandler.getMatch(player) != null && matchHandler.getMatch(player).getSpectators().contains(player.getUniqueId())) {
				Match match = matchHandler.getMatch(player);
				Location average = new Location(match.getArena().getFirstTeamLocation().getWorld(), ( (match.getArena().getFirstTeamLocation().getX() + match.getArena().getSecondTeamLocation().getX() ) / 2), ( (match.getArena().getFirstTeamLocation().getY() + match.getArena().getSecondTeamLocation().getY() ) / 2), ( (match.getArena().getFirstTeamLocation().getZ() + match.getArena().getSecondTeamLocation().getZ() ) / 2));
				player.teleport(average);
			} else {
				player.setHealth(0.0D);
			}
		}
	}

	@EventHandler
	public void onWater(PlayerMoveEvent event) {
		GameHandler gh = Brawl.getInstance().getGameHandler();
		Game game = gh.getActiveGame();
		if(game != null) {
			if(game.isEliminateOnWater()) {
				if(game.getPlayers(GamePlayerState.ALIVE).contains(event.getPlayer().getUniqueId())) {
					if(game.getState() == GameState.STARTED) {
						if(event.getTo().getBlock().isLiquid()) {
							game.eliminate(event.getPlayer().getUniqueId());
						}
					}
				}
			}
		}
	}
	
	@EventHandler
	public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
		Player player = event.getPlayer();
		if(player.hasPermission("kitpvp.admin"))
			return;
		if(Brawl.getInstance().getGameHandler().getPlayers().contains(player.getUniqueId())) {
			String split[] = event.getMessage().split(" ");
			if(!Brawl.getInstance().getConfig().getStringList("allowed-commands").contains(split[0].toLowerCase())) {
				player.sendMessage(ChatColor.RED + "That command has been blocked during the game...");
				event.setCancelled(true);
				return;
			}
			return;
		}
		
		if(Brawl.getInstance().getGameHandler().getActiveGame() != null) {
			if(Brawl.getInstance().getGameHandler().getActiveGame().getPlayers() != null) {
				if(Brawl.getInstance().getGameHandler().getActiveGame().getPlayers(GamePlayerState.ALIVE).contains(player.getUniqueId())) {
					String[] split = event.getMessage().split(" ");
					if(!Brawl.getInstance().getConfig().getStringList("allowed-commands").contains(split[0].toLowerCase())) {
						player.sendMessage(ChatColor.RED + "That command has been blocked during the game...");
						event.setCancelled(true);
						return;
					}
					
				}
			}
		}
	}
	
	@EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
    	if(event.getEntity() instanceof Player) {
    		Player player = (Player) event.getEntity();
    		GameHandler gh = Brawl.getInstance().getGameHandler();
    		if(gh.getPlayers().contains(player.getUniqueId())) {    			
    			event.setCancelled(true);
    		}
    	}
	}
	
	
}
