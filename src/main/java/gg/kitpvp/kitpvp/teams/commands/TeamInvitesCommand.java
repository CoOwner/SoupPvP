package gg.kitpvp.kitpvp.teams.commands;

import java.util.HashSet;
import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.teams.type.PlayerTeam;
import rip.mine.spartan.command.Command;
import gg.kitpvp.kitpvp.util.SimpleOfflinePlayer;

public class TeamInvitesCommand {

	
	/*@Command(names = { "team invites", "t invites", "f invites", "faction invites", "fac invites" }, permission = "")
    public static void teamInvites(Player sender) {
		StringBuilder yourInvites = new StringBuilder();
		HashSet<PlayerTeam> factionsInvitedTo = new HashSet<>();
        Profile profile = Profile.getByPlayer(sender);

        for (PlayerTeam faction : PlayerTeam.getPlayerFactions()) {
            if (faction.getInvitedPlayers().containsKey(sender.getUniqueId())) {
                factionsInvitedTo.add(faction);
                yourInvites.append(ChatColor.GOLD).append(faction.getName()).append(ChatColor.YELLOW).append(", ");
            }
        }
        if (yourInvites.length() > 2) {
            yourInvites.setLength(yourInvites.length() - 2);
        }
        else {
            yourInvites.append(ChatColor.RED).append("No pending invitations.");
        }
        sender.sendMessage(ChatColor.YELLOW + "Your Invites: " + yourInvites.toString());
        if (profile.getFaction() != null) {
        	PlayerTeam faction = profile.getFaction();
        	StringBuilder invitedToYourTeam = new StringBuilder();
            if (!faction.getInvitedPlayers().isEmpty()) {

            	for (UUID invitedPlayer : faction.getInvitedPlayers().keySet()) {
                    SimpleOfflinePlayer offlinePlayer = SimpleOfflinePlayer.getByUuid(invitedPlayer);
                    if (offlinePlayer != null) {
                    	invitedToYourTeam.append(ChatColor.GOLD).append(offlinePlayer.getName()).append(ChatColor.YELLOW).append(", ");
                    }
                }

            	if (invitedToYourTeam.length() > 2) {
            		invitedToYourTeam.setLength(invitedToYourTeam.length() - 2);
            	} else {
                    invitedToYourTeam.append(ChatColor.RED).append("No pending invitations.");
                }
                sender.sendMessage(ChatColor.YELLOW + "Invited to your Team: " + invitedToYourTeam.toString());
            }
        }
	}*/
}
