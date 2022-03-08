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

public class SoundButton extends Button {

	@Override
	public String getName(Player player) {
		return ChatColor.GOLD + "Sounds";
	}

	@Override
	public List<String> getDescription(Player player) {
		List<String> data = new ArrayList<String>();
		PlayerData profile = PlayerData.getByUuid(player.getUniqueId());
		
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        for(String description : ItemBuilder.wrap("If enabled, you will be notified when a private message is sent.", ChatColor.GRAY.toString())) {
        	data.add(description);
        }
        data.add("");
        if(!profile.isSoundsEnabled()) {
        	data.add(ChatColor.GOLD + " " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Sounds are enabled"));
        	data.add(ChatColor.GOLD + "    " + ChatColor.WHITE + "Sounds are disabled");
        } else {
        	data.add(ChatColor.GOLD + "    " + ChatColor.WHITE + "Sounds are enabled");
        	data.add(ChatColor.GOLD + " " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Sounds are disabled"));
        }
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
		
		return data;
	}

	@Override
	public Material getMaterial(Player player) {
		return Material.NOTE_BLOCK;
	}

	@Override
	public byte getDamageValue(Player player) {
		return 0;
	}

	@Override
	public void clicked(Player player, int slot, ClickType clickType) {
		PlayerData profile = PlayerData.getByUuid(player.getUniqueId());
		profile.setSoundsEnabled(!profile.isSoundsEnabled());
	}

}
