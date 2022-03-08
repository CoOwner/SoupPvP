package net.orbitgames.brawl.settings.buttons;

import com.google.common.collect.Lists;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.CC_SOUP;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.spartan.menu.Button;

import java.util.List;

public class TimerOnScoreboardButton extends Button {

	@Override
	public String getName(Player player) {
		return ChatColor.GOLD + "Timer on Scoreboard";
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
//		lore.add(CC_SOUP.translate("&7It will still appear."));
		return lore;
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
		Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());
		kitPvPProfile.setTimerOnScoreboard(!kitPvPProfile.isTimerOnScoreboard());
		kitPvPProfile.save();
	}

}
