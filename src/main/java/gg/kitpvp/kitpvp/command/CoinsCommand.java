package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.util.CC_SOUP;
import gg.kitpvp.kitpvp.util.NumberUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;

/**
 * Created by Chris
 * Date: 26/09/2020
 * Time: 23:29
 */
public class CoinsCommand {

    @Command(names = {"Balance", "Econ", "Bal", "$", "gold"}, permission = "")
    public static void coinsCommand(Player sender) {
        Profile profile =  Profile.getByPlayer(sender.getPlayer());

        sender.sendMessage(CC_SOUP.translate("&eYou have &d" + NumberUtil.decimalFormat.format(profile.getCoins()) + " &ecoins."));
    }

    @Command(names = {"bal set"}, permission = "op")
    public static void coinsSetCommand(Player sender, @Param(name = "target") String target, @Param(name = "amount") int amount) {
        Profile targetProfile = Profile.getByUuid(Bukkit.getOfflinePlayer(target).getUniqueId());

        if (targetProfile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        targetProfile.setCoins(amount);

        sender.sendMessage(CC_SOUP.translate("&eYou have set &b" + targetProfile.getName() + "'s &ecoins to &d" + amount));
    }

    @Command(names = {"bal add"}, permission = "op")
    public static void coinsAddCommand(Player sender, @Param(name = "target") String target, @Param(name = "amount") int amount) {
        Profile targetProfile = Profile.getByUuid(Bukkit.getOfflinePlayer(target).getUniqueId());

        if (targetProfile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        targetProfile.setCoins(targetProfile.getCoins() + amount);

        sender.sendMessage(CC_SOUP.translate("&eYou have added &b" + amount + "'s &ecoins to &d" + targetProfile.getName()));
    }
}
