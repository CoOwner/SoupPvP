package net.orbitgames.brawl.spectator;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.match.Match;
import net.orbitgames.brawl.match.MatchState;
import net.orbitgames.brawl.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import net.orbitgames.pivot.PivotConstants;
import net.orbitgames.spartan.util.PlayerUtils;

import java.util.Arrays;
import java.util.UUID;

public class SpectatorHandler {

	private Brawl plugin;
	
	public SpectatorHandler(Brawl plugin) {
		this.plugin = plugin;
	}
	
	public boolean spectatingEvent(UUID uuid) {
		return plugin.getGameHandler().getSpectators().contains(uuid);
	}
	
	public boolean spectatingMatch(Match match, UUID uuid) {
		return match.getSpectators().contains(uuid);
	}
	
	public void removeSpectator(UUID uuid, boolean teleport) {
		if(this.spectatingEvent(uuid)) {
			this.removeEvent(uuid, teleport);
		}
		if(this.spectatingMatch(uuid) != null) {
			this.removeMatch(uuid, teleport);
		}
		
	}
	
	public Match spectatingMatch(UUID uuid) {
		Player player = Bukkit.getPlayer(uuid);
		if(player != null) {
			Match match = plugin.getMatchHandler().getMatch(player);
			if(match != null && match.getSpectators().contains(uuid)) {
				return match;
			}
		}
		return null;
	}
	
	public boolean inSpectator(UUID uuid) {
		if(spectatingEvent(uuid) || spectatingMatch(uuid) != null) {
			return true;
		}
		return false;
	}
	
	public void removeEvent(UUID uuid, boolean teleport) {
		if(spectatingEvent(uuid)) {

			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {

				if(teleport) {
					PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
					player.setFlying(false);
					player.setAllowFlight(false);
					plugin.getProfileHandler().respawn(player);
				}
				plugin.getGameHandler().getSpectators().remove(uuid);

				System.out.println("[ERROR] UUID \"" + uuid + "\" TP " + teleport);
				for(Player online : Bukkit.getOnlinePlayers()) {
					online.showPlayer(player);
				}
				GameHandler gh = plugin.getGameHandler();
				Game game = gh.getActiveGame();
				if(game != null && game.getPlayers().containsKey(player.getUniqueId())) {
					game.getPlayers().put(player.getUniqueId(), GamePlayerState.REMOVED);
				}
			} else {
				System.out.println("[ERROR] UUID \"" + uuid + "\" CONVERTED TO PLAYER RETURNED NULL");
			}
		} else {
			System.out.println("[ERROR] UUID \"" + uuid + "\" NOT IN SPECTATOR! CONFUSION!?!!!!");
		}
	}

