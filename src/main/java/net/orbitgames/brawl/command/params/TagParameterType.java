package net.orbitgames.brawl.command.params;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import net.orbitgames.brawl.region.Tag;
import net.orbitgames.spartan.command.ParameterType;

public class TagParameterType implements ParameterType<Tag> {

    @Override
    public Tag transform(CommandSender commandSender, String s) {
        for (Tag tag : Tag.values()) {
            if (tag.name().equalsIgnoreCase(s)) {
                return tag;
            }
        }

        commandSender.sendMessage(ChatColor.RED + "Error: No tag '" + s + "' could be found.");
        return null;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> set, String s) {
        List<String> tab = new ArrayList<>();

        for (Tag tag : Tag.values()) {
            if (StringUtil.startsWithIgnoreCase(tag.name(), s)) {
                tab.add(tag.name());
            }
        }
        return tab;
    }
}
