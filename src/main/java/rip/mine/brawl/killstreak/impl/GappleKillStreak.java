package rip.mine.brawl.killstreak.impl;

import rip.mine.brawl.killstreak.KillStreak;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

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
