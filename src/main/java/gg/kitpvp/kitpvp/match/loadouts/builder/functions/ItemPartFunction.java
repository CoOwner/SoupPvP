package gg.kitpvp.kitpvp.match.loadouts.builder.functions;

import com.google.common.base.Function;

import org.bukkit.enchantments.Enchantment;

import gg.kitpvp.kitpvp.match.loadouts.builder.CustomPart;
import gg.kitpvp.kitpvp.match.loadouts.builder.ItemPart;
import gg.kitpvp.kitpvp.match.loadouts.builder.values.CustomEnchantmentValue;
import gg.kitpvp.kitpvp.match.loadouts.builder.values.CustomItemValue;
import gg.kitpvp.kitpvp.match.loadouts.builder.values.CustomValue;

import java.util.HashMap;
import java.util.Map;

public class ItemPartFunction implements Function<CustomPart<ItemPart>, ItemPart> {

    @Override
    public ItemPart apply(CustomPart customPart) {

        Map<Enchantment, Integer> enchts = new HashMap<>();

        CustomValue priamry = customPart.getCurrentPrimary();

        if (priamry instanceof CustomItemValue) {

            if (customPart.hasSecondary()) {
                CustomValue secondary = customPart.getCurrentSecondary();

                if (secondary.getIntData() > 0 && secondary instanceof CustomEnchantmentValue) {
                    enchts.put(((CustomEnchantmentValue) secondary).getData(), secondary.getIntData());
                }
            }

            return new ItemPart(((CustomItemValue) priamry).getData(), priamry.getShortData(), enchts);

        } else {
            return null;
        }

    }
}
