package net.orbitgames.brawl.scoreboard;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.command.CustomTimerCreateCommand;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.koth.Koth;
import net.orbitgames.brawl.match.Match;
import net.orbitgames.brawl.match.MatchHandler;
import net.orbitgames.brawl.match.loadouts.MatchLoadout;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.region.Region;
import net.orbitgames.brawl.timers.PlayerTimer;
import net.orbitgames.brawl.util.*;
import net.orbitgames.brawl.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.player.PlayerData;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.pivot.util.TimeUtil;
import net.orbitgames.spartan.scoreboard.ScoreFunction;
import net.orbitgames.spartan.scoreboard.ScoreGetter;
import net.orbitgames.spartan.util.LinkedList;
import net.orbitgames.spartan.util.TimeUtils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class KitPvPScoreGetter implements ScoreGetter {

    private static final DecimalFormat df = new DecimalFormat("#");

    private final Brawl plugin;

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

        lines.add(ChatColor.GOLD + "Event: " + ChatColor.YELLOW + g.getName());
        lines.add(ChatColor.GOLD + "Players: " + ChatColor.YELLOW + plugin.getGameHandler().getPlayers().size() + "/" + g.getMaxPlayers());
        lines.add(ChatColor.BLUE.toString());
        lines.add(ChatColor.GOLD + "Starting in " + ChatColor.YELLOW + gh.getStartTime() + "s");

        return lines;
    }

    public List<String> getMatchSpectatorLines(Profile profile, Player player) {
        List<String> lines = new ArrayList<>();
        ScoreboardPreset preset = profile.getPreset();

        Match match = plugin.getMatchHandler().getMatchSpectator(player);
        Player player1 = Bukkit.getPlayer(match.getPlayer1());
        Player player2 = Bukkit.getPlayer(match.getPlayer2());
        if(preset == ScoreboardPreset.ORIGINAL) {

            lines.add(ChatColor.GOLD + ChatColor.BOLD.toString() + "Kit&7: " + ChatColor.WHITE + match.getKitType().getName());
            lines.add(ChatColor.AQUA + player1.getName() + ChatColor.WHITE + " vs " + ChatColor.RED + player2.getName());
            lines.add(ChatColor.BLUE.toString());
            lines.add(ChatColor.GOLD + "Ping&7: " + ChatColor.WHITE + (player1 == null ? "?" : ((CraftPlayer)player1).getHandle().ping) + " " + ChatColor.GRAY.toString() + Brawl.getVerticalLine() + " " + ChatColor.WHITE + (player2 == null ? "?" : ((CraftPlayer)player2).getHandle().ping) + "");
            lines.add(ChatColor.GOLD + "CPS&7: " + ChatColor.WHITE + (player1 == null ? "0" : Profile.getByUuid(player1.getUniqueId()).getCps()) + " " + ChatColor.GRAY.toString() + Brawl.getVerticalLine() + " " + ChatColor.WHITE + (player2 == null ? "0" : Profile.getByUuid(player2.getUniqueId()).getCps()) + "");

        } else if(preset == ScoreboardPreset.ORIGINAL_V2) {

            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Kit&7: " + ChatColor.WHITE + match.getKitType().getName());
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + player1.getName() + ChatColor.WHITE + " vs " + ChatColor.GOLD + player2.getName());
            lines.add(ChatColor.BLUE.toString());
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Ping&7: " + ChatColor.WHITE + (player1 == null ? "?" : ((CraftPlayer)player1).getHandle().ping) + " " + ChatColor.GRAY.toString() + Brawl.getVerticalLine() + " " + ChatColor.WHITE + (player2 == null ? "?" : ((CraftPlayer)player2).getHandle().ping) + "");
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "CPS&7: " + ChatColor.WHITE + (player1 == null ? "0" : Profile.getByUuid(player1.getUniqueId()).getCps()) + " " + ChatColor.GRAY.toString() + Brawl.getVerticalLine() + " " + ChatColor.WHITE + (player2 == null ? "0" : Profile.getByUuid(player2.getUniqueId()).getCps()) + "");


        }
        return lines;
    }

    public List<String> getMatchLines(Profile profile, Player player) {
        List<String> lines = new ArrayList<>();
        ScoreboardPreset preset = profile.getPreset();

        Match match = plugin.getMatchHandler().getMatch(player);

        if(preset == ScoreboardPreset.ORIGINAL) {

            Player opponent = Bukkit.getPlayer(match.getOpposite(player.getUniqueId()));
            lines.add(ChatColor.GOLD + ChatColor.BOLD.toString() + "Kit&7: " + ChatColor.WHITE + (match.isArcade() ? match.getArcadeKit().getName() : match.getKitType().getName()));
            lines.add(ChatColor.RED + ChatColor.BOLD.toString() + "Opponent&7: " + ChatColor.WHITE + (opponent == null ? SimpleOfflinePlayer.getByUuid(match.getOpposite(player.getUniqueId())).getName() : opponent.getName()));
            lines.add(ChatColor.BLUE.toString());
            lines.add(ChatColor.GREEN + "Ping&7: " + ChatColor.WHITE + ((CraftPlayer)player).getHandle().ping + " " + ChatColor.GRAY.toString() + Brawl.getVerticalLine() + " " + ChatColor.WHITE + (opponent == null ? "?" : ((CraftPlayer)opponent).getHandle().ping) + "");
            lines.add(ChatColor.YELLOW + "CPS&7: " + ChatColor.WHITE + Profile.getByUuid(player.getUniqueId()).getCps()+ " " + ChatColor.GRAY.toString() + Brawl.getVerticalLine() + " " + ChatColor.WHITE + (opponent == null ? "0" : Profile.getByUuid(opponent.getUniqueId()).getCps()) + "");

        } else if(preset == ScoreboardPreset.ORIGINAL_V2) {

            Player opponent = Bukkit.getPlayer(match.getOpposite(player.getUniqueId()));
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Kit&7: " + ChatColor.WHITE + (match.isArcade() ? match.getArcadeKit().getName() : match.getKitType().getName()));
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Opponent&7: " + ChatColor.WHITE + (opponent == null ? SimpleOfflinePlayer.getByUuid(match.getOpposite(player.getUniqueId())).getName() : opponent.getName()));
            lines.add(ChatColor.BLUE.toString());
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Ping&7: " + ChatColor.WHITE + ((CraftPlayer)player).getHandle().ping + " " + ChatColor.GRAY.toString() + Brawl.getVerticalLine() + " " + ChatColor.WHITE + (opponent == null ? "?" : ((CraftPlayer)opponent).getHandle().ping) + "");
            lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "CPS&7: " + ChatColor.WHITE + Profile.getByUuid(player.getUniqueId()).getCps() + " " + ChatColor.GRAY.toString() + Brawl.getVerticalLine() + " " + ChatColor.WHITE + (opponent == null ? "0" : Profile.getByUuid(opponent.getUniqueId()).getCps()) + "");


        }
        return lines;
    }

    public List<String> getPvPLines(Player player, Profile profile) {
        List<String> lines = new ArrayList<>();

        lines.add(ChatColor.GREEN + ChatColor.BOLD.toString() + "Player Stats");

        int kills = (int) profile.getStats().get(StatSlot.KILLS);
        int deaths = (int) profile.getStats().get(StatSlot.DEATHS);

        lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&bKills&7: &f" + kills);
//        lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&cDeaths&7: &f" + deaths);
//        lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6K/D&7: &f" + (deaths == 0 ? "NaN" : NumbersFormat.KDR_FORMAT.format(pd.getStats().get(StatSlot.KDR)));

        int killStreak = (int) profile.getStats().get(StatSlot.CURRENT_STREAK);
        int killStreakmax = (int) profile.getStats().get(StatSlot.MAX_STREAK);

        if (killStreak >= 1) {
            lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&eKillstreak&7: &f" + killStreak + '/' + killStreakmax);
        }
        lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6CPS&7: &f" + profile.getCps());

        if (profile.getBounty() >= 1) {
            lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&aBounty&7: &f" + Style.DOUBLE_FORMAT.format(profile.getBounty()));
        }

        Koth koth = Brawl.getInstance().getActiveKoth();

        if (profile.isTimerOnScoreboard())  {
//            Timer.getActiveTimers(player.getUniqueId()).forEach((ability, timerType) -> {
//                lines.add("&6" + ability + ": &f" + TimeUtil.niceTime(timerType.getTime() - System.currentTimeMillis(), true, false));
//            });
            if (koth != null) {
                Region region = Brawl.getInstance().getRegionHandler().getRegion("koth_" + koth.getKothName().toLowerCase());
//                System.out.println(region.getWalls().length);
//                System.out.println(region.getFace(RegionDirection.WEST));
                lines.add(CC.GRAY + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 15));
                lines.add(CC.B_YELLOW + "Capture Point" /*+ "N/E/S/NE, DIRECTION IN HERE."*/);
                lines.add(CC.GRAY + "- " + CC.RESET + koth.getKothName());
                if (koth.getContestingPlayer() != null) {
//                    if (player.hasPermission("kitpvp.admin") || player.hasMetadata("modmode")) {
                    lines.add(CC.GRAY + "- " + CC.RESET + koth.getContestingPlayer().getName());
//                    }
//                    lines.add(CC.GRAY + "- " + CC.RESET + DurationFormatUtils.formatDuration(koth.getLength() + koth.getContestingTime() - System.currentTimeMillis(), "mm:ss") /*+ CC.GRAY + '/' + CC.RESET + DurationFormatUtils.formatDuration(koth.getLength(), "mm:ss")*/);
                    lines.add(CC.GRAY + "- " + CC.RESET + DurationFormatUtils.formatDuration(System.currentTimeMillis() - koth.getUptime(), "mm:ss") /*+ CC.GRAY + '/' + CC.RESET + DurationFormatUtils.formatDuration(koth.getLength(), "mm:ss")*/);
                }
            }
            if (PlayerTimer.isOnCooldown("pvpTag", player) || PlayerTimer.isOnCooldown("enderpearl", player) || PlayerTimer.isOnCooldown("spawn", player)) {
                lines.add("&3&7&m" + CC_SOUP.getSB_BAR());
                if (PlayerTimer.isOnCooldown("pvpTag", player)) {
                    lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + CC_SOUP.translate("&c&lCombat&7: &f" + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerLong("pvpTag", player), true, false)));
                }
                if (PlayerTimer.isOnCooldown("enderpearl", player)) {
                    lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + CC_SOUP.translate("&dEnderpearl&7: &f" + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerLong("enderpearl", player), true, false)));
                }
                if (PlayerTimer.isOnCooldown("spawn", player)) {
                    lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&aSpawn&7: &f" + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerLong("spawn", player), true, false));
                }
            }
        }

        return lines;
    }


    public List<String> getSpawnLines(Profile kitPvPProfile) {
        List<String> scores = new ArrayList<>();

        DecimalFormat dc = NumberUtil.decimalFormat;

        PlayerData data = PlayerData.getByUuid(kitPvPProfile.getUuid());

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
//        scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&2Rating&7: &f" + dc.format(kitPvPProfile.getGlobalElo()));

        int kills = (int) kitPvPProfile.getStats().get(StatSlot.KILLS);
        int deaths = (int) kitPvPProfile.getStats().get(StatSlot.DEATHS);

        GameHandler game = Brawl.getInstance().getGameHandler();
        Koth koth = Brawl.getInstance().getActiveKoth();

       if (game.getUpcomingGame() != null) {
//           scores.add("&6&7" + PivotConstants.SB_BAR);
           scores.add(CC_SOUP.translate("&a&lACTIVE GAME-EVENT"));
           scores.add((ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6&lName&7: &f" + game.getUpcomingGame().getName() + " &7(" + game.getPlayers().size() + "&7 players)"));
           scores.add((ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&e&lPrize&7: &f" + game.getUpcomingGame().getRewards()) + CC.GRAY + " (" + game.getUpcomingGame().getRewards().size() + ")");
           scores.add((ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&9Host&7: &f" + Bukkit.getPlayer(game.getUpcomingGame().getHost()).getName()));
           scores.add("");
//           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&bKills&7: &f" + kills);
//           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&cDeaths&7: &f" + deaths);
           scores.add(CC.translate("&6&lPlayer"));
           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6KDR&7: &f" + (deaths == 0 ? "NaN" : NumbersFormat.KDR_FORMAT.format(kitPvPProfile.getStats().get(StatSlot.KDR)) + CC.GRAY + " (" + kills + '/' + deaths + ")"));
           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6Balance&7: &f" + CC.D_GREEN + "$" + CC.GREEN + dc.format(kitPvPProfile.getCoins()) + CC.GRAY + "/" + CC.GOLD + data.getCoins() + CC.YELLOW + " ⛃");

           int killStreak = (int) kitPvPProfile.getStats().get(StatSlot.CURRENT_STREAK);

           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&eKillstreak&7: &f" + killStreak + ((kitPvPProfile.getStats().get(StatSlot.MAX_STREAK) <= 1) ? "" : " (Best: " + (int) kitPvPProfile.getStats().get(StatSlot.MAX_STREAK) + ")"));
           //           scores.add("&3&7" + PivotConstants.SB_BAR);

       } else if (koth != null) {
//           scores.add("&6&7" + PivotConstants.SB_BAR);
           scores.add(CC_SOUP.translate("&a&lACTIVE SPAWN-EVENT"));
           scores.add((ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6&lName&7: &f" + koth.getKothName()));
           scores.add((ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&e&lParticipants&7: &f" + koth.getParticipants().size()));
           scores.add((ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&9Uptime&7: &f" + DurationFormatUtils.formatDuration(System.currentTimeMillis() - koth.getUptime(), "mm:ss")));
           scores.add("");
//           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&bKills&7: &f" + kills);
           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6KDR&7: &f" + (deaths == 0 ? "NaN" : NumbersFormat.KDR_FORMAT.format(kitPvPProfile.getStats().get(StatSlot.KDR)) + CC.GRAY + " (" + kills + '/' + deaths + ")"));
           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6Balance&7: &f" + CC.D_GREEN + "$" + CC.GREEN + dc.format(kitPvPProfile.getCoins()) + CC.GRAY + "/" + CC.GOLD + data.getCoins() + CC.YELLOW + "⛃");

           int killStreak = (int) kitPvPProfile.getStats().get(StatSlot.CURRENT_STREAK);

           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&eKillstreak&7: &f" + killStreak + ((kitPvPProfile.getStats().get(StatSlot.MAX_STREAK) <= 1) ? "" : " (Best: " + (int) kitPvPProfile.getStats().get(StatSlot.MAX_STREAK) + ")"));

           if (kitPvPProfile.getBounty() >= 50) {
               scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&3Bounty&7: &f" + dc.format(kitPvPProfile.getBounty()));
           }
//           scores.add("&9&7" + PivotConstants.SB_BAR);
       } else {
           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6Balance&7: &f" + CC.D_GREEN + "$" + CC.GREEN + dc.format(kitPvPProfile.getCoins()) + CC.GRAY + "/" + CC.GOLD + data.getCoins() + CC.YELLOW + "⛃");
           scores.add("");
           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&bKills&7: &f" + kills);
           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&cDeaths&7: &f" + deaths);
           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6K/D&7: &f" + (deaths == 0 ? "NaN" : NumbersFormat.KDR_FORMAT.format(kitPvPProfile.getStats().get(StatSlot.KDR))));

           int killStreak = (int) kitPvPProfile.getStats().get(StatSlot.CURRENT_STREAK);

           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&eKillstreak&7: &f" + killStreak + ((kitPvPProfile.getStats().get(StatSlot.MAX_STREAK) <= 1) ? "" : " (Best: " + (int) kitPvPProfile.getStats().get(StatSlot.MAX_STREAK) + ")"));

           if (kitPvPProfile.getBounty() >= 50) {
               scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&3Bounty&7: &f" + dc.format(kitPvPProfile.getBounty()));
           }


           scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&aGames Wins&7: &f" + kitPvPProfile.getEventWins().values()
                   .stream()
                   .mapToInt(Integer::intValue)
                   .sum());
       }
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
//            lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.YELLOW + "Region&7: " + CC.GREEN + "NA");
            if(queuedUnranked != null || queuedRanked != null) {
                if(queuedUnranked != null) {
                    lines.add(ChatColor.AQUA + "Queue&7: " + ChatColor.GREEN + queuedUnranked.getName());
                    lines.add(ChatColor.GRAY + " » " + ChatColor.RESET + '1' + ChatColor.GRAY + '/' + ChatColor.RESET + '2');
                } else {
                    lines.add(ChatColor.AQUA + "Queue&7: " + ChatColor.GREEN + queuedRanked.getName());
                    lines.add(ChatColor.GRAY + " » " + ChatColor.RESET + '1' + ChatColor.GRAY + '/' + ChatColor.RESET + '2');
                }
                lines.add("");
                lines.add(ChatColor.AQUA + "Time&7: " + ChatColor.WHITE + TimeUtils.formatIntoMMSS((int) TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - profile.getQueueTime())));

                if(queuedRanked != null) {
                    lines.add(ChatColor.BLUE.toString());
                    lines.add(ChatColor.GOLD + "Elo Range&7: " + ChatColor.WHITE + "");
                    if( (System.currentTimeMillis() - profile.getQueueTime()) < 1100L) {
                        lines.add(ChatColor.WHITE + "[" + profile.getRegularElo().get(queuedRanked.getName()) + " -> " + profile.getRegularElo().get(queuedRanked.getName()) + "]");
                    } else {
                        lines.add(ChatColor.WHITE + "[" + profile.getEloMinRange() + " -> " + profile.getEloMaxRange() + "]");
                    }
                }

            } else {
                lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.GOLD + "Ping&7: " + ChatColor.RESET + ((CraftPlayer)player).getHandle().ping + "ms" + ' ' + CC.RESET + ChatColor.UNDERLINE + '+' + ChatColor.RESET + "0");
                lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.BLUE + "Online&7: " + ChatColor.WHITE + Bukkit.getOnlinePlayers().size());
                lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.DARK_AQUA + "Playing&7: " + ChatColor.WHITE + Brawl.getInstance().getMatchHandler().getPlaying() + "");
                lines.add(ChatColor.BLUE.toString());
                lines.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + ChatColor.DARK_GREEN + "Global Rating&7: " + ChatColor.WHITE.toString() + plugin.getProfileHandler().getGlobalElo(profile, false));
            }
        } else if(preset == ScoreboardPreset.ORIGINAL_V2) {
            if(queuedUnranked != null || queuedRanked != null) {
                if(queuedUnranked != null) {
                    lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Queue&7: " + ChatColor.WHITE + "Unranked " + queuedUnranked.getName());
                } else {
                    lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Queue&7: " + ChatColor.WHITE + "Ranked " + queuedRanked.getName());
                }
                lines.add(ChatColor.GOLD + "Time&7: " + ChatColor.WHITE + TimeUtils.formatIntoMMSS((int) TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - profile.getQueueTime())));
            } else {
                lines.add(ChatColor.GOLD.toString()+ ChatColor.BOLD + "Online&7: " + ChatColor.WHITE + Bukkit.getOnlinePlayers().size());
                lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Playing&7: " + ChatColor.WHITE + Brawl.getInstance().getMatchHandler().getPlaying());
                lines.add(ChatColor.BLUE.toString());
                lines.add(ChatColor.GOLD.toString() + ChatColor.BOLD + "Global Elo&7: " + ChatColor.WHITE.toString() + plugin.getProfileHandler().getGlobalElo(profile, false));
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