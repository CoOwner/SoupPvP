package net.orbitgames.brawl.match.gui.button;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.match.data.PostMatchData;
import net.orbitgames.brawl.match.gui.PostMatchDataMenu;
import lombok.AllArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.spartan.menu.Button;

import java.util.List;

@AllArgsConstructor
public class PostMatchDataOpponentButton extends Button {
	
	private PostMatchData data;
	
    @Override
    public String getName(Player player) {
    	Player opponent = Bukkit.getPlayer(data.getOpponent());
    	return ChatColor.YELLOW + "View " + ChatColor.GOLD + opponent.getName() + ChatColor.YELLOW + (opponent.getName().endsWith("s") ? "'" : "'s") + " Inventory";
    }

    @Override
    public List<String> getDescription(Player player) {
        return null;
    }
   
    @Override
    public Material getMaterial(Player player) {
        return Material.PAPER;
    }

    @Override
    public byte getDamageValue(Player player) {
        return 0;
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {
    	Player opponent = Bukkit.getPlayer(data.getOpponent());
    	
    	playSuccess(player);
    	(new PostMatchDataMenu(opponent.getName(), Brawl.getInstance().getMatchHandler().getInventory(data.getOpponent()))).openMenu(player);

    }
}
