package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.kit.Kit;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.profile.ProfileHandler;
import gg.kitpvp.kitpvp.region.Tag;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.spartan.util.PlayerUtils;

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

    	if (!profile.ownsKit(kit)) {
    		sender.sendMessage(ChatColor.RED + "You do not have access to " + kit.getName() + ChatColor.RED + "!");
            return;
    	}

    	if(profile.isDuelMode() || Tag.DUEL_LOBBY.isTagged(sender.getLocation()) || Tag.DUEL_SPAWN.isTagged(sender.getLocation())) return;
        
    	if ((profile.getSelectedKit() != null && !profile.isSpawnProt())) {
    		sender.sendMessage(ChatColor.RED + "You must have spawn protection to switch your kit.");
    		return;
    	}

    	kit.applyKit(sender);
    }

    @Command(names = {"clearkit", "nokit", "removekit", "resetkit", "ck", "rk"}, permission = "")
    public static void clearKit(Player sender) {
    	
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	
    	if (profile .getSelectedKit() == null) {
            sender.sendMessage(ChatColor.RED + "You do not have a kit equipped!");
            return;
    	}
    	
        if (!profile.isSpawnProt()) {
        	sender.sendMessage(ChatColor.RED + "You must have spawn protection to clear your kit.");
            return;
        }
        
        ProfileHandler ph = KitsPlugin.getInstance().getProfileHandler();
        
        profile.setSelectedKit(null);
        PlayerUtils.resetInventory(sender, GameMode.SURVIVAL);
        ph.addSpawnItems(sender);
        sender.sendMessage(ChatColor.YELLOW + "Your kit has been cleared.");
    }
}
