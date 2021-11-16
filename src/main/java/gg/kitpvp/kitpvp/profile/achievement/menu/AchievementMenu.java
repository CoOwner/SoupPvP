package gg.kitpvp.kitpvp.profile.achievement.menu;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.profile.achievement.ProfileAchievement;
import gg.kitpvp.kitpvp.profile.achievement.ProfileAchievementType;
import gg.kitpvp.kitpvp.profile.achievement.menu.buttons.AchievementButton;
import org.bukkit.entity.Player;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.pagination.PaginatedMenu;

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
