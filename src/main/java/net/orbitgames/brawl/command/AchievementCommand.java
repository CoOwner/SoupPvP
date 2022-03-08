package net.orbitgames.brawl.command;

import net.orbitgames.brawl.profile.achievement.menu.AchievementMenu;
import net.orbitgames.spartan.command.Command;

import org.bukkit.entity.Player;

public class AchievementCommand {

    @Command(names = { "achievement", "a" }, permission = "")
    public static void achievements(Player sender) {

        new AchievementMenu().openMenu(sender);
    }
}
