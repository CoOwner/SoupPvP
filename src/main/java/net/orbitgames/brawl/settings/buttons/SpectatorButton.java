package net.orbitgames.brawl.settings.buttons;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.ItemBuilder;
import net.orbitgames.spartan.menu.Button;

import com.google.common.base.Strings;

public class SpectatorButton extends Button {

	@Override
	public String getName(Player player) {
		return ChatColor.GOLD + "Spectator Join Message";
	}

	@Override
	public List<String> getDescription(Player player) {
		List<String> data = new ArrayList<String>();
		Profile profile = Profile.getByUuid(player.getUniqueId());
		
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        for(String description : ItemBuilder.wrap("If enabled, you will see spectator join messages.", ChatColor.GRAY.toString())) {
        	data.add(description);
        }
        data.add("");
        if(!profile.isSpectatorMessage()) {
        	data.add(ChatColor.GRAY + "  " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Show spectator join messages"));
        	data.add(ChatColor.GRAY + "    " + ChatColor.WHITE + "Hide spectator join messages");
        } else {
        	data.add(ChatColor.GRAY + "    " + ChatColor.WHITE + "Show spectator join messages");
        	data.add(ChatColor.GRAY + "  " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Hide spectator join messages"));
        }
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
		
		return data;
	}

	@Override
	public Material getMaterial(Player player) {
		return Material.EMPTY_MAP;
	}

	@Override
	public byte getDamageValue(Player player) {
		return 0;
	}

	@Override
	public void clicked(Player player, int slot, ClickType clickType) {
		Profile profile = Profile.getByUuid(player.getUniqueId());
		profile.setSpectatorMessage(!profile.isSpectatorMessage());
	}

}
