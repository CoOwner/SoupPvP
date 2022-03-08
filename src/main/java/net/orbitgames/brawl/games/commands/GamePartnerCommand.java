package net.orbitgames.brawl.games.commands;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.GamePlayerInvite;
import net.orbitgames.brawl.games.GameTeam;
import net.orbitgames.spartan.command.Command;


import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.Param;

public class GamePartnerCommand {

	
	@Command(names = { "partner", "games partner", "game partner", "event partner", "events partner" }, permission = "")
	public static void gamePartner(Player sender, @Param(name = "playerName") Player target) {
		GameHandler gh = Brawl.getInstance().getGameHandler();
		Game uGame = gh.getUpcomingGame();
		
		if(gh.getActiveGame() != null) {
			sender.sendMessage(ChatColor.RED + "Event has already started!");
			return;
		}
		
		if(!gh.getPlayers().contains(sender.getUniqueId())) {
			sender.sendMessage(ChatColor.RED + "You are not in the event!");
			return;
		}
		
		if(!gh.getPlayers().contains(target.getUniqueId())) {
			sender.sendMessage(ChatColor.RED + "That player is not in the event!");
			return;
		}
		
		if(uGame == null) {
			sender.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "[Event] " + ChatColor.RED + "You cannot partner at this stage!");
			return;
		}
		
		if(!uGame.isPartners() || !uGame.isTeamsEnabled()) {
			sender.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "[Event] " + ChatColor.RED + "Teaming is not enabled in this gamemode.");
			return;
		}
		if(sender == target) {
			sender.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "[Event] " + ChatColor.RED + "Nope! Nice Try.");
			return;
		}
		
		GameTeam team = gh.getByPlayer(sender);
		
		if(team != null) {
			sender.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "[Event] " + ChatColor.RED + "You are already in a team!");
			return;
		}
		
		GameTeam team2 = gh.getByPlayer(target);
		

		if(team2 != null) {
			sender.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "[Event] " + ChatColor.RED + "That player is already in a team!");
			return;
		}
		
		GamePlayerInvite invite = gh.getPlayerInvite(sender.getUniqueId(), target.getUniqueId());
		
		if(invite != null) {
			sender.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "[Event] " + ChatColor.RED + "You have already requested to partner with this player.");
			return;
		}
		
		gh.registerInvitation(GamePlayerInvite.createInvite(sender.getUniqueId(), target.getUniqueId()));
	}
	
}
