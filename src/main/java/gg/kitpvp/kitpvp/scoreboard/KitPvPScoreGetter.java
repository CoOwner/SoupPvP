package gg.kitpvp.kitpvp.scoreboard;

import com.comphenix.protocol.PacketType;
import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.command.CustomTimerCreateCommand;
import gg.kitpvp.kitpvp.database.MongoUtils;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.GameHandler;
import gg.kitpvp.kitpvp.games.GamePlayerState;
import gg.kitpvp.kitpvp.leaderboards.StatSlot;
import gg.kitpvp.kitpvp.match.Match;
import gg.kitpvp.kitpvp.match.MatchHandler;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.timers.PlayerTimer;
import gg.kitpvp.kitpvp.timers.Timer;
import gg.kitpvp.kitpvp.util.*;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import rip.mine.pivot.player.PlayerData;
import rip.mine.pivot.util.TimeUtil;
import rip.mine.spartan.scoreboard.ScoreFunction;
import rip.mine.spartan.scoreboard.ScoreGetter;
import rip.mine.spartan.util.LinkedList;
import rip.mine.spartan.util.TimeUtils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class KitPvPScoreGetter implements ScoreGetter {

    private static final DecimalFormat df = new DecimalFormat("#");

    private final KitsPlugin plugin;

    @Override
    public void getScores(LinkedList<String> scores, Player player) {
        Profile profile = Profile.getByUuid(player.getUniqueId());
        PlayerData data = PlayerData.getByUuid(player.getUniqueId());

        if (data.isScoreboardEnabled()) {
            if(plugin.getGameHandler().getActiveGame() != null && (plugin.getGameHandler().getActiveGame().getPlayers().containsKey(player.getUniqueId()) && plugin.getGameHandler().getActiveGame().getPlayers().get(player.getUniqueId()) != GamePlayerState.REMOVED) || plugin.getGameHandler().getSpectators().contains(player.getUniqueId())) {
                scores.addAll(plugin.getGameHandler().getActiveGame().getSidebar(player));
            } else if(plugin.getGameHandler().getUpcomingGame() != null && plugin.getGameHandler().getPlayers().contains(player.getUniqueId()) || plugin.getGameHandler().getSpectators().contains(player.getUniqueId())) {
                scores.addAll(this.getEventLines());
            } else if(plugin.getMatchHandler().getMatchSpectator(player) != null) {
                scores.addAll(this.getMatchSpectatorLines(profile, player));
            } else if(plugin.getMatchHandler().getMatch(player) != null) {
                scores.addAll(this.getMatchLines(profile, player));
            } else if(profile.isDuelMode()) {
                scores.addAll(getDuelLobbyLines(profile, player));
            } else if(profile.isSpawnProt()) {
                scores.addAll(getSpawnLines(profile));
            } else {
                scores.addAll(getPvPLines(player, profile));
            }

            if (!scores.isEmpty()) {
                scores.addFirst(ChatColor.RED + CC_SOUP.getSB_BAR());
                scores.add("");
                scores.add("&7&o" + this.plugin.getScoreboardAnimation().getMediaShow());
                scores.add(ChatColor.LIGHT_PURPLE + CC_SOUP.getSB_BAR());
            }
        }
    }

    public List<String> getEventLines() {
        List<String> lines = new ArrayList<>();
        GameHandler gh = plugin.getGameHandler();
        Game g = plugin.getGameHandler().getUpcomingGame();
        
        lines.add(ChatColor.GOLD + "Event: " + ChatColor.WHITE + g.getName());
        lines.add(ChatColor.GOLD + "Players: " + ChatColor.WHITE + plugin.getGameHandler().getPlayers().size() + "/" + g.getMaxPlayers());
        lines.add(ChatColor.BLUE.toString());
        lines.add(ChatColor.GOLD + "Starting in " + ChatColor.WHITE + gh.getStartTime() + "s");

        return lines;
    }

    public List<String> getMatchSpectatorLines(Profile profile, Player player) {
        List<String> lines = new ArrayList<>();
        ScoreboardPreset preset = profile.getPreset();

        Match match = plugin.getMatchHandler().getMatchSpectator(player);
        Player player1 = Bukkit.getPlayer(match.getPlayer1());
        Player player2 = Bukkit.getPlayer(match.getPlayer2());
        if(preset == ScoreboardPreset.ORIGINAL) {

            lines.add(ChatColor.GOLD + "Kit: " + ChatColor.WHITE + match.getKitType().getName());
            lines.add(ChatColor.GOLD + player1.getName() + ChatColor.WHITE + " vs " + ChatColor.GOLD + player2.getName());
            lines.add(ChatColor.BLUE.toString());
            lines.add(ChatColor.GOLD + "Ping: " + ChatColor.WHITE + (player1 == null ? "?" : ((CraftPlayer)player1).getHandle().ping) + " " + ChatColor.GRAY.toString() + KitsPlugin.getVerticalLine() + " " + ChatColor.WHITE + (player2 == null ? "?" : ((CraftPlayer)player2).getHandle().ping) + "");
            lines.add(ChatColor.GOLD + "CPS: " + ChatColor.WHITE + (player1 == null ? "0" : Profile.getByUuid(player1.getUniqueId()).getCps()) + " " + ChatColor.GRAY.toString() + KitsPlugin.getVerticalLine() + " " + ChatColor.WHITE + (player2 == null ? "0" : Profile.getByUuid(player2.getUniqueId()).getCps()) + "");

        } else if(preset == ScoreboardPreset.ORIGINAL_V2) {

            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Kit: " + ChatColor.WHITE + match.getKitType().getName());
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + player1.getName() + ChatColor.WHITE + " vs " + ChatColor.GOLD + player2.getName());
            lines.add(ChatColor.BLUE.toString());
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Ping: " + ChatColor.WHITE + (player1 == null ? "?" : ((CraftPlayer)player1).getHandle().ping) + " " + ChatColor.GRAY.toString() + KitsPlugin.getVerticalLine() + " " + ChatColor.WHITE + (player2 == null ? "?" : ((CraftPlayer)player2).getHandle().ping) + "");
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "CPS: " + ChatColor.WHITE + (player1 == null ? "0" : Profile.getByUuid(player1.getUniqueId()).getCps()) + " " + ChatColor.GRAY.toString() + KitsPlugin.getVerticalLine() + " " + ChatColor.WHITE + (player2 == null ? "0" : Profile.getByUuid(player2.getUniqueId()).getCps()) + "");


        }
        return lines;
    }

    public List<String> getMatchLines(Profile profile, Player player) {
        List<String> lines = new ArrayList<>();
        ScoreboardPreset preset = profile.getPreset();

        Match match = plugin.getMatchHandler().getMatch(player);

        if(preset == ScoreboardPreset.ORIGINAL) {

            Player opponent = Bukkit.getPlayer(match.getOpposite(player.getUniqueId()));
            lines.add(ChatColor.GOLD + "Kit: " + ChatColor.WHITE + (match.isArcade() ? match.getArcadeKit().getName() : match.getKitType().getName()));
            lines.add(ChatColor.GOLD + "Opponent: " + ChatColor.WHITE + (opponent == null ? SimpleOfflinePlayer.getByUuid(match.getOpposite(player.getUniqueId())).getName() : opponent.getName()));
            lines.add(ChatColor.BLUE.toString());
            lines.add(ChatColor.GOLD + "Ping: " + ChatColor.WHITE + ((CraftPlayer)player).getHandle().ping + " " + ChatColor.GRAY.toString() + KitsPlugin.getVerticalLine() + " " + ChatColor.WHITE + (opponent == null ? "?" : ((CraftPlayer)opponent).getHandle().ping) + "");
            lines.add(ChatColor.GOLD + "CPS: " + ChatColor.WHITE + Profile.getByUuid(player.getUniqueId()).getCps()+ " " + ChatColor.GRAY.toString() + KitsPlugin.getVerticalLine() + " " + ChatColor.WHITE + (opponent == null ? "0" : Profile.getByUuid(opponent.getUniqueId()).getCps()) + "");

        } else if(preset == ScoreboardPreset.ORIGINAL_V2) {

            Player opponent = Bukkit.getPlayer(match.getOpposite(player.getUniqueId()));
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Kit: " + ChatColor.WHITE + (match.isArcade() ? match.getArcadeKit().getName() : match.getKitType().getName()));
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Opponent: " + ChatColor.WHITE + (opponent == null ? SimpleOfflinePlayer.getByUuid(match.getOpposite(player.getUniqueId())).getName() : opponent.getName()));
            lines.add(ChatColor.BLUE.toString());
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Ping: " + ChatColor.WHITE + ((CraftPlayer)player).getHandle().ping + " " + ChatColor.GRAY.toString() + KitsPlugin.getVerticalLine() + " " + ChatColor.WHITE + (opponent == null ? "?" : ((CraftPlayer)opponent).getHandle().ping) + "");
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "CPS: " + ChatColor.WHITE + Profile.getByUuid(player.getUniqueId()).getCps() + " " + ChatColor.GRAY.toString() + KitsPlugin.getVerticalLine() + " " + ChatColor.WHITE + (opponent == null ? "0" : Profile.getByUuid(opponent.getUniqueId()).getCps()) + "");


        }
        return lines;
    }

    public List<String> getPvPLines(Player player, Profile profile) {
        List<String> lines = new ArrayList<>();

        lines.add(ChatColor.GREEN + ChatColor.BOLD.toString() + "Player Stats");

        int kills = (int) profile.getStats().get(StatSlot.KILLS);
        int deaths = (int) profile.getStats().get(StatSlot.KILLS);

        lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&bKills&7: &f" + kills);
        lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&cDeaths&7: &f" + deaths);
        lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6K/D&7: &f" + (deaths == 0 ? "NaN" : NumbersFormat.KDR_FORMAT.format(kills / deaths)));

        int killStreak = (int) profile.getStats().get(StatSlot.CURRENT_STREAK);

        if (killStreak >= 3) {
            lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&eKill Streak&7: &f" + killStreak + ChatColor.GRAY + " (" + (int) profile.getStats().get(StatSlot.MAX_STREAK) + ")");
        }

        if (profile.getBounty() >= 50) {
            lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&aBounty&7: &f" + Style.DOUBLE_FORMAT.format(profile.getBounty()));

        }
        if (profile.isTimerOnScoreboard()) {
            Timer.getActiveTimers(player.getUniqueId()).forEach((ability, timerType) -> {
                lines.add("&6" + ability + ": &f" + TimeUtil.niceTime(timerType.getTime() - System.currentTimeMillis(), true, false));
            });
            if (PlayerTimer.isOnCooldown("pvpTag", player) || PlayerTimer.isOnCooldown("enderpearl", player) || PlayerTimer.isOnCooldown("spawn", player)) {
                lines.add("&3&7&m" + CC_SOUP.getSB_BAR());
                if (PlayerTimer.isOnCooldown("pvpTag", player)) {
                    lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + CC_SOUP.translate("&c&lCombat: &f" + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerLong("pvpTag", player), true, false)));
                }
                if (PlayerTimer.isOnCooldown("enderpearl", player)) {
                    lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + CC_SOUP.translate("&dEnderpearl: &f" + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerLong("enderpearl", player), true, false)));
                }
                if (PlayerTimer.isOnCooldown("spawn", player)) {
                    lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&aSpawn: &f" + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerLong("spawn", player), true, false));
                }
            }
        }

        return lines;
    }


    public List<String> getSpawnLines(Profile kitPvPProfile) {
        List<String> scores = new ArrayList<>();

        DecimalFormat dc = NumberUtil.decimalFormat;

//        if (player.hasMetadata("frozen")) {
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//        }

        Iterator<Map.Entry<String, Long>> iterator = CustomTimerCreateCommand.getCustomTimers().entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Long> timer = iterator.next();
            if (timer.getValue() < System.currentTimeMillis()) {
                iterator.remove();
                continue;
            }

            scores.add(ChatColor.translateAlternateColorCodes('&', timer.getKey()) + "&7: &c" + getTimerScore(timer));

        }


        //scores.add(" " + CC.getUNICODE_ARROW_RIGHT() + " &cRank&7: &f" + kitPvPProfile.getGlobalRanking().displayerName);
        scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&2Rating&7: &f" + dc.format(kitPvPProfile.getGlobalElo()));
        scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6Gold&7: &f" + dc.format(kitPvPProfile.getCoins()));
        scores.add("");

        int kills = (int) kitPvPProfile.getStats().get(StatSlot.KILLS);
        int deaths = (int) kitPvPProfile.getStats().get(StatSlot.KILLS);

        scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&bKills&7: &f" + kills);
        scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&cDeaths&7: &f" + deaths);
        scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6K/D&7: &f" + (deaths == 0 ? "NaN" : NumbersFormat.KDR_FORMAT.format(kills / deaths)));

        int killStreak = (int) kitPvPProfile.getStats().get(StatSlot.CURRENT_STREAK);

        if (killStreak >= 3) {
            scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&eKill Streak&7: &f" + killStreak + ChatColor.GRAY + " (" + (int) kitPvPProfile.getStats().get(StatSlot.MAX_STREAK) + ")");
        }

        if (kitPvPProfile.getBounty() >= 50) {
            scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&aBounty&7: &f" + dc.format(kitPvPProfile.getBounty()));
        }


        scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&3Events Won&7: &f" + kitPvPProfile.getEventWins().values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum());

        return scores;
    }


    public List<String> getDuelLobbyLines(Profile profile, Player player) {
        List<String> lines = new ArrayList<>();
        ScoreboardPreset preset = profile.getPreset();

        MatchHandler mh = plugin.getMatchHandler();
        MatchLoadout queuedUnranked = mh.getMatchUnrankedQueue().entrySet().stream().filter(e -> e.getValue() == player.getUniqueId()).map(Map.Entry::getKey)
                .findFirst().orElse(null);
        MatchLoadout queuedRanked = mh.getMatchRankedQueue().entrySet().stream().filter(e -> e.getValue().contains(player.getUniqueId())).map(Map.Entry::getKey)
                .findFirst().orElse(null);
        if(preset == ScoreboardPreset.ORIGINAL) {
            if(queuedUnranked != null || queuedRanked != null) {
                if(queuedUnranked != null) {
                    lines.add(ChatColor.GOLD + "Queue: " + ChatColor.WHITE + "Unranked " + queuedUnranked.getName());
                } else {
                    lines.add(ChatColor.GOLD + "Queue: " + ChatColor.WHITE + "Ranked " + queuedRanked.getName());
                }
                lines.add(ChatColor.GOLD + "Time: " + ChatColor.WHITE + TimeUtils.formatIntoMMSS((int) TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - profile.getQueueTime())));

                if(queuedRanked != null) {
                    lines.add(ChatColor.BLUE.toString());
                    lines.add(ChatColor.GOLD + "Elo Range: " + ChatColor.WHITE + "");
                    if( (System.currentTimeMillis() - profile.getQueueTime()) < 1100L) {
                        lines.add(ChatColor.WHITE + "[" + profile.getRegularElo().get(queuedRanked.getName()) + " -> " + profile.getRegularElo().get(queuedRanked.getName()) + "]");
                    } else {
                        lines.add(ChatColor.WHITE + "[" + profile.getEloMinRange() + " -> " + profile.getEloMaxRange() + "]");
                    }
                }

            } else {
                lines.add(ChatColor.GOLD + "Online: " + ChatColor.WHITE + Bukkit.getOnlinePlayers().size());
                lines.add(ChatColor.GOLD + "Playing: " + ChatColor.WHITE + KitsPlugin.getInstance().getMatchHandler().getPlaying() + "");
                lines.add(ChatColor.BLUE.toString());
                lines.add(ChatColor.GOLD + "Global Elo: " + ChatColor.WHITE.toString() + plugin.getProfileHandler().getGlobalElo(profile, false));
            }
        } else if(preset == ScoreboardPreset.ORIGINAL_V2) {
            if(queuedUnranked != null || queuedRanked != null) {
                if(queuedUnranked != null) {
                    lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Queue: " + ChatColor.WHITE + "Unranked " + queuedUnranked.getName());
                } else {
                    lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Queue: " + ChatColor.WHITE + "Ranked " + queuedRanked.getName());
                }
                lines.add(ChatColor.GOLD + "Time: " + ChatColor.WHITE + TimeUtils.formatIntoMMSS((int) TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - profile.getQueueTime())));
            } else {
                lines.add(ChatColor.GOLD.toString()+ ChatColor.BOLD + "Online: " + ChatColor.WHITE + Bukkit.getOnlinePlayers().size());
                lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Playing: " + ChatColor.WHITE + KitsPlugin.getInstance().getMatchHandler().getPlaying());
                lines.add(ChatColor.BLUE.toString());
                lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Global Elo: " + ChatColor.WHITE.toString() + plugin.getProfileHandler().getGlobalElo(profile, false));
            }

        }
        return lines;
    }

    public String getTimerScore(Map.Entry<String, Long> timer) {
        long diff = timer.getValue() - System.currentTimeMillis();

        if (diff > 0) {
            return (ScoreFunction.TIME_FANCY.apply(diff / 1000F));
        } else {
            return (null);
        }
    }
}