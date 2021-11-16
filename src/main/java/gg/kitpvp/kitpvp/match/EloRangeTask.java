package gg.kitpvp.kitpvp.match;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.match.events.EloSearchExpireEvent;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.profile.Profile;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class EloRangeTask extends BukkitRunnable {

	private Player player;
	
	private int searchElo;
	private int eloRange;
	private int extraElo;
	private int lowestElo;
	private long time;
	private MatchLoadout mkt;
	
	public EloRangeTask(Player player, int searchElo, MatchLoadout mkt) {
		this.player = player;
		this.searchElo = searchElo;
		this.mkt = mkt;
		this.extraElo = searchElo;
		this.lowestElo = searchElo;
		this.time = System.currentTimeMillis();
	}
	
	@Override
	public void run() {

		if(player == null || !KitsPlugin.getInstance().getMatchHandler().inRankedQueue(player.getUniqueId())) {
			Bukkit.getPluginManager().callEvent(new EloSearchExpireEvent(player));
			this.cancel();
			if(player != null) {
				Profile profile = Profile.getByUuid(player.getUniqueId());
				profile.setEloTask(null);
			}
			return;
		}
		Profile profile = Profile.getByUuid(player.getUniqueId());
		if(profile.isInMatch() || profile.isSpawnProt()) {
			this.cancel();
			profile.setEloTask(null);
		}
		extraElo = extraElo + 5;
		
		if((lowestElo - 5) >= 0) {
			lowestElo = lowestElo - 5;
		}
		
		eloRange = extraElo - lowestElo;
		profile.setEloRange(eloRange);
		profile.setEloMaxRange(extraElo);
		profile.setEloMinRange(lowestElo);
		KitsPlugin.getInstance().getMatchHandler().checkForRanked(player, mkt);
/*        
		if (KitsPlugin.getInstance().getMatchHandler().isInMatch(player)) {
            this.cancel();
        	return;
        }
        MatchHandler mh = KitsPlugin.getInstance().getMatchHandler();
		
        UUID waiting = mh.getMatchRankedQueue().entrySet().stream().filter(e -> e.getValue() != player.getUniqueId() && profile.getEloMinRange() >= Profile.getByUuid(e.getValue()).getEloMinRange()).map(Map.Entry::getValue)
    			.findFirst().orElse(null);
    	MatchLoadout mkt = mh.getMatchRankedQueue().entrySet().stream().filter(e -> e.getValue() == player.getUniqueId()).map(Map.Entry::getKey)
    			.findFirst().orElse(null);
    	
        if (waiting != null) {
            Player waiter = Bukkit.getPlayer(waiting);

            Profile waiterProfile = Profile.getByUuid(waiter.getUniqueId());
            Profile clickerProfile = profile;
            Bukkit.broadcastMessage(clickerProfile.getEloMinRange() + "<=" + waiterProfile.getEloMaxRange());
            if (waiter != null && clickerProfile.getEloMinRange() >= waiterProfile.getEloMaxRange()) {
            	profile.setQueueTime(0L);
            	waiter.sendMessage(ChatColor.YELLOW.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + player.getName());
            	player.sendMessage(ChatColor.YELLOW.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + waiter.getName());
                mh.createMatch(waiter.getUniqueId(), player.getUniqueId(), mkt, false, false);
                return;
            }
            Bukkit.broadcastMessage("still searching");


        }
        Bukkit.broadcastMessage("yup still searching");*/
		long sec = TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - time);
		if (sec % 10 == 0){
			player.sendMessage(ChatColor.GOLD + "Searching for an opponent... " + ChatColor.LIGHT_PURPLE + "[" + profile.getEloMinRange() + " -> " + profile.getEloMaxRange() + "]");
		}
	}
	
}
