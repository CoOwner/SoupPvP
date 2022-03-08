package net.orbitgames.brawl.settings.buttons;

import com.google.common.base.Strings;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.spartan.menu.Button;

import java.util.ArrayList;
import java.util.List;

public class TimeButton extends Button {

	@Override
	public String getName(Player player) {
		return ChatColor.GOLD + "Time";
	}

	@Override
	public List<String> getDescription(Player player) {
		List<String> data = new ArrayList<String>();

        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        for(String description : ItemBuilder.wrap("Set your time to day or night.", ChatColor.GRAY.toString())) {
        	data.add(description);
        }
        data.add("");
        long time = player.getPlayerTime();
        if(time < 12300 || time > 23850) {
        	data.add(ChatColor.GOLD + " " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Day"));
        	data.add(ChatColor.GOLD + "    " + ChatColor.WHITE + "Night");
        } else {
        	data.add(ChatColor.GOLD + "    " + ChatColor.WHITE + "Night");
        	data.add(ChatColor.GOLD + " " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Day"));
        }
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
		
		return data;
	}

	@Override
	public Material getMaterial(Player player) {
		return Material.WATCH;
	}

	@Override
	public byte getDamageValue(Player player) {
		return 0;
	}

	@Override
	public void clicked(Player player, int slot, ClickType clickType) {
		long time = player.getPlayerTime();
        if(time < 12300 || time > 23850) {
        	player.performCommand("night");
        } else {
			player.performCommand("day");
        }
        player.closeInventory();
	}

}
