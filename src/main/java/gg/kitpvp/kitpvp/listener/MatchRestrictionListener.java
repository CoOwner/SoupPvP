package gg.kitpvp.kitpvp.listener;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.command.DuelCommand;
import gg.kitpvp.kitpvp.match.Match;
import gg.kitpvp.kitpvp.match.MatchState;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.region.Tag;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;

public class MatchRestrictionListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();

        if (KitsPlugin.getInstance().getMatchHandler().isInMatch(player)) {
        	String split[] = event.getMessage().split(" ");
			if(player.isOp()) return;
        	if(!(KitsPlugin.getInstance().getConfig().getStringList("allowed-commands").contains(split[0].toLowerCase())) ) {
				player.sendMessage(ChatColor.RED + "You may not execute commands while in a match!");
				event.setCancelled(true);
			}
        }
    }
    
    @EventHandler
    public void onPlayerAttack(EntityDamageByEntityEvent event) {
    	if(event.getDamager() instanceof Player) {
	    	Player player = (Player) event.getDamager();
	    	if(event.getDamager() instanceof Player) {
		    	Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(player);
		          
		    	if(match != null) {
		    		match.getTotalHits().put(player.getUniqueId(), (match.getTotalHits().get(player.getUniqueId()) != null ? match.getTotalHits().get(player.getUniqueId()) : 0) + 1);
		    	}
	    	}
    	}
    }
    
    @EventHandler
    public void onThrow(ProjectileLaunchEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player)) return;
        
        Player player = (Player) event.getEntity().getShooter();
        Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(player);
        if(match != null && match.contains(player)) {
        	Projectile entity = event.getEntity();
        	 for (Player p : Bukkit.getOnlinePlayers()) {
        		 if(match.contains(p) || match.getSpectators().contains(p)) continue;
        		 KitsPlugin.getInstance().getEntityHider().hideEntity(p, entity);
        	 }
        }
        
    }
    
    @EventHandler
    public void onThrow(PotionSplashEvent event) {
    	if (!(event.getEntity().getShooter() instanceof Player)) return;
    	
        Player player = (Player) event.getEntity().getShooter();
        Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(player);
        if(match != null && match.contains(player)) {
        	for(Entity entity : event.getAffectedEntities()) {
        		if(entity instanceof Player) {
        			
        			Player player2 = (Player)entity;
        			if(!match.contains(player2)) {

        				event.setIntensity((LivingEntity) entity, 0);
        			}
        			
        		} else {
        			event.setIntensity((LivingEntity) entity, 0);
        		}
        	}
        }
    }
    
    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(player);

        if (match != null) {
            if (!Tag.ARENA.isTagged(event.getTo()) && match.getState() == MatchState.FIGHTING) {
            	if(event.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL) return;
                player.sendMessage(ChatColor.RED + ChatColor.BOLD.toString() + "You have been eliminated because you teleported.");
                match.eliminated(player);

            }
        }

    }
    
    @EventHandler
    public void onPlayerFall(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(player);

        if (match != null && !match.getSpectators().contains(player.getUniqueId())) {
        	if(match.getState() == MatchState.FIGHTING) {
	        	if(match.getKitType().getIcon() == Material.LEASH) {
		        	if(event.getTo().getBlock().isLiquid()) {
		        		match.eliminated(player);
		        	}
	        	}
        	}
        }

    }
    
    @EventHandler
    public void onEntityInteractEntityEvent(PlayerInteractEntityEvent event) {
        Player clicker = event.getPlayer();
        Entity rightClicked = event.getRightClicked();


        if (rightClicked instanceof Player) {
            ItemStack item = clicker.getItemInHand();

            if (item.getType() != null && item.hasItemMeta()) {

                if (item.getType() == Material.GOLD_AXE && item.getItemMeta().getDisplayName().contains("Duel Player")) {
                	Profile profile = Profile.getByUuid(clicker.getUniqueId());
                	Profile profile2 = Profile.getByUuid((rightClicked).getUniqueId());
                	 
                	if (!profile2.isDuelMode() || KitsPlugin.getInstance().getMatchHandler().isInMatch(((Player)rightClicked))) {
                		clicker.sendMessage(ChatColor.RED + "That player is not in the duel arena.");
                		return;
                	}
                	 
                	if(!profile2.isToggleDuels()) {
                		clicker.sendMessage((rightClicked).getDisplayName() + ChatColor.RED + " has disabled duel requests.");
                		return;
                	}
                	if(profile.isDuelMode()) {
                		DuelCommand.duel(clicker, (Player)rightClicked);
                	}
                	
                }

            }
        }

    }
    
    @EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
    	if(event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
    		Player player = (Player) event.getEntity();
    		Player damager = (Player) event.getDamager();
    		Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(player);
    		Match matchD = KitsPlugin.getInstance().getMatchHandler().getMatch(damager);

    		if (match != null) {
    			if(match.getKitType().getIcon() == Material.LEASH) {
    				event.setDamage(0);
    			}
    		}
    		if(match == null & Profile.getByUuid(player.getUniqueId()).isDuelMode()) {
    			event.setCancelled(true);
    		}
    		if(matchD == null & Profile.getByUuid(damager.getUniqueId()).isDuelMode()) {
    			event.setCancelled(true);
    		}
    		if(match != null && matchD == null) {
    			event.setCancelled(true);
    		}
    	}
    }
}

