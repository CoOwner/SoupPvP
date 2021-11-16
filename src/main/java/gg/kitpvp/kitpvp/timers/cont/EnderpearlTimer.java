package gg.kitpvp.kitpvp.timers.cont;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import gg.kitpvp.kitpvp.timers.PlayerTimer;
import gg.kitpvp.kitpvp.timers.Timer;
import gg.kitpvp.kitpvp.util.CC_SOUP;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import rip.mine.pivot.util.TimeUtil;

import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 05/04/2020
 * Time: 23:39
 */
public class EnderpearlTimer implements Listener {

    @EventHandler
    public void onEnderpearl(PlayerInteractEvent e) {
        Player p = e.getPlayer();

        if (e.getItem() != null && e.getItem().getType() == Material.ENDER_PEARL) {
            if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
                e.setCancelled(true);
                return;
            }
            if (e.getAction() == Action.RIGHT_CLICK_AIR && p.getGameMode() != GameMode.CREATIVE) {
                if (PlayerTimer.isOnCooldown("enderpearl", p)) {
                    p.sendMessage(ChatColor.RED + "Your enderpearls are locked for" + ChatColor.BOLD + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerInt("enderpearl", p)) + ChatColor.RED + " seconds");
                    e.setCancelled(true);
                    return;
                }
                PlayerTimer.addCooldown("enderpearl", p, 16);
                LunarClientAPI.getInstance().sendCooldown(p, new LCCooldown("enderpearl", 16L, TimeUnit.SECONDS, Material.ENDER_PEARL));
            }
        }
    }
}