	public void removeMatch(UUID uuid, boolean teleport) {
		Match match = spectatingMatch(uuid);
		if(match != null) {
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				for(Player online : Bukkit.getOnlinePlayers()) {
					if(spectatingEvent(online.getUniqueId()) || spectatingMatch(online.getUniqueId()) != null) {
						if(!player.hasMetadata("hidden")) {
							online.showPlayer(player);
						}
						player.hidePlayer(online);
					}
				}
				if(teleport) {
					PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
					player.setFlying(false);
					player.setAllowFlight(false);
					Profile.getByUuid(uuid).setDuelMode(true);
					plugin.getProfileHandler().respawn(player);
				}
				if(match.getState() != MatchState.FINISHED) {
					if(!player.hasPermission(PivotConstants.STAFF_PERMISSION)) {
						match.broadcast(ChatColor.GOLD + player.getName() + ChatColor.YELLOW + " is no longer spectating.");
					}
				}
				match.getSpectators().remove(uuid);
				
			} else {
				System.out.println("[ERROR] UUID \"" + uuid + "\" CONVERTED TO PLAYER RETURNED NULL");
			}
		} else {
			System.out.println("[ERROR] UUID \"" + uuid + "\" NOT IN SPECTATOR! CONFUSION!?!!!!");
		}
	}

	
	public void spectateEvent(UUID uuid) {
		if(spectatingEvent(uuid)) {
			System.out.println("[ERROR] UUID \"" + uuid + "\" IS ALREADY SPECTATING EVENT! CONFUSION!?!!!!");
			return;
		}
		Match match = spectatingMatch(uuid);
		
		if(match != null) {
			removeMatch(uuid, false);
		}
		
		Game game = plugin.getGameHandler().getActiveGame();
		if(game == null) {
			System.out.println("[ffERROR] UUID \"" + uuid + "\" ATTEMPTED TO SPECTATE EVENT BUT HAS NOT STARTED!");
			return;
		}
		
		Player player = Bukkit.getPlayer(uuid);
		Profile profile = Profile.getByUuid(uuid);
		profile.setDuelMode(false);
		profile.setSpawnProt(false);
		profile.setSelectedKit(null);
		Brawl.getInstance().getGameHandler().getSpectators().add(uuid);
		if(player != null) {
			game.addSpectator(uuid);
			player.teleport(game.getLocation());
			PlayerUtils.resetInventory(player, GameMode.CREATIVE);
			player.setFlying(true);
			player.setAllowFlight(true);
			plugin.getProfileHandler().addSpectatorItems(player);
			player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
			player.updateInventory();
			for(Player online : Bukkit.getOnlinePlayers()) {
				online.hidePlayer(player);
				
//				if(spectatingEvent(online.getUniqueId()) || spectatingMatch(online.getUniqueId()) != null && Profile.getByUuid(online.getUniqueId()).isSpectatorPlayersHidden()) {
//					online.hidePlayer(player);	
//					if(profile.isSpectatorPlayersHidden()) {
//						player.hidePlayer(online);
//					} else {
//						if(spectatingEvent(online.getUniqueId())) {
//							if(!online.hasMetadata("hidden")) {
//								player.showPlayer(online);
//							}
//						}
//					}
//				}
//				online.hidePlayer(player);
//				if(spectatingEvent(online.getUniqueId()) || spectatingMatch(online.getUniqueId()) != null) {
//					if(!player.hasMetadata("hidden")) {
//						if(Profile.getByUuid(online.getUniqueId()).isSpectatorPlayersHidden()) {
//							online.hidePlayer(player);
//						} else {
//							online.showPlayer(player);
//						}
//					}
//					if(profile.isSpectatorPlayersHidden()) {
//						player.hidePlayer(online);
//					}
//				}
			}
		} else {
			System.out.println("[ERROR] UUID \"" + uuid + "\" CONVERTED TO PLAYER RETURNED NULL");
		}
		
	}
	
	public void spectateMatch(UUID uuid, Match match, Player target) {
		if(this.spectatingEvent(uuid)) {
			this.removeEvent(uuid, false);
		}
		
		if(this.spectatingMatch(uuid) != null) {
			this.removeMatch(uuid, false);
		}
		Player player = Bukkit.getPlayer(uuid);
		Profile profile = Profile.getByUuid(uuid);
		if(player != null) {
			Player bad = Arrays.asList(match.getPlayers()).stream().filter(p -> !Profile.getByUuid(p.getUniqueId()).isAllowSpectators()).findFirst().orElse(null);
			if(bad != null) {
				player.sendMessage(ChatColor.RED + bad.getDisplayName() + ChatColor.RED + " has disabled spectating matches.");
				return;
			}
			
			profile.setSpawnProt(false);
			profile.setDuelMode(false);
			profile.setSelectedKit(null);
			
			for(Player player2 : match.getPlayers()) {
				player.showPlayer(player2);
				player2.hidePlayer(player);
			}
			for(Match match2 : plugin.getMatchHandler().getMatches()) {
				for(Player m : match2.getPlayers()) {
					m.hidePlayer(player);
				}
			}
//			for(Player g : Bukkit.getOnlinePlayers()) {
//				if(Tag.DUEL_LOBBY.isTagged(p.getLocation())) {
//					g.hidePlayer(player);
//				}
//			}
			match.getSpectators().add(uuid);
			if(!player.hasPermission(PivotConstants.STAFF_PERMISSION)) {
				match.broadcast(ChatColor.GOLD + player.getName() + ChatColor.YELLOW + " is now spectating.");
			}
			player.teleport(target);
			player.sendMessage(ChatColor.YELLOW + "You are now" + (player.hasPermission(PivotConstants.STAFF_PERMISSION) ? ChatColor.ITALIC + " silently" : "")+ ChatColor.YELLOW + " spectating " + ChatColor.GOLD.toString() + match.getPlayers()[0].getName() + " vs " + match.getPlayers()[1].getName() + ChatColor.YELLOW + " match.");
			PlayerUtils.resetInventory(player, GameMode.CREATIVE);
			plugin.getProfileHandler().addSpectatorItems(player);
			player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
			
		} else {
			System.out.println("[ERROR] UUID \"" + uuid + "\" CONVERTED TO PLAYER RETURNED NULL");
		}
	}
	
}
