package gg.kitpvp.kitpvp.killstreaks.type;

import gg.kitpvp.kitpvp.killstreaks.Killstreak;
import gg.kitpvp.kitpvp.util.ItemBuilder;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class GoldenApples extends Killstreak {

	@Override
	public void onKill(Player player) {
		ItemStack icon = new ItemBuilder().withMaterial(getIcon()).withDisplayName(getDisplayName()).withAmount(getAmount()).withData(getIconData()).withLore(ItemBuilder.wrap(this.getDescription(), ChatColor.GRAY.toString())).create();
		
		if(player.getInventory().contains(icon) || player.getInventory().firstEmpty() != -1) {
			player.getInventory().addItem(icon);
		} else {
			for(int i = 0; i < player.getInventory().getSize(); i++) {
				ItemStack item = player.getInventory().getItem(i);
				if(item != null) {
					if(item.getType() == Material.MUSHROOM_SOUP || item.getType() == Material.BOW) {
						player.getInventory().setItem(i, new ItemBuilder().withMaterial(getIcon()).withDisplayName(getDisplayName()).withAmount(getAmount()).withData(getIconData()).withLore(ItemBuilder.wrap(this.getDescription(), ChatColor.GRAY.toString())).create());
						player.updateInventory();
						break;
					}
				}
			}
		}
	}

	@Override
	public void onActivate(Player player) {
		
	}
	
    public boolean isInteractable() {
    	return false;
    }
    
	@Override
	public String getName() {
		return ChatColor.GOLD + "Golden Apples";
	}

	@Override
	public Material getIcon() {
		return Material.GOLDEN_APPLE;
	}

	@Override
	public String getDisplayName() {
		return ChatColor.GOLD + "Golden Apples";
	}
	
	public byte getIconData() {
		return (byte)8193;
	}

	@Override
	public String getDescription() {
		return "Golden Apples from a 15 killstreak.";
	}

	@Override
	public Integer getAmount() {
		return 15;
	}
	
	@Override
	public int getId() {
		return 15;
	}

}
