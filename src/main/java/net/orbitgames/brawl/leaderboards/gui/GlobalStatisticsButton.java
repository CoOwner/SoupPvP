package net.orbitgames.brawl.leaderboards.gui;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.leaderboards.Leaderboards;
import net.orbitgames.brawl.util.SimpleOfflinePlayer;
import net.orbitgames.brawl.util.Style;
import lombok.AllArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.craftbukkit.libs.joptsimple.internal.Strings;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.spartan.menu.Button;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@AllArgsConstructor
public class GlobalStatisticsButton extends Button {

    @Override
    public String getName(Player player) {
        return ChatColor.GOLD + "Global Elo" + ChatColor.GRAY + " " + Brawl.getVerticalLine() + " " + ChatColor.WHITE + "Top 10";
    }

    @Override
    public List<String> getDescription(Player player) {
        List<String> data = new ArrayList<>();
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 30));
        Map.Entry<UUID, Integer>[] top = Leaderboards.retrieve("global");


        for (int i = 0; i < Math.min(10, top.length); i++) {
            int rank = i + 1;

            String base = (rank == 1 ? ChatColor.GOLD + "1" : (rank <= 3 ? ChatColor.YELLOW.toString() + rank  : ChatColor.WHITE.toString() + rank))
            		+ ChatColor.GRAY + " " + Brawl.getVerticalLine() + " " + ChatColor.WHITE + (Bukkit.getPlayer(top[i].getKey()) != null ? Bukkit.getPlayer(top[i].getKey()).getDisplayName() : SimpleOfflinePlayer.getByUuid(top[i].getKey()).getName())
            		+ ChatColor.WHITE + ": " + ChatColor.GOLD + 
                    Style.DOUBLE_FORMAT.format(top[i].getValue());

            data.add(base);


        }
//        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 30));
//        int rank = Leaderboards.position("global", player.getUniqueId());
//        data.add(ChatColor.WHITE + "Your Position: " + ChatColor.GOLD + (rank == -1 ? ChatColor.RED + "Unranked" : rank + "/" + top.length));
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 30));
        return data;
    }

    @Override
    public Material getMaterial(Player player) {
        return Material.NETHER_STAR;
    }

    @Override
    public byte getDamageValue(Player player) {
        return 0;
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {

    }
}
