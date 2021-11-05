package gg.kitpvp.kitpvp.killstreaks.type;

import gg.kitpvp.kitpvp.killstreaks.Killstreak;
import gg.kitpvp.kitpvp.util.ItemBuilder;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class RegenV extends Killstreak {

	@Override
	public void onKill(Player player) {
		ItemStack icon = new ItemStack(Material.POTION, 1);
    	PotionMeta meta = (PotionMeta) icon.getItemMeta();
    	meta.addCustomEffect(new PotionEffect(PotionEffectType.REGENERATION, 600, 4), true);
    	icon.setItemMeta(meta);
		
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
		return ChatColor.LIGHT_PURPLE + "Regen V";
	}

	@Override
	public Material getIcon() {
		return Material.POTION;
	}

	@Override
	public String getDisplayName() {
		return ChatColor.LIGHT_PURPLE + "Regen V";
	}
	
	public byte getIconData() {
		return (byte)8193;
	}

	@Override
	public String getDescription() {
		return "Consume in order to receive Regeneration V for 30s";
	}

	@Override
	public Integer getAmount() {
		return 1;
	}
	
	@Override
	public int getId() {
		return 10;
	}

}
