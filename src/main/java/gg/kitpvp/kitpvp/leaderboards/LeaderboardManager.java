package gg.kitpvp.kitpvp.leaderboards;

import gg.kitpvp.kitpvp.KitsPlugin;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Created by Chris
 * Date: 17/04/2020
 * Time: 23:03
 */
public class LeaderboardManager {

    private final KitsPlugin plugin;

    public LeaderboardManager(KitsPlugin plugin) {
        this.plugin = plugin;

        this.initLeaderboardHolograms();
    }

    private void initLeaderboardHolograms() {
        new BukkitRunnable() {
            @Override
            public void run() {
                plugin.getNpcHandler().update();
            }
        }.runTaskTimer(this.plugin, 0L, 20L * 60); // every 60 seconds
    }
}
