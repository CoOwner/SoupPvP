package gg.kitpvp.kitpvp.listener;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.profile.stats.StatsMenu;
import gg.kitpvp.kitpvp.region.RegionUtil;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Created by Chris
 * Date: 20/09/2020
 * Time: 01:34
 */
public class NPCListeners implements Listener {

    private final KitsPlugin plugin;

    public NPCListeners(KitsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onNPCInteractEvent(NPCRightClickEvent event) {
        if (RegionUtil.inSpawn(event.getClicker())) {
            String name = event.getNPC().getName().toLowerCase();

            if (name.toLowerCase().contains(" kills")) {
                new StatsMenu(Profile.getByUuid(plugin.getNpcHandler().getFirstKills())).openMenu(event.getClicker());
            } else if (name.contains(" deaths")) {
                new StatsMenu(Profile.getByUuid(plugin.getNpcHandler().getFirstStreak())).openMenu(event.getClicker());
            } else if (name.contains(" elo")) {
                new StatsMenu(Profile.getByUuid(plugin.getNpcHandler().getFirstElo())).openMenu(event.getClicker());
            }
        }
    }

    /*
    @EventHandler
    public void onChunk(ChunkUnloadEvent event) {
        if (plugin.getNpcHandler().getTopKillsLoc() != null) {
            Location location = plugin.getNpcHandler().getTopKillsLoc();
            int x = location.getChunk().getX(), z = location.getChunk().getZ();
            if (event.getChunk().getX() == x && event.getChunk().getZ() == z) {
                event.setCancelled(true);
            }
        }
    }*/
}
