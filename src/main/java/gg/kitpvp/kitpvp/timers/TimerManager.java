package gg.kitpvp.kitpvp.timers;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.timers.cont.EnderpearlTimer;
import gg.kitpvp.kitpvp.timers.cont.PvPTagTimer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

/**
 * Created by Chris
 * Date: 05/04/2020
 * Time: 23:31
 */
public class TimerManager {

    private final KitsPlugin plugin;

    public TimerManager(KitsPlugin plugin) {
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
