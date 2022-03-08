package net.orbitgames.brawl.match.gui;

import net.orbitgames.brawl.match.data.PostMatchData;
import net.orbitgames.brawl.match.gui.button.PostMatchDataHealthButton;
import net.orbitgames.brawl.match.gui.button.PostMatchDataItemButton;
import net.orbitgames.brawl.match.gui.button.PostMatchDataOpponentButton;
import net.orbitgames.brawl.util.ItemBuilder;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.Menu;

import java.util.HashMap;
import java.util.Map;

import lombok.AllArgsConstructor;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
public class PostMatchDataMenu extends Menu {

    private String playerName;
    private PostMatchData postMatchData;

    public String getTitle(Player player) {
        return playerName + CC.YELLOW + "'s inventory";
    }

    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        int x = 0;
        int y = 0;
        ItemStack[] items = postMatchData.getInventoryContents();
        for (int i = 0; i < 36; ++i) {
            if (items[i] != null) {
                buttons.put(i, new PostMatchDataItemButton(items[i]));
            }
          if (x++ >= 9) {
        	  x = 0;
        	  y++;
          }
        }

//        for (ItemStack inventoryItem : postMatchData.getInventoryContents()) {
//            buttons.put(getSlot(x, y), new PostMatchDataItemButton(inventoryItem));
//
//            if (x++ >= 9) {
//                x = 0;
//                y++;
//            }
//        }
        y++;
        x = 3;

        for (ItemStack armorItem : postMatchData.getArmorContents()) {
            buttons.put(getSlot(x--, y), new PostMatchDataItemButton(armorItem));
        }
        y++;
        x = 4;
        ItemBuilder item = new ItemBuilder();
        int soup = 0;
        for(ItemStack inventoryItems : postMatchData.getInventoryContents()) {
        	if(inventoryItems.getType() == Material.MUSHROOM_SOUP || inventoryItems.getType() == Material.POTION && inventoryItems.getDurability() == 16421) {
        		soup++;
        	}
        }
        buttons.put(getSlot(1, y), new PostMatchDataItemButton(item.withMaterial((this.postMatchData.isSoup() ? Material.MUSHROOM_SOUP : Material.POTION)).withData((this.postMatchData.isSoup() ? 0 : (byte)16421)).withAmount(soup).withDisplayName(ChatColor.GOLD + (this.postMatchData.isSoup() ? "Soup" : "Potion") + "(s): " + ChatColor.WHITE.toString() + soup).create()));
        item.reset();

        buttons.put(getSlot(0, y), new PostMatchDataItemButton(item.withMaterial(Material.SPECKLED_MELON).withAmount(postMatchData.getHealth() / 2).withDisplayName(ChatColor.GOLD.toString() + "Heart(s): " + ChatColor.WHITE + postMatchData.getHealth()/2 + "/10" + ChatColor.DARK_RED + " \u2764").create()));
        item.reset();
        buttons.put(getSlot(2, y), new PostMatchDataHealthButton(postMatchData.getTotalHits()));
        
        buttons.put(getSlot(8, y), new PostMatchDataOpponentButton(postMatchData));
        return (buttons);
    }

}