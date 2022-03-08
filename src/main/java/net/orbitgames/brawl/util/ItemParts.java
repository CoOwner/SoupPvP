package net.orbitgames.brawl.util;

import org.bukkit.Material;
import net.orbitgames.pivot.util.ItemUtils.ItemData;

import java.util.ArrayList;
import java.util.List;

public class ItemParts {

    public static ItemData[] armorOf(ArmorPart part) {
        List<ItemData> data = new ArrayList<>();

        for (ArmorType at : ArmorType.values()) {
            data.add(new ItemData(Material.valueOf(at.name() + "_" + part.name()), (short) 0));
        }

        return data.toArray(new ItemData[data.size()]);
    }

    public static ItemData[] swords() {
        List<ItemData> data = new ArrayList<>();

        for (SwordType at : SwordType.values()) {
            data.add(new ItemData(Material.valueOf(at.name() + "_SWORD"), (short) 0));
        }

        return data.toArray(new ItemData[data.size()]);
    }

    public enum ArmorPart {
        HELMET, CHESTPLATE, LEGGINGS, BOOTS
    }

    public enum ArmorType {
        DIAMOND, IRON, GOLD, LEATHER
    }

    public enum SwordType {
        DIAMOND, IRON, GOLD, STONE
    }


}
