package net.orbitgames.brawl.settings.buttons;

import com.google.common.collect.Lists;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.CC_SOUP;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.spartan.menu.Button;

import java.util.List;

public class CustomTabButton extends Button {

	@Override
	public String getName(Player player) {
		return CC_SOUP.translate("&6&lTablist");
	}

	@Override
	public List<String> getDescription(Player player) {
		Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());
		List<String> lore = Lists.newArrayList();
		lore.add(CC_SOUP.translate("&7Click to change your tab preference."));
		lore.add("");
		lore.add(CC_SOUP.translate("&7 " + (kitPvPProfile.isCustomTab() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Custom (Detailed)"));
		lore.add(CC_SOUP.translate("&7 " + (!kitPvPProfile.isCustomTab() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Default (Player Names)"));
		return lore;
	}

	@Override
	public Material getMaterial(Player player) {
		return Material.EMPTY_MAP;
	}

	@Override
	public void clicked(Player player, int slot, ClickType clickType) {
		Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());
		kitPvPProfile.setCustomTab(!kitPvPProfile.isCustomTab());
		kitPvPProfile.save();
	}
}
