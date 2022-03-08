package net.orbitgames.brawl.teams.commands;

public class TeamLeaveCommand {

	/*@Command(names = { "team leave", "t leave", "f leave", "faction leave", "fac leave" }, permission = "")
    public static void teamLeave(Player sender) {
		Profile profile = Profile.getByPlayer(sender);
		PlayerTeam faction = profile.getFaction();
		
        if (faction == null) {
            sender.sendMessage(ChatColor.RED + "You are not on a team!");
            return;
        }
        
        if (faction.getLeader().equals(sender.getUniqueId())) {
            sender.sendMessage(ChatColor.RED + "Please choose a new leader before leaving your team!");
            return;
        }

        faction.getMembers().remove(sender.getUniqueId());
        faction.getOfficers().remove(sender.getUniqueId());
        profile.setFaction(null);
      
        faction.sendMessage(ChatColor.GOLD + sender.getName() + ChatColor.YELLOW + " has left the team.");
        sender.sendMessage(ChatColor.GREEN + "Successfully left the team.");

    }*/
	
}
