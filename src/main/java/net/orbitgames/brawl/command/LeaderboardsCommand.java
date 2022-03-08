package net.orbitgames.brawl.command;

import net.orbitgames.brawl.leaderboards.menu.LeaderboardCategories;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.Command;

public class LeaderboardsCommand {

    @Command(names = {"newlb"}, permission = "")
    public static void lb(Player player) {
        new LeaderboardCategories().openMenu(player);
    }

}
