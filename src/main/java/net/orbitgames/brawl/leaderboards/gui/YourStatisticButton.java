package net.orbitgames.brawl.leaderboards.gui;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.Style;
import lombok.AllArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.craftbukkit.libs.joptsimple.internal.Strings;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.spartan.menu.Button;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
public class YourStatisticButton extends Button {
	
    private Profile profile;

    @Override
    public String getName(Player player) {
        return ChatColor.GOLD + player.getName() + ChatColor.GRAY + " " + Brawl.getVerticalLine() + " " + ChatColor.WHITE + "Statistics";
    }

    @Override
    public List<String> getDescription(Player player) {
        List<String> data = new ArrayList<>();
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 30));
        for(StatSlot entry : StatSlot.values()) {
        	data.add(ChatColor.WHITE + entry.getFriendlyName() + ": " + ChatColor.GOLD + (profile.getStats().getStatSlots().containsKey(entry) ? Style.DOUBLE_FORMAT.format(profile.getStats().get(entry)) : 0));
        }
        data.add(ChatColor.WHITE + "Global Elo: " + ChatColor.GOLD + profile.getGlobalElo());
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 30));
        return data;
    }

    @Override
    public Material getMaterial(Player player) {
        return Material.SKULL_ITEM;
    }

    @Override
    public byte getDamageValue(Player player) {
        return (byte)3;
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {

    }
}
