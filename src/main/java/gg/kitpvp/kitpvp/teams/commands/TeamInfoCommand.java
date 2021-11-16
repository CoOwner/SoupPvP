package gg.kitpvp.kitpvp.teams.commands;

import java.util.Set;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.teams.Team;
import gg.kitpvp.kitpvp.teams.type.PlayerTeam;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;


public class TeamInfoCommand {

	/*@Command(names = { "team info", "t info", "f info", "faction info", "fac info", "team who", "t who", "f who", "faction who", "fac who", "team show", "t show", "f show", "faction show", "fac show", "team i", "t i", "f i", "faction i", "fac i" }, permission = "")
	public static void teamInfo(Player sender, @Param(name = "team", defaultValue = "self") String target) {
		 Profile profile = Profile.getByPlayer(sender);
		 if(target.equals("self")) {
			 if(profile.getFaction() == null) {
				 sender.sendMessage(ChatColor.RED + "Team not found!");
				 return;
			 }
			 profile.getFaction().sendTeamInfo(sender);
		 } else {
			 Set<Team> matchedFactions = Team.getAllByString(target);

			 if (matchedFactions.isEmpty()) {
				 sender.sendMessage(ChatColor.RED + "Team not found!");
				 return;
			 }

			 for (Team faction2 : matchedFactions) {
				 ((PlayerTeam)faction2).sendTeamInfo(sender);
			 }
		 }
	}*/
}
