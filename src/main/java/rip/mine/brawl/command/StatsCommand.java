package rip.mine.brawl.command;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.command.params.UsernameParameterType;
import rip.mine.brawl.leaderboards.Leaderboards;
import rip.mine.brawl.leaderboards.StatSlot;
import rip.mine.brawl.leaderboards.Stats;
import rip.mine.brawl.leaderboards.gui.LeaderboardsMenu;
import rip.mine.brawl.profile.Profile;
import rip.mine.brawl.util.NumbersFormat;
import rip.mine.brawl.util.SimpleOfflinePlayer;
import rip.mine.brawl.util.Style;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.libs.joptsimple.internal.Strings;
import org.bukkit.entity.Player;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Flag;
import rip.mine.spartan.command.Param;

import java.util.Map;
import java.util.UUID;

public class StatsCommand {

    @Command(names = {"stats", "statistic"}, permission = "")
    public static void stats(CommandSender sender, @Param(name = "name", defaultValue = "self") Player target, @Flag(value = "a", description = "View Arena Information") boolean arena) {
//        String name = username.getName();
//        SimpleOfflinePlayer player = SimpleOfflinePlayer.getByName(name); //not getting the DATABASE Player.

        if (target == null) {
            sender.sendMessage(ChatColor.RED + "This player does not exist");
            return;
        }

        Profile pd = Profile.getByUuid(target.getUniqueId());

        int kills = (int) pd.getStats().get(StatSlot.KILLS);
        int deaths = (int) pd.getStats().get(StatSlot.DEATHS);

        sender.sendMessage(ChatColor.GRAY + PivotConstants.CHAT_BAR);
        sender.sendMessage(CC.YELLOW + "Displaying " + CC.GOLD + target.getName() + CC.YELLOW + "'s Statistics.");
//        sender.sendMessage(ChatColor.BLUE + PivotConstants.CHAT_BAR);
//        sender.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "Remember: " + ChatColor.YELLOW + "You can use our leaderboard GUI!");
        sender.sendMessage(ChatColor.YELLOW + " Kills: " + ChatColor.WHITE + (int) pd.getStats().get(StatSlot.KILLS));
        sender.sendMessage(ChatColor.YELLOW + " Deaths: " + ChatColor.WHITE + (int) pd.getStats().get(StatSlot.DEATHS));
        sender.sendMessage(ChatColor.YELLOW + " K/D Ratio: " + ChatColor.WHITE + (deaths == 0 ? "NaN" : NumbersFormat.KDR_FORMAT.format(pd.getStats().get(StatSlot.KDR))));
        sender.sendMessage(ChatColor.YELLOW + " Killstreak: " + ChatColor.WHITE + (int) pd.getStats().get(StatSlot.CURRENT_STREAK));
        sender.sendMessage(ChatColor.YELLOW + " Maximum Killstreak: " + ChatColor.WHITE + (int) pd.getStats().get(StatSlot.MAX_STREAK));
        sender.sendMessage(ChatColor.YELLOW + " Event Wins: " + ChatColor.WHITE + (int) pd.getStats().get(StatSlot.EVENT_WINS));
        sender.sendMessage(ChatColor.YELLOW + " Gold: " + ChatColor.WHITE + NumbersFormat.KDR_FORMAT.format(pd.getCoins()));
        sender.sendMessage(ChatColor.YELLOW + " Bounty: " + ChatColor.WHITE + pd.getBounty());

        if (arena) {
            sender.sendMessage("");
            sender.sendMessage(ChatColor.YELLOW + " Arena Information: ");
            sender.sendMessage(ChatColor.YELLOW + "  Wins: " + ChatColor.WHITE + (int) pd.getStats().get(StatSlot.DUEL_WINS));
            sender.sendMessage(ChatColor.YELLOW + "  Losses: " + ChatColor.WHITE + (int) pd.getStats().get(StatSlot.DUEL_LOSSES));
            sender.sendMessage(ChatColor.YELLOW + "  Win-Streak: " + ChatColor.WHITE + (int) pd.getStats().get(StatSlot.WINSTREAK));
            sender.sendMessage(ChatColor.YELLOW + "  Win-Streak Max: " + ChatColor.WHITE + (int) pd.getStats().get(StatSlot.WINSTREAK_MAX));
            sender.sendMessage(ChatColor.YELLOW + "  W/L Ratio: " + ChatColor.WHITE + (int) pd.getStats().get(StatSlot.WLR));
            sender.sendMessage(ChatColor.YELLOW + "  Rating: " + ChatColor.WHITE + pd.getGlobalElo());// get the division maybe?
        }
            sender.sendMessage(ChatColor.GRAY + PivotConstants.CHAT_BAR);
    }

