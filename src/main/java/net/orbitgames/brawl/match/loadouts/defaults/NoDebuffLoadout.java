package net.orbitgames.brawl.match.loadouts.defaults;

import net.orbitgames.brawl.kit.item.Armor;
import net.orbitgames.brawl.kit.item.Items;
import net.orbitgames.brawl.match.loadouts.MatchLoadout;
import net.orbitgames.brawl.util.ItemBuilder;

import java.util.HashMap;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

public class NoDebuffLoadout extends MatchLoadout {

	public NoDebuffLoadout() {
		
		super(
				"No Debuff", 
				Material.POTION, 
				Armor.of(

						new ItemBuilder().withMaterial(Material.DIAMOND_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).create(),
						new ItemBuilder().withMaterial(Material.DIAMOND_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).create(),
						new ItemBuilder().withMaterial(Material.DIAMOND_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).create(),
						new ItemBuilder().withMaterial(Material.DIAMOND_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).create()),
				new Items(
						new ItemBuilder().withMaterial(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 3).enchant(Enchantment.FIRE_ASPECT, 2).create(),
						new ItemBuilder().withMaterial(Material.ENDER_PEARL).withAmount(16).create(), 
						new ItemBuilder().withMaterial(Material.COOKED_BEEF).withAmount(64).create(), 
						null, 
						null, 
						null, 
						null, 
						new ItemBuilder().withMaterial(Material.POTION).withData((byte)8259).create(), 
						new ItemBuilder().withMaterial(Material.POTION).withData((byte)8226).create(),
						null, 
						null, 
						null, 
						null, 
						null, 
						null, 
						null, 
						null,
						new ItemBuilder().withMaterial(Material.POTION).withData((byte)8226).create(),
						null, 
						null, 
						null, 
						null, 
						null, 
						null, 
						null, 
						null,
						new ItemBuilder().withMaterial(Material.POTION).withData((byte)8226).create(),
						null, 
						null, 
						null, 
						null, 
						null, 
						null, 
						null, 
						null,
						new ItemBuilder().withMaterial(Material.POTION).withData((byte)8226).create()), 
				null,
				50, 
				false, 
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
        return 2;
    }
}
