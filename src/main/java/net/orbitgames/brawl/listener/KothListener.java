package net.orbitgames.brawl.listener;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.koth.Koth;
import net.orbitgames.brawl.region.Region;
import net.orbitgames.brawl.region.Tag;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import net.orbitgames.pivot.util.CC;


public class KothListener implements Listener {

	@EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Location from = event.getFrom();

        Koth activeKoth = Brawl.getInstance().getActiveKoth();


        if(activeKoth != null) {
			Region region = Brawl.getInstance().getRegionHandler().getRegion("koth_" + activeKoth.getKothName().toLowerCase());
			if(!Tag.KOTH.isTagged(event.getFrom()) && Tag.KOTH.isTagged(event.getTo())) { //here. (get active koth & region to match)
        		if(activeKoth.getContestingPlayer() != null) {
        			if(!activeKoth.getParticipants().contains(event.getPlayer())) {
        				activeKoth.getParticipants().add(event.getPlayer());
        			}
        		} else {
        			activeKoth.setContestingPlayer(event.getPlayer());
        			activeKoth.setContestingTime(System.currentTimeMillis());
        			event.getPlayer().sendMessage(CC.B_GREEN + "KOTH" + ChatColor.GRAY + " \u2758 " + ChatColor.YELLOW + "You are now controlling " + CC.B_AQUA + activeKoth.getKothName());
        		}
        	}
        	if(Tag.KOTH.isTagged(event.getFrom()) && !Tag.KOTH.isTagged(event.getTo())) {
        		if(activeKoth.getContestingPlayer() == event.getPlayer()) {
        			activeKoth.setContestingPlayer(null);
        			activeKoth.setContestingTime(0L);
        			event.getPlayer().sendMessage(CC.B_GREEN + "KOTH" + ChatColor.GRAY + " \u2758 " + ChatColor.YELLOW + "You are no longer controlling " + CC.B_AQUA + activeKoth.getKothName());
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

        Koth activeKoth = Brawl.getInstance().getActiveKoth();
        if(activeKoth != null) {
        	if(!Tag.KOTH.isTagged(event.getFrom()) && Tag.KOTH.isTagged(event.getTo())) {
        		if(activeKoth.getContestingPlayer() != null) {
        			if(!activeKoth.getParticipants().contains(event.getPlayer())) {
        				activeKoth.getParticipants().add(event.getPlayer());
        			}
        		} else {
        			activeKoth.setContestingPlayer(event.getPlayer());
        			activeKoth.setContestingTime(System.currentTimeMillis());
					event.getPlayer().sendMessage(CC.B_GREEN + "KOTH" + ChatColor.GRAY + " \u2758 " + ChatColor.YELLOW + "You are now controlling " + CC.B_AQUA + activeKoth.getKothName());
        		}
        	}
        	if(Tag.KOTH.isTagged(event.getFrom()) && !Tag.KOTH.isTagged(event.getTo())) {
        		if(activeKoth.getContestingPlayer() == event.getPlayer()) {
        			activeKoth.setContestingPlayer(null);
        			activeKoth.setContestingTime(0L);
					event.getPlayer().sendMessage(CC.B_GREEN + "KOTH" + ChatColor.GRAY + " \u2758 " + ChatColor.YELLOW + "You are no longer controlling " + CC.B_AQUA + activeKoth.getKothName());
        		}
        		if(activeKoth.getParticipants().contains(event.getPlayer())) {
    				activeKoth.getParticipants().remove(event.getPlayer());
    			}
        	}
        }
	}
	
	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		Koth koth = Brawl.getInstance().getActiveKoth();
		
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
			Koth koth = Brawl.getInstance().getActiveKoth();
			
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
