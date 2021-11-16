package gg.kitpvp.kitpvp.profile.achievement.menu.buttons;

import com.google.common.base.Strings;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.profile.achievement.ProfileAchievementType;
import gg.kitpvp.kitpvp.util.ItemBuilder;
import lombok.AllArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.util.TimeUtils;

import java.util.Date;
import java.util.List;

@AllArgsConstructor
public class AchievementButton extends Button {

    private ProfileAchievementType achievement;

    @Override
    public String getName(Player player) {
    	Profile profile = Profile.getByUuid(player.getUniqueId());
    	return (profile.getAchievementByType(achievement) != null ? ChatColor.GREEN : ChatColor.RED) + achievement.getName();
    }

    @Override
    public List<String> getDescription(Player player) {
    	Profile profile = Profile.getByUuid(player.getUniqueId());
        List<String> data = ItemBuilder.wrap(achievement.getDescription(), ChatColor.GRAY.toString());
        data.add(0, ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        data.add("");
        if(profile.getAchievementByType(achievement) != null) {
        	Date date = new Date(profile.getAchievementByType(achievement).getCreatedAt());
        	data.add(ChatColor.GREEN + "Unlocked At " + ChatColor.BOLD + TimeUtils.formatIntoCalendarString(date));
        } else {
        	data.add(ChatColor.RED + "You have not unlocked this achievement.");
        }
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));

        return data;
    }
    

    @Override
    public Material getMaterial(Player player) {
    	Profile profile = Profile.getByUuid(player.getUniqueId());
    	return (profile.getAchievementByType(achievement) != null ? Material.DIAMOND : Material.EMERALD);
    }

    @Override
    public byte getDamageValue(Player player) {
        return 0;
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {
    
    }
}
