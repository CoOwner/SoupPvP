package gg.kitpvp.kitpvp.teams.commands;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;

import mkremins.fanciful.FancyMessage;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.teams.type.PlayerTeam;
import rip.mine.spartan.command.Command;


import com.google.common.base.Strings;
import rip.mine.spartan.command.Param;

public class TeamListCommand {

	/*@Command(names = { "team list", "t list", "f list", "faction list", "fac list" }, permission = "")
	public static void teamList(Player sender, @Param(name = "page", defaultValue = "1") int page) {
		if (page < 1) {
			sender.sendMessage(ChatColor.RED + "You cannot view a page less than 1");
			return;
		}
		
        HashMap<PlayerTeam, Integer> factions = new HashMap<>();
        
        for (PlayerTeam playerTeam : PlayerTeam.getPlayerFactions()) {
            if (playerTeam.getOnlinePlayers().size() > 0) {
                factions.put(playerTeam, playerTeam.getOnlinePlayers().size());
            }
        }

		
		if(factions.isEmpty()) {
			sender.sendMessage(ChatColor.RED + "No teams online!");
			return;
		}
		
		int maxPages = factions.size() / 10;
		++maxPages;
		if (page > maxPages) {
			page = maxPages;
		}
        int start = (page - 1) * 10;
        LinkedHashMap<PlayerTeam, Integer> sortedTeamPlayerCount = sortByValues(factions);
        int index = 0;
		sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
		sender.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "Team List" + ChatColor.GRAY + " (Page " + page + "/" + maxPages + ")");
		for (Map.Entry<PlayerTeam, Integer> teamEntry : sortedTeamPlayerCount.entrySet()) {
            if (++index < start) {
                continue;
            }
            if (index > start + 10) {
                break;
            }
            new FancyMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + index + ". " + ChatColor.YELLOW + teamEntry.getKey().getName() + ChatColor.GRAY + " (" + teamEntry.getValue() + "/" + teamEntry.getKey().getAllPlayerUuids().size() + ")")
            .tooltip(ChatColor.YELLOW + "Click to view team info")
            .command("/t info " + teamEntry.getKey().getName())
            .send(sender);
        }
		sender.sendMessage(ChatColor.YELLOW + "You are currently on " + ChatColor.GOLD + "Page " + page + "/" + maxPages + ChatColor.YELLOW + ".");
        sender.sendMessage(ChatColor.YELLOW + "To view other pages, use " + ChatColor.GOLD + "/t list <page#>" + ChatColor.YELLOW + ".");
		sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
		
	}
	
    private static LinkedHashMap<PlayerTeam, Integer> sortByValues(HashMap<PlayerTeam, Integer> map) {
        LinkedList<Map.Entry<PlayerTeam, Integer>> list = new LinkedList<Map.Entry<PlayerTeam, Integer>>(map.entrySet());
        Collections.sort(list, new Comparator<Map.Entry<PlayerTeam, Integer>>() {
            @Override
            public int compare(Map.Entry<PlayerTeam, Integer> o1, Map.Entry<PlayerTeam, Integer> o2) {
                return o2.getValue().compareTo(o1.getValue());
            }
        });
        LinkedHashMap<PlayerTeam, Integer> sortedHashMap = new LinkedHashMap<PlayerTeam, Integer>();
        for (Map.Entry<PlayerTeam, Integer> entry : list) {
            sortedHashMap.put(entry.getKey(), entry.getValue());
        }
        return sortedHashMap;
    }*/
}
