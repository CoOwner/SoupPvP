package net.orbitgames.brawl.command;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.match.MatchHandler;
import net.orbitgames.brawl.match.gui.PostMatchDataMenu;
import net.orbitgames.spartan.command.Command;


import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.Param;

public class ViewMatchInvCommand {

    
    @Command(names = {"viewmatchinv", "_"}, permission = "")
    public static void lol2(Player sender, @Param(name = "player") UUID player) {
    	MatchHandler mh = Brawl.getInstance().getMatchHandler();
    	if(mh.getInventory(player) != null) {
    		(new PostMatchDataMenu(Profile.getByUuid(player).getName(), mh.getInventory(player))).openMenu(sender);
    	} else {
    		sender.sendMessage(ChatColor.RED + "Data has expired.");
    	}
    }
    
    
}
