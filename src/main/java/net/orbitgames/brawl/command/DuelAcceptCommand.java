package net.orbitgames.brawl.command;

import java.util.UUID;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.command.params.ChallengerParameterType;
import net.orbitgames.brawl.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import net.orbitgames.brawl.match.PlayerMatchInvite;
import net.orbitgames.spartan.command.Command;
import net.orbitgames.spartan.command.Param;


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
	