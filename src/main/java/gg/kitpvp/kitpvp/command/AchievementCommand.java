package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.profile.achievement.menu.AchievementMenu;
import rip.mine.spartan.command.Command;

import org.bukkit.entity.Player;

public class AchievementCommand {

    @Command(names = { "achievement", "a" }, permission = "")
    public static void achievements(Player sender) {

        new AchievementMenu().openMenu(sender);
    }
}
