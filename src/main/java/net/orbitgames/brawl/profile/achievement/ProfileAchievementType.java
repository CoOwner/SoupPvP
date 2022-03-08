package net.orbitgames.brawl.profile.achievement;

import net.orbitgames.brawl.profile.RewardType;
import lombok.Getter;
import org.bukkit.Bukkit;

import java.util.UUID;

public enum ProfileAchievementType {

    JOINED_SERVER("Join Server", "sign-in", "Join for the first time",RewardType.MONEY, 250),
    DOMINATION("Domination", "domination", "Reach a 10 player kill streak", RewardType.BASIC_KEY, 1),
    MARKSMAN("Marksman", "marks-man","Kill 15 players with a bow", RewardType.BASIC_KEY, 1),
    BRAMMKINDS_SON("Brammkinds son", "bammkinds-son" , "Eat one million soups.", RewardType.MONEY, 1),
    CHAMPION("Champion", "champion","Win an events", RewardType.BASIC_KEY, 1),
    CRIMINAL("Criminal", "criminal","Kill 500 Players", RewardType.BASIC_KEY, 1),
    EXECUTIONER("Executioner", "executioner", "Kill 5000 Players", RewardType.BASIC_KEY, 1),
    GENERAL_KITPVP("General of KitPvP", "general-kitpvp","Reach a Killstreak of 200", RewardType.BASIC_KEY, 1),
    MURDERER("Murderer", "murderer","Kill 1000 Players", RewardType.MONEY, 1500),
    NEWCOMER("Newcomer", "new-comer","Eat 50,000 soups", RewardType.BASIC_KEY, 1),
    OFFICER("Officer", "officer","Reach a Killstreak of 100", RewardType.BASIC_KEY, 1),
    ORIGINAL_SOUPER("Original souper", "souper","Eat 500,000 soups", RewardType.BASIC_KEY, 500),
    REGULAR("Learner", "regular","Eat 200.000 soups", RewardType.MONEY, 750),
    SLAUGHTERER("Slaughterer", "slaughtered","Kill 8000 players", RewardType.BASIC_KEY, 1),
    SOLDIER("Soldier", "soldier","Reach a Killstreak of 50", RewardType.BASIC_KEY, 1),
    KILL_HOWDYFAM("Kill " + Bukkit.getOfflinePlayer(UUID.fromString("43654ea3-05d3-4268-96bf-dc9374e6b803")).getName(), "kill-howdyfam", "You must kill an Owner called " + Bukkit.getOfflinePlayer(UUID.fromString("43654ea3-05d3-4268-96bf-dc9374e6b803")).getName(), RewardType.MONEY, 500),
    HOSTER("Hoster", "hoster","Host an event", RewardType.MONEY, 300);
    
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
