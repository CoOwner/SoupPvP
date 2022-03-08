package net.orbitgames.brawl.koth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import lombok.Getter;
import lombok.Setter;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.region.Region;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.util.TimeUtils;

@Getter @Setter
public class Koth {

	private Brawl plugin;
	private Player contestingPlayer;
	private List<Player> participants;
	private List<Long> announcementTime;
	private long contestingTime;
	private String kothName;
    private long length;
    private long uptime;
	
	public Koth(Brawl plugin, long length, String kothName) {
		this.plugin = plugin;
        this.length = length;
        this.kothName = kothName;
        this.uptime = System.currentTimeMillis();
        this.contestingPlayer = null;
        this.participants = new ArrayList<Player>();
        
        Region region = Brawl.getInstance().getRegionHandler().getRegion("koth_" + kothName.toLowerCase());

        for(Player p : plugin.getServer().getOnlinePlayers()) {
            Location loc = p.getLocation();
            if(region.contains(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ())) {
            	this.participants.add(p);
            }
        }
      
        this.announcementTime = Arrays.asList(
        		TimeUnit.SECONDS.toMillis(5), 
        		TimeUnit.SECONDS.toMillis(15), 
        		TimeUnit.SECONDS.toMillis(30), 
        		TimeUnit.SECONDS.toMillis(45));
        this.contestingTime = 0L;
	}
	
	public String getScoreboardTime() {
    	if(getContestingTime() <= 0L) {
    		return TimeUtils.formatIntoMMSS((int) TimeUnit.MILLISECONDS.toSeconds(getLength()));
    	} else {
    		return TimeUtils.formatIntoMMSS((int) TimeUnit.MILLISECONDS.toSeconds(getContestingTime() - System.currentTimeMillis() + getLength()));
    	}
	}

	public String getTime() {
    	if(getContestingTime() <= 0L) {
    		return DurationFormatUtils.formatDurationWords(getLength(), true, true);
    	} else {
    		return DurationFormatUtils.formatDurationWords(getContestingTime() - System.currentTimeMillis() + getLength(), true, true);
    	}
	}
	
	public String getStartTime() {
		return DurationFormatUtils.formatDurationWords(System.currentTimeMillis() - this.getUptime(), true, true);
	}

	public void getRandomKothParticipant() {
		Koth koth = Brawl.getInstance().getActiveKoth();

		Region region = Brawl.getInstance().getRegionHandler().getRegion("koth_" + koth.getKothName());

		if(koth.getParticipants().size() > 0) {
			Player random = koth.getParticipants().get(0);
			koth.setContestingPlayer(random);
			koth.setContestingTime(System.currentTimeMillis());
			random.sendMessage(CC.B_GREEN + "KOTH" + ChatColor.GRAY + " \u2758 " + ChatColor.YELLOW + "You are now controlling " + CC.B_AQUA + koth.getKothName());

		}
	}
}
