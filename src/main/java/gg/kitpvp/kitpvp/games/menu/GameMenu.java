package gg.kitpvp.kitpvp.games.menu;

import com.google.common.collect.Lists;
import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.menu.buttons.GameButton;
import org.bukkit.entity.Player;
import rip.mine.pivot.rank.Rank;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameMenu extends Menu {
	{ 
		setPlaceholder(true);
		setAutoUpdate(true);
	}
	@Override
	public String getTitle(Player player) {
		return "Event Selector";
	}

	@Override
	public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int x = 1;
        int y = 0;
        
        List<Rank> ranks = Arrays.asList(Rank.values());
        List<Rank> reverseView = Lists.reverse(ranks);
		for(Rank rank : reverseView) {
			for(Game game : KitsPlugin.getInstance().getGameHandler().getGames()) {
				if(game.getRank() == rank) {
					buttons.put(getSlot(x, y), new GameButton(game));
					  if (x++ >= 7) {
						  x = 1;   
						  y++;
					  }
				}
				
			}
		}

        return buttons;
	}

}
