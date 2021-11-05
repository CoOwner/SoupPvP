package gg.kitpvp.kitpvp.profile.achievement;

import gg.kitpvp.kitpvp.profile.RewardType;
import lombok.Getter;

public enum ProfileAchievementType {
	
	JOINED_SERVER("Join Server", "sign-in", "Join for the first time", RewardType.MONEY, 150);
    
    @Getter private final String name;
    @Getter private final String icon;
    @Getter private final String description;
    @Getter private final RewardType reward;
    @Getter private final Integer rewardAmount;

    ProfileAchievementType(String name, String icon, String description, RewardType reward, Integer rewardAmount) {
        this.name = name;
        this.icon = icon;
        this.description = description;
        this.reward = reward;
        this.rewardAmount = rewardAmount;
    }
}
