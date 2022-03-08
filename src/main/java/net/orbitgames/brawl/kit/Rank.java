package net.orbitgames.brawl.kit;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;

@AllArgsConstructor
public enum Rank {
    HIGHROLLER(Color.PURPLE, "Highroller", ChatColor.DARK_PURPLE, Material.GOLDEN_APPLE),
    EPIC(Color.BLUE, "Epic", ChatColor.BLUE, Material.LAPIS_ORE),
    PRO(Color.ORANGE, "PRO", ChatColor.GOLD, Material.GOLD_INGOT),
    MVP(Color.AQUA, "MVP", ChatColor.AQUA, Material.DIAMOND),
    VIP(Color.GREEN, "VIP", ChatColor.GREEN, Material.EMERALD);

    @Getter private Color color;
    @Getter private String name;
    @Getter private ChatColor chatColor;
    @Getter private Material material;

}
