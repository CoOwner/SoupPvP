package gg.kitpvp.kitpvp.match.gui.duel;

import java.util.HashMap;
import java.util.Map;

import lombok.AllArgsConstructor;

import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.match.gui.button.LoadoutDuelButton;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;

@AllArgsConstructor
public class DuelMenu extends Menu {

	private Player target;
	
	@Override
	public String getTitle(Player player) {
		return CC.YELLOW + "Choose Duel Kit";
	}

	@Override
	public Map<Integer, Button> getButtons(Player player) {

        Map<Integer, Button> buttons = new HashMap<>();


        int i = 0;
        for (MatchLoadout ml : KitsPlugin.getInstance().getMatchHandler().getMatchLoadouts()) {
        	buttons.put(i++, new LoadoutDuelButton(ml, target));
            
        }

        return buttons;
	}

}
