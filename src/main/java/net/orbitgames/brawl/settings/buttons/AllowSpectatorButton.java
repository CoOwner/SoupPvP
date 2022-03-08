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

public class AllowSpectatorButton extends Button {

	@Override
	public String getName(Player player) {
		return ChatColor.GOLD + "Allow Spectators";
	}

	@Override
	public List<String> getDescription(Player player) {
		List<String> data = new ArrayList<String>();
		Profile profile = Profile.getByUuid(player.getUniqueId());
		
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
		data.addAll(ItemBuilder.wrap("If enabled, players can spectate your match.", ChatColor.GRAY.toString()));
        data.add("");
        if(profile.isAllowSpectators()) {
        	data.add(ChatColor.GRAY + "  " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Allow player to spectate"));
        	data.add(ChatColor.GRAY + "    " + ChatColor.WHITE + "Don't allow players to spectate");
        } else {
        	data.add(ChatColor.GRAY + "    " + ChatColor.WHITE + "Allow player to spectate");
        	data.add(ChatColor.GRAY + "  " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Don't allow players to spectate"));
        }
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
		
		return data;
	}

	@Override
	public Material getMaterial(Player player) {
		return Material.REDSTONE_TORCH_ON;
	}

	@Override
	public byte getDamageValue(Player player) {
		return 0;
	}

	@Override
	public void clicked(Player player, int slot, ClickType clickType) {
		Profile profile = Profile.getByUuid(player.getUniqueId());
		profile.setAllowSpectators(!profile.isAllowSpectators());
	}

}
