package gg.kitpvp.kitpvp.killstreaks.type;

import gg.kitpvp.kitpvp.killstreaks.Killstreak;
import gg.kitpvp.kitpvp.util.ItemBuilder;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class FullRepair extends Killstreak {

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
		ItemStack item = player.getItemInHand();
		if(item != null && item.getType() == getIcon() && item.getItemMeta().getDisplayName().contains(getDisplayName())) {
			if(item.getAmount() <= 1) {
				player.setItemInHand(null);
			} else {
				item.setAmount(item.getAmount() - 1);
			}
			for(ItemStack content : player.getInventory().getContents()) {
				if(content != null && content.getType().getMaxDurability() > 0) {
					content.setDurability((short)0);
				}
			}
			for(ItemStack content : player.getInventory().getArmorContents()) {
				if(content != null && content.getType().getMaxDurability() > 0) {
					content.setDurability((short)0);
				}
			}
			player.sendMessage(ChatColor.YELLOW + "You have repaired all items in your inventory.");
		}
	}
	
	@Override
	public String getName() {
		return ChatColor.WHITE + "Full Repair";
	}

	@Override
	public Material getIcon() {
		return Material.ANVIL;
	}

	@Override
	public String getDisplayName() {
		return ChatColor.GOLD + "Full Repair" + ChatColor.GRAY + " (Right Click)";
	}

	@Override
	public String getDescription() {
		return "Repair any damageable items that are in your inventory.";
	}

	@Override
	public Integer getAmount() {
		return 1;
	}
	
	@Override
	public int getId() {
		return 5;
	}

}
