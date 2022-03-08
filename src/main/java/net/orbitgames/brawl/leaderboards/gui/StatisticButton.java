package net.orbitgames.brawl.leaderboards.gui;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.leaderboards.Leaderboards;
import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.util.Style;
import net.orbitgames.brawl.util.SimpleOfflinePlayer;
import net.orbitgames.spartan.menu.Button;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.AllArgsConstructor;

import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

@AllArgsConstructor
public class StatisticButton extends Button {
    private StatSlot statSlot;

    @Override
    public String getName(Player player) {
        return ChatColor.GOLD + statSlot.getFriendlyName() + ChatColor.GRAY + " " + Brawl.getVerticalLine() + " " + ChatColor.WHITE + "Top 10";
    }

    @Override
    public List<String> getDescription(Player player) {
        List<String> data = new ArrayList<>();
        data.add(0, ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 30));
        Map.Entry<UUID, Double>[] top = Leaderboards.retrieve(statSlot);

        for (int i = 0; i < Math.min(10, top.length); i++) {
            int rank = i + 1;
            String base = (rank == 1 ? ChatColor.GOLD : (rank <= 3 ? ChatColor.YELLOW : ChatColor.WHITE)) + "" + rank + ChatColor.GRAY + " " + Brawl.getVerticalLine() + " "
            		+ ChatColor.WHITE + (Bukkit.getPlayer(top[i].getKey()) != null ? Bukkit.getPlayer(top[i].getKey()).getDisplayName() : SimpleOfflinePlayer.getByUuid(top[i].getKey()).getName()) + ChatColor.WHITE + ": " + ChatColor.GOLD + (statSlot == StatSlot.KDR ? Style.DOUBLE_FORMAT.format(top[i].getValue()) : Style.DOUBLE_FORMAT.format(top[i].getValue()));
            data.add(base);


        }
//        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 30));
//        data.add(ChatColor.GOLD + "Your Position: " + (Leaderboards.position(statSlot, player.getUniqueId()) == 0 ? ChatColor.RED + "Unranked" : ChatColor.GOLD + "#" + Leaderboards.position(statSlot, player.getUniqueId())));
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 30));
        return data;
    }

    @Override
    public Material getMaterial(Player player) {
        return Material.BOOK;
    }

    @Override
    public byte getDamageValue(Player player) {
        return 0;
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {

    }
}
