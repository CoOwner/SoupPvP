package rip.mine.brawl.command;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.match.MatchHandler;
import rip.mine.brawl.match.gui.PostMatchDataMenu;
import rip.mine.brawl.profile.Profile;
import rip.mine.spartan.command.Command;


import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Param;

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
