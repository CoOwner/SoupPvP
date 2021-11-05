package gg.kitpvp.kitpvp.kit.menu;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.kit.Kit;
import gg.kitpvp.kitpvp.kit.menu.button.KitButton;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.pagination.PaginatedMenu;

import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
public class KitSelectMenu extends PaginatedMenu {

    {
        setPlaceholder(true);
        setAutoUpdate(true);
    }

    @Override
    public String getTitle(Player player) {
        return "Kit Selector";
    }

    @Override
    public int getMaxItemsPerPage(Player player) {
        return 27;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Kit kit : KitsPlugin.getInstance().getKitHandler().getKits()) {
            if (kit.isDisabled()) {
                if (!player.hasPermission("kit.staff")) {
                    continue;
                }
            }
            buttons.put(buttons.size(), new KitButton(kit));
        }
        return buttons;
    }


    public String getPrePaginatedTitle(Player player) {
        return "Kit Selector";
    }

}
