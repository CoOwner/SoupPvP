package gg.kitpvp.kitpvp.listener;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.GameHandler;
import gg.kitpvp.kitpvp.games.GamePlayerState;
import gg.kitpvp.kitpvp.games.commands.GameLeaveCommand;
import gg.kitpvp.kitpvp.match.Match;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.region.Tag;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class JoinQuitListener implements Listener {
    
    public void handleClicks(UUID uuid) {
    	Profile profile = Profile.getByUuid(uuid);
    	if(profile != null) {
    		int cps = profile.getCps();
    		++cps;
    		profile.setCps(cps);
    		Bukkit.getScheduler().scheduleSyncDelayedTask(KitsPlugin.getInstance(), new Runnable() {
	    		public void run() {
	    			if(profile != null) {
	    				profile.setCps(profile.getCps() - 1);
	    			}
	    		}
	    	}, 20L);
    	}
    }
    
    @EventHandler
    public void onPlayerClick(PlayerInteractEvent event) {
    	if (event.getAction() == Action.LEFT_CLICK_AIR) {
    		this.handleClicks(event.getPlayer().getUniqueId());
    	}

    }
    
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);
        if(!event.getPlayer().hasPlayedBefore()) {
        	KitsPlugin.getInstance().getProfileHandler().respawn(event.getPlayer());
        }
        GameLeaveCommand.leave2(event.getPlayer());
        for (Match match : KitsPlugin.getInstance().getMatchHandler().getMatches()) {
        	if(match == null) continue;
        	if(match.getKitType() == null) continue;
        	for (Player other : Bukkit.getOnlinePlayers()) {
        		for (Player member : match.getPlayers()) {
        			if (!match.contains(other) && !match.getSpectators().contains(other.getUniqueId())) {
        				member.hidePlayer(other);
        				if(match.getKitType().isSumo()) {
        					other.hidePlayer(member);
        				}
        			}
        		}
        	}
        }
        Profile profile = Profile.getByUuid(event.getPlayer().getUniqueId());
        if(Tag.SPAWN.isTagged(event.getPlayer().getLocation())) {
        	profile.setSelectedKit(null);
        	profile.setSpawnProt(true);

        }
        
        profile.setDuelMode(false);
        event.getPlayer().teleport(KitsPlugin.getInstance().getProfileHandler().getSpawnLocation());
        KitsPlugin.getInstance().getProfileHandler().addSpawnItems(event.getPlayer());
        profile.setSpawnProt(true);

    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);
        Profile pd =  Profile.getByPlayer(event.getPlayer());

        KitsPlugin.getInstance().getMatchHandler().cleanup(event.getPlayer().getUniqueId());

        Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(event.getPlayer());

        GameHandler gh = KitsPlugin.getInstance().getGameHandler();
        Game game = gh.getActiveGame();
        if(gh.getActiveGame() != null && game.getPlayers().containsKey(event.getPlayer().getUniqueId()) && game.getPlayers().get(event.getPlayer().getUniqueId()) != GamePlayerState.REMOVED) {
          	GameLeaveCommand.leave2(event.getPlayer());

          	GameLeaveCommand.leave2(event.getPlayer());
          	KitsPlugin.getInstance().getSpectatorHandler().removeEvent(event.getPlayer().getUniqueId(), false);
        } else if(gh.getUpcomingGame() != null && gh.getPlayers().contains(event.getPlayer().getUniqueId())) {
        	gh.leave(event.getPlayer().getUniqueId());

        } else  if (match != null) {
            match.quit(event.getPlayer());
        } else if (pd.hasCombatLogged()) {
            event.getPlayer().setHealth(0D);
            KitsPlugin.getInstance().getProfileHandler().respawn(event.getPlayer());
        }
        pd.setDuelMode(false);
        event.getPlayer().teleport(KitsPlugin.getInstance().getProfileHandler().getSpawnLocation());
        KitsPlugin.getInstance().getProfileHandler().addSpawnItems(event.getPlayer());
        pd.setSpawnProt(true);
        pd.save();
        Profile.getProfiles().remove(pd);
    }

}
