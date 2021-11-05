package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.match.MatchHandler;
import gg.kitpvp.kitpvp.match.gui.PostMatchDataMenu;
import gg.kitpvp.kitpvp.profile.Profile;
import rip.mine.spartan.command.Command;


import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Param;

public class ViewMatchInvCommand {

    
    @Command(names = {"viewmatchinv", "_"}, permission = "")
    public static void lol2(Player sender, @Param(name = "player") UUID player) {
    	MatchHandler mh = KitsPlugin.getInstance().getMatchHandler();
    	if(mh.getInventory(player) != null) {
    		(new PostMatchDataMenu(Profile.getByUuid(player).getName(), mh.getInventory(player))).openMenu(sender);
    	} else {
    		sender.sendMessage(ChatColor.RED + "Data has expired.");
    	}
    }
    
    
}
