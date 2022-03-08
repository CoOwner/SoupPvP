package net.orbitgames.brawl.leaderboards.gui;

import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.Menu;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.entity.Player;

public class LeaderboardsMenu extends Menu {
	{ 
		setPlaceholder(true); 
	}
	
    @Override
    public String getTitle(Player player) {
        return "Leaderboards";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        Profile profile = Profile.getByUuid(player.getUniqueId());
        buttons.put(12, new YourStatisticButton(profile));
        buttons.put(14, new GlobalStatisticsButton());
//        
        int x = 1;
        int y = 3;
        for(StatSlot stat : StatSlot.values()) {
        	buttons.put(getSlot(x, y), new StatisticButton(stat));
        	if (x++ >= 7) {
                x = 1;
                
                y++;
            }
        	
        }
//        buttons.put(1, new StatisticButton(StatSlot.KILLS));
//        buttons.put(2, new StatisticButton(StatSlot.DEATHS));
//
//        buttons.put(4, new StatisticButton(StatSlot.KDR));
//
//        buttons.put(6, new StatisticButton(StatSlot.CURRENT_STREAK));
//        buttons.put(7, new StatisticButton(StatSlot.MAX_STREAK));
//
//        buttons.put(10, new StatisticButton(StatSlot.DUEL_WINS));
//        buttons.put(11, new StatisticButton(StatSlot.DUEL_LOSSES));
//
//        buttons.put(13, new StatisticButton(StatSlot.WLR));
//
//        buttons.put(15, new StatisticButton(StatSlot.WINSTREAK));
//        buttons.put(16, new StatisticButton(StatSlot.WINSTREAK_MAX));

        return buttons;
    }
}
