package net.orbitgames.brawl.match.loadouts.defaults;

import net.orbitgames.brawl.kit.item.Armor;
import net.orbitgames.brawl.kit.item.Items;
import net.orbitgames.brawl.match.loadouts.MatchLoadout;
import net.orbitgames.brawl.util.ItemBuilder;

import java.util.HashMap;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class ArcadeLoadout extends MatchLoadout {

	public ArcadeLoadout() {
		super(
				"Arcade", 
				Material.BLAZE_POWDER,
				Armor.of(

						new ItemBuilder().withMaterial(Material.DIAMOND_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 4).create(),
						new ItemBuilder().withMaterial(Material.DIAMOND_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 4).create(),
						new ItemBuilder().withMaterial(Material.DIAMOND_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 4).create(),
						new ItemBuilder().withMaterial(Material.DIAMOND_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 4).create()),
				new Items(new ItemBuilder().withMaterial(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 5).enchant(Enchantment.FIRE_ASPECT, 1).create(), new ItemBuilder().withMaterial(Material.GOLDEN_APPLE).withAmount(5).create()),
				new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1), new PotionEffect(PotionEffectType.INCREASE_DAMAGE, Integer.MAX_VALUE, 0), new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0)},
				7, 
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
        return 3;
    }
}
