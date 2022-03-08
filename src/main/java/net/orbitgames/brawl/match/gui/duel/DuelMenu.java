package net.orbitgames.brawl.match.gui.duel;

import java.util.HashMap;
import java.util.Map;

import lombok.AllArgsConstructor;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.match.gui.button.LoadoutDuelButton;
import net.orbitgames.brawl.match.loadouts.MatchLoadout;
import org.bukkit.entity.Player;

import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.Menu;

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
        for (MatchLoadout ml : Brawl.getInstance().getMatchHandler().getMatchLoadouts()) {
        	buttons.put(i++, new LoadoutDuelButton(ml, target));
            
        }

        return buttons;
	}

}
