package rip.mine.brawl.listener;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.region.RegionUtil;
import org.bukkit.GameMode;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.CraftingInventory;

/**
 * Created by Chris
 * Date: 22/03/2020
 * Time: 14:16
 */
public class SpawnListener implements Listener {

//    @EventHandler
//    public void onEnderchestInteract(final PlayerInteractEvent e) {
//        final Player p = e.getPlayer();
//        if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getClickedBlock().getType() == Material.ENDER_CHEST) {
//            if (!p.hasPermission("kitpvp.enderchest")) {
//                e.setCancelled(true);
//                p.sendMessage(CC_SOUP.translate("&cPurchase the enderchest perk via /shop."));
//            }
//        }
//    }

    @EventHandler
    public void onInvClick(InventoryClickEvent e) {
        if(e.getWhoClicked().getGameMode() == GameMode.CREATIVE && e.getClickedInventory() instanceof CraftingInventory) {
            e.setCancelled(true);
        }
    }

//    @EventHandler
//    public void onPlayerFall(EntityDamageEvent event) {
//        boolean inSpawn = RegionUtil.inSpawn(event.getEntity().getLocation());
//
//        if (inSpawn) {
//            event.setCancelled(true);
//            return;
//        }
//
//        if (event.getCause() == EntityDamageEvent.DamageCause.FALL && event.getEntity().hasMetadata("JumpDamage")) {
//            event.setCancelled(true);
//            event.getEntity().removeMetadata("JumpDamage", Brawl.getInstance());
//        }
//    }
}
