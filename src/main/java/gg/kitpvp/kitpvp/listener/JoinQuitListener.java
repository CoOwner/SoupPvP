package gg.kitpvp.kitpvp.listener;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCNotification;
import com.lunarclient.bukkitapi.object.MinimapStatus;
import com.lunarclient.bukkitapi.object.TitleType;
import gg.kitpvp.kitpvp.KitsConstants;
import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.GameHandler;
import gg.kitpvp.kitpvp.games.GamePlayerState;
import gg.kitpvp.kitpvp.games.commands.GameLeaveCommand;
import gg.kitpvp.kitpvp.match.Match;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.region.Tag;

import java.time.Duration;
import java.util.UUID;

import gg.kitpvp.kitpvp.util.CC_SOUP;
import gg.kitpvp.kitpvp.util.XPBarTimer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.util.CC;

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
        Player p = event.getPlayer();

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

//        p.sendMessage(CC.GRAY + PivotConstants.CHAT_BAR);
        p.sendMessage(CC.YELLOW + "Welcome to" + CC.B_GOLD + " Mine RIP " + CC.YELLOW + "Brawl // SoupPvP");
        p.sendMessage("");
        p.sendMessage(CC.YELLOW + "Current Season: " + KitsConstants.SOUP_SEASON + CC.GRAY + " (Started October 10th)");
        p.sendMessage(CC.B_RED + "Remember! " + CC.GRAY + "If you find any issues, report it to a staff member.");
//        p.sendMessage("");
//        p.sendMessage(CC.B_AQUA + "NEW" + CC.YELLOW + " Features:");
//        p.sendMessage(CC.YELLOW + "• " + CC.AQUA + "1v1 Warps " + CC.GRAY + "(/warps)");
//        p.sendMessage(CC.YELLOW + "• " + CC.AQUA + "Chests " + CC.GRAY + "(/chest)");
//        p.sendMessage(CC.YELLOW + "• " + CC.AQUA + "New Killstreak items " + CC.D_AQUA + "(/killstreaks)");
        p.sendMessage("");
        p.sendMessage(CC.GRAY + "TIP: Like us on NameMC to receive a free death effect and receive a pretty prefix with aqua color! " + CC.AQUA + "https://namemc.com/server/mine.rip/");
//        p.sendMessage(CC.GRAY + PivotConstants.CHAT_BAR);
        Profile kitPvPProfile = Profile.getByUuid(event.getPlayer().getUniqueId());

        p.getActivePotionEffects().clear();
        kitPvPProfile.setLastKit(kitPvPProfile.getSelectedKit());
//        p.sendMessage(CC.translate("&7&o*This is a beta, report bugs*"));
        LunarClientAPI.getInstance().sendTitle(p, TitleType.TITLE, CC_SOUP.translate("&6&lMine.RIP &e&lSoupPvP"), Duration.ofMillis(5000));
        LunarClientAPI.getInstance().sendTitle(p, TitleType.SUBTITLE, CC_SOUP.translate("&7&oSeason 1"), Duration.ofMillis(5700));
        LunarClientAPI.getInstance().setCompetitiveGame(p, true);
        LunarClientAPI.getInstance().setMinimapStatus(p, MinimapStatus.NEUTRAL);
        LunarClientAPI.getInstance().sendNotification(p, new LCNotification("Welcome to MineRIP", Duration.ofSeconds(3L)));
//        LunarClientAPI.getInstance().sendWaypoint(p, new LCWaypoint("Spawn", Bukkit.getWorld("world").getSpawnLocation(), 22000, true));

        if (kitPvPProfile.getBounty() >= 1) {
            p.sendMessage(CC_SOUP.translate("&c&lCAUTION! &eYou have a bounty of " + kitPvPProfile.getBounty()));
        }

    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        event.setQuitMessage(null);
        Profile pd =  Profile.getByPlayer(event.getPlayer());

        KitsPlugin.getInstance().getMatchHandler().cleanup(event.getPlayer().getUniqueId());

        Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(event.getPlayer());

        XPBarTimer.remove(player);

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
