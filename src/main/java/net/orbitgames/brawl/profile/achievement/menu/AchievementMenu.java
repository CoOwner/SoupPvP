package net.orbitgames.brawl.profile.achievement.menu;

import net.orbitgames.brawl.profile.achievement.ProfileAchievement;
import net.orbitgames.brawl.profile.achievement.ProfileAchievementType;
import net.orbitgames.brawl.profile.achievement.menu.buttons.AchievementButton;
import net.orbitgames.brawl.profile.Profile;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.pagination.PaginatedMenu;

import java.util.HashMap;
import java.util.Map;

public class AchievementMenu extends PaginatedMenu {
	{
		setAutoUpdate(true);
	}
	
	@Override
	public String getPrePaginatedTitle(Player player) {
		return CC.B_AQUA + "Achievements";
	}

	@Override
	public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int i = 0;
        Profile profile = Profile.getByUuid(player.getUniqueId());
        for(ProfileAchievement achievement : profile.getAchievements()) {
        	buttons.put(i++, new AchievementButton(achievement.getType()));
        }
        for(ProfileAchievementType achievement: ProfileAchievementType.values()) {
        	if(profile.getAchievementByType(achievement) == null) {
        		buttons.put(i++, new AchievementButton(achievement));
        	}
        }

        return buttons;
	}

}
