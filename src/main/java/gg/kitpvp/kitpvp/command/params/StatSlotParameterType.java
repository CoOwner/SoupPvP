package gg.kitpvp.kitpvp.command.params;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import gg.kitpvp.kitpvp.leaderboards.StatSlot;
import rip.mine.spartan.command.ParameterType;

public class StatSlotParameterType implements ParameterType<StatSlot> {

    @Override
    public StatSlot transform(CommandSender commandSender, String s) {
        StatSlot ss = StatSlot.parse(s);

        if (ss != null) {
            return ss;
        }
        commandSender.sendMessage(ChatColor.RED + "Error: No stat '" + s + "' exists.");
        return null;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> set, String s) {
        List<String> tab = new ArrayList<>();

        Stream.of(StatSlot.values())
                .map(ss -> ss.getFriendlyName().replace(" ", ""))
                .filter(ss -> StringUtil.startsWithIgnoreCase(ss, s))
                .collect(Collectors.toCollection(() -> tab));
        return tab;
    }
}
