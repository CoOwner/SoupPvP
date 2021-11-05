package gg.kitpvp.kitpvp.match;

import lombok.Data;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

@Data
public class Rematch {
	
    public static final ItemStack   REMATCH_ITEM;
 
    static {

    	REMATCH_ITEM = new ItemStack(Material.BLAZE_POWDER);
    	
        ItemMeta meta = REMATCH_ITEM.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Rematch Opponent" + ChatColor.GRAY + " (Right Click)");

        REMATCH_ITEM.setItemMeta(meta);
    }

}