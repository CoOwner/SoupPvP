package net.orbitgames.brawl.kit.menu;

import net.orbitgames.brawl.kit.menu.button.KitButton;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.kit.Kit;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.pagination.PaginatedMenu;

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

        for (Kit kit : Brawl.getInstance().getKitHandler().getKits()) {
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
