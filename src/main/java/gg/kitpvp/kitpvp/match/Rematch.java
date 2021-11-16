package gg.kitpvp.kitpvp.match;

import lombok.Data;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static gg.kitpvp.kitpvp.match.MatchHandler.REMATCH_TIMEOUT;

@Data
public class Rematch {
	
    public static final ItemStack REQUEST_REMATCH_ITEM;
    public static final ItemStack SENT_REMATCH_ITEM;
    public static final ItemStack ACCEPT_REMATCH_ITEM;

    static {

    	REQUEST_REMATCH_ITEM = new ItemStack(Material.DIAMOND);
        SENT_REMATCH_ITEM = new ItemStack(Material.EMERALD);
        ACCEPT_REMATCH_ITEM = new ItemStack(Material.EMERALD);

        ItemMeta meta = REQUEST_REMATCH_ITEM.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Request Rematch" + ChatColor.GRAY + " (Right Click)");

        REQUEST_REMATCH_ITEM.setAmount(REMATCH_TIMEOUT);
        REQUEST_REMATCH_ITEM.setItemMeta(meta);
    }

}