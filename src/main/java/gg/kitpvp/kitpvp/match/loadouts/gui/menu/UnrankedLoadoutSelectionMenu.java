package gg.kitpvp.kitpvp.match.loadouts.gui.menu;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.match.loadouts.gui.button.LoadoutUnrankedButton;
import gg.kitpvp.kitpvp.profile.Profile;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;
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
        for (MatchLoadout ml : KitsPlugin.getInstance().getMatchHandler().getMatchLoadouts()) {
            buttons.put(i++, new LoadoutUnrankedButton(ml, null, false, false));
        }

        //buttons.put(8, new CreateCustomLoadoutButton(callback, queue, this));


        return buttons;
    }
}
