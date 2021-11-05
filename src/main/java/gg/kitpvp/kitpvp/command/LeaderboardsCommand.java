package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.leaderboards.menu.LeaderboardCategories;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;

public class LeaderboardsCommand {

    @Command(names = {"leaderboard", "leaderboards", "lb",  "lbs", "statstop", "top10"}, permission = "")
    public static void lb(Player player) {
        new LeaderboardCategories().openMenu(player);
    }

}
