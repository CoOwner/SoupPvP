package gg.kitpvp.kitpvp.match.gui.button;

import java.util.List;

import lombok.AllArgsConstructor;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import rip.mine.spartan.menu.Button;

@AllArgsConstructor
public class LoadoutDuelButton extends Button {
    private MatchLoadout loadout;
    private Player target;
    @Override
    public String getName(Player player) {
    	return ChatColor.GOLD.toString() + ChatColor.BOLD + loadout.getName();
    }

    @Override
    public List<String> getDescription(Player player) {
        return null;
    }
   
    @Override
    public Material getMaterial(Player player) {
        return loadout.getIcon();
    }

    @Override
    public byte getDamageValue(Player player) {
        return (byte) (loadout.getIcon() == Material.RAW_FISH ? 3 : (loadout.getIcon() == Material.POTION ? 16421 : 0));
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {

    	playSuccess(player);
    	KitsPlugin.getInstance().getMatchHandler().quickMatch(player, target, loadout);
    	player.closeInventory();

    }
}
