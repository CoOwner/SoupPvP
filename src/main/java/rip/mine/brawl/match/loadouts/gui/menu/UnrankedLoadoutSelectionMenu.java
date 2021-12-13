package rip.mine.brawl.match.loadouts.gui.menu;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.entity.Player;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.match.loadouts.MatchLoadout;
import rip.mine.brawl.match.loadouts.gui.button.LoadoutUnrankedButton;
import rip.mine.brawl.profile.Profile;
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
        for (MatchLoadout ml : Brawl.getInstance().getMatchHandler().getMatchLoadouts()) {
            buttons.put(i++, new LoadoutUnrankedButton(ml, null, false, false));
        }

        //buttons.put(8, new CreateCustomLoadoutButton(callback, queue, this));


        return buttons;
    }
}
