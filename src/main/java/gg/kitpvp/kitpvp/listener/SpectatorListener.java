package gg.kitpvp.kitpvp.listener;

import gg.kitpvp.kitpvp.KitsPlugin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class SpectatorListener implements Listener {

	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		new BukkitRunnable() {
			public void run() {
				for(Player player : Bukkit.getOnlinePlayers()) {
					if(player == null) continue;
					if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
						event.getPlayer().hidePlayer(player);
					}
				}
			}
		}.runTaskLater(KitsPlugin.getInstance(), 5L);
	}
	
	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		KitsPlugin.getInstance().getSpectatorHandler().removeSpectator(event.getPlayer().getUniqueId(), true);
		new BukkitRunnable() {
			public void run() {
				for(Player player : Bukkit.getOnlinePlayers()) {
					if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
						event.getPlayer().showPlayer(player);
						player.showPlayer(event.getPlayer());
					}
				}
			}
		}.runTaskLater(KitsPlugin.getInstance(), 5L);
	}
	
	@EventHandler
	public void pickupItems(PlayerPickupItemEvent event) {
		Player player = event.getPlayer();
		if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler
	public void dropItems(PlayerDropItemEvent event) {
		Player player = event.getPlayer();
		if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
			event.setCancelled(true);
		}
	}
	
	@EventHandler
	public void inventoryClick(InventoryClickEvent event) {
		if(event.getWhoClicked() instanceof Player) {
			Player player = (Player) event.getWhoClicked();
			if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
				event.setCancelled(true);
			}
		}
	}
	
	@EventHandler
	public void onPlayerSpectate(PlayerCommandPreprocessEvent event) {
		Player player = event.getPlayer();
		if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
			String split[] = event.getMessage().split(" ");
			if(split[0].equalsIgnoreCase("/spec")) return;
			if(player.isOp()) return;
			if(!KitsPlugin.getInstance().getConfig().getStringList("allowed-commands").contains(split[0].toLowerCase())) {
				event.setCancelled(true);
				player.sendMessage(ChatColor.RED + "You cannot execute commands while in spectator mode.");
				return;
			}
		}
	}
	
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerEmptyBucket(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerFillBucket(PlayerBucketFillEvent event) {
        Player player = event.getPlayer();
        if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPaintingBreakByEntity(HangingBreakByEntityEvent event) {
        if(event.getRemover() instanceof Player) {
            Player player = (Player) event.getRemover();
            if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
                event.setCancelled(true);
            }
        }
        if(event.getRemover() instanceof Projectile) {
            Projectile proj = (Projectile) event.getRemover();
            if(proj.getShooter() instanceof Player) {
                Player player = (Player) proj.getShooter();
                if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onItemRemoveFromItemFrame(EntityDamageByEntityEvent event) {
        Entity e = event.getEntity();
        if(e instanceof ItemFrame) {
            if(event.getDamager() instanceof Player) {
                Player player = (Player) event.getDamager();
                if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onPaintingPlace(HangingPlaceEvent event) {
        Player player = event.getPlayer();
        if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerInteractWithEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

	@EventHandler
	public void entityDamageByEntity(EntityDamageByEntityEvent event) {
		if(event.getDamager() instanceof Player) {
			Player player = (Player) event.getDamager();
			if(KitsPlugin.getInstance().getSpectatorHandler().inSpectator(player.getUniqueId())) {
				event.setCancelled(true);
			}
		}
	}
	
}
