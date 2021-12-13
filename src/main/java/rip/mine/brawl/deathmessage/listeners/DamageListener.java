package rip.mine.brawl.deathmessage.listeners;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.deathmessage.DeathMessageHandler;
import rip.mine.brawl.deathmessage.event.CustomPlayerDamageEvent;
import rip.mine.brawl.deathmessage.objects.Damage;
import rip.mine.brawl.deathmessage.objects.PlayerDamage;
import rip.mine.brawl.deathmessage.util.UnknownDamage;
import rip.mine.brawl.games.GamePlayerState;
import rip.mine.brawl.games.GameState;
import rip.mine.brawl.profile.Profile;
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

            Profile pd = Profile.getByPlayer(player);

            if (player.hasMetadata("VANISHED") || player.hasMetadata("invisible") || player.hasMetadata("hidden") || player.hasMetadata("ModMode")) {
                return;
            }

            if (pd.isDuelMode() || Brawl.getInstance().getGameHandler().getPlayers().contains(player.getUniqueId())) {

                return;
            }

            CustomPlayerDamageEvent customEvent = new CustomPlayerDamageEvent(event, new UnknownDamage(player.getName(), event.getDamage()));

            Brawl.getInstance().getServer().getPluginManager().callEvent(customEvent);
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
                Player killer = Brawl.getInstance().getServer().getPlayerExact(killerName);

                if (killer != null) {
                    ((CraftPlayer) event.getEntity()).getHandle().killer = ((CraftPlayer) killer).getHandle();
                }
            }

            deathMessage = deathCause.getDeathMessage();
        } else {
            deathMessage = new UnknownDamage(event.getEntity().getName(), 1).getDeathMessage();
        }

        Bukkit.getScheduler().scheduleAsyncDelayedTask(Brawl.getInstance(), () -> {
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
