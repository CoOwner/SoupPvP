package rip.mine.brawl.command;

import rip.mine.brawl.profile.achievement.menu.AchievementMenu;
import rip.mine.spartan.command.Command;

import org.bukkit.entity.Player;

public class AchievementCommand {

    @Command(names = { "achievement", "a" }, permission = "")
    public static void achievements(Player sender) {

        new AchievementMenu().openMenu(sender);
    }
}
