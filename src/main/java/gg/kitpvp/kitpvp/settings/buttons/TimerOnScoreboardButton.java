package gg.kitpvp.kitpvp.settings.buttons;

import com.google.common.collect.Lists;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.util.CC_SOUP;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import rip.mine.spartan.menu.Button;

import java.util.List;

public class TimerOnScoreboardButton extends Button {

	@Override
	public String getName(Player player) {
		return ChatColor.GOLD + "Allow Spectators";
	}

	@Override
	public List<String> getDescription(Player player) {
		Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());
		List<String> lore = Lists.newArrayList();
		lore.add(CC_SOUP.translate("&7Click to toggle timers on the scoreboard."));
		lore.add("");
		lore.add(CC_SOUP.translate("&7 " + (kitPvPProfile.isTimerOnScoreboard() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Visible"));
		lore.add(CC_SOUP.translate("&7 " + (!kitPvPProfile.isTimerOnScoreboard() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&c " : "") + "Not Visible"));
		lore.add("");
		lore.add(CC_SOUP.translate("&c&lNOTE: &eThis setting excludes the LunarClient \"Cooldowns\" mod."));
		lore.add(CC_SOUP.translate("&7It will still appear."));
		return lore;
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
		Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());
		kitPvPProfile.setTimerOnScoreboard(!kitPvPProfile.isTimerOnScoreboard());
		kitPvPProfile.save();
	}

}
