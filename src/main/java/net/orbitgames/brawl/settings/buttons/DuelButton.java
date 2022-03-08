package net.orbitgames.brawl.settings.buttons;

import com.google.common.base.Strings;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.spartan.menu.Button;

import java.util.ArrayList;
import java.util.List;

public class DuelButton extends Button {

	@Override
	public String getName(Player player) {
		return ChatColor.GOLD + "Toggle Duels";
	}

	@Override
	public List<String> getDescription(Player player) {
		List<String> data = new ArrayList<String>();
		Profile profile = Profile.getByUuid(player.getUniqueId());
		
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        for(String description : ItemBuilder.wrap("If enabled, players can send duel requests.", ChatColor.GRAY.toString())) {
        	data.add(description);
        }
        data.add("");
        if(profile.isToggleDuels()) {
        	data.add(ChatColor.GRAY + "  " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Let players send duel request"));
        	data.add(ChatColor.GRAY + "    " + ChatColor.WHITE + "Don't let players send duel request");
        } else {
        	data.add(ChatColor.GRAY + "    " + ChatColor.WHITE + "Let players send duel request");
        	data.add(ChatColor.GRAY + "  " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Don't let players send duel request"));
        }
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
		
		return data;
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
	public void clicked(Player player, int slot, ClickType clickType) {
		Profile profile = Profile.getByUuid(player.getUniqueId());
		profile.setToggleDuels(!profile.isToggleDuels());
	}

}
