package net.orbitgames.brawl.listener;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
//import com.lunarclient.bukkitapi.LunarClientAPI;
//import com.lunarclient.bukkitapi.object.LCCooldown;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.kit.Kit;
import net.orbitgames.brawl.leaderboards.StatSlot;
import org.bukkit.block.BlockFace;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.match.Match;
import net.orbitgames.brawl.match.MatchState;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.region.RegionUtil;
import net.orbitgames.brawl.region.Tag;
import net.orbitgames.brawl.timers.PlayerTimer;
import net.orbitgames.brawl.timers.Timer;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.NumbersFormat;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.*;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import net.orbitgames.brawl.util.XPBarTimer;
import net.orbitgames.pivot.PivotConstants;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.pivot.util.TimeUtil;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class PVPListener implements Listener {

    private final Map<UUID, List<DeathData>> killDatas = Maps.newHashMap();

	@EventHandler
	public void onPlayerMove(PlayerMoveEvent event) {
		Player player = event.getPlayer();
		if (player instanceof Player) {
			if((event.getTo().getBlock().getRelative(0, -1, 0).getType() == Material.IRON_BLOCK && event.getTo().getBlock().getType() == Material.IRON_PLATE) && !(event.getFrom().getBlock().getRelative(0, -1, 0).getType() == Material.IRON_BLOCK && event.getFrom().getBlock().getType() == Material.IRON_PLATE)) {
				player.setVelocity(player.getLocation().getDirection().multiply(4.5));
				player.setVelocity(new Vector(player.getVelocity().getX(), 1.0, player.getVelocity().getZ()));
				player.playSound(player.getLocation(), Sound.PISTON_EXTEND, 10.0f, 1.0f);	
			}

            if (event.getTo().getBlock().getRelative(BlockFace.SELF).getType() == Material.GOLD_PLATE) {
                player.setVelocity(player.getLocation().getDirection().multiply(1.5));
                player.setVelocity(new Vector(player.getVelocity().getX(), 2.5, player.getVelocity().getZ()));
            }
		}
	}
	
	
	@EventHandler
	public void onRespawn(PlayerRespawnEvent event) {
		  Match match = Brawl.getInstance().getMatchHandler().getMatch(event.getPlayer());
		  Game game = Brawl.getInstance().getGameHandler().getActiveGame();
		  if(game != null && game.getPlayers(GamePlayerState.ALIVE).contains(event.getPlayer().getUniqueId())) {
			  event.setRespawnLocation(game.getLocation());
		  } else if(match != null) {
			  event.setRespawnLocation(Brawl.getInstance().getProfileHandler().chooseDuelSpawnLocation());
		  }
		 
	}
	
    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();
        if (projectile instanceof EnderPearl) {
            EnderPearl enderPearl = (EnderPearl) projectile;
            ProjectileSource source = enderPearl.getShooter();
            if (source instanceof Player) {
                Player shooter = (Player) source;
                if(Timer.hasTimer(shooter, "Enderpearl")) {
                	shooter.sendMessage(ChatColor.RED + "Your enderpearls are locked for " + ChatColor.BOLD + TimeUtil.niceTime(Timer.getRemaining(shooter.getUniqueId(), "Enderpearl"), true) + ChatColor.RED + " seconds");
                	event.setCancelled(true);
                	shooter.updateInventory();
                	return;
                }
                Timer.addTimer(shooter, "Enderpearl", TimeUnit.SECONDS.toMillis(16), false);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if (event.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL) {
            if (Tag.SPAWN.isTagged(event.getTo()) && !Tag.SPAWN.isTagged(event.getFrom())) {
                Player player = event.getPlayer();
                player.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "Invalid Pearl! " + ChatColor.YELLOW + "You cannot Enderpearl into spawn!");
                player.getInventory().addItem(new ItemStack(Material.ENDER_PEARL, 1));
                player.updateInventory();
                event.setCancelled(true);
            }
        }
    }
    
	@EventHandler
	public void onEntityDamage(EntityDamageEvent event) {
        boolean inSpawn = RegionUtil.inSpawn(event.getEntity().getLocation());
        Game game = Brawl.getInstance().getGameHandler().getActiveGame();

        if (inSpawn) {
            event.setCancelled(true);
            return;
        }

        if (event.getCause() == DamageCause.FALL && !event.getEntity().hasMetadata("JumpDamage") && game.isNofalldamage()) {
            event.setCancelled(true);
        }

        if (event.getCause() == DamageCause.FALL && event.getEntity().hasMetadata("JumpDamage")) {
            event.setCancelled(true);
            event.getEntity().removeMetadata("JumpDamage", Brawl.getInstance());
        }
	}
	
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player dead = event.getEntity();
        Player killer = dead.getKiller();

        dead.setExp(0.0F);
        dead.setLevel(0);
        event.setDroppedExp(0);
        XPBarTimer.remove(dead.getPlayer());

        event.setDeathMessage(null);

        dead.setVelocity(new Vector(0, 0, 0));

        Profile pd = Profile.getByUuid(dead.getUniqueId());

        Match match = Brawl.getInstance().getMatchHandler().getMatch(dead);

        GameHandler gH = Brawl.getInstance().getGameHandler();
        Game game = gH.getActiveGame();
        int i = 0;

        if (game != null && game.getPlayers(GamePlayerState.ALIVE).contains(dead.getUniqueId()) || match != null) {
            dead.setHealth(20);
            dead.setVelocity(dead.getVelocity().add(new Vector(-0.25, 0.3, -0.25)));
            if (game != null && game.getPlayers(GamePlayerState.ALIVE).contains(dead.getUniqueId())) {
                pd.setSelectedKit(null);
                pd.setDuelMode(false);
                pd.setSpawnProt(false);
                event.getDrops().clear();
                event.setDroppedExp(0);
            }
        } else {
            for (ItemStack it : event.getDrops()) {
                Item item = dead.getWorld().dropItem(dead.getLocation().add(ThreadLocalRandom.current().nextInt(2) - 1, 0, ThreadLocalRandom.current().nextInt(2) - 1), it);
                i++;
                Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
                    item.remove();
                }, 5L + (4 * i));
            }
        }

        event.getDrops().clear();
        Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
            if (dead.isDead()) {
                dead.spigot().respawn();
            }
        }, 1L);

        if (match == null) {
            for (ItemStack it : event.getDrops()) {
                Item item = dead.getWorld().dropItem(dead.getLocation().add(ThreadLocalRandom.current().nextInt(2) - 1, 0, ThreadLocalRandom.current().nextInt(2) - 1), it);
                i++;
                Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), item::remove, 5L + (4L * i));
            }
        } else {

            dead.setHealth(20);
            dead.setVelocity(dead.getVelocity().add(new Vector(-0.3, 0.3, -0.3)));
        }
        event.getDrops().clear();
        if (game != null && game.getPlayers(GamePlayerState.ALIVE).contains(dead.getUniqueId())) {
            dead.setHealth(20);
            dead.setVelocity(dead.getVelocity().add(new Vector(-0.3, 0.3, -0.3)));
            pd.setSelectedKit(null);
            pd.setDuelMode(false);
            pd.setSpawnProt(false);
        } else {
            Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
                dead.spigot().respawn();
            }, 1L);
        }


        if (match != null) {
            match.eliminated(dead);
        } else if (game != null && game.getPlayers(GamePlayerState.ALIVE).contains(dead.getUniqueId())) {
            if (game.isEliminateOnDeath()) {
                game.eliminate(dead.getUniqueId());
            }
        } else {

            Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
                if (dead.isOnline()) {
                    Brawl.getInstance().getProfileHandler().respawn(dead);
                }

            }, 2L);

            pd.getStats().inc(StatSlot.DEATHS);

            //Remove timers on player after death.
            if (PlayerTimer.isOnCooldown("pvpTag", dead)) {
                PlayerTimer.removeCooldown("pvpTag", dead);
//                LunarClientAPI.getInstance().clearCooldown(dead, new LCCooldown("pvpTag", 0L, TimeUnit.MICROSECONDS, Material.NAME_TAG));
            }

            if (PlayerTimer.isOnCooldown("enderpearl", dead)) {
                PlayerTimer.removeCooldown("enderpearl", dead);
//                LunarClientAPI.getInstance().clearCooldown(dead, new LCCooldown("enderpearl", 0L, TimeUnit.MICROSECONDS, Material.NAME_TAG));
            }

            // You shouldn't have a cooldown for any of your kits once you die. - C0an.
            Timer.timerPlayersMap.remove(dead.getUniqueId());
