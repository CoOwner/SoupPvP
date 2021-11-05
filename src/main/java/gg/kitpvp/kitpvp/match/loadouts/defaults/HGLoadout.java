package gg.kitpvp.kitpvp.match.loadouts.defaults;

import gg.kitpvp.kitpvp.kit.item.Armor;
import gg.kitpvp.kitpvp.kit.item.Items;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.util.ItemBuilder;

import java.util.HashMap;

import org.bukkit.Material;

public class HGLoadout extends MatchLoadout {

	public HGLoadout() {
		super(
				"HG", 
				Material.RED_MUSHROOM, 
				Armor.of(Material.AIR, Material.AIR, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS),
				new Items(new ItemBuilder().withMaterial(Material.STONE_SWORD).create(), new ItemBuilder().withMaterial(Material.BOWL).withAmount(64).create(), new ItemBuilder().withMaterial(Material.RED_MUSHROOM).withAmount(64).create(), new ItemBuilder().withMaterial(Material.BROWN_MUSHROOM).withAmount(64).create()), 
				null,
				40, 
				true, 
				false, 
				false,
				false, 
				-1, 
				1, 
				1, 
				new HashMap<>(), false);
	}

    @Override
    public int getWeight() {
        return 7;
    }
}
