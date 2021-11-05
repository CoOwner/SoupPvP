package gg.kitpvp.kitpvp.listener;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.GameHandler;
import gg.kitpvp.kitpvp.games.GamePlayerState;
import gg.kitpvp.kitpvp.games.GameState;
import gg.kitpvp.kitpvp.match.Match;
import gg.kitpvp.kitpvp.match.MatchHandler;
import net.minecraft.server.v1_8_R3.PacketPlayInCustomPayload;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRegisterChannelEvent;

public class GameListener implements Listener {
	
	@EventHandler
	public void onQuit(PlayerMoveEvent event) {
		Player player = event.getPlayer();
		
		if(player.getLocation().getBlockY() <= 0) {
			GameHandler gameHandler = KitsPlugin.getInstance().getGameHandler();
			MatchHandler matchHandler = KitsPlugin.getInstance().getMatchHandler();
			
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
		GameHandler gh = KitsPlugin.getInstance().getGameHandler();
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
	public void onPlayerChat(PlayerCommandPreprocessEvent event) {
		Player player = event.getPlayer();
		if(player.isOp()) return;
		if(KitsPlugin.getInstance().getGameHandler().getPlayers().contains(player.getUniqueId())) {
			String split[] = event.getMessage().split(" ");
			if(!KitsPlugin.getInstance().getConfig().getStringList("allowed-commands").contains(split[0].toLowerCase())) {
				player.sendMessage(ChatColor.RED + "You cannot execute commands while in a event.");
				event.setCancelled(true);
				return;
			}
			return;
		}
		
		if(KitsPlugin.getInstance().getGameHandler().getActiveGame() != null) {
			if(KitsPlugin.getInstance().getGameHandler().getActiveGame().getPlayers() != null) {
				if(KitsPlugin.getInstance().getGameHandler().getActiveGame().getPlayers(GamePlayerState.ALIVE).contains(player.getUniqueId())) {
				
					String[] split = event.getMessage().split(" ");
					if(!KitsPlugin.getInstance().getConfig().getStringList("allowed-commands").contains(split[0].toLowerCase())) {
						player.sendMessage(ChatColor.RED + "You cannot execute commands while in a event.");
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
    		GameHandler gh = KitsPlugin.getInstance().getGameHandler();
    		if(gh.getPlayers().contains(player.getUniqueId())) {    			
    			event.setCancelled(true);
    		}
    	}
	}
	
	
}
