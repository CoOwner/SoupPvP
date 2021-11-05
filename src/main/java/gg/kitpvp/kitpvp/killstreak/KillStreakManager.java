package gg.kitpvp.kitpvp.killstreak;

import com.google.common.collect.Maps;
import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.killstreak.impl.*;
import lombok.Getter;
import org.bukkit.event.Listener;

import java.util.Map;

public class KillStreakManager {

    private final KitsPlugin plugin;

    @Getter
    private final Map<Integer, KillStreak> killStreaks;

    public KillStreakManager(KitsPlugin plugin) {
        this.plugin = plugin;
        this.killStreaks = Maps.newHashMap();

        this.registerKillStreaks(
                new FullRepairKillStreak(), new RegionVKillStreak(), new GappleKillStreak(),
                new AttackDogsKillStreak(), new MushroomCowKillStreak(), new EggStrikeKillStreak(),
                new Speed3KillStreak(), new GrandmaStewKillStreak(), new SnowBombsKillStreak(),
                new WitherBowKillStreak(), new NukeKillStreak()
        );
    }

    private void registerKillStreaks(KillStreak... streaks) {
        for(KillStreak streak : streaks) {
            this.killStreaks.put(streak.getStreak(), streak);

            if(streak instanceof Listener) {
                this.plugin.getServer().getPluginManager().registerEvents((Listener) streak, this.plugin);
            }

            streak.onEnable();
        }
    }

    public KillStreak getKillStreak(int streak) {
        return this.killStreaks.get(streak);
    }
}
