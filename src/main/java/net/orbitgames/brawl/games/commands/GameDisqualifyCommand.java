package net.orbitgames.brawl.games.commands;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.profile.ProfileHandler;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.games.GameTeam;
import net.orbitgames.pivot.player.PlayerData;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.command.Command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.Param;

public class GameDisqualifyCommand {

    @Command(names = { "game disqualify", "game dq", "game kick", "game k" }, permission = "game.staff")
    public static void leave(Player sender, @Param(name = "playerName") Player target, @Param(name = "reason", defaultValue = "Teaming") String reason) {
        GameHandler gh = Brawl.getInstance().getGameHandler();
        Profile profile = Profile.getByUuid(target.getUniqueId());
        ProfileHandler ph = Brawl.getInstance().getProfileHandler();
        PlayerData data = PlayerData.getByUuid(target.getUniqueId());
        Game game = null;

//        if (gh.getPlayers().contains(target.getUniqueId())) {
//            sender.sendMessage(CC.RED + "This player ain't at the event.");
//            return;
//        }

        if(gh.getPlayers().contains(target.getUniqueId())) {
            gh.leave(target.getUniqueId());
            profile.setSelectedKit(null);
            profile.setSpawnProt(true);
            profile.setDuelMode(false);
            target.teleport(ph.getSpawnLocation());
            ph.addSpawnItems(target);

            sender.sendMessage(CC.RED + "You have kicked " + data.getDisplayRank().getPrefix() + target.getDisplayName() + CC.RED + " for " + '\'' + CC.GRAY + reason + CC.RED + '\'');

            target.sendMessage(ChatColor.RED + "You were disqualified for '" + CC.GRAY + reason + CC.RED + "' from the event by a staff member.");
            gh.broadcast(data.getDisplayRank().getPrefix() + target.getDisplayName() + CC.RED + " was disqualified for teaming by an staff member. " + CC.GRAY + '(' + gh.getActiveGame().getPlayers().size() + '/' + gh.getActiveGame().getMaxPlayers() + ')');
        }
        if( (game = gh.getActiveGame()) != null && game.getPlayers().containsKey(target.getUniqueId()) && game.getPlayers().get(target.getUniqueId()) != GamePlayerState.REMOVED) {
            game.eliminate(target.getUniqueId());
            game.getPlayers().put(target.getUniqueId(), GamePlayerState.REMOVED);
            profile.setSelectedKit(null);
            profile.setSpawnProt(true);
            profile.setDuelMode(false);
            target.teleport(ph.getSpawnLocation());
            ph.addSpawnItems(target);

            sender.sendMessage(CC.RED + "You have kicked " + data.getDisplayRank().getPrefix() + target.getDisplayName() + CC.RED + " from the event for " + '\'' + CC.GRAY + reason + CC.RED + '\'');

            target.sendMessage(ChatColor.RED + "You were disqualified for '" + CC.GRAY + "teaming" + CC.RED + "' from the event by a staff member.");
            gh.broadcast(data.getDisplayRank().getPrefix() + ' ' + target.getDisplayName() + CC.RED + " was disqualified for teaming by an staff member. " + CC.GRAY + '(' + gh.getActiveGame().getPlayers().size() + '/' + gh.getActiveGame().getMaxPlayers() + ')');

            if(game.isTeamsEnabled()) {
                GameTeam team = game.getTeamByUUID(target.getUniqueId());
                if(team != null) {
                    team.getPlayers().put(target.getUniqueId(), GamePlayerState.REMOVED);
                }
            }
        }

    }
}
