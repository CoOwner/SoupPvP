package rip.mine.brawl.match.loadouts.gui.menu;

import java.util.HashMap;
import java.util.Map;

import lombok.AllArgsConstructor;

import org.bukkit.entity.Player;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.match.loadouts.MatchLoadout;
import rip.mine.brawl.match.loadouts.gui.button.LoadoutRankedButton;
import rip.mine.brawl.profile.Profile;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;
import rip.mine.spartan.util.Callback;

@AllArgsConstructor
public class RankedLoadoutSelectionMenu extends Menu {
    private Callback<MatchLoadout> callback;
    private boolean queue;

    {
        setAutoUpdate(true);
        setUpdateAfterClick(false);
    }

    @Override
    public String getTitle(Player player) {
        return CC.B_BLUE + "Join Ranked Queue...";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {

        Map<Integer, Button> buttons = new HashMap<>();
        Profile pd = Profile.getByPlayer(player);

//        buttons.put(4, new MyLoadoutsButton(callback, queue));



        int i = 0;
        for (MatchLoadout ml : Brawl.getInstance().getMatchHandler().getMatchLoadouts()) {
            if(ml.isRanked()) {
        	buttons.put(i++, new LoadoutRankedButton(ml, callback, false, queue));
            }
        }

        return buttons;
    }
}
