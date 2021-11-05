package gg.kitpvp.kitpvp.killstreak.impl;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import gg.kitpvp.kitpvp.killstreak.KillStreak;

public class GappleKillStreak extends KillStreak {

    @Override
    public ItemStack getItem() {
        return new ItemStack(Material.GOLDEN_APPLE, 15);
    }

    @Override
    public String getDisplayMessage() {
        return "15 Gapples";
    }

    @Override
    public int getStreak() {
        return 15;
    }
}
