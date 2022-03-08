package net.orbitgames.brawl.command.params;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.match.PlayerMatchInvite;
import net.orbitgames.brawl.util.SimpleOfflinePlayer;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang.StringUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.ParameterType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ChallengerParameterType implements ParameterType<ChallengerParameterType.Challenger> {

    private Set<String> getChallengers(CommandSender sender) {
        Set<String> names = new HashSet<>();

        for (PlayerMatchInvite pmi : Brawl.getInstance().getMatchHandler().getAllPlayerInvites(((Player) sender).getUniqueId())) {
        	names.add(SimpleOfflinePlayer.getByUuid(pmi.getSender()).getName());
        }

        return names;
    }


    @Override
    public Challenger transform(CommandSender commandSender, String s) {

        if (s.equalsIgnoreCase("§")) {
            return new Challenger(null);
        }

        for (String str : getChallengers(commandSender)) {
            if (str.equalsIgnoreCase(s)) {
                return new Challenger(str);
            }
        }

        commandSender.sendMessage("§cYou don't have a duel invite from " + s + ".");
        return null;

    }

    @Override
    public List<String> tabComplete(Player player, Set<String> set, String s) {
        return getChallengers(player).stream().filter(n -> StringUtils.startsWithIgnoreCase(n, s)).collect(Collectors.toList());
    }

    @AllArgsConstructor
    @Data
    public static class Challenger {
        private String name;

    }
}
