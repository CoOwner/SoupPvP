package rip.mine.brawl.command;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.command.params.ChallengerParameterType;
import rip.mine.brawl.match.PlayerMatchInvite;
import rip.mine.brawl.profile.Profile;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;


public class DuelAcceptCommand {

    @Command(names = "accept", permission = "")
    public static void accept(Player sender, @Param(name = "player", defaultValue = "§") ChallengerParameterType.Challenger challenger) {
    	String name = challenger.getName();
    	UUID uuid = name == null ? null : Bukkit.getPlayer(name).getUniqueId();
        Profile profile = Profile.getByUuid(sender.getUniqueId());
        if(!profile.isDuelMode()) {
        	sender.sendMessage(ChatColor.RED + "You must be in the duel arena to accept duel requests.");
        	return;
        }
        if (!Profile.getByUuid(uuid).isDuelMode() || Brawl.getInstance().getMatchHandler().isInMatch(Bukkit.getPlayer(name))) {
        	sender.sendMessage(ChatColor.RED + "That player is not in the duel arena.");
        	return;
        }
        
        PlayerMatchInvite pmi = Brawl.getInstance().getMatchHandler().getPlayerInvite(uuid, sender.getUniqueId());
        Brawl.getInstance().getMatchHandler().acceptInvitation(pmi);
    }

}
	