//            LunarClientAPI.getInstance().clearCooldown(dead, new LCCooldown("enderpearl", 0L, TimeUnit.MICROSECONDS, Material.WATER));

            if (killer != null && killer != dead) {
                pd.applyAssists(killer, 5); //gives the assist.

                if(killer.getPassenger() != null && killer.getPassenger().getUniqueId().equals(dead.getUniqueId())) {
                    killer.setPassenger(null);
                    killer.eject();
                }

                if (killer.getAddress().getAddress().getHostAddress().equals(dead.getAddress().getAddress().getHostAddress())) {
                    killer.sendMessage(CC_SOUP.translate("&c&lBoosting! &eYou've killed a player on the same &6IP address as you&e."));

                    System.out.println("Skipped kill! player:" + dead.getName()
                            + ", killer:" + killer.getName()
                            + ", same ip:" /*+ dead.getAddress().getAddress().getHostAddress()*/);

                    for (Player player2 : Bukkit.getOnlinePlayers()) {
                        if (player2.hasPermission(PivotConstants.STAFF_PERMISSION)) {
                            player2.sendMessage(CC.B_RED + "Boosting! " + dead.getDisplayName() + ' ' + CC.YELLOW + "is potentially boosting, the player has died to " + killer.getDisplayName() + CC.YELLOW + " and they're on the same IP Address.");
                            player2.sendMessage(CC.I_GRAY + "Do not rely on these, still watch the players to get more context.");
                        }
                    }
                    return;
                }

                this.killDatas.putIfAbsent(killer.getUniqueId(), Lists.newArrayList());

                List<DeathData> deathDatas = this.killDatas.get(killer.getUniqueId());


                DeathData deathData = deathDatas.stream()
                        .filter(data -> data.uuid.equals(dead.getUniqueId()))
                        .findFirst()
                        .orElse(null);


                if (deathData != null) {
                    if (++deathData.count >= 5) {
                        if (System.currentTimeMillis() < deathData.lastDeath) {
                            killer.sendMessage(CC_SOUP.translate("&c&lWarning! &eYou have killed &4" + dead.getName() + " &e" + deathData.count + " times in a row. No statistics were changed."));

                            System.out.println("Skipped kill! player:" + dead.getName()
                                    + ", killer:" + killer.getName()
                                    + ", time:" + DurationFormatUtils.formatDurationWords(deathData.lastDeath - System.currentTimeMillis(), true, true));

                            for (Player player2 : Bukkit.getOnlinePlayers()) {
                                if (player2.hasPermission(PivotConstants.STAFF_PERMISSION)) {
                                    player2.sendMessage(CC.B_RED + "Boosting! " + dead.getDisplayName() + ' ' + CC.YELLOW + "is potentially boosting, the player has died to " + killer.getDisplayName() + CC.YELLOW + ' ' + deathData.count + " times.");
                                    player2.sendMessage(CC.I_GRAY + "Do not rely on these, still watch the players to get more context.");
                                }
                            }

                            return;
                        }

                        deathData.count = 1;
                        deathData.lastDeath = System.currentTimeMillis() + DeathData.TIME;
                    }
                } else {
                    deathDatas.add(new DeathData(dead.getUniqueId()));
                }

                Brawl.getInstance().getProfileHandler().kill(killer, dead);

                Profile profile = Profile.getByUuid(killer.getUniqueId());

                if (pd.getStats().get(StatSlot.CURRENT_STREAK) >= 15)
                    Bukkit.broadcastMessage(CC_SOUP.translate(killer.getDisplayName() + " &ehas ended " + dead.getDisplayName() + "&e's killstreak of &d" + (int) pd.getStats().get(StatSlot.CURRENT_STREAK) + ChatColor.YELLOW + '!'));


//                dead.sendMessage(ChatColor.YELLOW + "You have been killed by " + killer.getDisplayName() + ChatColor.YELLOW + " using kit " + ChatColor.GOLD + (profile.getSelectedKit() == null ? "None" : profile.getSelectedKit().getName()) + ChatColor.GOLD + ".");
            }

            pd.getStats().set(StatSlot.CURRENT_STREAK, 0);

            Kit selectedKit = pd.getSelectedKit();
            if (selectedKit != null) {
                if(killer != null) {
                    Profile profile = Profile.getByUuid(killer.getUniqueId());
                    dead.sendMessage(CC_SOUP.translate("&cYou have been killed by " + killer.getDisplayName() + " &c[" + NumbersFormat.HEALTH_FORMAT.format((killer).getHealth()) + "&c❤] using &f" + profile.getSelectedKit().getName() + "&c kit."));
                }

                pd.getStats().getKitStats(selectedKit).setDeaths(pd.getStats().getKitStats(selectedKit).getDeaths() + 1);
                pd.setSelectedKit(null);
            }


        }
        pd.save();


    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDropItemEvent(PlayerDropItemEvent e) {
        Material type = e.getItemDrop().getItemStack().getType();
        if (type == Material.BOWL || type == Material.GLASS_BOTTLE) {
//            e.getItemDrop().remove();
            new BukkitRunnable() {
                @Override
                public void run() {
                    for (int i = 0; i < 4; ++i) {
                        e.getItemDrop().remove();
                    }
                }
//            }.runTaskLater(Brawl.getInstance(), 2L);
            }.runTaskLater(Brawl.getInstance(), 2L);
        } else if (type == Material.MUSHROOM_SOUP || type == Material.TRIPWIRE_HOOK) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    for (int i = 0; i < 4; ++i) {
                        e.getItemDrop().remove();
                    }
                }
            }.runTaskLater(Brawl.getInstance(), 250L);
        } else if(type.name().endsWith("_HELMET") || type.name().endsWith("_CHESTPLATE") || type.name().endsWith("_LEGGINGS") || type.name().endsWith("_BOOTS")) {
            e.getItemDrop().remove();
        } else {
            e.setCancelled(true);
        }
    }


    @EventHandler
    public void onItemPickup(PlayerPickupItemEvent e) {
        Material type = e.getItem().getItemStack().getType();
        Profile pd = Profile.getByPlayer(e.getPlayer());

        if (pd.getSelectedKit() != null && (pd.getSelectedKit().getName().equalsIgnoreCase("Barbarian") || pd.getSelectedKit().getName().equalsIgnoreCase("Tank"))) {
            if (type != Material.MUSHROOM_SOUP) {
                e.setCancelled(true);
            }
        }

        if (type == Material.MUSHROOM_SOUP
                || type.name().endsWith("_HELMET")
                || type.name().endsWith("_BOOTS") || type == Material.TRIPWIRE_HOOK) {
            return;
        }

        e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamagePercentage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player) {
            Player damaged = (Player) e.getEntity();
            Profile pd = Profile.getByPlayer(damaged);

            if (pd.isInMatch() && Brawl.getInstance().getMatchHandler().getMatch(damaged).getState() != MatchState.FIGHTING) {
                e.setCancelled(true);
                return;
            }

            if (Tag.SPAWN.isTagged(damaged.getLocation())) {
                e.setCancelled(true);
                return;
            }


            Player damager = null;

            if (e instanceof EntityDamageByEntityEvent) {
                EntityDamageByEntityEvent event = (EntityDamageByEntityEvent) e;
                if (event.getDamager() instanceof Player) {
                    damager = (Player) event.getDamager();

                } else if (event.getDamager() instanceof Projectile) {
                    if (!(((Projectile) event.getDamager()).getShooter() instanceof Player)) {
                        return;
                    }
                    damager = ((Player) ((Projectile) event.getDamager()).getShooter());
                }

                if (damager == damaged) {
                    return;
                }

            }
            pd.damagedBy(damager, e.getDamage());
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {

        if (event.getEntity() instanceof Player) {

            if (event.isCancelled()) {
                return;
            }

            Player player = (Player) event.getEntity();
            Profile pd = Profile.getByPlayer(player);

            if (pd.isWarping()) {
                pd.cancelWarp();
            }

            Player damager;

            if (event.getDamager() instanceof Player) {
                damager = (Player) event.getDamager();


            } else if (event.getDamager() instanceof Projectile) {
                if (!(((Projectile) event.getDamager()).getShooter() instanceof Player)) {
                    return;
                }
                damager = ((Player) ((Projectile) event.getDamager()).getShooter());

                if (damager == player) {
                    Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
                        player.setVelocity(new Vector(0, 0, 0));
                    }, 1L);
                }
            } else {
                return;
            }
            if (damager == player) {
                return;
            }

            Profile damagerData = Profile.getByPlayer(damager);


            
            if (pd.isSpawnProt()) {
                damager.sendMessage(ChatColor.WHITE + player.getDisplayName() + ChatColor.RED + " is inside of spawn!");
                event.setCancelled(true);
            } else if (damagerData.isSpawnProt()) {
                damager.sendMessage(ChatColor.RED + "You have spawn protection!");
                event.setCancelled(true);
            }

        }

    }

    @EventHandler
    public void onPotionSplash(PotionSplashEvent event) {

        Player shooter = (Player) event.getPotion().getShooter();

        Iterator<LivingEntity> iter = event.getAffectedEntities().iterator();

        while (iter.hasNext()) {
            LivingEntity ent = iter.next();

            if (ent instanceof Player) {
                Player player = (Player) ent;
                Profile pd = Profile.getByPlayer(player);
                Profile shooterData = Profile.getByPlayer(shooter);

                if (!pd.isSpawnProt()) {

                    if (shooterData.isSpawnProt()) {
                        shooterData.setSpawnProt(false);
                        shooter.sendMessage(ChatColor.YELLOW + "Your safety has been removed");
                    }
                }
            }

        }

    }

    @EventHandler
    public void onDamage(EntityDamageEvent entity) {
        if (entity.getEntity() instanceof Player) {
            Player player = (Player) entity.getEntity();
            Profile pd = Profile.getByPlayer(player);

            if (pd.isSpawnProt()) {
                entity.setCancelled(true);
                return;
            }
        }
    }

    @RequiredArgsConstructor
    private static class DeathData {

        private static final long TIME = TimeUnit.MINUTES.toMillis(5L);

        private final UUID uuid;

        private int count = 1;
        private long lastDeath = System.currentTimeMillis() + TIME;
    }
}
