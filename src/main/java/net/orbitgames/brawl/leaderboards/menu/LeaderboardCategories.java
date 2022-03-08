package net.orbitgames.brawl.leaderboards.menu;

import net.orbitgames.brawl.leaderboards.LeaderboardType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.Menu;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by Chris
 * Date: 17/04/2020
 * Time: 23:39
 */
public class LeaderboardCategories extends Menu {

    @Override
    public String getTitle(Player player) {
        return ChatColor.GOLD + "Leaderboard - Categories";
    }

    {
        setPlaceholder(true);
    }

    @Override
    public int size(Map<Integer, Button> buttons) {
        return 27;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (LeaderboardType type : LeaderboardType.LEADERBOARD_TYPES) {
            buttons.put(type.getSlot(), new Button() {
                
                @Override
                public String getName(Player player) {
                    return null;
                }

                
                @Override
                public Material getMaterial(Player player) {
                    return null;
                }

                
                @Override
                public List<String> getDescription(Player player) {
                    return null;
                }

                @Override
                public ItemStack getButtonItem(Player player) {
                    return type.getItem();
                }

                @Override
                public void clicked(Player player, int slot, ClickType clickType) {
                    new LeaderboardMenu(type.getObjectName()).openMenu(player);
                }
            });
        }

        return buttons;
    }
}
