package gg.kitpvp.kitpvp.profile.tasks;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.profile.Profile;

import org.bukkit.entity.Player;

public class RemovePlayerTask implements Runnable {

    private Player player;

    public RemovePlayerTask(Player player) {
        this.player = player;
    }

    @Override
    public void run() {

        Profile profile = Profile.getByUuid(player.getUniqueId());

        if (profile != null) {
        	profile.setGlobalElo(KitsPlugin.getInstance().getProfileHandler().getGlobalElo(profile, false));
            profile.save();
            Profile.getProfiles().remove(profile);
        }

    }
}
