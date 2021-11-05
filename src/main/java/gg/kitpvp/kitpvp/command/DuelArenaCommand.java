package gg.kitpvp.kitpvp.command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.profile.ProfileHandler;
import rip.mine.spartan.command.Command;

public class DuelArenaCommand {

    @Command(names = {"1v1"}, permission = "")
    public static void duel(Player sender) {
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	
        if (!profile.isSpawnProt()) {
            sender.sendMessage(ChatColor.RED + "You need to be in spawn to warp to this location.");
            return;
        }

        ProfileHandler ph = KitsPlugin.getInstance().getProfileHandler();
        
        ph.warp(sender, ph.chooseDuelSpawnLocation(), 0, () -> {
                    ph.addArenaItems(sender);
                    profile.setDuelMode(true);
                    profile.setSelectedKit(null);
                }
        );
    }
}
