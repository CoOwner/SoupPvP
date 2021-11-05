package gg.kitpvp.kitpvp.match.loadouts.defaults;

import gg.kitpvp.kitpvp.kit.item.Armor;
import gg.kitpvp.kitpvp.kit.item.Items;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.util.ItemBuilder;

import java.util.HashMap;

import org.bukkit.Material;

public class EliteLoadout extends MatchLoadout {

	public EliteLoadout() {
		super(
				"Elite", 
				Material.DIAMOND_SWORD, 
				Armor.of(Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS),
				new Items(new ItemBuilder().withMaterial(Material.DIAMOND_SWORD).create()), 
				null,
				8, 
				true, 
				true, 
				false,
				false, 
				-1, 
				1, 
				1, 
				new HashMap<>(), false);
	}

    @Override
    public int getWeight() {
        return 4;
    }
}
