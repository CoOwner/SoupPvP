package net.orbitgames.brawl.profile.tasks;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.profile.Profile;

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
        	profile.setGlobalElo(Brawl.getInstance().getProfileHandler().getGlobalElo(profile, false));
            profile.save();
            Profile.getProfiles().remove(profile);
        }

    }
}
