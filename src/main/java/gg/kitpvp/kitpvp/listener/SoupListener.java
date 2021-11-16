package gg.kitpvp.kitpvp.listener;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.match.Match;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Sign;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class SoupListener implements Listener {

	@EventHandler
	public void onSign(SignChangeEvent event) {
		if (event.getLine(0).equalsIgnoreCase("[Soup]") && event.getPlayer().isOp()) {
			event.setLine(0, ChatColor.GOLD + "[Soup]");
			event.setLine(1, "Click here");
			event.setLine(2, "to refill");
			event.setLine(3, "your soups.");
		}
	}
	
    @EventHandler
    public void onFoodLoss(FoodLevelChangeEvent event) {
    	if(event.getEntity() instanceof Player) {
    		Player player = ((Player)event.getEntity());
    		Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(player);
    		if(match != null && match.contains(player) && !match.getKitType().isSoup() && !match.getKitType().isSumo()) return;
    		
    		event.setCancelled(true);
    		event.setFoodLevel(20);
    	}

    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {

//        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
//
//            double h = ((Damageable)event.getPlayer()).getHealth();
//
//            if (event.getPlayer().getItemInHand().getTypeId() == 282 && h < 20D) {
//
//                event.setCancelled(true);
//                Player player = event.getPlayer();
//                player.setHealth((((Damageable)player).getHealth() + 7) > 20D ? 20 : ((Damageable)player).getHealth() + 7);
//                player.getItemInHand().setType(Material.BOWL);
//
//            } else if (event.getPlayer().getItemInHand().getTypeId() == 282 && event.getPlayer().getFoodLevel() < 20) {
//
//                event.setCancelled(true);
//                Player player = event.getPlayer();
//                player.setFoodLevel((player.getFoodLevel() + 7) > 20D ? 20 : player.getFoodLevel() + 7);
//                player.getItemInHand().setType(Material.BOWL);
//            }
//        }

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
        	if (event.getClickedBlock().getState() instanceof Sign) {
        		Sign sign = (Sign) event.getClickedBlock().getState();
        		if(sign.getLine(0).equalsIgnoreCase(ChatColor.GOLD + "[Soup]")) {
        			Inventory inventory = Bukkit.createInventory(null, 27, "Soups");
        			for(int i = 0; i < inventory.getSize(); i++) {
        				inventory.setItem(i, new ItemStack(Material.MUSHROOM_SOUP));
        			}
        			event.getPlayer().openInventory(inventory);
        		}
        	}
        }
    }
}
