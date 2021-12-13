package rip.mine.brawl.timers;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.timers.cont.EnderpearlTimer;
import rip.mine.brawl.timers.cont.PvPTagTimer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

/**
 * Created by Chris
 * Date: 05/04/2020
 * Time: 23:31
 */
public class TimerManager {

    private final Brawl plugin;

    public TimerManager(Brawl plugin) {
        this.plugin = plugin;

        this.registerTimers();
    }

    private void registerTimers() {
        PlayerTimer.createCooldown("pvpTag");
        PlayerTimer.createCooldown("enderpearl");

        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(new PvPTagTimer(), plugin);
        pm.registerEvents(new EnderpearlTimer(), plugin);
    }
}
