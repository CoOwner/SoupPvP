package gg.kitpvp.kitpvp.listener;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.koth.Koth;
import gg.kitpvp.kitpvp.region.Tag;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;


public class KothListener implements Listener {

	@EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Location from = event.getFrom();

        Koth activeKoth = KitsPlugin.getInstance().getActiveKoth();
        if(activeKoth != null) {
        	if(!Tag.KOTH.isTagged(event.getFrom()) && Tag.KOTH.isTagged(event.getTo())) {
        		if(activeKoth.getContestingPlayer() != null) {
        			if(!activeKoth.getParticipants().contains(event.getPlayer())) {
        				activeKoth.getParticipants().add(event.getPlayer());
        			}
        		} else {
        			activeKoth.setContestingPlayer(event.getPlayer());
        			activeKoth.setContestingTime(System.currentTimeMillis());
        			event.getPlayer().sendMessage(ChatColor.YELLOW + "You are now contesting " + ChatColor.GOLD + activeKoth.getKothName() + ChatColor.YELLOW + ".");
        		}
        	}
        	if(Tag.KOTH.isTagged(event.getFrom()) && !Tag.KOTH.isTagged(event.getTo())) {
        		if(activeKoth.getContestingPlayer() == event.getPlayer()) {
        			activeKoth.setContestingPlayer(null);
        			activeKoth.setContestingTime(0L);
        			event.getPlayer().sendMessage(ChatColor.YELLOW + "You are no longer contesting " + ChatColor.GOLD + activeKoth.getKothName() + ChatColor.YELLOW + ".");
        		}
        		if(activeKoth.getParticipants().contains(event.getPlayer())) {
    				activeKoth.getParticipants().remove(event.getPlayer());
    			}
        	}
        }
	}
	
	@EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Location to = event.getTo();
        Location from = event.getFrom();

        Koth activeKoth = KitsPlugin.getInstance().getActiveKoth();
        if(activeKoth != null) {
        	if(!Tag.KOTH.isTagged(event.getFrom()) && Tag.KOTH.isTagged(event.getTo())) {
        		if(activeKoth.getContestingPlayer() != null) {
        			if(!activeKoth.getParticipants().contains(event.getPlayer())) {
        				activeKoth.getParticipants().add(event.getPlayer());
        			}
        		} else {
        			activeKoth.setContestingPlayer(event.getPlayer());
        			activeKoth.setContestingTime(System.currentTimeMillis());
        			event.getPlayer().sendMessage(ChatColor.YELLOW + "You are now contesting " + ChatColor.GOLD + activeKoth.getKothName() + ChatColor.YELLOW + ".");
        		}
        	}
        	if(Tag.KOTH.isTagged(event.getFrom()) && !Tag.KOTH.isTagged(event.getTo())) {
        		if(activeKoth.getContestingPlayer() == event.getPlayer()) {
        			activeKoth.setContestingPlayer(null);
        			activeKoth.setContestingTime(0L);
        			event.getPlayer().sendMessage(ChatColor.YELLOW + "You are no longer contesting " + ChatColor.GOLD + activeKoth.getKothName() + ChatColor.YELLOW + ".");
        		}
        		if(activeKoth.getParticipants().contains(event.getPlayer())) {
    				activeKoth.getParticipants().remove(event.getPlayer());
    			}
        	}
        }
	}
	
	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		Koth koth = KitsPlugin.getInstance().getActiveKoth();
		
		if(koth != null) {
			
			if(koth.getContestingPlayer() == event.getPlayer()) {
				koth.setContestingPlayer(null);
				koth.setContestingTime(0L);
			}
			
			if(koth.getParticipants().contains(event.getPlayer())) {
				koth.getParticipants().remove(event.getPlayer());
			}
			
		}
	
	}
	
	@EventHandler
	public void onDeath(EntityDeathEvent event) {
		if(event.getEntity() instanceof Player) {
			Player player = ((Player)event.getEntity());
			Koth koth = KitsPlugin.getInstance().getActiveKoth();
			
			if(koth != null) {
				
				if(koth.getContestingPlayer() == player) {
					koth.setContestingPlayer(null);
					koth.setContestingTime(0L);
				}
				
				if(koth.getParticipants().contains(player)) {
					koth.getParticipants().remove(player);
				}
				
			}
		}
	
	}
}
