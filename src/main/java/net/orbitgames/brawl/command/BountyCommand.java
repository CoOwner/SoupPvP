package net.orbitgames.brawl.command;

import net.orbitgames.brawl.bounties.BountiesMenu;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.CC_SOUP;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.player.PlayerData;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.command.Command;
import net.orbitgames.spartan.command.Param;
import net.orbitgames.spartan.util.UUIDUtils;

import java.util.UUID;

/**
 * Created by Chris
 * Date: 26/04/2020
 * Time: 02:56
 */
public class BountyCommand {

    @Command(names = {"bountyhunter", "bh", "bounty"}, permission = "")
    public static void bounty(Player sender) {
        new BountiesMenu().openMenu(sender.getPlayer());
        sender.sendMessage(ChatColor.GOLD + "If you wish setting a bounty onto a player, use");
        sender.sendMessage(CC.I_GRAY + "/bounty set (player) (amount)");
    }

    @Command(names = {"bounty help", "bh help" ,"bountyhunter help"}, permission = "")
    public static void bountyHelp(Player sender) {
        sender.sendMessage(" ");
        sender.sendMessage(CC_SOUP.translate("&6&lBounty &7- &fHelp & Info"));
        sender.sendMessage(" ");
        sender.sendMessage(CC_SOUP.translate("&e/bounty &7- &fOpens the active bounties menu"));
        sender.sendMessage(CC_SOUP.translate("&e/bounty help &7- &fShows this help menu"));
        sender.sendMessage(CC_SOUP.translate("&e/bounty check <player> &7- &fCheck a player's bounty"));
        sender.sendMessage(CC_SOUP.translate("&e/bounty set <player> <amount> &7- &fUpdates player's bounty"));
        sender.sendMessage(" ");
    }

    @Command(names = {"bountyhunter set", "bh set", "bounty set"}, permission = "")
    public static void bountySet(Player sender, @Param(name = "target") String name, @Param(name = "amount") int amount) {
        UUID targetUUID = UUIDUtils.uuid(name);
//        Profile targetStarkProfile = Falcon.getInstance().getProfileHandler().getProfile(targetUUID).orElse(null);

        Profile targetProfile = Profile.getByUuid(targetUUID);

        if (targetProfile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        Profile profile = Profile.getByUuid(sender.getUniqueId());

        if (amount > profile.getCoins()) {
            sender.sendMessage(ChatColor.RED + "You don't have enough gold to do this!");
            return;
        }

        profile.setCoins(profile.getCoins() - amount);
        targetProfile.setBounty(targetProfile.getBounty() + amount);
        targetProfile.save();
        sender.sendMessage(CC.YELLOW + ("You have set a bounty of " + CC.D_GREEN + "$" + CC.GREEN + amount + CC.YELLOW + " gold on " + UUIDUtils.name(targetUUID) + CC.YELLOW + "."));
        Bukkit.broadcastMessage(profile.getName() + CC.YELLOW + " has placed a bounty worth " + CC.D_GREEN + "$" + CC.GREEN + amount + CC.YELLOW + " on " + targetProfile.getName() + CC.YELLOW + ".");
    }

    @Command(names = {"bounty check", "bounty info"}, permission = "")
    public static void bountyCheck(Player sender, @Param(name = "target") String name) {
        UUID targetUUID = UUIDUtils.uuid(name);
        Profile targetProfile = Profile.getByUuid(Bukkit.getOfflinePlayer(name).getUniqueId());

        if (targetProfile.getName() == null || targetUUID == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        if (targetProfile.getBounty() < 1) {
            sender.sendMessage(ChatColor.RED + "That player does not have a bounty!");
        }

        PlayerData data = PlayerData.getByUuid(targetUUID);
            sender.sendMessage(((data != null ? data.getDisplayRank().getColor() : "") + UUIDUtils.name(targetUUID) + CC.YELLOW + " has a bounty of " + CC.LIGHT_PURPLE + targetProfile.getBounty() + CC.YELLOW + "."));
    }
}
