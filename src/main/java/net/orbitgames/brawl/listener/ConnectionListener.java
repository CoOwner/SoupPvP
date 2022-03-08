package net.orbitgames.brawl.listener;

//import com.lunarclient.bukkitapi.LunarClientAPI;
//import com.lunarclient.bukkitapi.object.LCNotification;
//import com.lunarclient.bukkitapi.object.LCWaypoint;
//import com.lunarclient.bukkitapi.object.MinimapStatus;
//import com.lunarclient.bukkitapi.object.TitleType;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.BrawlConstants;
import org.bukkit.metadata.FixedMetadataValue;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.games.commands.GameLeaveCommand;
import net.orbitgames.brawl.koth.Koth;
import net.orbitgames.brawl.match.Match;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.region.Region;
import net.orbitgames.brawl.region.Tag;

import java.util.UUID;

import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.XPBarTimer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import net.orbitgames.pivot.util.CC;

public class ConnectionListener implements Listener {
    
    public void handleClicks(UUID uuid) {
    	Profile profile = Profile.getByUuid(uuid);
    	if(profile != null) {
    		int cps = profile.getCps();
    		++cps;
    		profile.setCps(cps);
    		Bukkit.getScheduler().scheduleSyncDelayedTask(Brawl.getInstance(), new Runnable() {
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

        p.setWalkSpeed(0.2F);
        event.setJoinMessage(null);
        p.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));
        if(!event.getPlayer().hasPlayedBefore()) {
        	Brawl.getInstance().getProfileHandler().respawn(event.getPlayer());
        }
        GameLeaveCommand.leave2(event.getPlayer());
        for (Match match : Brawl.getInstance().getMatchHandler().getMatches()) {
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
        event.getPlayer().teleport(Brawl.getInstance().getProfileHandler().getSpawnLocation());
        Brawl.getInstance().getProfileHandler().addSpawnItems(event.getPlayer());
        profile.setSpawnProt(true);

//        p.sendMessage(CC.GRAY + PivotConstants.CHAT_BAR);
        p.sendMessage(CC.YELLOW + "Welcome to" + CC.B_GOLD + " Mine RIP " + CC.YELLOW + "Brawl // SoupPvP");
        p.sendMessage("");
        p.sendMessage(CC.YELLOW + "Current Season: " + BrawlConstants.SOUP_SEASON + CC.GRAY + " (Started November 22nd)");
        p.sendMessage(CC.B_RED + "Remember! " + CC.GRAY + "If you find any issues, report it to a staff member.");
//        p.sendMessage("");
//        p.sendMessage(CC.B_AQUA + "NEW" + CC.YELLOW + " Features:");
//        p.sendMessage(CC.YELLOW + "• " + CC.AQUA + "1v1 Warps " + CC.GRAY + "(/warps)");
//        p.sendMessage(CC.YELLOW + "• " + CC.AQUA + "Chests " + CC.GRAY + "(/chest)");
//        p.sendMessage(CC.YELLOW + "• " + CC.AQUA + "New Killstreak items " + CC.D_AQUA + "(/killstreaks)");
//        p.sendMessage("");
//        p.sendMessage(CC.GRAY + "TIP: Like us on NameMC to receive a free death effect and receive a pretty prefix with aqua color! " + CC.AQUA + "https://namemc.com/server/mine.rip/");
//        p.sendMessage(CC.GRAY + PivotConstants.CHAT_BAR);
        Profile kitPvPProfile = Profile.getByUuid(event.getPlayer().getUniqueId());

        if (kitPvPProfile.isTimerOnScoreboard()) {
            kitPvPProfile.setTimerOnScoreboard(true);
        }
        p.getActivePotionEffects().clear();
        kitPvPProfile.setLastKit(kitPvPProfile.getSelectedKit());
//        p.sendMessage(CC.translate("&7&o*This is a beta, report bugs*"));
//        LunarClientAPI.getInstance().sendTitle(p, TitleType.TITLE, CC_SOUP.translate("&6&lMine.RIP &e&lSoupPvP"), Duration.ofMillis(5000));
//        LunarClientAPI.getInstance().sendTitle(p, TitleType.SUBTITLE, CC_SOUP.translate("&7&oSeason 1"), Duration.ofMillis(5700));
//        LunarClientAPI.getInstance().setCompetitiveGame(p, true);
//        LunarClientAPI.getInstance().setMinimapStatus(p, MinimapStatus.NEUTRAL);
//        LunarClientAPI.getInstance().sendNotification(p, new LCNotification("Welcome to MineRIP", Duration.ofSeconds(3L)));
//        LunarClientAPI.getInstance().sendWaypoint(p, new LCWaypoint("Spawn", Bukkit.getWorld("world").getSpawnLocation(), 22000, true));

        Koth koth = Brawl.getInstance().getActiveKoth();

        if (koth != null) {
            Region region = Brawl.getInstance().getRegionHandler().getRegion("koth_" + koth.getKothName().toLowerCase());
//            LunarClientAPI.getInstance().sendWaypoint(p, new LCWaypoint(koth.getKothName(), (int) region.getCenter().getX(), (int) region.getCenter().getY(), (int) region.getCenter().getZ(), "world", 12345, true, true));
        }

        if (kitPvPProfile.getBounty() >= 1) {
            p.sendMessage(CC_SOUP.translate("&c&lCAUTION! &eYou have a bounty of " + kitPvPProfile.getBounty()));
        }

    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        event.setQuitMessage(null);
        Profile pd =  Profile.getByPlayer(event.getPlayer());

        Brawl.getInstance().getMatchHandler().cleanup(event.getPlayer().getUniqueId());

        Match match = Brawl.getInstance().getMatchHandler().getMatch(event.getPlayer());

        XPBarTimer.remove(player);

        if (pd.getSelectedKit() != null) {
            pd.setLastKit(pd.getSelectedKit());
        }

        GameHandler gh = Brawl.getInstance().getGameHandler();
        Game game = gh.getActiveGame();
        if(gh.getActiveGame() != null && game.getPlayers().containsKey(event.getPlayer().getUniqueId()) && game.getPlayers().get(event.getPlayer().getUniqueId()) != GamePlayerState.REMOVED) {
          	GameLeaveCommand.leave2(event.getPlayer());

          	GameLeaveCommand.leave2(event.getPlayer());
          	Brawl.getInstance().getSpectatorHandler().removeEvent(event.getPlayer().getUniqueId(), false);
        } else if(gh.getUpcomingGame() != null && gh.getPlayers().contains(event.getPlayer().getUniqueId())) {
        	gh.leave(event.getPlayer().getUniqueId());

        } else  if (match != null) {
            match.quit(event.getPlayer());
        } else if (pd.hasCombatLogged()) {
            if (player.hasMetadata("vanished") || player.hasMetadata("invisible") ||
                    player.hasMetadata("modmode") || player.hasMetadata("adminmode")) {
                return;
            }

            System.out.println("==================================================================");
            System.out.println("COMBAT LOG!");
            System.out.println(" - " + CC.GREEN + player.getName() + " has combat logged and been fined $100.");
            System.out.println("==================================================================");
            Bukkit.broadcastMessage(CC_SOUP.translate("&d&lBRAWL &8┃ " + player.getDisplayName() + " &ewas fined &2$&a100 &efor combat-logging..."));
            pd.setCoins(pd.getCoins() - 100);
            //combat logging fine end

            event.getPlayer().setHealth(0D);
            Brawl.getInstance().getProfileHandler().respawn(event.getPlayer());
        }

        pd.setDuelMode(false);
        event.getPlayer().teleport(Brawl.getInstance().getProfileHandler().getSpawnLocation());
        Brawl.getInstance().getProfileHandler().addSpawnItems(event.getPlayer());
        pd.setSpawnProt(true);
        pd.setSelectedKit(null);
        pd.save();
        Profile.getProfiles().remove(pd);
    }

}
