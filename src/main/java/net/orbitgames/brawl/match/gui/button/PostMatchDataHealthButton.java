package net.orbitgames.brawl.match.gui.button;

import java.util.Arrays;
import java.util.List;

import lombok.AllArgsConstructor;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import net.orbitgames.spartan.menu.Button;

@AllArgsConstructor
public class PostMatchDataHealthButton extends Button {

	private int hits;
	
    @Override
    public String getName(Player player) {
    	return ChatColor.GOLD + "Statistics";
    }

    @Override
    public List<String> getDescription(Player player) {
        return Arrays.asList(ChatColor.GOLD + "Total Hits: " + ChatColor.WHITE + hits);
    }
   
    @Override
    public Material getMaterial(Player player) {
        return Material.DIAMOND_SWORD;
    }

    @Override
    public byte getDamageValue(Player player) {
        return 0;
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {

    }
}
