package net.orbitgames.brawl.command;

import com.google.common.base.Joiner;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.killstreak.KillStreak;
import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.CC_SOUP;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.PivotConstants;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.command.Command;
import net.orbitgames.spartan.command.Param;

public class KillstreakCommand {

    @Command(names = { "killstreaks", "ks", "killstreak" }, permission = "")
    public static void lb(Player player) {
        Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());

        player.sendMessage(ChatColor.GRAY + PivotConstants.CHAT_BAR);
        player.sendMessage(ChatColor.YELLOW + "Showing all complete-able kill streaks for SoupPvP"); //replaced "for" from "of"
        player.sendMessage("");
        player.sendMessage(ChatColor.GREEN + "✔" + ' ' + ChatColor.GRAY + "-" + ' ' + ChatColor.RESET + "You completed it.");
        player.sendMessage(ChatColor.RED + "✘" + ' ' + ChatColor.GRAY + "-" + ' ' + ChatColor.RESET + "You haven't completed it " + ChatColor.UNDERLINE + "yet" + ChatColor.RESET + '.');
        
        int killStreak = (int) kitPvPProfile.getStats().get(StatSlot.CURRENT_STREAK);
        //jelly boots killstreak soon maybe?
        player.sendMessage(CC.GRAY + "1. " + CC.RESET + '5' + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.RED + "Armor Repair" + CC.GRAY + " (clickable) " + CC.GRAY + "[" + (killStreak >= 5 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "2. " + CC.RESET + "10" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.L_PURPLE + "Regen V" + CC.GRAY + " (30s) " + CC.GRAY + "[" + (killStreak >= 10 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "3. " + CC.RESET + "15" + CC.YELLOW + " kills " + CC.GRAY + " - x15 " + CC.AQUA + "Golden Apples" + CC.GRAY + " (normal) " + CC.GRAY + "[" + (killStreak >= 15 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "4. " + CC.RESET + "20" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.L_PURPLE + "Attack Dogs" + CC.GRAY + CC.GRAY + " [" + (killStreak >= 20 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "5. " + CC.RESET + "25" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.RED + "Armor Repair" + CC.GRAY + " (clickable) " + CC.GRAY + "[" + (killStreak >= 25 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "6. " + CC.RESET + "30" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.L_PURPLE + "Mooshroom Cow Egg" + CC.GRAY + CC.GRAY + " [" + (killStreak >= 30 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "7. " + CC.RESET + "35" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.YELLOW + "Egg Strike" + CC.GRAY + " [" + (killStreak >= 35 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "8. " + CC.RESET + "40" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.AQUA + "Speed III|IV" + CC.GRAY + " (5m) " + CC.GRAY + "[" + (killStreak >= 40 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "9. " + CC.RESET + "50" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.GOLD + "Grandma's Stew" + CC.GRAY + " [" + (killStreak >= 50 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "10. " + CC.RESET + "60" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.WHITE + "Snow Bombs" + CC.GRAY + CC.GRAY + " [" + (killStreak >= 60 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "11. " + CC.RESET + "70" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.GRAY + "Wither Bow" + CC.GRAY + " [" + (killStreak >= 70 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "12. " + CC.RESET + "100" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.DARK_RED + "Nuke" + CC.GRAY + " (clickable) " + CC.GRAY + "[" + (killStreak >= 100 ? CC.GREEN + "✔" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(ChatColor.GRAY + PivotConstants.CHAT_BAR);
    }

    @Command(names = {"ks give"}, permission = "ks.give")
    public static void ksGive(Player player, @Param(name = "amount") int amount) {
        KillStreak killStreak = Brawl.getInstance().getKillStreakManager().getKillStreak(amount);

        if(killStreak == null) {
            player.sendMessage(CC.RED + "Kill streak " + amount + " doesn't exist! Valid streaks are: " + Joiner.on(", ").join(Brawl.getInstance().getKillStreakManager().getKillStreaks().keySet()) + ".");
            return;
        }

        killStreak.onActivate(player);
        player.sendMessage(CC_SOUP.translate("&eYou have received &7" + killStreak.getDisplayMessage() + " &efor a streak of " + killStreak.getStreak() + "!"));
    }
}
