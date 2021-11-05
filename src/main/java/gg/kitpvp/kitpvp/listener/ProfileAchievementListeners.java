package gg.kitpvp.kitpvp.listener;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.profile.RewardType;
import gg.kitpvp.kitpvp.profile.achievement.ProfileAchievement;
import gg.kitpvp.kitpvp.profile.achievement.ProfileAchievementType;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class ProfileAchievementListeners implements Listener {

	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		Profile profile = Profile.getByUuid(player.getUniqueId());
		
		if(profile.getAchievementByType(ProfileAchievementType.JOINED_SERVER) == null) {
			addAchievement(player, profile, ProfileAchievementType.JOINED_SERVER);
		}
	}
	
	public void addAchievement(Player player, Profile profile, ProfileAchievementType type) {
		player.sendMessage(" ");
		player.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "ACHIEVEMENT COMPLATE!");
		player.sendMessage(ChatColor.GRAY + type.getDescription());
		player.sendMessage("");
		player.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD.toString() + "REWARD " + ChatColor.WHITE + type.getRewardAmount() + " " + type.getReward().getName());
		player.sendMessage(" ");
		profile.addAchievement(new ProfileAchievement(type));
		if(type.getReward() == RewardType.MONEY) {
			profile.setCoins(profile.getCoins() + type.getRewardAmount());
		}
	}
}
