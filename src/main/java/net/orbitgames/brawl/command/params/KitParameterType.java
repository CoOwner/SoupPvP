package net.orbitgames.brawl.command.params;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.kit.Kit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import net.orbitgames.spartan.command.ParameterType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class KitParameterType implements ParameterType<Kit> {

    @Override
    public Kit transform(CommandSender commandSender, String s) {
        for (Kit kit : Brawl.getInstance().getKitHandler().getKits()) {
            if (kit.getName().equalsIgnoreCase(s)) {
                return kit;
            }
        }

        commandSender.sendMessage(ChatColor.RED + "Error: No kit '" + s + "' could be found.");
        return null;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> set, String s) {
        List<String> tab = new ArrayList<>();

        Brawl.getInstance().getKitHandler().getKits()
                .stream().filter(kit -> StringUtil.startsWithIgnoreCase(kit.getName(), s))
                .map(kit -> kit.getName())
                .collect(Collectors.toCollection(() -> tab));
        return tab;
    }
}
