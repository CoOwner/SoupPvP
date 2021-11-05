package gg.kitpvp.kitpvp.killstreaks.type;

import gg.kitpvp.kitpvp.killstreaks.Killstreak;
import gg.kitpvp.kitpvp.util.ItemBuilder;
import net.minecraft.server.v1_8_R3.AttributeInstance;
import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.GenericAttributes;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.inventory.ItemStack;

public class SpawnHorse extends Killstreak {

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
			Horse horse = (Horse) player.getWorld().spawn(player.getLocation(), Horse.class);
			horse.setAdult();
			horse.setAgeLock(true);
			horse.setOwner(player);
			horse.setVariant(Horse.Variant.HORSE);
			horse.setColor(Horse.Color.WHITE);
			horse.setStyle(Horse.Style.NONE);
			AttributeInstance speed = ((EntityLiving) ((CraftEntity) horse).getHandle()).getAttributeInstance(GenericAttributes.c);
			speed.setValue(0.75D);
			horse.setJumpStrength(1.0D);
			horse.getInventory().setSaddle(new ItemStack(Material.SADDLE));
	        horse.setMaxHealth(30.0D);
	        horse.setHealth(30.0D);
	        horse.setCustomName(ChatColor.GOLD + player.getName() + ChatColor.YELLOW + "'s horse");
	        horse.setCustomNameVisible(true);
	        horse.setPassenger(player);
			player.sendMessage(ChatColor.YELLOW + "You have spawned your horse.");
		}
	}
	
	@EventHandler
	public void onVehicleExitEvent(VehicleExitEvent event) {
		if (event.getVehicle() instanceof Horse) {
			Horse horse = (Horse) event.getVehicle();
			if (horse.getPassenger() instanceof Player) {
				Player player = (Player) horse.getPassenger();
				player.sendMessage(ChatColor.RED + "Your horse has been removed as you have left it.");
				horse.remove();
			}
		}
	}
	
	@Override
	public String getName() {
		return ChatColor.WHITE + "Horse";
	}

	@Override
	public Material getIcon() {
		return Material.EGG;
	}

	@Override
	public String getDisplayName() {
		return ChatColor.GOLD + "Spawn Horse" + ChatColor.GRAY + " (Right Click)";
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
