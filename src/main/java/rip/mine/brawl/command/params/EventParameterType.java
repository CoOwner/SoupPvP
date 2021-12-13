package rip.mine.brawl.command.params;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.Game;
import rip.mine.spartan.command.ParameterType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

public class EventParameterType implements ParameterType<Game> {

    @Override
    public Game transform(CommandSender commandSender, String s) {
        for (Game game : Brawl.getInstance().getGameHandler().getGames()) {
            if (game.getName().replace(" ", "").equalsIgnoreCase(s)) {
                return game;
            }
        }

        commandSender.sendMessage(ChatColor.RED + "Error: No game '" + s + "' could be found.");
        return null;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> set, String s) {
        List<String> tab = new ArrayList<>();

        Brawl.getInstance().getGameHandler().getGames()
                .stream().filter(game -> StringUtil.startsWithIgnoreCase(game.getName(), s))
                .map(game -> game.getName().replace(" ", ""))
                .collect(Collectors.toCollection(() -> tab));
        return tab;
    }
}
