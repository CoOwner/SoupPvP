package net.orbitgames.brawl.games.menu;

import com.google.common.collect.Lists;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.games.menu.buttons.GameButton;
import net.orbitgames.brawl.games.Game;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.rank.Rank;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.Menu;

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
		return CC.B_GOLD + "Game Selector";
	}

	@Override
	public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int x = 1;
        int y = 0;
        
        List<Rank> ranks = Arrays.asList(Rank.values());
        List<Rank> reverseView = Lists.reverse(ranks);
		for(Rank rank : reverseView) {
			for(Game game : Brawl.getInstance().getGameHandler().getGames()) {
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
