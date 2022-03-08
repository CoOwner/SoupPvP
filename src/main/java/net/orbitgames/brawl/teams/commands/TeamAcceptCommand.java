package net.orbitgames.brawl.teams.commands;


public class TeamAcceptCommand {

	/*@Command(names = { "team accept", "t accept", "f accept", "faction accept", "fac accept", "team a", "t a", "f a", "faction a", "fac a", "team join", "t join", "f join", "faction join", "fac join" }, permission = "")
    public static void teamAccept(Player sender, @Param(name = "team") String teamName) {
		Profile profile = Profile.getByPlayer(sender);
		if (profile.getFaction() != null) {
		    sender.sendMessage(ChatColor.RED + "You are already on a team!");
            return;
		}
		
		PlayerTeam faction = (PlayerTeam) Team.getByName(teamName);
		
		
        if (faction.getInvitedPlayers().containsKey(sender.getUniqueId())) {
        	faction.getInvitedPlayers().remove(sender.getUniqueId());
            faction.getMembers().add(sender.getUniqueId());
            profile.setFaction(faction);
            faction.sendMessage(ChatColor.GOLD + sender.getName() + ChatColor.YELLOW + " has joined the team.");
        }
        else {
            sender.sendMessage(ChatColor.RED + "This team has not invited you!");
        }
    }*/
	
}
