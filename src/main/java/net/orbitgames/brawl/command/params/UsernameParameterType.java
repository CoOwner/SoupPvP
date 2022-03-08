package net.orbitgames.brawl.command.params;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.md_5.bungee.api.chat.TextComponent;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.orbitgames.spartan.command.ParameterType;

public class UsernameParameterType implements ParameterType<UsernameParameterType.Username> {


    @Override
    public Username transform(CommandSender commandSender, String s) {
        return new Username(s.equalsIgnoreCase("§") ? commandSender.getName() : s);
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> set, String s) {
        return Collections.emptyList();
    }

    @AllArgsConstructor
    @Data
    public static class Username {
        private String name;

        public void notFound(Player sender) {
            TextComponent header = new TextComponent("No player with the name " + name + " found.");
            header.setColor(net.md_5.bungee.api.ChatColor.RED);

            sender.spigot().sendMessage(header);

        }
    }
}
