package net.orbitgames.brawl.settings.buttons;

import com.google.common.base.Strings;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.pivot.player.PlayerData;
import net.orbitgames.spartan.menu.Button;

import java.util.ArrayList;
import java.util.List;

public class ScoreboardButton extends Button {
	
	@Override
	public String getName(Player player) {
		return ChatColor.GOLD + "Scoreboard";
	}

	@Override
	public List<String> getDescription(Player player) {
		List<String> data = new ArrayList<String>();

        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        for(String description : ItemBuilder.wrap("Toggle side-scoreboard", ChatColor.GRAY.toString())) {
        	data.add(description);
        }
        
        data.add("");

		PlayerData playerData = PlayerData.getByUuid(player.getUniqueId());

        if(playerData.isScoreboardEnabled()) {
        	data.add(ChatColor.GRAY + "  " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Show scoreboard"));
        	data.add(ChatColor.GRAY + "    " + ChatColor.WHITE + "Hide scoreboard");
        } else {
        	data.add(ChatColor.GRAY + "    " + ChatColor.WHITE + "Show scoreboard");
        	data.add(ChatColor.GRAY + "  " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Hide scoreboard"));
        }
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
		
		return data;
	}

	@Override
	public Material getMaterial(Player player) {
		return Material.ITEM_FRAME;
	}

	@Override
	public byte getDamageValue(Player player) {
		return 0;
	}

	@Override
	public void clicked(Player player, int slot, ClickType clickType) {
		PlayerData playerData = PlayerData.getByUuid(player.getUniqueId());
		playerData.setScoreboardEnabled(!playerData.isScoreboardEnabled());
	}

}
