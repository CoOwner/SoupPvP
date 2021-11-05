package gg.kitpvp.kitpvp.kit.type.defaults;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import gg.kitpvp.kitpvp.kit.Kit;
import gg.kitpvp.kitpvp.kit.item.Armor;
import gg.kitpvp.kitpvp.kit.item.Items;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.List;

public class Pro extends Kit {

    @Override
    public Material getIcon() {
        return Material.IRON_CHESTPLATE;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Made only for the best players",
                "out there, this kit features",
                "no enchantments and no effects.");
    }

    @Override
    public Armor getArmor() {
        return Armor.of(
                Material.IRON_HELMET,
                Material.IRON_CHESTPLATE,
                Material.IRON_LEGGINGS,
                Material.IRON_BOOTS
        );
    }


    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
        };
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(
                        Material.DIAMOND_SWORD).enchant(Enchantment.DURABILITY, 3).build()
        );
    }

    @Override
    public int getCost() {
        return 0;
    }

    @Override
    public void onSelect(Player player) {
//        player.setMetadata("PRO_CREDITS", new FixedMetadataValue(KitsPlugin.getInstance(), true)); // remember to remove if player is dead & if player switch kits --- NOT USED ANYMORE
    }

    @Override
    public int getId() {
        return 3;
    }

    @Override
    public boolean isFree() {
        return true;
    }
}

