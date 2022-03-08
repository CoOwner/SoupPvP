package net.orbitgames.brawl.command;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.kit.Kit;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.profile.ProfileHandler;
import net.orbitgames.brawl.region.Tag;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.XPBarTimer;
import net.orbitgames.pivot.PivotConstants;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.pivot.util.StringUtil;
import net.orbitgames.spartan.command.Command;
import net.orbitgames.spartan.command.Param;
import net.orbitgames.spartan.util.PlayerUtils;

public class KitCommands {

    public static double A = 0.5, B = 0.9;

    @Command(names = {"changea"}, permission = "op")
    public static void asd(Player sender, @Param(name = "sheesh", defaultValue = "GUI SHHHH") double num) {
        A = num;
        sender.sendMessage("set a");
    }

    @Command(names = {"changeb"}, permission = "op")
    public static void asda(Player sender, @Param(name = "sheesh", defaultValue = "GUI SHHHH") double num) {
        B = num;
        sender.sendMessage("set b");
    }

    @Command(names = {"kit", "kits"}, permission = "")
    public static void kit(Player sender, @Param(name = "kit") Kit kit) {
    	
    	Profile profile = Profile.getByUuid(sender.getUniqueId());

    	Player player = (Player) sender.getPlayer();

        if (sender.hasMetadata("modmode")) {
            sender.sendMessage(ChatColor.RED + "You cannot apply a kit while in mod mode.");
            return;
        }

        if (!sender.hasPermission("op")) {
            if (kit.isDisabled()) {
                sender.sendMessage(ChatColor.RED + "This kit is disabled");
                sender.sendMessage(ChatColor.RED + "Reason: " + ChatColor.YELLOW + "unknown.");
                return;
            }
        }

    	if (!profile.ownsKit(kit)) {
    		sender.sendMessage(CC.GRAY + PivotConstants.CHAT_BAR_SMALL);
    		sender.sendMessage(CC.YELLOW + "You do not have access to " + CC.B_RED + kit.getName() + CC.YELLOW + "!");
    		sender.sendMessage(CC.YELLOW + "Purchase kits at our store or complete achievements to rent out kits.");
    		sender.sendMessage(CC.GOLD + "Donate at: " + CC.YELLOW + StringUtil.STORE_LINK);
            sender.sendMessage(CC.GRAY + PivotConstants.CHAT_BAR_SMALL);
            return;
    	}

    	if(profile.isDuelMode() || Tag.DUEL_LOBBY.isTagged(sender.getLocation()) || Tag.DUEL_SPAWN.isTagged(sender.getLocation()))
    	    return;
        
    	if ((profile.getSelectedKit() != null && !profile.isSpawnProt())) {
    		sender.sendMessage(ChatColor.RED + "You must have spawn protection to switch your kit.");
    		return;
    	}

        if (kit.isDisabled() && player.hasPermission("op")) {
            sender.sendMessage(CC_SOUP.translate("&c&lTHIS KIT IS DISABLED, BUT YOU HAVE ACCESS TO IT SINCE YOU'RE OPPED."));
            sender.sendMessage(CC_SOUP.translate("&7&oUse this at your own risk."));
        }

    	kit.applyKit(sender);
        
        if (sender.hasMetadata("CopyCat") && !profile.getSelectedKit().getName().equalsIgnoreCase("CopyCat")) {
            sender.removeMetadata("CopyCat", Brawl.getInstance());
        }
    }

    @Command(names = "kit toggle", permission = "op")
    public static void kitDisable(Player sender, @Param(name = "kit") String kitName) {
        Kit kit = Brawl.getInstance().getKitHandler().getKitByName(kitName);
        if (kit == null) {
            sender.sendMessage(ChatColor.RED + "No kit by this name.");
            return;
        }

        kit.setDisabled(!kit.isDisabled());
        sender.sendMessage(ChatColor.YELLOW + "The kit " + ChatColor.GOLD + kit.getName() + ChatColor.YELLOW + " toggled now equals " + ChatColor.GOLD + kit.isDisabled() + ChatColor.YELLOW + ".");
    }

    @Command(names = {"clearkit", "nokit", "removekit", "resetkit", "ck", "rk"}, permission = "")
    public static void clearKit(Player sender) {

        Profile profile = Profile.getByUuid(sender.getUniqueId());

        if (profile.getSelectedKit() == null) {
            sender.sendMessage(ChatColor.RED + "You do not have a kit equipped!");
            return;
        }

        if (!profile.isSpawnProt()) {
            sender.sendMessage(ChatColor.RED + "You must have spawn protection to clear your kit.");
            return;
        }

        ProfileHandler ph = Brawl.getInstance().getProfileHandler();

        profile.setSelectedKit(null);
        PlayerUtils.resetInventory(sender, GameMode.SURVIVAL);
        XPBarTimer.remove(sender.getPlayer());
        ph.addSpawnItems(sender);
        sender.sendMessage(ChatColor.YELLOW + "Your kit has been cleared.");

        if (sender.getHealth() >= 21 && !profile.getSelectedKit().getName().equalsIgnoreCase("Tank")) {
            sender.setMaxHealth(20);
        }

        if (sender.hasMetadata("CopyCat")) {
            sender.removeMetadata("CopyCat", Brawl.getInstance());
        }
    }
}
