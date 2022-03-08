package net.orbitgames.brawl.games;

import net.orbitgames.brawl.util.BukkitUtils;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.util.PlayerUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.UUID;

public class GameTeam {

	@Getter private HashMap<UUID, GamePlayerState> players;
	@Getter private String name;
	
	public static GameTeam registerTeam(List<UUID> members, String name) {
		HashMap<UUID, GamePlayerState> players = new HashMap<>();
		
		for(UUID uuid : members) {
			players.put(uuid, GamePlayerState.ALIVE);
		}
		
		return new GameTeam(players, name);
	}
	
	public boolean isEliminated() {
		if(!players.containsValue(GamePlayerState.ALIVE)) {
			return true;
		}
		return false;
	}

	public GameTeam(HashMap<UUID, GamePlayerState> players, String name) {
		this.players = players;
		this.name = name;
	}
	
	public void sendMessage(String message) {
		for(UUID uuid : players.keySet()) {
			if(players.get(uuid) == GamePlayerState.REMOVED) continue;
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				player.sendMessage(message);
			}
		}
	}
	
	public void playSound(Sound sound, float float1, float float2) {
		for(UUID uuid : players.keySet()) {
			if(players.get(uuid) == GamePlayerState.REMOVED) continue;
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				player.playSound(player.getLocation(), sound, float1, float2);
			}
		}
	}
	
	public void showPlayer(Player target) {
		for(UUID uuid : players.keySet()) {
			if(players.get(uuid) == GamePlayerState.REMOVED) continue;
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				player.showPlayer(target);
			}
		}
	}
	
	public void hidePlayer(Player target) {
		for(UUID uuid : players.keySet()) {
			if(players.get(uuid) == GamePlayerState.REMOVED) continue;
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				player.hidePlayer(target);
			}
		}
	}
	
	public void teleport(Location location) {
		for(UUID uuid : players.keySet()) {
			if(players.get(uuid) != GamePlayerState.ALIVE) continue;
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				player.teleport(location);
			}
		}
	}
	
	public void resetInventory(GameMode gameMode) {
		for(UUID uuid : players.keySet()) {
			if(players.get(uuid) != GamePlayerState.ALIVE) continue;
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				PlayerUtils.resetInventory(player, gameMode);
			}
		}
	}
	
	
	public String formatTeam(boolean color) {
		List<String> hot = new ArrayList<>();
		for(UUID uuid : players.keySet()) {
			if(players.get(uuid) == GamePlayerState.REMOVED) continue;
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				hot.add(ChatColor.GOLD + (color ? player.getDisplayName() : player.getName()) + ChatColor.YELLOW);
			}
		}
		return BukkitUtils.andJoin(hot, false);
	}
	
	public List<Player> getTeamPlayers() {
		List<Player > players2 = new ArrayList<>();
		for(Entry<UUID, GamePlayerState> entry : players.entrySet()) {
			players2.add(Bukkit.getPlayer(entry.getKey()));
		}
		return players2;
	}
	
	public List<Player> getPlayers(GamePlayerState state) {
		List<Player > players2 = new ArrayList<>();
		for(Entry<UUID, GamePlayerState> entry : players.entrySet()) {
			if(entry.getValue() == state) {
				players2.add(Bukkit.getPlayer(entry.getKey()));
			}
		}
		return players2;
	}
}
