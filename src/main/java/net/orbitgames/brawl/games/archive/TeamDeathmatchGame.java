package net.orbitgames.brawl.games.archive;

import net.orbitgames.brawl.games.Game;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.rank.Rank;

import java.util.List;
import java.util.UUID;

public class TeamDeathmatchGame extends Game {

	public TeamDeathmatchGame() {
		super("TDM", "Team Deathmatch");
	}

	@Override
	public void start() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void addRewards() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void eliminate(UUID uuid) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<String> getSidebar(Player player) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getDescription() {
		return "Two teams face off against each other in a match to the death. Last team standing wins!";
	}

	@Override
	public Material getIcon() {
		return Material.IRON_CHESTPLATE;
	}

	@Override
	public Rank getRank() {
		return Rank.VIP;
	}

	@Override
	public void addSpectator(UUID uuid) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Integer getMinPlayers() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Integer getMaxPlayers() {
		// TODO Auto-generated method stub
		return null;
	}

}