    @Command(names = "stats reset", permission = "kitpvp.stats.reset")
    public static void statsReset(Player sender, @Param(name = "target") String target) {
        Profile profile = Profile.getByUuid(Bukkit.getOfflinePlayer(target).getUniqueId());
        SimpleOfflinePlayer offlinePlayer = SimpleOfflinePlayer.getByUuid(Bukkit.getOfflinePlayer(target).getUniqueId());

        if (profile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        profile.getStats().set(StatSlot.KILLS, 0);
        profile.getStats().set(StatSlot.DEATHS, 0);
        profile.getStats().set(StatSlot.KDR, 0);
        profile.getStats().set(StatSlot.CURRENT_STREAK, 0);
        profile.getStats().set(StatSlot.MAX_STREAK, 0);
        profile.getStats().set(StatSlot.DUEL_WINS, 0);
        profile.getStats().set(StatSlot.DUEL_LOSSES, 0);
        profile.getStats().set(StatSlot.WLR, 0);
        profile.getStats().set(StatSlot.EVENT_WINS, 0);
        profile.getStats().set(StatSlot.WINSTREAK, 0);
        profile.getStats().set(StatSlot.WINSTREAK_MAX, 0);

        profile.save();

        sender.sendMessage(ChatColor.YELLOW + "You have reset " + ChatColor.AQUA + profile.getName() + "'s " + ChatColor.YELLOW + " stats.");
        sender.sendMessage(CC.B_YELLOW + "To reset the entire profile, /profile reset <name>");
    }

    @Command(names = "profile reset", permission = "kitpvp.profile.reset")
    public static void profileReset(Player sender, @Param(name = "target") String target) {
        Profile profile = Profile.getByUuid(Bukkit.getOfflinePlayer(target).getUniqueId());
        SimpleOfflinePlayer offlinePlayer = SimpleOfflinePlayer.getByUuid(Bukkit.getOfflinePlayer(target).getUniqueId());

        if (profile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        profile.getStats().set(StatSlot.KILLS, 0);
        profile.getStats().set(StatSlot.DEATHS, 0);
        profile.getStats().set(StatSlot.KDR, 0);
        profile.getStats().set(StatSlot.CURRENT_STREAK, 0);
        profile.getStats().set(StatSlot.MAX_STREAK, 0);
        profile.getStats().set(StatSlot.DUEL_WINS, 0);
        profile.getStats().set(StatSlot.DUEL_LOSSES, 0);
        profile.getStats().set(StatSlot.WLR, 0);
        profile.getStats().set(StatSlot.EVENT_WINS, 0);
        profile.getStats().set(StatSlot.WINSTREAK, 0);
        profile.getStats().set(StatSlot.WINSTREAK_MAX, 0);
        profile.setCoins(0);
        profile.setBounty(0);
        profile.setAchievements(null);
        profile.setSelectedKit(null);
        profile.setLastLoadout(null);
        profile.setLastKit(null);

        profile.save();

        sender.sendMessage(ChatColor.YELLOW + "You have reset " + ChatColor.AQUA + profile.getName() + "'s " + ChatColor.YELLOW + " stats.");
    }

    @Command(names = { "leaderboards", "lb", "statstop", "stats top", "toplb" } , permission = "")
    public static void statsTop(Player sender, @Param(name = "stat", defaultValue = "kills") StatSlot val) {
    	Map.Entry<UUID, Double>[] top = Leaderboards.retrieve(val);

//    	if (menu) {
//            new LeaderboardsMenu().openMenu(sender);
//        }
    	sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 51));
    	sender.sendMessage(ChatColor.YELLOW + "Displaying top players of statistics based off " + ChatColor.GOLD + val.getFriendlyName() + ChatColor.YELLOW + ".");
        for (int i = 0; i < Math.min(10, top.length); i++) {
            int rank = i + 1;

            sender.sendMessage((rank == 1 ? CC.B_GOLD + rank : CC.GRAY + rank) + ". " + ChatColor.WHITE + (Bukkit.getPlayer(top[i].getKey()) != null ? Bukkit.getPlayer(top[i].getKey()).getDisplayName() : (SimpleOfflinePlayer.getByUuid(top[i].getKey()) == null ? "null" : SimpleOfflinePlayer.getByUuid(top[i].getKey()).getName())) + ChatColor.GRAY + " - " + ChatColor.WHITE + Style.DOUBLE_FORMAT.format(top[i].getValue()) + CC.YELLOW + ' ' + val.getFriendlyName() + '.');


        }
    	sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 51));

    }
}
