package net.orbitgames.brawl.settings.buttons;

import net.orbitgames.brawl.scoreboard.ScoreboardPreset;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.ItemBuilder;
import net.orbitgames.spartan.menu.Button;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.google.common.base.Strings;

public class ScoreboardPresetButton extends Button {

	@Override
	public String getName(Player player) {
		return ChatColor.GOLD + "Scoreboard Preset";
	}

	@Override
	public List<String> getDescription(Player player) {
		List<String> data = new ArrayList<String>();
		Profile profile = Profile.getByUuid(player.getUniqueId());
		
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        for(String description : ItemBuilder.wrap("Click to choose between presets.", ChatColor.GRAY.toString())) {
        	data.add(description);
        }
        data.add("");
        if(profile.getPreset() == ScoreboardPreset.ORIGINAL) {
        	data.add(ChatColor.GOLD + " " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Original"));
        	data.add(ChatColor.GOLD + "    " + ChatColor.WHITE + "Original V2");
        } else {
        	data.add(ChatColor.GOLD + "    " + ChatColor.WHITE + "Original");
        	data.add(ChatColor.GOLD + " " + (CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.WHITE + "Original V2"));
        }
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
		
		return data;
	}

	@Override
	public Material getMaterial(Player player) {
		return Material.SIGN_POST;
	}

	@Override
	public byte getDamageValue(Player player) {
		return 0;
	}

	@Override
	public void clicked(Player player, int slot, ClickType clickType) {
		Profile profile = Profile.getByUuid(player.getUniqueId());
		if(profile.getPreset() == ScoreboardPreset.ORIGINAL) {
			profile.setPreset(ScoreboardPreset.ORIGINAL_V2);
		} else {
			profile.setPreset(ScoreboardPreset.ORIGINAL);
		}
	}

}
