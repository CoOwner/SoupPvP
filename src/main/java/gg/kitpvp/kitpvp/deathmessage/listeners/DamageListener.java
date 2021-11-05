package gg.kitpvp.kitpvp.deathmessage.listeners;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.deathmessage.DeathMessageHandler;
import gg.kitpvp.kitpvp.deathmessage.event.CustomPlayerDamageEvent;
import gg.kitpvp.kitpvp.deathmessage.objects.Damage;
import gg.kitpvp.kitpvp.deathmessage.objects.PlayerDamage;
import gg.kitpvp.kitpvp.deathmessage.util.UnknownDamage;
import gg.kitpvp.kitpvp.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class DamageListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if (player.hasMetadata("VANISHED") || player.hasMetadata("invisible") || player.hasMetadata("hidden") || player.hasMetadata("ModMode")) {
                return;
            }

            CustomPlayerDamageEvent customEvent = new CustomPlayerDamageEvent(event, new UnknownDamage(player.getName(), event.getDamage()));

            KitsPlugin.getInstance().getServer().getPluginManager().callEvent(customEvent);
            DeathMessageHandler.addDamage(player, customEvent.getTrackerDamage());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        DeathMessageHandler.clearDamage(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        List<Damage> record = DeathMessageHandler.getDamage(event.getEntity());

        event.setDeathMessage(null);

        String deathMessage;

        if (record != null) {
            Damage deathCause = record.get(record.size() - 1);

            if (deathCause instanceof PlayerDamage && deathCause.getTimeDifference() < TimeUnit.MINUTES.toMillis(1)) {
                String killerName = ((PlayerDamage) deathCause).getDamager();
                Player killer = KitsPlugin.getInstance().getServer().getPlayerExact(killerName);

                if (killer != null) {
                    ((CraftPlayer) event.getEntity()).getHandle().killer = ((CraftPlayer) killer).getHandle();
                }
            }

            deathMessage = deathCause.getDeathMessage();
        } else {
            deathMessage = new UnknownDamage(event.getEntity().getName(), 1).getDeathMessage();
        }

        Bukkit.getScheduler().scheduleAsyncDelayedTask(KitsPlugin.getInstance(), () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());
                if (kitPvPProfile.isDeathMessages()) {
                    player.sendMessage(deathMessage);
                }
            }
        });

        DeathMessageHandler.clearDamage(event.getEntity());
    }
}
