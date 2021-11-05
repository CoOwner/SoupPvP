package gg.kitpvp.kitpvp.match.loadouts.defaults;

import gg.kitpvp.kitpvp.kit.item.Armor;
import gg.kitpvp.kitpvp.kit.item.Items;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.util.ItemBuilder;

import java.util.HashMap;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class RefillLoadout extends MatchLoadout {

	public RefillLoadout() {
		super(
				"Refill", 
				Material.MUSHROOM_SOUP, 
				Armor.of(Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS),
				new Items(new ItemBuilder().withMaterial(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).create()), 
				new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1)},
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
        return 6;
    }
}
