package rip.mine.brawl.command;

import rip.mine.brawl.leaderboards.menu.LeaderboardCategories;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;

public class LeaderboardsCommand {

    @Command(names = {"newlb"}, permission = "")
    public static void lb(Player player) {
        new LeaderboardCategories().openMenu(player);
    }

}
