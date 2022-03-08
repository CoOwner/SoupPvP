package net.orbitgames.brawl.listener;

import net.orbitgames.brawl.Brawl;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Horse;
import org.bukkit.event.block.*;
import org.bukkit.event.vehicle.VehicleExitEvent;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.games.GameState;
import net.orbitgames.brawl.match.Match;
import net.orbitgames.brawl.profile.Profile;

import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.EnumSet;

public class ProtectListener implements Listener {

    private static final EnumSet<Material> DISALLOWED_MATERIALS = EnumSet.of(
            Material.WHEAT, Material.SOIL, Material.MELON_SEEDS
    );

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() == Action.PHYSICAL && DISALLOWED_MATERIALS.contains(event.getClickedBlock().getType())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onArrowStrike(ProjectileHitEvent event) {
        if (event.getEntity() instanceof Arrow) {
            event.getEntity().remove();
        }
    }

    @EventHandler
    public void preventMobSpawn(CreatureSpawnEvent event) {
        if (event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.SPAWNER_EGG && event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.CUSTOM) {
            event.setCancelled(true);
        }
    }


    @EventHandler
    public void onBlockFromTo(BlockFromToEvent event) {
      int id = event.getBlock().getTypeId();
      if(id == 8 || id == 9) {
        event.setCancelled(true);
      }
    }
    

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Profile pd = Profile.getByPlayer(event.getPlayer());
    	Game game = Brawl.getInstance().getGameHandler().getActiveGame();

    	Player player = event.getPlayer();

        if (player.hasMetadata("build") || game != null && game.getPlayers(GamePlayerState.ALIVE).contains(event.getPlayer().getUniqueId()) && game.getState() == GameState.STARTED)
            return;

        if (event.getClickedBlock() != null && player.hasMetadata("build")) {
        
            if (event.getItem() != null && (event.getItem().getType() == Material.CHEST || event.getItem().getType() == Material.TRAPPED_CHEST)) {

            	event.setUseInteractedBlock(Event.Result.DENY);
                event.setUseItemInHand(Event.Result.DENY);
                event.setCancelled(true);
                event.getPlayer().updateInventory();
            }

            return;
        }
    }

        @EventHandler
        public void craftItem(PrepareItemCraftEvent event) {
            if(event.getView().getPlayer() instanceof Player) {
                Player player = (Player) event.getView().getPlayer();
                Match match = Brawl.getInstance().getMatchHandler().getMatch(player);
                if(match != null && match.contains(player)) return;
                event.getInventory().setResult(new ItemStack(Material.AIR));
            }
        }
    @EventHandler
    public void onEntityRegainHealth(EntityRegainHealthEvent e) {
    	if(e.getEntity() instanceof Player) {
    		Match match = Brawl.getInstance().getMatchHandler().getMatch(((Player)e.getEntity()));
    		if(match != null && match.contains(((Player)e.getEntity())) && !match.getKitType().isSoup() && !match.getKitType().isSumo()) return;
    	}
        if (e.getRegainReason() != EntityRegainHealthEvent.RegainReason.MAGIC
                && e.getRegainReason() != EntityRegainHealthEvent.RegainReason.MAGIC_REGEN
                && e.getRegainReason() != EntityRegainHealthEvent.RegainReason.REGEN) 
            e.setCancelled(true);
    }

    @EventHandler
    public void onBlockBreak(BlockPlaceEvent event) {
    	Profile pd = Profile.getByPlayer(event.getPlayer());
 		Game game = Brawl.getInstance().getGameHandler().getActiveGame();

 		Player player = event.getPlayer();

 		if(game != null && game.isPlaceBlocks() && game.getBlocks().contains(event.getBlock().getType()) && game.getPlayers(GamePlayerState.ALIVE).contains(event.getPlayer().getUniqueId()) && game.getState() == GameState.STARTED) {
 			if(game.isLogBlocks()) {
 				game.getBlockData().put(event.getBlock().getLocation(), event.getBlock().getState());
 			}
 			return;
 		}
        if (event.getPlayer().hasPermission("build.access") && event.getPlayer().hasMetadata("build") && event.getPlayer().getGameMode() == GameMode.CREATIVE) {
            return;
        }
        
        event.setBuild(false);
        event.setCancelled(true);


    }

    @EventHandler
    public void onHangingBreakByEntity(HangingBreakByEntityEvent event) {
        if (!(event.getRemover() instanceof Player)) {
            return;
        }

        Profile pd = Profile.getByPlayer((Player) event.getRemover());

        if (!event.getRemover().hasMetadata("build")) {

            event.setCancelled(true);
            return;
        }
    }

    @EventHandler
    public void onVehicleExitEvent(VehicleExitEvent event) {
        if (event.getVehicle() instanceof Horse) {
            Horse horse = (Horse) event.getVehicle();
            if (horse.getPassenger() instanceof Player) {
                Player player = (Player) horse.getPassenger();
                player.sendMessage(ChatColor.RED + "Your horse has been removed as you have left it.");
                horse.remove();
            }
        }
    }


    @EventHandler
    public void onPlayerInteractEntityEvent(PlayerInteractEntityEvent event) {
        if (event.getRightClicked().getType() != EntityType.ITEM_FRAME) {
            return;
        }
        Profile pd = Profile.getByPlayer(event.getPlayer());

        Player player = event.getPlayer();

        if (player.hasMetadata("build")) {
            return;
        }
        event.setCancelled(true);
    }


    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) || event.getEntity().getType() != EntityType.ITEM_FRAME) {
            return;
        }


        event.setCancelled(true);
    }


    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {

    	Profile pd = Profile.getByPlayer(event.getPlayer());
    	Game game = Brawl.getInstance().getGameHandler().getActiveGame();

    	Player player = event.getPlayer();

    	 if(game != null && game.isBreakBlocks() && game.getBlocks().contains(event.getBlock().getType()) && game.getPlayers(GamePlayerState.ALIVE).contains(event.getPlayer().getUniqueId()) && game.getState() == GameState.STARTED) {
  			if(game.isLogBlocks()) {
  				game.getBlockData().put(event.getBlock().getLocation(), event.getBlock().getState());
  			}
  			if(game.isPickupDrops()) {
  				for(ItemStack item : event.getBlock().getDrops()) {
  					event.getPlayer().getInventory().addItem(item);
  				}
  				event.setExpToDrop(0);
  				event.setCancelled(true);
  				event.getBlock().setType(Material.AIR);
  			}
  			return;
  		}
        if (event.getPlayer().hasPermission("build.access") && event.getPlayer().hasMetadata("build") && event.getPlayer().getGameMode() == GameMode.CREATIVE) {
            return;
        }
        
        
        event.setCancelled(true);


    }


    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().clear();
    }

    @EventHandler
    public void onBlockFade(BlockFadeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onBlockBurn(BlockBurnEvent event) {
        event.setCancelled(true);
    }


}
