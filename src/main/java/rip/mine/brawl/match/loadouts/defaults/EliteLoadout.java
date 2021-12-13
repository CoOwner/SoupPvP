package rip.mine.brawl.match.loadouts.defaults;

import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.match.loadouts.MatchLoadout;
import rip.mine.brawl.util.ItemBuilder;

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
