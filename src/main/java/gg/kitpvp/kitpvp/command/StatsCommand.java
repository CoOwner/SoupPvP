package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.command.params.UsernameParameterType;
import gg.kitpvp.kitpvp.leaderboards.Leaderboards;
import gg.kitpvp.kitpvp.leaderboards.StatSlot;
import gg.kitpvp.kitpvp.leaderboards.Stats;
import gg.kitpvp.kitpvp.leaderboards.gui.LeaderboardsMenu;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.util.SimpleOfflinePlayer;
import gg.kitpvp.kitpvp.util.Style;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.libs.joptsimple.internal.Strings;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;

import java.util.Map;
import java.util.UUID;

public class StatsCommand {

    @Command(names = "stats", permission = "")
    public static void stats(CommandSender sender, @Param(name = "name", defaultValue = "§") UsernameParameterType.Username username) {
        String name = username.getName();
        SimpleOfflinePlayer player = SimpleOfflinePlayer.getByName(name);

        if (player == null) {
            username.notFound((Player) sender);
            return;
        }

        Profile pd = Profile.getByUuid(player.getUuid());
        if (pd != null && pd.getPlayer() != null) {
            Stats stats = pd.getStats();

            sendStats(sender, stats, player.getName());
        } else {
          
            Bukkit.getScheduler().runTaskAsynchronously(KitsPlugin.getInstance(), () -> {
                Profile newProfile = Profile.getByName(player.getName());
                
                if(newProfile == null) {
                	 username.notFound((Player) sender);
                	return;
                }
                
                sendStats(sender, newProfile.getStats(), player.getName());
                Profile.getProfilesMap().remove(newProfile);

            });
        }

    }

    @Command(names = { "stats top", "leaderboards", "lb", "statstop", "toplb" }, permission = "")
    public static void statsTopGeneric(Player sender) {
        new LeaderboardsMenu().openMenu(sender);
    }

    @Command(names = { "stats top", "leaderboards", "lb", "statstop", "toplb" } , permission = "")
    public static void statsTop(Player sender, @Param(name = "stat") StatSlot val) {
    	Map.Entry<UUID, Double>[] top = Leaderboards.retrieve(val);
    	
    	sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 51));
    	sender.sendMessage(ChatColor.GOLD + "Leaderboards of " + ChatColor.BOLD + val.getFriendlyName() + ChatColor.GOLD + ".");
        for (int i = 0; i < Math.min(10, top.length); i++) {
            int rank = i + 1;
            sender.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + rank + ". " + ChatColor.WHITE + (Bukkit.getPlayer(top[i].getKey()) != null ? Bukkit.getPlayer(top[i].getKey()).getDisplayName() : (SimpleOfflinePlayer.getByUuid(top[i].getKey()) == null ? "null" : SimpleOfflinePlayer.getByUuid(top[i].getKey()).getName())) + ChatColor.GRAY + " - " + ChatColor.WHITE + Style.DOUBLE_FORMAT.format(top[i].getValue()));
            
            
        }
    	sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 51));
        
//        sender.sendMessage(data[0]);
//
//        for (int i = 0; i < Math.min(10, top.length); i++) {
//            int rank = i + 1;
//
//            String base = (rank == 1 ? "§6§l1§7. §a" : "§7" + rank + ".") + " %s{"
//                    + (rank == 1 ? "d" : "c") + "} §7-§e "
//                    + Style.DOUBLE_FORMAT.format(top[i].getValue()) + " " + val.getFriendlyName().toLowerCase();
//
//            TextComponent formatted = Style.format(base, top[i].getKey());
//
//            sender.spigot().sendMessage(formatted);
//
//
//        }
//
//        sender.sendMessage(data[1]);
//

    }


    private static void sendStats(CommandSender sender, Stats stats, String name) {


        for (TextComponent tc : stats.createTooltipStatArray(false)) {
            String legacy = tc.toLegacyText();

            if (sender instanceof Player) {
                ((Player) sender).spigot().sendMessage(tc);
            } else {
                sender.sendMessage(legacy);
            }
        }

    }
}
