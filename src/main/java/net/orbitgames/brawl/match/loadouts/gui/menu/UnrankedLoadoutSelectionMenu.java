package net.orbitgames.brawl.match.loadouts.gui.menu;

import java.util.HashMap;
import java.util.Map;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.match.loadouts.MatchLoadout;
import net.orbitgames.brawl.match.loadouts.gui.button.LoadoutUnrankedButton;
import net.orbitgames.brawl.profile.Profile;
import org.bukkit.entity.Player;

import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.Menu;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class UnrankedLoadoutSelectionMenu extends Menu {
    {
        setAutoUpdate(true);
        setUpdateAfterClick(false);
    }



    @Override
    public String getTitle(Player player) {
        return CC.B_BLUE + "Join Unranked Queue...";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {

        Map<Integer, Button> buttons = new HashMap<>();
        Profile pd = Profile.getByPlayer(player);

//        buttons.put(4, new MyLoadoutsButton(callback, queue));


        int i = 0;
        for (MatchLoadout ml : Brawl.getInstance().getMatchHandler().getMatchLoadouts()) {
            buttons.put(i++, new LoadoutUnrankedButton(ml, null, false, false));
        }

        //buttons.put(8, new CreateCustomLoadoutButton(callback, queue, this));


        return buttons;
    }
}
